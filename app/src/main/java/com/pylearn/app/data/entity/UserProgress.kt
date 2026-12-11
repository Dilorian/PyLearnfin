package com.pylearn.app.data.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import kotlinx.serialization.builtins.ListSerializer
import kotlinx.serialization.builtins.MapSerializer
import kotlinx.serialization.builtins.serializer
import kotlinx.serialization.json.Json

@Entity(tableName = "user_progress")
data class UserProgress(
    @PrimaryKey val userId: Int = 1, // приложение для одного пользователя
    val totalXp: Int = 0,
    val currentStreak: Int = 0,
    val lastActiveDay: Long = 0L,          // день последней активности (дни с 1970 г.)
    val lastLessonId: Int = 0,
    val lastTopicId: Int = 0,
    val completedLessons: String = "[]",   // JSON-массив id уроков
    val completedExercises: String = "[]", // JSON-массив id заданий
    val testScores: String = "{}",         // JSON-словарь topicId -> лучший результат
    val unlockedTopics: String = "[1]",    // JSON-массив id открытых тем
    val achievements: String = "[]"        // JSON-массив id достижений
)

private val progressJson = Json { ignoreUnknownKeys = true }
private val intListSerializer = ListSerializer(Int.serializer())
private val intMapSerializer = MapSerializer(Int.serializer(), Int.serializer())

private fun parseIntList(value: String, default: List<Int>): List<Int> =
    if (value.isBlank()) default
    else try {
        progressJson.decodeFromString(intListSerializer, value)
    } catch (e: Exception) {
        default
    }

fun UserProgress.completedLessonIds(): List<Int> = parseIntList(completedLessons, emptyList())
fun UserProgress.completedExerciseIds(): List<Int> = parseIntList(completedExercises, emptyList())
fun UserProgress.achievementIds(): List<Int> = parseIntList(achievements, emptyList())
fun UserProgress.unlockedTopicIds(): List<Int> = parseIntList(unlockedTopics, listOf(1))

fun UserProgress.testScoreMap(): Map<Int, Int> =
    if (testScores.isBlank()) emptyMap()
    else try {
        progressJson.decodeFromString(intMapSerializer, testScores)
    } catch (e: Exception) {
        emptyMap()
    }
