package com.pylearn.app.data.repository

import com.pylearn.app.data.dao.LessonDao
import com.pylearn.app.data.entity.Lesson
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class LessonRepository @Inject constructor(
    private val lessonDao: LessonDao
) {
    fun getLessonsByTopic(topicId: Int): Flow<List<Lesson>> = lessonDao.getLessonsByTopic(topicId)
    fun getUnlockedLessonsByTopic(topicId: Int): Flow<List<Lesson>> = lessonDao.getUnlockedLessonsByTopic(topicId)
    fun getAllLessons(): Flow<List<Lesson>> = lessonDao.getAllLessons()
    fun getLessonById(id: Int): Flow<Lesson?> = lessonDao.getLessonById(id)
    suspend fun insertLessons(lessons: List<Lesson>) = lessonDao.insertAllLessons(lessons)
    suspend fun unlockLesson(id: Int) = lessonDao.unlockLesson(id)
}