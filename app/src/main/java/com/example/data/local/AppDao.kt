package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface AppDao {
    @Query("SELECT * FROM child_profile WHERE id = 1")
    fun observeProfile(): Flow<ChildProfileEntity?>

    @Query("SELECT * FROM child_profile WHERE id = 1")
    suspend fun getProfileOnce(): ChildProfileEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertProfile(profile: ChildProfileEntity)

    @Query("SELECT lessonId FROM completed_lessons")
    fun observeCompletedLessonIds(): Flow<List<String>>

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertCompletedLesson(entity: CompletedLessonEntity)

    @Query("SELECT * FROM custom_paths ORDER BY createdAt DESC")
    fun observeAllPaths(): Flow<List<CustomPathEntity>>

    @Query("SELECT COUNT(*) FROM custom_paths")
    suspend fun getPathCount(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPath(path: CustomPathEntity): Long

    @Query("UPDATE custom_paths SET completedIndicesCsv = :csv WHERE id = :pathId")
    suspend fun updatePathProgress(pathId: Long, csv: String)

    @Query("DELETE FROM custom_paths WHERE id = :pathId")
    suspend fun deletePathById(pathId: Long)
}
