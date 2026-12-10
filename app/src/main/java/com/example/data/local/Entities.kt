package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "child_profile")
data class ChildProfileEntity(
    @PrimaryKey val id: Int = 1,
    val name: String = "بطل المستقبل",
    val avatarIndex: Int = 0,
    val totalStars: Int = 0,
    val sorterBestScore: Int = 0,
    val quizBestScore: Int = 0,
    val matchBestMoves: Int = 0,
    val dailyChallengeDay: String = "",
    val recitedSurahIdsCsv: String = "",
    val writtenAyahCount: Int = 0,
    val prayedTodayDay: String = "",
    val prayedTodayCsv: String = "",
    val familyTimeId: String = "after_maghrib",
    val familyHadithId: String = "h_prayer",
    val familyGatheringCount: Int = 0
)

@Entity(tableName = "completed_lessons")
data class CompletedLessonEntity(
    @PrimaryKey val lessonId: String,
    val completedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "custom_paths")
data class CustomPathEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val title: String,
    val creatorName: String,
    val themeIndex: Int,
    val stationsJson: String,
    val completedIndicesCsv: String = "",
    val isPeerImported: Boolean = false,
    val shareCode: String,
    val createdAt: Long = System.currentTimeMillis()
)
