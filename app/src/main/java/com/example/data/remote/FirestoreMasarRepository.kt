package com.example.data.remote

import android.content.Context
import com.example.R
import com.example.domain.ChildProfile
import com.example.domain.CurriculumData
import com.example.domain.CustomPath
import com.example.domain.PathShareCodec
import com.example.domain.PathStation
import com.example.domain.SalahSlot
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await

class FirestoreMasarRepository(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth = Firebase.auth
) {
    constructor(context: Context) : this(
        FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        )
    )

    private fun requireUserId(expectedUserId: String? = null): String {
        val uid = auth.currentUser?.uid
            ?: throw IllegalStateException("User must be signed in with Google before accessing Firestore.")
        if (expectedUserId != null) {
            check(uid == expectedUserId) { "Signed-in user changed; refusing cross-user access." }
        }
        return uid
    }

    fun observeProfileDoc(userId: String): Flow<UserProgressDoc> {
        val path = "users/$userId"
        return db.collection("users").document(userId)
            .snapshots()
            .map { snapshot ->
                snapshot.toObject(
                    UserProgressDoc::class.java,
                    DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                ) ?: UserProgressDoc(userId = userId)
            }
            .catch { error ->
                val firestoreError = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (firestoreError == null && error is CancellationException) throw error
                val exceptionToLog = firestoreError ?: (error as? Exception)
                if (exceptionToLog != null && auth.currentUser?.uid == userId) {
                    handleFirestoreError(exceptionToLog, OperationType.GET, path)
                }
                throw error
            }
    }

    fun observePaths(userId: String): Flow<List<CustomPath>> {
        val path = "users/$userId/paths"
        return db.collection("users").document(userId).collection("paths")
            .snapshots()
            .map { querySnapshot ->
                querySnapshot.toObjects(
                    UserCustomPathDoc::class.java,
                    DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                ).map { it.toDomain() }
                    .sortedByDescending { it.createdAt }
            }
            .catch { error ->
                val firestoreError = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (firestoreError == null && error is CancellationException) throw error
                val exceptionToLog = firestoreError ?: (error as? Exception)
                if (exceptionToLog != null && auth.currentUser?.uid == userId) {
                    handleFirestoreError(exceptionToLog, OperationType.LIST, path)
                }
                throw error
            }
    }

    suspend fun ensureSeeded(userId: String, displayNameHint: String?): Result<Unit> {
        val userDocPath = "users/$userId"
        return try {
            val uid = requireUserId(userId)
            val userRef = db.collection("users").document(uid)
            val userSnap = userRef.get().await()
            if (!userSnap.exists()) {
                val safeName = displayNameHint?.trim()?.takeIf { it.isNotBlank() }?.take(24) ?: "بطل المستقبل"
                userRef.set(UserProgressDoc.initialCreatePayload(uid, safeName)).await()
            }

            val pathsCol = userRef.collection("paths")
            val existingPaths = pathsCol.limit(1).get().await()
            if (existingPaths.isEmpty) {
                val starters = CurriculumData.createStarterPeerPaths()
                starters.forEachIndexed { idx, starter ->
                    val docId = "starter_${idx + 1}"
                    pathsCol.document(docId).set(
                        UserCustomPathDoc.createPayload(
                            uid = uid,
                            title = starter.title,
                            creatorName = starter.creatorName,
                            themeIndex = starter.themeIndex,
                            stations = starter.stations,
                            peerImported = true,
                            shareCode = starter.shareCode
                        )
                    ).await()
                }
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, userDocPath)
            Result.failure(e)
        }
    }

    suspend fun updateProfileIdentity(userId: String, name: String, avatarIndex: Int): Result<Unit> {
        val path = "users/$userId"
        return try {
            val uid = requireUserId(userId)
            val cleanName = name.trim().ifBlank { "بطل المستقبل" }.take(24)
            val cleanAvatar = avatarIndex.coerceIn(0, 3).toLong()
            db.collection("users").document(uid).update(
                mapOf(
                    "name" to cleanName,
                    "avatarIndex" to cleanAvatar,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun completeLesson(userId: String, lessonId: String, rewardStars: Int): Result<Unit> {
        val path = "users/$userId"
        return try {
            val uid = requireUserId(userId)
            require(lessonId.isNotBlank() && lessonId.length <= 64) { "Invalid lessonId" }
            val userRef = db.collection("users").document(uid)
            val snap = userRef.get().await()
            val current = snap.toObject(UserProgressDoc::class.java) ?: UserProgressDoc(userId = uid)
            val updatedLessons = (current.completedLessonIds + lessonId).distinct().take(100)
            userRef.update(
                mapOf(
                    "completedLessonIds" to updatedLessons,
                    "totalStars" to (current.totalStars + rewardStars.coerceAtLeast(0)),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun completeDailyChallenge(userId: String, dayKey: String, bonusStars: Int): Result<Unit> {
        val path = "users/$userId"
        return try {
            val uid = requireUserId(userId)
            val cleanDay = dayKey.trim().take(20)
            val userRef = db.collection("users").document(uid)
            val current = userRef.get().await().toObject(UserProgressDoc::class.java) ?: UserProgressDoc(userId = uid)
            if (current.dailyChallengeDay != cleanDay) {
                userRef.update(
                    mapOf(
                        "dailyChallengeDay" to cleanDay,
                        "totalStars" to (current.totalStars + bonusStars.coerceAtLeast(0)),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun recordQuranRecitation(userId: String, surahId: String, starsEarned: Int): Result<Unit> {
        val path = "users/$userId"
        return try {
            val uid = requireUserId(userId)
            require(surahId.isNotBlank() && surahId.length <= 40) { "Invalid surahId" }
            val userRef = db.collection("users").document(uid)
            val current = userRef.get().await().toObject(UserProgressDoc::class.java) ?: UserProgressDoc(userId = uid)
            val updatedSurahs = (current.recitedSurahIds + surahId).distinct().take(50)
            userRef.update(
                mapOf(
                    "recitedSurahIds" to updatedSurahs,
                    "totalStars" to (current.totalStars + starsEarned.coerceAtLeast(0)),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun recordQuranWriting(userId: String, starsEarned: Int): Result<Unit> {
        val path = "users/$userId"
        return try {
            val uid = requireUserId(userId)
            db.collection("users").document(uid).update(
                mapOf(
                    "writtenAyahCount" to FieldValue.increment(1L),
                    "totalStars" to FieldValue.increment(starsEarned.coerceAtLeast(0).toLong()),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun togglePrayerForDay(userId: String, dayKey: String, slot: SalahSlot): Result<Boolean> {
        val path = "users/$userId"
        return try {
            val uid = requireUserId(userId)
            val cleanDay = dayKey.trim().take(20)
            val userRef = db.collection("users").document(uid)
            val current = userRef.get().await().toObject(UserProgressDoc::class.java) ?: UserProgressDoc(userId = uid)
            val activeSet = if (current.prayedTodayDay == cleanDay) {
                current.prayedTodayIds.toMutableSet()
            } else {
                mutableSetOf()
            }
            val addedNow = if (activeSet.contains(slot.id)) {
                activeSet.remove(slot.id)
                false
            } else {
                activeSet.add(slot.id)
                true
            }
            val newStars = if (addedNow) current.totalStars + 5L else current.totalStars
            userRef.update(
                mapOf(
                    "prayedTodayDay" to cleanDay,
                    "prayedTodayIds" to activeSet.toList().take(10),
                    "totalStars" to newStars,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(addedNow)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun saveFamilyGatheringPlan(
        userId: String,
        timeId: String,
        hadithId: String,
        bonusStars: Int
    ): Result<Unit> {
        val path = "users/$userId"
        return try {
            val uid = requireUserId(userId)
            db.collection("users").document(uid).update(
                mapOf(
                    "familyTimeId" to timeId.trim().take(40),
                    "familyHadithId" to hadithId.trim().take(40),
                    "familyGatheringCount" to FieldValue.increment(1L),
                    "totalStars" to FieldValue.increment(bonusStars.coerceAtLeast(0).toLong()),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun recordSorterResult(userId: String, score: Int, starsEarned: Int): Result<Unit> {
        val path = "users/$userId"
        return try {
            val uid = requireUserId(userId)
            val userRef = db.collection("users").document(uid)
            val current = userRef.get().await().toObject(UserProgressDoc::class.java) ?: UserProgressDoc(userId = uid)
            val best = maxOf(current.sorterBestScore, score.coerceIn(0, 10000).toLong())
            userRef.update(
                mapOf(
                    "sorterBestScore" to best,
                    "totalStars" to (current.totalStars + starsEarned.coerceAtLeast(0)),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun recordQuizResult(userId: String, score: Int, starsEarned: Int): Result<Unit> {
        val path = "users/$userId"
        return try {
            val uid = requireUserId(userId)
            val userRef = db.collection("users").document(uid)
            val current = userRef.get().await().toObject(UserProgressDoc::class.java) ?: UserProgressDoc(userId = uid)
            val best = maxOf(current.quizBestScore, score.coerceIn(0, 10000).toLong())
            userRef.update(
                mapOf(
                    "quizBestScore" to best,
                    "totalStars" to (current.totalStars + starsEarned.coerceAtLeast(0)),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun recordMatchResult(userId: String, moves: Int, starsEarned: Int): Result<Unit> {
        val path = "users/$userId"
        return try {
            val uid = requireUserId(userId)
            val safeMoves = moves.coerceIn(1, 1000).toLong()
            val userRef = db.collection("users").document(uid)
            val current = userRef.get().await().toObject(UserProgressDoc::class.java) ?: UserProgressDoc(userId = uid)
            val newBest = if (current.matchBestMoves == 0L) safeMoves else minOf(current.matchBestMoves, safeMoves)
            userRef.update(
                mapOf(
                    "matchBestMoves" to newBest,
                    "totalStars" to (current.totalStars + starsEarned.coerceAtLeast(0)),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun createCustomPath(
        userId: String,
        title: String,
        creatorName: String,
        themeIndex: Int,
        stations: List<PathStation>
    ): Result<String> {
        var docPath = "users/$userId/paths"
        return try {
            val uid = requireUserId(userId)
            require(title.trim().isNotEmpty() && stations.isNotEmpty()) { "Invalid custom path" }
            val docRef = db.collection("users").document(uid).collection("paths").document()
            docPath = docRef.path
            val shareCode = PathShareCodec.encode(title, creatorName, themeIndex, stations)
            docRef.set(
                UserCustomPathDoc.createPayload(
                    uid = uid,
                    title = title,
                    creatorName = creatorName,
                    themeIndex = themeIndex,
                    stations = stations,
                    peerImported = false,
                    shareCode = shareCode
                )
            ).await()
            Result.success(docRef.id)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun importPeerPath(userId: String, decoded: CustomPath): Result<CustomPath> {
        var docPath = "users/$userId/paths"
        return try {
            val uid = requireUserId(userId)
            require(decoded.stations.isNotEmpty()) { "Imported path must have stations" }
            val docRef = db.collection("users").document(uid).collection("paths").document()
            docPath = docRef.path
            docRef.set(
                UserCustomPathDoc.createPayload(
                    uid = uid,
                    title = decoded.title,
                    creatorName = decoded.creatorName,
                    themeIndex = decoded.themeIndex,
                    stations = decoded.stations,
                    peerImported = true,
                    shareCode = decoded.shareCode
                )
            ).await()
            val stableId = (docRef.id.hashCode().toLong() and 0x7FFFFFFFL).let { if (it == 0L) 1L else it }
            Result.success(decoded.copy(id = stableId, remoteId = docRef.id))
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun markPathStationCompleted(
        userId: String,
        path: CustomPath,
        stationIndex: Int,
        bonusStars: Int
    ): Result<Unit> {
        val docId = path.remoteId
        val docPath = "users/$userId/paths/$docId"
        return try {
            val uid = requireUserId(userId)
            require(docId.isNotBlank()) { "Path document ID is blank" }
            val updated = (path.completedIndices + stationIndex).sorted().map { it.toLong() }.take(20)
            db.collection("users").document(uid).collection("paths").document(docId)
                .update(
                    mapOf(
                        "completedIndices" to updated,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            if (!path.completedIndices.contains(stationIndex) && bonusStars > 0) {
                db.collection("users").document(uid).update(
                    mapOf(
                        "totalStars" to FieldValue.increment(bonusStars.toLong()),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun deletePath(userId: String, remoteId: String): Result<Unit> {
        val docPath = "users/$userId/paths/$remoteId"
        return try {
            val uid = requireUserId(userId)
            require(remoteId.isNotBlank()) { "Path ID must not be blank" }
            db.collection("users").document(uid).collection("paths").document(remoteId)
                .delete()
                .await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, docPath)
            Result.failure(e)
        }
    }
}
