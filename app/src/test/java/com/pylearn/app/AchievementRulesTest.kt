package com.pylearn.app

import com.pylearn.app.data.entity.Achievement
import com.pylearn.app.data.entity.AchievementRules
import com.pylearn.app.data.entity.UserProgress
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class AchievementRulesTest {

    private fun progress(
        lessons: List<Int> = emptyList(),
        exercises: List<Int> = emptyList(),
        streak: Int = 0,
        xp: Int = 0,
        scores: Map<Int, Int> = emptyMap()
    ) = UserProgress(
        totalXp = xp,
        currentStreak = streak,
        completedLessons = lessons.joinToString(prefix = "[", postfix = "]"),
        completedExercises = exercises.joinToString(prefix = "[", postfix = "]"),
        testScores = scores.entries.joinToString(prefix = "{", postfix = "}") { "\"${it.key}\":${it.value}" }
    )

    @Test
    fun emptyProgress_earnsNothing() {
        assertTrue(AchievementRules.earned(progress(), totalLessons = 25).isEmpty())
    }

    @Test
    fun firstLessonAndExercise() {
        val earned = AchievementRules.earned(progress(lessons = listOf(1), exercises = listOf(1)), 25)
        assertEquals(setOf(Achievement.FIRST_LESSON, Achievement.FIRST_EXERCISE), earned)
    }

    @Test
    fun streakThresholds() {
        assertFalse(Achievement.STREAK_3 in AchievementRules.earned(progress(streak = 2), 25))
        assertTrue(Achievement.STREAK_3 in AchievementRules.earned(progress(streak = 3), 25))
        assertFalse(Achievement.STREAK_7 in AchievementRules.earned(progress(streak = 6), 25))
        assertTrue(Achievement.STREAK_7 in AchievementRules.earned(progress(streak = 7), 25))
    }

    @Test
    fun testScores_passAndPerfect() {
        val failed = AchievementRules.earned(progress(scores = mapOf(1 to 40)), 25)
        assertFalse(Achievement.TEST_PASSED in failed)

        val passed = AchievementRules.earned(progress(scores = mapOf(1 to 60)), 25)
        assertTrue(Achievement.TEST_PASSED in passed)
        assertFalse(Achievement.TEST_PERFECT in passed)

        val perfect = AchievementRules.earned(progress(scores = mapOf(1 to 100)), 25)
        assertTrue(Achievement.TEST_PERFECT in perfect)
    }

    @Test
    fun courseComplete_requiresAllLessons() {
        val all = (1..3).toList()
        assertTrue(Achievement.COURSE_COMPLETE in AchievementRules.earned(progress(lessons = all), totalLessons = 3))
        assertFalse(Achievement.COURSE_COMPLETE in AchievementRules.earned(progress(lessons = all), totalLessons = 4))
        // пустая база не должна давать «выпускника»
        assertFalse(Achievement.COURSE_COMPLETE in AchievementRules.earned(progress(), totalLessons = 0))
    }

    @Test
    fun achievementIds_areUnique() {
        assertEquals(Achievement.entries.size, Achievement.entries.map { it.id }.toSet().size)
    }
}
