package com.pylearn.app.data.repository

import com.pylearn.app.data.dao.ExerciseDao
import com.pylearn.app.data.entity.Exercise
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ExerciseRepository @Inject constructor(
    private val exerciseDao: ExerciseDao
) {
    fun getExercisesByLesson(lessonId: Int): Flow<List<Exercise>> = exerciseDao.getExercisesByLesson(lessonId)
    fun getExerciseById(id: Int): Flow<Exercise?> = exerciseDao.getExerciseById(id)
    suspend fun insertExercises(exercises: List<Exercise>) = exerciseDao.insertAllExercises(exercises)
}