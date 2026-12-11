package com.pylearn.app.di

import com.pylearn.app.data.repository.ExerciseRepository
import com.pylearn.app.data.repository.LessonRepository
import com.pylearn.app.data.repository.TestQuestionRepository
import com.pylearn.app.data.repository.TopicRepository
import com.pylearn.app.data.repository.UserProgressRepository
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object RepositoryModule {

    @Provides
    @Singleton
    fun provideTopicRepository(dao: com.pylearn.app.data.dao.TopicDao): TopicRepository =
        TopicRepository(dao)

    @Provides
    @Singleton
    fun provideLessonRepository(dao: com.pylearn.app.data.dao.LessonDao): LessonRepository =
        LessonRepository(dao)

    @Provides
    @Singleton
    fun provideExerciseRepository(dao: com.pylearn.app.data.dao.ExerciseDao): ExerciseRepository =
        ExerciseRepository(dao)

    @Provides
    @Singleton
    fun provideTestQuestionRepository(dao: com.pylearn.app.data.dao.TestQuestionDao): TestQuestionRepository =
        TestQuestionRepository(dao)

    @Provides
    @Singleton
    fun provideUserProgressRepository(
        dao: com.pylearn.app.data.dao.UserProgressDao,
        lessonDao: com.pylearn.app.data.dao.LessonDao
    ): UserProgressRepository =
        UserProgressRepository(dao, lessonDao)
}