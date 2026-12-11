package com.pylearn.app

import com.pylearn.app.data.entity.ExerciseType
import com.pylearn.app.data.entity.optionList
import com.pylearn.app.data.repository.ExtraContent
import com.pylearn.app.ui.exercise.ExerciseChecker
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/** Проверяет целостность учебных данных, чтобы опечатка в контенте не ломала приложение. */
class ExtraContentTest {

    @Test
    fun idsAreUnique() {
        assertEquals(ExtraContent.lessons.size, ExtraContent.lessons.map { it.id }.toSet().size)
        assertEquals(ExtraContent.exercises.size, ExtraContent.exercises.map { it.id }.toSet().size)
        assertEquals(ExtraContent.questions.size, ExtraContent.questions.map { it.id }.toSet().size)
    }

    @Test
    fun totalLessonsMatchesBaseAndExtra() {
        assertEquals(ExtraContent.TOTAL_LESSONS, 16 + ExtraContent.lessons.size)
    }

    @Test
    fun everyExerciseBelongsToExtraLesson() {
        val lessonIds = ExtraContent.lessons.map { it.id }.toSet()
        assertTrue(ExtraContent.exercises.all { it.lessonId in lessonIds })
    }

    @Test
    fun multipleChoice_correctLetterPointsToExistingOption() {
        ExtraContent.exercises.filter { it.type == ExerciseType.MULTIPLE_CHOICE }.forEach { e ->
            val options = e.optionList()
            assertEquals("options of exercise ${e.id}", 4, options.size)
            val index = e.correctAnswer.first() - 'A'
            assertTrue("correct letter of exercise ${e.id}", index in options.indices)
            // и ответ реально принимается проверкой
            assertTrue(ExerciseChecker.check(e, e.correctAnswer).isCorrect)
        }
    }

    @Test
    fun everyExerciseAcceptsItsOwnCorrectAnswer() {
        ExtraContent.exercises.forEach { e ->
            assertTrue("exercise ${e.id}", ExerciseChecker.check(e, e.correctAnswer).isCorrect)
        }
    }

    @Test
    fun debugExercises_rejectBrokenStarterCode() {
        ExtraContent.exercises.filter { it.type == ExerciseType.DEBUG_CODE }.forEach { e ->
            assertTrue("exercise ${e.id}", !ExerciseChecker.check(e, e.starterCode).isCorrect)
        }
    }

    @Test
    fun testQuestions_haveFourDistinctOptionsAndValidAnswer() {
        ExtraContent.questions.forEach { q ->
            val options = listOf(q.optionA, q.optionB, q.optionC, q.optionD)
            assertEquals("question ${q.id}", 4, options.toSet().size)
            assertTrue("question ${q.id}", q.correctOption in 0..3)
        }
    }

    @Test
    fun everyTopicGetsFiveNewQuestions() {
        (1..8).forEach { topic ->
            assertEquals("topic $topic", 5, ExtraContent.questions.count { it.topicId == topic })
        }
    }
}
