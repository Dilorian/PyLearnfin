package com.pylearn.app.data.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.pylearn.app.data.entity.TestQuestion
import kotlinx.coroutines.flow.Flow

@Dao
interface TestQuestionDao {
    @Query("SELECT * FROM test_questions WHERE topicId = :topicId ORDER BY orderIndex ASC")
    fun getQuestionsByTopic(topicId: Int): Flow<List<TestQuestion>>

    @Query("SELECT * FROM test_questions WHERE id = :id")
    fun getQuestionById(id: Int): Flow<TestQuestion?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertQuestions(vararg questions: TestQuestion)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAllQuestions(questions: List<TestQuestion>)

    @Query("DELETE FROM test_questions")
    suspend fun deleteAll()
}