package com.pylearn.app.data.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.pylearn.app.data.entity.Lesson
import kotlinx.coroutines.flow.Flow

@Dao
interface LessonDao {
    @Query("SELECT * FROM lessons WHERE topicId = :topicId ORDER BY orderIndex ASC")
    fun getLessonsByTopic(topicId: Int): Flow<List<Lesson>>

    @Query("SELECT * FROM lessons ORDER BY topicId ASC, orderIndex ASC")
    fun getAllLessons(): Flow<List<Lesson>>

    @Query("SELECT * FROM lessons WHERE id = :id")
    fun getLessonById(id: Int): Flow<Lesson?>

    @Query("SELECT * FROM lessons WHERE topicId = :topicId AND isUnlocked = 1 ORDER BY orderIndex ASC")
    fun getUnlockedLessonsByTopic(topicId: Int): Flow<List<Lesson>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertLessons(vararg lessons: Lesson)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAllLessons(lessons: List<Lesson>)

    @Query("UPDATE lessons SET isUnlocked = 1 WHERE id = :id")
    suspend fun unlockLesson(id: Int)

    @Query("SELECT COUNT(*) FROM lessons")
    suspend fun count(): Int

    @Query("DELETE FROM lessons")
    suspend fun deleteAll()
}