package com.pylearn.app.data.repository

import com.pylearn.app.data.dao.TopicDao
import com.pylearn.app.data.entity.Topic
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class TopicRepository @Inject constructor(
    private val topicDao: TopicDao
) {
    fun getAllTopics(): Flow<List<Topic>> = topicDao.getAllTopics()
    fun getUnlockedTopics(): Flow<List<Topic>> = topicDao.getUnlockedTopics()
    fun getTopicById(id: Int): Flow<Topic?> = topicDao.getTopicById(id)
    suspend fun insertTopics(topics: List<Topic>) = topicDao.insertAllTopics(topics)
    suspend fun unlockTopic(id: Int) = topicDao.unlockTopic(id)
}