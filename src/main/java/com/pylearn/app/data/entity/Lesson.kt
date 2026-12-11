package com.pylearn.app.data.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import kotlinx.serialization.Serializable

@Entity(
    tableName = "lessons",
    foreignKeys = [ForeignKey(entity = Topic::class, parentColumns = ["id"], childColumns = ["topicId"], onDelete = ForeignKey.CASCADE)],
    indices = [Index("topicId")]
)
@Serializable
data class Lesson(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val topicId: Int,
    val title: String,
    val theory: String,
    val codeExample: String = "",
    val orderIndex: Int,
    val xpReward: Int = 10,
    val isUnlocked: Boolean = true
)