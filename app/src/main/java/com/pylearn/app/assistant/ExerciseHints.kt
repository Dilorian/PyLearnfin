package com.pylearn.app.assistant

import com.pylearn.app.data.entity.Exercise
import com.pylearn.app.data.entity.ExerciseType
import com.pylearn.app.data.entity.optionList

/** Лестница из трёх подсказок: тема → авторская подсказка → почти ответ. Полный ответ не раскрывается. */
object ExerciseHints {

    fun build(exercise: Exercise, assistant: OfflineAssistant): List<String> = buildList {
        add(assistant.topicHint(exercise.question))
        if (exercise.hint.isNotBlank()) add(exercise.hint.trim())
        add(finalStep(exercise))
    }

    private fun finalStep(e: Exercise): String {
        val answer = e.correctAnswer.trim()
        return when (e.type) {
            ExerciseType.MULTIPLE_CHOICE -> {
                val options = e.optionList()
                val correct = answer.firstOrNull()?.uppercaseChar()?.minus('A') ?: -1
                val wrong = options.indices.firstOrNull { it != correct }
                if (wrong != null) "Вариант ${'A' + wrong} точно неверный — исключите его и подумайте над остальными."
                else "Перечитайте условие и каждый вариант по очереди."
            }
            ExerciseType.FILL_BLANK ->
                if (answer.isEmpty()) "Перечитайте условие."
                else "Ответ начинается с «${answer.first()}» и состоит из ${answer.length} символов."
            ExerciseType.CODE_OUTPUT, ExerciseType.DEBUG_CODE -> {
                val lines = answer.lines().filter { it.isNotBlank() }
                val first = lines.firstOrNull()?.trim()?.split(Regex("\\W+"))?.firstOrNull { it.isNotEmpty() }
                if (first == null) "Перечитайте условие."
                else "В решении ${lines.size} стр., первая строка начинается с «$first»."
            }
        }
    }
}
