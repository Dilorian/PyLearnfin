package com.pylearn.app.data.repository

import com.pylearn.app.data.dao.TestQuestionDao
import com.pylearn.app.data.entity.TestQuestion
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class TestQuestionRepository @Inject constructor(
    private val testQuestionDao: TestQuestionDao
) {
    fun getQuestionsByTopic(topicId: Int): Flow<List<TestQuestion>> = testQuestionDao.getQuestionsByTopic(topicId)
    fun getQuestionById(id: Int): Flow<TestQuestion?> = testQuestionDao.getQuestionById(id)
    suspend fun insertQuestions(questions: List<TestQuestion>) = testQuestionDao.insertAllQuestions(questions)
}