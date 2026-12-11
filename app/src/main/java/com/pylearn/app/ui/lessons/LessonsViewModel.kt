package com.pylearn.app.ui.lessons

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.pylearn.app.data.entity.Lesson
import com.pylearn.app.data.entity.completedLessonIds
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
class LessonsViewModel @Inject constructor(
    topicRepository: TopicRepository,
    lessonRepository: LessonRepository,
    userProgressRepository: UserProgressRepository,
    savedStateHandle: SavedStateHandle
) : ViewModel() {

    private val topicId: Int = savedStateHandle.get<Int>("topicId") ?: 1

    val uiState: StateFlow<UiState> = combine(
        topicRepository.getTopicById(topicId),
        lessonRepository.getUnlockedLessonsByTopic(topicId),
        userProgressRepository.getProgress()
    ) { topic, lessons, progress ->
        UiState(
            topicTitle = topic?.title.orEmpty(),
            lessons = lessons,
            completedLessonIds = progress?.completedLessonIds() ?: emptyList()
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), UiState())

    data class UiState(
        val topicTitle: String = "",
        val lessons: List<Lesson> = emptyList(),
        val completedLessonIds: List<Int> = emptyList()
    )
}
