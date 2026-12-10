package com.example.data.remote

import androidx.annotation.Keep
import com.example.domain.ChildProfile
import com.example.domain.CustomPath
import com.example.domain.PathStation
import com.example.domain.StationKind
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

@Keep
@IgnoreExtraProperties
data class UserProgressDoc(
    @DocumentId val id: String = "",
    val userId: String = "",
    val name: String = "بطل المستقبل",
    val avatarIndex: Long = 0L,
    val totalStars: Long = 0L,
    val sorterBestScore: Long = 0L,
    val quizBestScore: Long = 0L,
    val matchBestMoves: Long = 0L,
    val dailyChallengeDay: String = "",
    val completedLessonIds: List<String> = emptyList(),
    val recitedSurahIds: List<String> = emptyList(),
    val writtenAyahCount: Long = 0L,
    val prayedTodayDay: String = "",
    val prayedTodayIds: List<String> = emptyList(),
    val familyTimeId: String = "after_maghrib",
    val familyHadithId: String = "h_prayer",
    val familyGatheringCount: Long = 0L,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    fun toDomain(): ChildProfile = ChildProfile(
        name = name.ifBlank { "بطل المستقبل" },
        avatarIndex = avatarIndex.toInt().coerceIn(0, 3),
        totalStars = totalStars.toInt().coerceAtLeast(0),
        sorterBestScore = sorterBestScore.toInt().coerceAtLeast(0),
        quizBestScore = quizBestScore.toInt().coerceAtLeast(0),
        matchBestMoves = matchBestMoves.toInt().coerceAtLeast(0),
        dailyChallengeDay = dailyChallengeDay,
        recitedSurahIds = recitedSurahIds.filter { it.isNotBlank() }.toSet(),
        writtenAyahCount = writtenAyahCount.toInt().coerceAtLeast(0),
        prayedTodayDay = prayedTodayDay,
        prayedTodayIds = prayedTodayIds.filter { it.isNotBlank() }.toSet(),
        familyTimeId = familyTimeId.ifBlank { "after_maghrib" },
        familyHadithId = familyHadithId.ifBlank { "h_prayer" },
        familyGatheringCount = familyGatheringCount.toInt().coerceAtLeast(0)
    )

    companion object {
        fun initialCreatePayload(uid: String, defaultName: String): Map<String, Any> = mapOf(
            "userId" to uid,
            "name" to defaultName.trim().ifBlank { "بطل المستقبل" }.take(24),
            "avatarIndex" to 0L,
            "totalStars" to 0L,
            "sorterBestScore" to 0L,
            "quizBestScore" to 0L,
            "matchBestMoves" to 0L,
            "dailyChallengeDay" to "",
            "completedLessonIds" to emptyList<String>(),
            "recitedSurahIds" to emptyList<String>(),
            "writtenAyahCount" to 0L,
            "prayedTodayDay" to "",
            "prayedTodayIds" to emptyList<String>(),
            "familyTimeId" to "after_maghrib",
            "familyHadithId" to "h_prayer",
            "familyGatheringCount" to 0L,
            "createdAt" to FieldValue.serverTimestamp(),
            "updatedAt" to FieldValue.serverTimestamp()
        )
    }
}

@Keep
@IgnoreExtraProperties
data class UserCustomPathDoc(
    @DocumentId val id: String = "",
    val userId: String = "",
    val title: String = "",
    val creatorName: String = "بطل المستقبل",
    val themeIndex: Long = 0L,
    val stations: List<Map<String, Any?>> = emptyList(),
    val completedIndices: List<Long> = emptyList(),
    val peerImported: Boolean = false,
    val shareCode: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    fun toDomain(): CustomPath {
        val stableId = (id.hashCode().toLong() and 0x7FFFFFFFL).let { if (it == 0L) 1L else it }
        return CustomPath(
            id = stableId,
            remoteId = id,
            title = title,
            creatorName = creatorName.ifBlank { "بطل المستقبل" },
            themeIndex = themeIndex.toInt().coerceIn(0, 3),
            stations = stations.map { stationFromMap(it) },
            completedIndices = completedIndices.map { it.toInt() }.toSet(),
            isPeerImported = peerImported,
            shareCode = shareCode,
            createdAt = (createdAt ?: Timestamp.now()).toDate().time
        )
    }

    companion object {
        fun createPayload(
            uid: String,
            title: String,
            creatorName: String,
            themeIndex: Int,
            stations: List<PathStation>,
            peerImported: Boolean,
            shareCode: String
        ): Map<String, Any> = mapOf(
            "userId" to uid,
            "title" to title.trim().ifBlank { "مسار القيم" }.take(80),
            "creatorName" to creatorName.trim().ifBlank { "بطل المستقبل" }.take(40),
            "themeIndex" to themeIndex.coerceIn(0, 3).toLong(),
            "stations" to stations.take(20).map { stationToMap(it) },
            "completedIndices" to emptyList<Long>(),
            "peerImported" to peerImported,
            "shareCode" to shareCode.take(16000),
            "createdAt" to FieldValue.serverTimestamp(),
            "updatedAt" to FieldValue.serverTimestamp()
        )

        fun stationToMap(st: PathStation): Map<String, Any> = mapOf(
            "id" to st.id,
            "kind" to st.kind.name,
            "refId" to st.refId,
            "title" to st.title,
            "prompt" to st.prompt,
            "options" to st.options,
            "correctIndex" to st.correctIndex.toLong(),
            "explanation" to st.explanation,
            "halalTag" to st.isHalalTag
        )

        @Suppress("UNCHECKED_CAST")
        fun stationFromMap(map: Map<String, Any?>): PathStation {
            val rawKind = map["kind"] as? String ?: StationKind.CUSTOM_SCENARIO.name
            val kind = StationKind.entries.firstOrNull { it.name == rawKind } ?: StationKind.CUSTOM_SCENARIO
            val optionsRaw = map["options"] as? List<*>
            val options = optionsRaw?.mapNotNull { it as? String }?.takeIf { it.isNotEmpty() }
                ?: listOf("صحيح", "غير صحيح")
            return PathStation(
                id = (map["id"] as? String).orEmpty(),
                kind = kind,
                refId = (map["refId"] as? String).orEmpty(),
                title = (map["title"] as? String).orEmpty(),
                prompt = (map["prompt"] as? String).orEmpty(),
                options = options,
                correctIndex = ((map["correctIndex"] as? Number)?.toInt() ?: 0).coerceIn(0, options.lastIndex),
                explanation = (map["explanation"] as? String).orEmpty(),
                isHalalTag = (map["halalTag"] as? Boolean) ?: true
            )
        }
    }
}
