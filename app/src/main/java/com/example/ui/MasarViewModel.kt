package com.example.ui

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.remote.FirestoreMasarRepository
import com.example.data.remote.UserProgressDoc
import com.example.domain.BadgeInfo
import com.example.domain.ChildProfile
import com.example.domain.CustomPath
import com.example.domain.PathShareCodec
import com.example.domain.PathStation
import com.example.domain.SalahSlot
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

data class MasarUiState(
    val profile: ChildProfile = ChildProfile(),
    val completedLessonIds: Set<String> = emptySet(),
    val myPaths: List<CustomPath> = emptyList(),
    val peerPaths: List<CustomPath> = emptyList(),
    val badges: List<BadgeInfo> = emptyList(),
    val todayKey: String = "",
    val isDailyCompleted: Boolean = false,
    val prayedTodayIds: Set<String> = emptySet(),
    val snackbarMessage: String? = null,
    val cloudError: String? = null
)

class MasarViewModel(
    private val repository: FirestoreMasarRepository,
    private val currentUserId: String,
    initialDisplayName: String? = null
) : ViewModel() {

    private val _snackbarMessage = MutableStateFlow<String?>(null)

    private val todayKey: String
        get() = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())

    private val profileStream = repository.observeProfileDoc(currentUserId)
        .map<UserProgressDoc, Result<UserProgressDoc>> { Result.success(it) }
        .catch { error ->
            val firestoreError = generateSequence(error) { it.cause }
                .filterIsInstance<FirebaseFirestoreException>()
                .firstOrNull()
            if (firestoreError == null && error is CancellationException) throw error
            val rootError = firestoreError ?: error
            Log.w(TAG, "Error observing profile", rootError)
            emit(Result.failure(rootError))
        }

    private val pathsStream = repository.observePaths(currentUserId)
        .map<List<CustomPath>, Result<List<CustomPath>>> { Result.success(it) }
        .catch { error ->
            val firestoreError = generateSequence(error) { it.cause }
                .filterIsInstance<FirebaseFirestoreException>()
                .firstOrNull()
            if (firestoreError == null && error is CancellationException) throw error
            val rootError = firestoreError ?: error
            Log.w(TAG, "Error observing paths", rootError)
            emit(Result.failure(rootError))
        }

    val uiState: StateFlow<MasarUiState> = combine(
        profileStream,
        pathsStream,
        _snackbarMessage
    ) { profileResult, pathsResult, snackbar ->
        val doc = profileResult.getOrNull() ?: UserProgressDoc(userId = currentUserId)
        val profile = doc.toDomain()
        val completedLessons = doc.completedLessonIds.filter { it.isNotBlank() }.toSet()
        val allPaths = pathsResult.getOrNull().orEmpty()
        val myPaths = allPaths.filter { !it.isPeerImported }
        val peerPaths = allPaths.filter { it.isPeerImported }
        val badges = computeBadges(profile, completedLessons, myPaths, peerPaths)
        val day = todayKey
        val activePrayers = if (profile.prayedTodayDay == day) profile.prayedTodayIds else emptySet()
        val streamError = profileResult.exceptionOrNull()?.localizedMessage
            ?: pathsResult.exceptionOrNull()?.localizedMessage

        MasarUiState(
            profile = profile,
            completedLessonIds = completedLessons,
            myPaths = myPaths,
            peerPaths = peerPaths,
            badges = badges,
            todayKey = day,
            isDailyCompleted = profile.dailyChallengeDay == day,
            prayedTodayIds = activePrayers,
            snackbarMessage = snackbar,
            cloudError = streamError
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
        initialValue = MasarUiState(todayKey = todayKey)
    )

    init {
        viewModelScope.launch {
            repository.ensureSeeded(currentUserId, initialDisplayName)
                .onFailure { err ->
                    Log.w(TAG, "Failed to ensure cloud profile seed", err)
                }
        }
    }

    fun clearSnackbar() {
        _snackbarMessage.value = null
    }

    fun showMessage(msg: String) {
        _snackbarMessage.value = msg
    }

    fun updateIdentity(name: String, avatarIndex: Int) {
        viewModelScope.launch {
            val clean = name.trim().ifBlank { "بطل المستقبل" }
            repository.updateProfileIdentity(currentUserId, clean, avatarIndex)
                .onSuccess {
                    _snackbarMessage.value = "أهلاً بك يا $clean! تم حفظ اسمك في السحابة 🌟"
                }
                .onFailure {
                    _snackbarMessage.value = "تعذّر حفظ الاسم في السحابة، تأكد من الاتصال وحاول مرة أخرى."
                }
        }
    }

    fun markLessonCompleted(lessonId: String) {
        val alreadyDone = uiState.value.completedLessonIds.contains(lessonId)
        val childName = uiState.value.profile.name
        val stars = if (alreadyDone) 3 else 15
        viewModelScope.launch {
            repository.completeLesson(currentUserId, lessonId, stars)
                .onSuccess {
                    _snackbarMessage.value = if (alreadyDone) {
                        "مراجعة رائعة يا $childName! +3 نجوم ⭐"
                    } else {
                        "أحسنت يا $childName! أتممت الدرس وحصلت على +15 نجمة ⭐"
                    }
                }
                .onFailure {
                    _snackbarMessage.value = "تعذّر حفظ التقدم سحابياً، حاول مرة أخرى."
                }
        }
    }

    fun completeDailyChallenge() {
        val childName = uiState.value.profile.name
        viewModelScope.launch {
            repository.completeDailyChallenge(currentUserId, todayKey, 20)
                .onSuccess {
                    _snackbarMessage.value = "بطل اليوم يا $childName! +20 نجمة 🌟"
                }
        }
    }

    fun togglePrayer(slot: SalahSlot) {
        val childName = uiState.value.profile.name
        viewModelScope.launch {
            repository.togglePrayerForDay(currentUserId, todayKey, slot)
                .onSuccess { added ->
                    if (added) {
                        _snackbarMessage.value = "يا $childName، ${slot.encouragement} (+5 نجوم ⭐)"
                    }
                }
        }
    }

    fun recordQuranRecitation(surahId: String, accuracyPercent: Int) {
        val childName = uiState.value.profile.name
        val stars = if (accuracyPercent >= 70) 15 else 5
        viewModelScope.launch {
            repository.recordQuranRecitation(currentUserId, surahId, stars)
                .onSuccess {
                    _snackbarMessage.value = if (accuracyPercent >= 70) {
                        "ما شاء الله يا $childName! تسميع ممتاز ($accuracyPercent%) +$stars نجمة 📖⭐"
                    } else {
                        "محاولة جميلة يا $childName! واصل المراجعة +$stars نجوم ⭐"
                    }
                }
        }
    }

    fun recordQuranWriting(surahName: String) {
        val childName = uiState.value.profile.name
        viewModelScope.launch {
            repository.recordQuranWriting(currentUserId, 10)
                .onSuccess {
                    _snackbarMessage.value = "خط جميل يا $childName! أتممت كتابة آية من $surahName (+10 نجوم ✍️⭐)"
                }
        }
    }

    fun saveFamilyGatheringPlan(timeId: String, hadithId: String) {
        val childName = uiState.value.profile.name
        viewModelScope.launch {
            repository.saveFamilyGatheringPlan(currentUserId, timeId, hadithId, 15)
                .onSuccess {
                    _snackbarMessage.value = "يا $childName، تم حفظ موعد لمّة الأسرة والحديث المختار (+15 نجمة 👨‍👩‍👧‍👦⭐)"
                }
        }
    }

    fun recordSorterGame(score: Int, starsEarned: Int) {
        viewModelScope.launch {
            repository.recordSorterResult(currentUserId, score, starsEarned)
                .onSuccess {
                    if (starsEarned > 0) {
                        _snackbarMessage.value = "عمل رائع في فرز الحلال والحرام! +$starsEarned نجمة ⭐"
                    }
                }
        }
    }

    fun recordQuizGame(score: Int, starsEarned: Int) {
        viewModelScope.launch {
            repository.recordQuizResult(currentUserId, score, starsEarned)
                .onSuccess {
                    if (starsEarned > 0) {
                        _snackbarMessage.value = "تحدي المواقف الذكية: +$starsEarned نجمة ⭐"
                    }
                }
        }
    }

    fun recordMatchGame(moves: Int, starsEarned: Int) {
        viewModelScope.launch {
            repository.recordMatchResult(currentUserId, moves, starsEarned)
                .onSuccess {
                    if (starsEarned > 0) {
                        _snackbarMessage.value = "ذاكرة ذهبية! +$starsEarned نجمة ⭐"
                    }
                }
        }
    }

    fun saveCustomPath(
        title: String,
        themeIndex: Int,
        stations: List<PathStation>,
        onSaved: () -> Unit = {}
    ) {
        viewModelScope.launch {
            val creator = uiState.value.profile.name
            repository.createCustomPath(currentUserId, title, creator, themeIndex, stations)
                .onSuccess {
                    _snackbarMessage.value = "تم حفظ مسارك الجديد سحابياً! يمكنك مشاركته مع أقرانك الآن 🎉"
                    onSaved()
                }
                .onFailure {
                    _snackbarMessage.value = "تعذّر حفظ المسار، تأكد من الاتصال بالإنترنت."
                }
        }
    }

    fun importPeerPathFromCode(rawCode: String, onResult: (Boolean, CustomPath?) -> Unit) {
        val decoded = PathShareCodec.decode(rawCode)
        if (decoded == null) {
            onResult(false, null)
            return
        }
        viewModelScope.launch {
            repository.importPeerPath(currentUserId, decoded)
                .onSuccess { savedPath ->
                    _snackbarMessage.value = "تم استيراد مسار «${decoded.title}» من ${decoded.creatorName}!"
                    onResult(true, savedPath)
                }
                .onFailure {
                    onResult(false, null)
                }
        }
    }

    fun completePathStation(path: CustomPath, stationIndex: Int) {
        viewModelScope.launch {
            val isNew = !path.completedIndices.contains(stationIndex)
            val willFinishPath = isNew && (path.completedIndices.size + 1 >= path.stations.size)
            val bonus = when {
                willFinishPath -> 25
                isNew -> 10
                else -> 0
            }
            repository.markPathStationCompleted(currentUserId, path, stationIndex, bonus)
                .onSuccess {
                    if (willFinishPath) {
                        _snackbarMessage.value = "مبروك! أكملت المسار بالكامل وحصلت على +25 نجمة 🏆"
                    } else if (isNew) {
                        _snackbarMessage.value = "تم فتح المحطة التالية! +10 نجوم ⭐"
                    }
                }
        }
    }

    fun deletePath(pathId: Long) {
        val allPaths = uiState.value.myPaths + uiState.value.peerPaths
        val targetRemoteId = allPaths.firstOrNull { it.id == pathId }?.remoteId
        if (targetRemoteId.isNullOrBlank()) return
        viewModelScope.launch {
            repository.deletePath(currentUserId, targetRemoteId)
                .onSuccess {
                    _snackbarMessage.value = "تم حذف المسار"
                }
        }
    }

    private fun computeBadges(
        profile: ChildProfile,
        completedLessons: Set<String>,
        myPaths: List<CustomPath>,
        peerPaths: List<CustomPath>
    ): List<BadgeInfo> {
        val peerCompleted = peerPaths.count { it.isFullyCompleted }
        return listOf(
            BadgeInfo(
                id = "b_first_step",
                title = "بداية الخير",
                description = "أتمم أول درس من دروس القيم والآداب",
                emoji = "🌱",
                unlocked = completedLessons.isNotEmpty(),
                progressText = "${completedLessons.size.coerceAtMost(1)} / 1"
            ),
            BadgeInfo(
                id = "b_quran_reciter",
                title = "حافظ القرآن الصغير",
                description = "أتمم تسميع سورة أو أكثر في صفحة القرآن",
                emoji = "📖",
                unlocked = profile.recitedSurahIds.isNotEmpty(),
                progressText = "${profile.recitedSurahIds.size.coerceAtMost(1)} / 1"
            ),
            BadgeInfo(
                id = "b_quran_writer",
                title = "خطاط الآيات",
                description = "اكتب 3 آيات في لوحة الكتابة القرآنية",
                emoji = "✍️",
                unlocked = profile.writtenAyahCount >= 3,
                progressText = "${profile.writtenAyahCount.coerceAtMost(3)} / 3"
            ),
            BadgeInfo(
                id = "b_family_hero",
                title = "نجم لَمّة الأسرة",
                description = "خطط لتجمع عائلي وحدد الوقت والحديث المناسب",
                emoji = "👨‍👩‍👧‍👦",
                unlocked = profile.familyGatheringCount > 0,
                progressText = "${profile.familyGatheringCount.coerceAtMost(1)} / 1"
            ),
            BadgeInfo(
                id = "b_halal_hero",
                title = "حارس الحلال",
                description = "احصل على 60 نقطة أو أكثر في لعبة فرز الحلال والحرام",
                emoji = "🛡️",
                unlocked = profile.sorterBestScore >= 60,
                progressText = "${profile.sorterBestScore.coerceAtMost(60)} / 60"
            ),
            BadgeInfo(
                id = "b_path_maker",
                title = "مهندس المسارات",
                description = "صمم مسارك الخاص الأول لتشاركه مع أقرانك",
                emoji = "🗺️",
                unlocked = myPaths.isNotEmpty(),
                progressText = "${myPaths.size.coerceAtMost(1)} / 1"
            ),
            BadgeInfo(
                id = "b_peer_friend",
                title = "رفيق الأقران",
                description = "أكمل مساراً صممه أحد أقرانك",
                emoji = "🤝",
                unlocked = peerCompleted > 0,
                progressText = "${peerCompleted.coerceAtMost(1)} / 1"
            ),
            BadgeInfo(
                id = "b_ambassador",
                title = "بطل المستقبل",
                description = "اجمع 150 نجمة من القرآن والصلاة والألعاب والمسارات",
                emoji = "👑",
                unlocked = profile.totalStars >= 150,
                progressText = "${profile.totalStars.coerceAtMost(150)} / 150"
            )
        )
    }

    private companion object {
        const val TAG = "MasarViewModel"
        const val STOP_TIMEOUT_MILLIS = 5000L
    }
}
