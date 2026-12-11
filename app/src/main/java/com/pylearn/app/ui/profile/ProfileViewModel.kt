package com.pylearn.app.ui.profile

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.pylearn.app.data.entity.Achievement
import com.pylearn.app.data.entity.achievementIds
import com.pylearn.app.data.entity.completedExerciseIds
import com.pylearn.app.data.entity.completedLessonIds
import com.pylearn.app.data.entity.testScoreMap
import com.pylearn.app.data.repository.TopicRepository
import com.pylearn.app.data.repository.UserProgressRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import javax.inject.Inject

@HiltViewModel
class ProfileViewModel @Inject constructor(
    topicRepository: TopicRepository,
    userProgressRepository: UserProgressRepository
) : ViewModel() {

    val uiState: StateFlow<UiState> = combine(
        topicRepository.getAllTopics(),
        userProgressRepository.getProgress()
    ) { topics, progress ->
        val scores = progress?.testScoreMap() ?: emptyMap()
        val earnedIds = progress?.achievementIds() ?: emptyList()
        UiState(
            totalXp = progress?.totalXp ?: 0,
            currentStreak = progress?.currentStreak ?: 0,
            completedLessons = progress?.completedLessonIds()?.size ?: 0,
            completedExercises = progress?.completedExerciseIds()?.size ?: 0,
            achievements = Achievement.entries.map { AchievementItem(it, it.id in earnedIds) },
            topicProgress = topics.map { topic ->
                val score = scores[topic.id] ?: 0
                TopicProgress(topic.title, score, score >= PASS_SCORE, scores.containsKey(topic.id))
            }
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), UiState())

    data class UiState(
        val totalXp: Int = 0,
        val currentStreak: Int = 0,
        val completedLessons: Int = 0,
        val completedExercises: Int = 0,
        val achievements: List<AchievementItem> = emptyList(),
        val topicProgress: List<TopicProgress> = emptyList()
    )

    data class AchievementItem(val achievement: Achievement, val earned: Boolean)

    data class TopicProgress(
        val topicName: String,
        val score: Int,
        val isPassed: Boolean,
        val isAttempted: Boolean
    )

    private companion object {
        const val PASS_SCORE = 60
    }
}
