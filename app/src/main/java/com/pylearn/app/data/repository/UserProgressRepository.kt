package com.pylearn.app.data.repository

import com.pylearn.app.data.dao.LessonDao
import com.pylearn.app.data.dao.UserProgressDao
import com.pylearn.app.data.entity.Achievement
import com.pylearn.app.data.entity.AchievementRules
import com.pylearn.app.data.entity.achievementIds
import com.pylearn.app.data.entity.UserProgress
import com.pylearn.app.data.entity.completedExerciseIds
import com.pylearn.app.data.entity.completedLessonIds
import com.pylearn.app.data.entity.testScoreMap
import com.pylearn.app.data.entity.unlockedTopicIds
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.serialization.builtins.ListSerializer
import kotlinx.serialization.builtins.MapSerializer
import kotlinx.serialization.builtins.serializer
import kotlinx.serialization.json.Json
import java.util.TimeZone
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class UserProgressRepository @Inject constructor(
    private val dao: UserProgressDao,
    private val lessonDao: LessonDao
) {
    private val json = Json { ignoreUnknownKeys = true }
    private val intList = ListSerializer(Int.serializer())
    private val intMap = MapSerializer(Int.serializer(), Int.serializer())

    // Защита от одновременных «прочитал-изменил-записал» над JSON-полями
    private val mutex = Mutex()

    // Новые достижения: UI подписывается и показывает баннер
    private val _unlocked = MutableSharedFlow<Achievement>(extraBufferCapacity = 16)
    val unlocked: SharedFlow<Achievement> = _unlocked.asSharedFlow()

    fun getProgress(): Flow<UserProgress?> = dao.getProgress(USER_ID)

    /** Возвращает текущую запись прогресса, создавая её при первом обращении. */
    private suspend fun current(): UserProgress {
        val existing = dao.getProgressOnce(USER_ID)
        if (existing != null) return existing
        val created = UserProgress(userId = USER_ID)
        dao.insertProgress(created)
        return created
    }

    suspend fun initializeProgress() {
        mutex.withLock { current() }
    }

    suspend fun completeLesson(lessonId: Int, topicId: Int, xpReward: Int) {
        mutex.withLock {
            val progress = current()
            val done = progress.completedLessonIds()
            if (lessonId !in done) {
                dao.updateCompletedLessons(USER_ID, json.encodeToString(intList, done + lessonId))
                dao.addXp(USER_ID, xpReward)
            }
            dao.updateLastPosition(USER_ID, lessonId, topicId)
            touchStreak(progress)
            awardAchievements()
        }
    }

    suspend fun completeExercise(exerciseId: Int, xpReward: Int) {
        mutex.withLock {
            val progress = current()
            val done = progress.completedExerciseIds()
            if (exerciseId !in done) {
                dao.updateCompletedExercises(USER_ID, json.encodeToString(intList, done + exerciseId))
                dao.addXp(USER_ID, xpReward)
            }
            touchStreak(progress)
            awardAchievements()
        }
    }

    /** Сохраняет лучший результат теста по теме. */
    suspend fun saveTestScore(topicId: Int, score: Int) {
        mutex.withLock {
            val progress = current()
            val scores = progress.testScoreMap().toMutableMap()
            val best = maxOf(scores[topicId] ?: 0, score)
            scores[topicId] = best
            dao.updateTestScores(USER_ID, json.encodeToString(intMap, scores))
            touchStreak(progress)
            awardAchievements()
        }
    }

    suspend fun unlockTopic(topicId: Int) {
        mutex.withLock {
            val progress = current()
            val unlocked = progress.unlockedTopicIds()
            if (topicId !in unlocked) {
                dao.updateUnlockedTopics(USER_ID, json.encodeToString(intList, unlocked + topicId))
            }
        }
    }

    /** Проверяет правила и выдаёт новые достижения. Вызывается под mutex после изменения прогресса. */
    private suspend fun awardAchievements() {
        val progress = current()
        val known = progress.achievementIds()
        val fresh = AchievementRules.earned(progress, lessonDao.count())
            .filter { it.id !in known }
        if (fresh.isEmpty()) return
        dao.updateAchievements(USER_ID, json.encodeToString(intList, known + fresh.map { it.id }))
        fresh.forEach { _unlocked.tryEmit(it) }
    }

    /** Серия дней подряд: +1, если вчера была активность; иначе начинается заново с 1. */
    private suspend fun touchStreak(progress: UserProgress) {
        val now = System.currentTimeMillis()
        val today = (now + TimeZone.getDefault().getOffset(now)) / DAY_MS
        if (progress.lastActiveDay == today) return
        val newStreak = if (progress.lastActiveDay == today - 1) progress.currentStreak + 1 else 1
        dao.updateStreak(USER_ID, newStreak, today)
    }

    private companion object {
        const val USER_ID = 1
        const val DAY_MS = 24L * 60 * 60 * 1000
    }
}
