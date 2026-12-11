package com.pylearn.app.data.database

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import com.pylearn.app.data.dao.ExerciseDao
import com.pylearn.app.data.dao.LessonDao
import com.pylearn.app.data.dao.TestQuestionDao
import com.pylearn.app.data.dao.TopicDao
import com.pylearn.app.data.dao.UserProgressDao
import com.pylearn.app.data.entity.Exercise
import com.pylearn.app.data.entity.Lesson
import com.pylearn.app.data.entity.TestQuestion
import com.pylearn.app.data.entity.Topic
import com.pylearn.app.data.entity.UserProgress

@Database(
    entities = [
        Topic::class,
        Lesson::class,
        Exercise::class,
        TestQuestion::class,
        UserProgress::class
    ],
    version = 2,
    exportSchema = false
)
@TypeConverters(Converters::class)
abstract class PyLearnDatabase : RoomDatabase() {
    abstract fun topicDao(): TopicDao
    abstract fun lessonDao(): LessonDao
    abstract fun exerciseDao(): ExerciseDao
    abstract fun testQuestionDao(): TestQuestionDao
    abstract fun userProgressDao(): UserProgressDao
}
