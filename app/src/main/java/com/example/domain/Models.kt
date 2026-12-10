package com.example.domain

enum class BehaviorWorld(
    val id: String,
    val title: String,
    val subtitle: String,
    val emoji: String
) {
    MANNERS_HONESTY(
        id = "manners_honesty",
        title = "الصدق والأمانة",
        subtitle = "أخلاق المسلم الصغير في كل مكان",
        emoji = "🌟"
    ),
    HALAL_FOOD(
        id = "halal_food",
        title = "الطعام والشراب",
        subtitle = "الحلال الطيب وآداب المائدة",
        emoji = "🍎"
    ),
    GOOD_SPEECH(
        id = "good_speech",
        title = "أدب اللسان والصحبة",
        subtitle = "الكلمة الطيبة وحسن معاملة الأصدقاء",
        emoji = "💬"
    ),
    DAILY_HALAL_HARAM(
        id = "daily_halal_haram",
        title = "الحلال والحرام اليومي",
        subtitle = "سلوكيات ذكية تحمينا وتنور يومنا",
        emoji = "🕌"
    )
}

enum class RulingType(val label: String) {
    HALAL("حلال ومستحب"),
    ADAB("أدب جميل"),
    HARAM("حرام - نبتعد عنه")
}

data class ValueLesson(
    val id: String,
    val world: BehaviorWorld,
    val title: String,
    val ruling: RulingType,
    val shortSummary: String,
    val detailedGuidance: String,
    val wisdomNote: String,
    val scenarioQuestion: String,
    val options: List<String>,
    val correctOptionIndex: Int,
    val feedbackCorrect: String,
    val feedbackWrong: String
)

data class SorterChallenge(
    val id: String,
    val statement: String,
    val isHalalOrGood: Boolean,
    val explanation: String,
    val world: BehaviorWorld
)

data class MatchPair(
    val id: String,
    val valueTitle: String,
    val actionTitle: String
)

enum class StationKind {
    LESSON_REF,
    SORTER_REF,
    CUSTOM_SCENARIO
}

data class PathStation(
    val id: String,
    val kind: StationKind,
    val refId: String = "",
    val title: String,
    val prompt: String,
    val options: List<String>,
    val correctIndex: Int,
    val explanation: String,
    val isHalalTag: Boolean = true
)

data class CustomPath(
    val id: Long = 0L,
    val remoteId: String = "",
    val title: String,
    val creatorName: String,
    val themeIndex: Int = 0,
    val stations: List<PathStation>,
    val completedIndices: Set<Int> = emptySet(),
    val isPeerImported: Boolean = false,
    val shareCode: String = "",
    val createdAt: Long = System.currentTimeMillis()
) {
    val isFullyCompleted: Boolean
        get() = stations.isNotEmpty() && completedIndices.size >= stations.size
}

data class BadgeInfo(
    val id: String,
    val title: String,
    val description: String,
    val emoji: String,
    val unlocked: Boolean,
    val progressText: String
)

data class ChildProfile(
    val name: String = "بطل المستقبل",
    val avatarIndex: Int = 0,
    val totalStars: Int = 0,
    val sorterBestScore: Int = 0,
    val quizBestScore: Int = 0,
    val matchBestMoves: Int = 0,
    val dailyChallengeDay: String = "",
    val recitedSurahIds: Set<String> = emptySet(),
    val writtenAyahCount: Int = 0,
    val prayedTodayDay: String = "",
    val prayedTodayIds: Set<String> = emptySet(),
    val familyTimeId: String = "after_maghrib",
    val familyHadithId: String = "h_prayer",
    val familyGatheringCount: Int = 0
) {
    val levelNumber: Int
        get() = (totalStars / 60) + 1

    val levelTitle: String
        get() = when {
            totalStars >= 300 -> "سفير الأخلاق"
            totalStars >= 180 -> "فارس القيم"
            totalStars >= 100 -> "نجم الأدب"
            totalStars >= 40 -> "صديق الخير"
            else -> "برعم القيم"
        }

    val starsIntoCurrentLevel: Int
        get() = totalStars % 60
}
