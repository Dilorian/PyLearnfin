package com.pylearn.app.data.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.pylearn.app.data.entity.Topic
import kotlinx.coroutines.flow.Flow

@Dao
interface TopicDao {
    @Query("SELECT * FROM topics ORDER BY orderIndex ASC")
    fun getAllTopics(): Flow<List<Topic>>

    @Query("SELECT * FROM topics WHERE id = :id")
    fun getTopicById(id: Int): Flow<Topic?>

    @Query("SELECT * FROM topics WHERE isUnlocked = 1 ORDER BY orderIndex ASC")
    fun getUnlockedTopics(): Flow<List<Topic>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTopics(vararg topics: Topic)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAllTopics(topics: List<Topic>)

    @Query("UPDATE topics SET isUnlocked = 1 WHERE id = :id")
    suspend fun unlockTopic(id: Int)

    @Query("SELECT COUNT(*) FROM topics")
    suspend fun count(): Int

    @Query("DELETE FROM topics")
    suspend fun deleteAll()
}