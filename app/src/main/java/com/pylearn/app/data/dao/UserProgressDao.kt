package com.pylearn.app.data.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.pylearn.app.data.entity.UserProgress
import kotlinx.coroutines.flow.Flow

@Dao
interface UserProgressDao {
    @Query("SELECT * FROM user_progress WHERE userId = :userId")
    fun getProgress(userId: Int): Flow<UserProgress?>

    @Query("SELECT * FROM user_progress WHERE userId = :userId")
    suspend fun getProgressOnce(userId: Int): UserProgress?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertProgress(progress: UserProgress)

    @Query("UPDATE user_progress SET totalXp = totalXp + :amount WHERE userId = :userId")
    suspend fun addXp(userId: Int, amount: Int)

    @Query("UPDATE user_progress SET currentStreak = :streak, lastActiveDay = :day WHERE userId = :userId")
    suspend fun updateStreak(userId: Int, streak: Int, day: Long)

    @Query("UPDATE user_progress SET lastLessonId = :lessonId, lastTopicId = :topicId WHERE userId = :userId")
    suspend fun updateLastPosition(userId: Int, lessonId: Int, topicId: Int)

    @Query("UPDATE user_progress SET completedLessons = :lessons WHERE userId = :userId")
    suspend fun updateCompletedLessons(userId: Int, lessons: String)

    @Query("UPDATE user_progress SET completedExercises = :exercises WHERE userId = :userId")
    suspend fun updateCompletedExercises(userId: Int, exercises: String)

    @Query("UPDATE user_progress SET testScores = :scores WHERE userId = :userId")
    suspend fun updateTestScores(userId: Int, scores: String)

    @Query("UPDATE user_progress SET unlockedTopics = :topics WHERE userId = :userId")
    suspend fun updateUnlockedTopics(userId: Int, topics: String)

    @Query("UPDATE user_progress SET achievements = :achievements WHERE userId = :userId")
    suspend fun updateAchievements(userId: Int, achievements: String)

    @Query("DELETE FROM user_progress")
    suspend fun deleteAll()
}
