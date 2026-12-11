package com.pylearn.app

import com.pylearn.app.assistant.ExerciseHints
import com.pylearn.app.assistant.OfflineAssistant
import com.pylearn.app.assistant.PythonErrorExplainer
import com.pylearn.app.data.entity.Exercise
import com.pylearn.app.data.entity.ExerciseType
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class OfflineAssistantTest {

    private val assistant = OfflineAssistant()

    @Test
    fun explainsNameError() {
        val text = PythonErrorExplainer.explain(
            "Traceback (most recent call last):\n  File \"main.py\", line 3, in <module>\nNameError: name 'x' is not defined"
        )
        assertTrue(text != null && text.contains("NameError") && text.contains("строке 3"))
    }

    @Test
    fun answersTopicQuestionOffline() {
        val reply = assistant.reply("Что такое переменная?")
        assertTrue(reply.text.contains("Переменные"))
    }

    @Test
    fun unknownQuestionGivesFallback() {
        val reply = assistant.reply("zzzzqqq")
        assertTrue(reply.text.isNotBlank())
    }

    @Test
    fun hintLadderHasThreeLevelsWithoutRevealingAnswer() {
        val e = Exercise(
            lessonId = 1, type = ExerciseType.FILL_BLANK, question = "Допишите вывод",
            correctAnswer = "print", hint = "Нужна встроенная функция", orderIndex = 1
        )
        val levels = ExerciseHints.build(e, assistant)
        assertEquals(3, levels.size)
        assertTrue(levels.none { it.trim() == "print" })
    }
}
