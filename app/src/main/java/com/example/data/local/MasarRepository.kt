package com.example.data.local

import com.example.domain.ChildProfile
import com.example.domain.CurriculumData
import com.example.domain.CustomPath
import com.example.domain.PathShareCodec
import com.example.domain.PathStation
import com.example.domain.SalahSlot
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class MasarRepository(private val dao: AppDao) {

    val profileFlow: Flow<ChildProfile> = dao.observeProfile().map { entity ->
        if (entity == null) {
            ChildProfile()
        } else {
            ChildProfile(
                name = entity.name,
                avatarIndex = entity.avatarIndex,
                totalStars = entity.totalStars,
                sorterBestScore = entity.sorterBestScore,
                quizBestScore = entity.quizBestScore,
                matchBestMoves = entity.matchBestMoves,
                dailyChallengeDay = entity.dailyChallengeDay,
                recitedSurahIds = entity.recitedSurahIdsCsv.split(",").map { it.trim() }.filter { it.isNotBlank() }.toSet(),
                writtenAyahCount = entity.writtenAyahCount,
                prayedTodayDay = entity.prayedTodayDay,
                prayedTodayIds = entity.prayedTodayCsv.split(",").map { it.trim() }.filter { it.isNotBlank() }.toSet(),
                familyTimeId = entity.familyTimeId,
                familyHadithId = entity.familyHadithId,
                familyGatheringCount = entity.familyGatheringCount
            )
        }
    }

    val completedLessonIdsFlow: Flow<Set<String>> = dao.observeCompletedLessonIds().map { it.toSet() }

    val pathsFlow: Flow<List<CustomPath>> = dao.observeAllPaths().map { list ->
        list.map { it.toDomain() }
    }

    suspend fun ensureSeeded() {
        if (dao.getProfileOnce() == null) {
            dao.upsertProfile(ChildProfileEntity())
        }
        if (dao.getPathCount() == 0) {
            CurriculumData.createStarterPeerPaths().forEach { starter ->
                dao.insertPath(
                    CustomPathEntity(
                        title = starter.title,
                        creatorName = starter.creatorName,
                        themeIndex = starter.themeIndex,
                        stationsJson = PathShareCodec.stationsToJson(starter.stations),
                        completedIndicesCsv = "",
                        isPeerImported = true,
                        shareCode = starter.shareCode,
                        createdAt = System.currentTimeMillis()
                    )
                )
            }
        }
    }

    suspend fun updateProfileIdentity(name: String, avatarIndex: Int) {
        val current = dao.getProfileOnce() ?: ChildProfileEntity()
        dao.upsertProfile(
            current.copy(
                name = name.trim().ifBlank { "بطل المستقبل" }.take(24),
                avatarIndex = avatarIndex.coerceIn(0, 3)
            )
        )
    }

    suspend fun addStars(stars: Int) {
        if (stars <= 0) return
        val current = dao.getProfileOnce() ?: ChildProfileEntity()
        dao.upsertProfile(current.copy(totalStars = current.totalStars + stars))
    }

    suspend fun completeLesson(lessonId: String, rewardStars: Int): Boolean {
        val current = dao.getProfileOnce() ?: ChildProfileEntity()
        dao.insertCompletedLesson(CompletedLessonEntity(lessonId = lessonId))
        dao.upsertProfile(current.copy(totalStars = current.totalStars + rewardStars))
        return true
    }

    suspend fun completeDailyChallenge(dayKey: String, bonusStars: Int) {
        val current = dao.getProfileOnce() ?: ChildProfileEntity()
        if (current.dailyChallengeDay != dayKey) {
            dao.upsertProfile(
                current.copy(
                    dailyChallengeDay = dayKey,
                    totalStars = current.totalStars + bonusStars
                )
            )
        }
    }

    suspend fun recordQuranRecitation(surahId: String, starsEarned: Int) {
        val current = dao.getProfileOnce() ?: ChildProfileEntity()
        val existingSet = current.recitedSurahIdsCsv.split(",").map { it.trim() }.filter { it.isNotBlank() }.toMutableSet()
        existingSet.add(surahId)
        dao.upsertProfile(
            current.copy(
                recitedSurahIdsCsv = existingSet.joinToString(","),
                totalStars = current.totalStars + starsEarned
            )
        )
    }

    suspend fun recordQuranWriting(starsEarned: Int) {
        val current = dao.getProfileOnce() ?: ChildProfileEntity()
        dao.upsertProfile(
            current.copy(
                writtenAyahCount = current.writtenAyahCount + 1,
                totalStars = current.totalStars + starsEarned
            )
        )
    }

    suspend fun togglePrayerForDay(dayKey: String, slot: SalahSlot): Boolean {
        val current = dao.getProfileOnce() ?: ChildProfileEntity()
        val activeSet = if (current.prayedTodayDay == dayKey) {
            current.prayedTodayCsv.split(",").map { it.trim() }.filter { it.isNotBlank() }.toMutableSet()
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
        dao.upsertProfile(
            current.copy(
                prayedTodayDay = dayKey,
                prayedTodayCsv = activeSet.joinToString(","),
                totalStars = if (addedNow) current.totalStars + 5 else current.totalStars
            )
        )
        return addedNow
    }

    suspend fun saveFamilyGatheringPlan(timeId: String, hadithId: String, bonusStars: Int) {
        val current = dao.getProfileOnce() ?: ChildProfileEntity()
        dao.upsertProfile(
            current.copy(
                familyTimeId = timeId,
                familyHadithId = hadithId,
                familyGatheringCount = current.familyGatheringCount + 1,
                totalStars = current.totalStars + bonusStars
            )
        )
    }

    suspend fun recordSorterResult(score: Int, starsEarned: Int) {
        val current = dao.getProfileOnce() ?: ChildProfileEntity()
        dao.upsertProfile(
            current.copy(
                totalStars = current.totalStars + starsEarned,
                sorterBestScore = maxOf(current.sorterBestScore, score)
            )
        )
    }

    suspend fun recordQuizResult(score: Int, starsEarned: Int) {
        val current = dao.getProfileOnce() ?: ChildProfileEntity()
        dao.upsertProfile(
            current.copy(
                totalStars = current.totalStars + starsEarned,
                quizBestScore = maxOf(current.quizBestScore, score)
            )
        )
    }

    suspend fun recordMatchResult(moves: Int, starsEarned: Int) {
        val current = dao.getProfileOnce() ?: ChildProfileEntity()
        val newBest = if (current.matchBestMoves == 0) moves else minOf(current.matchBestMoves, moves)
        dao.upsertProfile(
            current.copy(
                totalStars = current.totalStars + starsEarned,
                matchBestMoves = newBest
            )
        )
    }

    suspend fun createCustomPath(
        title: String,
        creatorName: String,
        themeIndex: Int,
        stations: List<PathStation>
    ): Long {
        val shareCode = PathShareCodec.encode(title, creatorName, themeIndex, stations)
        return dao.insertPath(
            CustomPathEntity(
                title = title.trim(),
                creatorName = creatorName.trim().ifBlank { "بطل المستقبل" },
                themeIndex = themeIndex.coerceIn(0, 3),
                stationsJson = PathShareCodec.stationsToJson(stations),
                completedIndicesCsv = "",
                isPeerImported = false,
                shareCode = shareCode
            )
        )
    }

    suspend fun importPeerPath(decoded: CustomPath): Long {
        return dao.insertPath(
            CustomPathEntity(
                title = decoded.title,
                creatorName = decoded.creatorName,
                themeIndex = decoded.themeIndex,
                stationsJson = PathShareCodec.stationsToJson(decoded.stations),
                completedIndicesCsv = "",
                isPeerImported = true,
                shareCode = decoded.shareCode
            )
        )
    }

    suspend fun markPathStationCompleted(path: CustomPath, stationIndex: Int, bonusStars: Int) {
        val updated = (path.completedIndices + stationIndex).sorted()
        val csv = updated.joinToString(",")
        dao.updatePathProgress(path.id, csv)
        if (!path.completedIndices.contains(stationIndex)) {
            addStars(bonusStars)
        }
    }

    suspend fun deletePath(pathId: Long) {
        dao.deletePathById(pathId)
    }

    private fun CustomPathEntity.toDomain(): CustomPath {
        val indices = completedIndicesCsv
            .split(",")
            .mapNotNull { it.trim().toIntOrNull() }
            .toSet()
        return CustomPath(
            id = id,
            title = title,
            creatorName = creatorName,
            themeIndex = themeIndex,
            stations = PathShareCodec.stationsFromJson(stationsJson),
            completedIndices = indices,
            isPeerImported = isPeerImported,
            shareCode = shareCode,
            createdAt = createdAt
        )
    }
}
