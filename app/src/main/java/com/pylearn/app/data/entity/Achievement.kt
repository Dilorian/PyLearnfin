package com.pylearn.app.data.entity

/** Достижения PyLearn. Выданные хранятся в UserProgress.achievements (JSON-массив id). */
enum class Achievement(val id: Int, val title: String, val description: String) {
    FIRST_LESSON(1, "Первый шаг", "Пройдите первый урок"),
    LESSONS_10(2, "Прилежный ученик", "Пройдите 10 уроков"),
    FIRST_EXERCISE(3, "Проба пера", "Решите первое задание"),
    EXERCISES_10(4, "Практик", "Решите 10 заданий"),
    STREAK_3(5, "Три дня подряд", "Занимайтесь 3 дня подряд"),
    STREAK_7(6, "Неделя в строю", "Занимайтесь 7 дней подряд"),
    TEST_PASSED(7, "Зачёт!", "Сдайте любой тест на 60% и выше"),
    TEST_PERFECT(8, "Без единой ошибки", "Наберите 100% в тесте"),
    XP_200(9, "200 очков опыта", "Заработайте 200 XP"),
    COURSE_COMPLETE(10, "Выпускник PyLearn", "Пройдите все уроки курса");

    companion object {
        fun fromId(id: Int): Achievement? = entries.firstOrNull { it.id == id }
    }
}

/** Правила выдачи достижений. Чистая функция от прогресса — легко тестируется. */
object AchievementRules {
    private const val PASS_SCORE = 60

    fun earned(progress: UserProgress, totalLessons: Int): Set<Achievement> {
        val lessons = progress.completedLessonIds().size
        val exercises = progress.completedExerciseIds().size
        val scores = progress.testScoreMap().values
        return buildSet {
            if (lessons >= 1) add(Achievement.FIRST_LESSON)
            if (lessons >= 10) add(Achievement.LESSONS_10)
            if (exercises >= 1) add(Achievement.FIRST_EXERCISE)
            if (exercises >= 10) add(Achievement.EXERCISES_10)
            if (progress.currentStreak >= 3) add(Achievement.STREAK_3)
            if (progress.currentStreak >= 7) add(Achievement.STREAK_7)
            if (scores.any { it >= PASS_SCORE }) add(Achievement.TEST_PASSED)
            if (scores.any { it >= 100 }) add(Achievement.TEST_PERFECT)
            if (progress.totalXp >= 200) add(Achievement.XP_200)
            if (totalLessons > 0 && lessons >= totalLessons) add(Achievement.COURSE_COMPLETE)
        }
    }
}
