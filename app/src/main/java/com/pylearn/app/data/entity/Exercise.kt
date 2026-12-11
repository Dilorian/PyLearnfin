package com.pylearn.app.data.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import kotlinx.serialization.Serializable

@Entity(
    tableName = "exercises",
    foreignKeys = [ForeignKey(entity = Lesson::class, parentColumns = ["id"], childColumns = ["lessonId"], onDelete = ForeignKey.CASCADE)],
    indices = [Index("lessonId")]
)
@Serializable
data class Exercise(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val lessonId: Int,
    val type: ExerciseType,
    val question: String,
    val starterCode: String = "",
    val expectedOutput: String = "",
    val correctAnswer: String,
    val explanation: String = "",
    val hint: String = "",
    val orderIndex: Int,
    val xpReward: Int = 5,
    val options: String = "" // варианты ответа для MULTIPLE_CHOICE, разделитель "|"
)

enum class ExerciseType {
    CODE_OUTPUT,      // Написать код, проверяется вывод
    FILL_BLANK,       // Заполнить пропуск
    MULTIPLE_CHOICE,  // Выбор варианта ответа
    DEBUG_CODE        // Исправить код
}

/** Варианты ответа для заданий типа MULTIPLE_CHOICE. */
fun Exercise.optionList(): List<String> =
    options.split("|").map { it.trim() }.filter { it.isNotEmpty() }
