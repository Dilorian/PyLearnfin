package com.pylearn.app.ui.exercise

import com.pylearn.app.data.entity.Exercise
import com.pylearn.app.data.entity.ExerciseType
import com.pylearn.app.data.entity.optionList

data class CheckResult(
    val isCorrect: Boolean,
    val message: String
)

/** Проверка ответов на задания. Не зависит от Android — легко тестируется. */
object ExerciseChecker {

    fun check(exercise: Exercise, answer: String): CheckResult {
        if (answer.isBlank()) {
            return CheckResult(false, "Сначала введите ответ")
        }
        return when (exercise.type) {
            ExerciseType.CODE_OUTPUT -> checkCodeOutput(exercise, answer)
            ExerciseType.FILL_BLANK -> checkFillBlank(exercise, answer)
            ExerciseType.MULTIPLE_CHOICE -> checkMultipleChoice(exercise, answer)
            ExerciseType.DEBUG_CODE -> checkDebugCode(exercise, answer)
        }
    }

    private fun checkCodeOutput(exercise: Exercise, code: String): CheckResult {
        if (normalize(code) == normalize(exercise.correctAnswer)) {
            return CheckResult(true, "Правильно! Код даёт ожидаемый результат.")
        }
        val expected = exercise.expectedOutput.trim()
        val actual = PythonMini.run(code)?.trim()
        if (actual != null && actual == expected) {
            return CheckResult(true, "Правильно! Вывод программы: $actual")
        }
        val message = if (actual != null) {
            "Ожидался вывод:\n$expected\n\nВаш вывод:\n${actual.ifEmpty { "(пусто)" }}"
        } else {
            "Результат не совпал с ожидаемым. Ожидается вывод:\n$expected"
        }
        return CheckResult(false, message)
    }

    private fun checkFillBlank(exercise: Exercise, answer: String): CheckResult {
        return if (answer.trim().equals(exercise.correctAnswer.trim(), ignoreCase = true)) {
            CheckResult(true, "Правильно!")
        } else {
            CheckResult(false, "Неправильно. Попробуйте ещё раз — подсказка поможет.")
        }
    }

    private fun checkMultipleChoice(exercise: Exercise, answer: String): CheckResult {
        val correct = exercise.correctAnswer.trim()
        return if (answer.trim().equals(correct, ignoreCase = true)) {
            CheckResult(true, "Правильно!")
        } else {
            val index = correct.firstOrNull()?.let { it.uppercaseChar() - 'A' } ?: -1
            val text = exercise.optionList().getOrNull(index)
            CheckResult(false, "Неправильно. Правильный вариант: $correct" + if (text != null) " — $text" else "")
        }
    }

    private fun checkDebugCode(exercise: Exercise, code: String): CheckResult {
        return if (normalize(code) == normalize(exercise.correctAnswer)) {
            CheckResult(true, "Правильно! Ошибка исправлена.")
        } else {
            CheckResult(false, "В коде всё ещё есть ошибка.")
        }
    }

    /** Убирает пустые строки, комментарии, лишние пробелы по краям и приводит кавычки к одному виду. */
    private fun normalize(code: String): String =
        code.lines()
            .map { it.trimEnd() }
            .filter { it.isNotBlank() && !it.trimStart().startsWith("#") }
            .joinToString("\n")
            .replace('\'', '"')
            .trim()
}
