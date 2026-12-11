package com.pylearn.app.data.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import kotlinx.serialization.Serializable

@Entity(tableName = "topics")
@Serializable
data class Topic(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val title: String,
    val description: String,
    val orderIndex: Int,
    val iconRes: String = "",
    val isUnlocked: Boolean = true
)