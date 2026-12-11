package com.pylearn.app.ui.main

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.pylearn.app.data.entity.Lesson
import com.pylearn.app.data.entity.Topic
import com.pylearn.app.data.entity.completedLessonIds
import com.pylearn.app.data.entity.unlockedTopicIds
import com.pylearn.app.data.repository.LessonRepository
import com.pylearn.app.data.repository.TopicRepository
import com.pylearn.app.data.repository.UserProgressRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import javax.inject.Inject

@HiltViewModel
class MainViewModel @Inject constructor(
    topicRepository: TopicRepository,
    lessonRepository: LessonRepository,
    userProgressRepository: UserProgressRepository
) : ViewModel() {

    val uiState: StateFlow<UiState> = combine(
        topicRepository.getAllTopics(),
        lessonRepository.getAllLessons(),
        userProgressRepository.getProgress()
    ) { topics, lessons, progress ->
        val unlocked = progress?.unlockedTopicIds() ?: listOf(1)
        val done = progress?.completedLessonIds() ?: emptyList()

        val items = topics.map { topic ->
            val topicLessons = lessons.filter { it.topicId == topic.id }
            val doneCount = topicLessons.count { it.id in done }
            TopicItem(
                topic = topic,
                lessonsTotal = topicLessons.size,
                lessonsDone = doneCount,
                isUnlocked = topic.id in unlocked,
                isDone = topicLessons.isNotEmpty() && doneCount == topicLessons.size
            )
        }

        // Следующий урок — первый непройденный в открытой теме
        val next = items
            .filter { it.isUnlocked }
            .firstNotNullOfOrNull { item ->
                lessons.filter { it.topicId == item.topic.id && it.id !in done }
                    .minByOrNull { it.orderIndex }
            }
        val currentTopicId = next?.topicId

        UiState(
            topics = items.map { it.copy(isCurrent = it.topic.id == currentTopicId) },
            nextLesson = next,
            totalXp = progress?.totalXp ?: 0,
            currentStreak = progress?.currentStreak ?: 0,
            lessonsDone = done.size,
            lessonsTotal = lessons.size
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), UiState())

    data class TopicItem(
        val topic: Topic,
        val lessonsTotal: Int,
        val lessonsDone: Int,
        val isUnlocked: Boolean,
        val isDone: Boolean,
        val isCurrent: Boolean = false
    )

    data class UiState(
        val topics: List<TopicItem> = emptyList(),
        val nextLesson: Lesson? = null,
        val totalXp: Int = 0,
        val currentStreak: Int = 0,
        val lessonsDone: Int = 0,
        val lessonsTotal: Int = 0
    ) {
        val isCourseComplete: Boolean
            get() = lessonsTotal > 0 && lessonsDone >= lessonsTotal
    }
}
