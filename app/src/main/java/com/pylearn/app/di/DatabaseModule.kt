package com.pylearn.app.di

import android.content.Context
import androidx.room.Room
import com.pylearn.app.data.dao.ExerciseDao
import com.pylearn.app.data.dao.LessonDao
import com.pylearn.app.data.dao.TestQuestionDao
import com.pylearn.app.data.dao.TopicDao
import com.pylearn.app.data.dao.UserProgressDao
import com.pylearn.app.data.database.PyLearnDatabase
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    @Provides
    @Singleton
    fun provideDatabase(@ApplicationContext context: Context): PyLearnDatabase =
        Room.databaseBuilder(context, PyLearnDatabase::class.java, "pylearn_database")
            .fallbackToDestructiveMigration()
            .build()

    @Provides
    fun provideTopicDao(database: PyLearnDatabase): TopicDao = database.topicDao()

    @Provides
    fun provideLessonDao(database: PyLearnDatabase): LessonDao = database.lessonDao()

    @Provides
    fun provideExerciseDao(database: PyLearnDatabase): ExerciseDao = database.exerciseDao()

    @Provides
    fun provideTestQuestionDao(database: PyLearnDatabase): TestQuestionDao = database.testQuestionDao()

    @Provides
    fun provideUserProgressDao(database: PyLearnDatabase): UserProgressDao = database.userProgressDao()
}
