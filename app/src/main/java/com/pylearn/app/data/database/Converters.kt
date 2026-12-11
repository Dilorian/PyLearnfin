package com.pylearn.app.data.database

import androidx.room.TypeConverter
import com.pylearn.app.data.entity.ExerciseType
import kotlinx.serialization.decodeFromString
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

class Converters {
    private val json = Json { ignoreUnknownKeys = true }

    @TypeConverter
    fun exerciseTypeToString(type: ExerciseType): String = type.name

    @TypeConverter
    fun stringToExerciseType(value: String): ExerciseType = ExerciseType.valueOf(value)

    @TypeConverter
    fun listToJson(list: List<Int>): String = json.encodeToString(list)

    @TypeConverter
    fun jsonToList(value: String): List<Int> = if (value.isBlank()) emptyList() else json.decodeFromString(value)

    @TypeConverter
    fun mapToJson(map: Map<Int, Int>): String = json.encodeToString(map)

    @TypeConverter
    fun jsonToMap(value: String): Map<Int, Int> = if (value.isBlank()) emptyMap() else json.decodeFromString(value)
}