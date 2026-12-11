package com.pylearn.app

import com.pylearn.app.data.entity.Exercise
import com.pylearn.app.data.entity.ExerciseType
import com.pylearn.app.ui.exercise.ExerciseChecker
import com.pylearn.app.ui.exercise.PythonMini
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ExerciseCheckerTest {

    private fun exercise(
        type: ExerciseType,
        correct: String,
        expectedOutput: String = "",
        options: String = ""
    ) = Exercise(
        lessonId = 1, type = type, question = "q", expectedOutput = expectedOutput,
        correctAnswer = correct, orderIndex = 1, options = options
    )

    @Test
    fun codeOutput_acceptsCorrectCodeAndQuoteVariants() {
        val e = exercise(ExerciseType.CODE_OUTPUT, "print(\"Hello, Python!\")", "Hello, Python!")
        assertTrue(ExerciseChecker.check(e, "print(\"Hello, Python!\")").isCorrect)
        assertTrue(ExerciseChecker.check(e, "print('Hello, Python!')").isCorrect)
    }

    @Test
    fun codeOutput_rejectsStarterCodeAndWrongOutput() {
        val e = exercise(ExerciseType.CODE_OUTPUT, "print(\"Hello, Python!\")", "Hello, Python!")
        assertFalse(ExerciseChecker.check(e, "# Ваш код здесь").isCorrect)
        assertFalse(ExerciseChecker.check(e, "print(\"Hello\")").isCorrect)
        assertFalse(ExerciseChecker.check(e, "   ").isCorrect)
    }

    @Test
    fun codeOutput_acceptsAlternativeSolutionThatGivesSameOutput() {
        val e = exercise(ExerciseType.CODE_OUTPUT, "name = \"Alex\"\nprint(name)", "Alex")
        assertTrue(ExerciseChecker.check(e, "print(\"Alex\")").isCorrect)
    }

    @Test
    fun fillBlank_isCaseInsensitive() {
        val e = exercise(ExerciseType.FILL_BLANK, "int")
        assertTrue(ExerciseChecker.check(e, " INT ").isCorrect)
        assertFalse(ExerciseChecker.check(e, "float").isCorrect)
    }

    @Test
    fun multipleChoice_checksSelectedLetter() {
        val e = exercise(ExerciseType.MULTIPLE_CHOICE, "B", options = "a|b|c|d")
        assertTrue(ExerciseChecker.check(e, "B").isCorrect)
        assertFalse(ExerciseChecker.check(e, "A").isCorrect)
    }

    @Test
    fun pythonMini_evaluatesFStringsAndArithmetic() {
        assertEquals("Привет, Alex!", PythonMini.run("name = input()\nprint(f\"Привет, {name}!\")"))
        assertEquals("26", PythonMini.run("age = 25\nprint(age + 1)"))
    }

    @Test
    fun pythonMini_returnsNullForUnsupportedCode() {
        assertEquals(null, PythonMini.run("for i in range(3):\n    print(i)"))
    }
}
