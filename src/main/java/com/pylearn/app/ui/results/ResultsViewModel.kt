package com.pylearn.app.ui.results

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.pylearn.app.data.repository.LessonRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ResultsViewModel @Inject constructor(
    private val lessonRepository: LessonRepository,
    savedStateHandle: SavedStateHandle
) : ViewModel() {

    private val lessonId: Int = savedStateHandle.get<Int>("lessonId") ?: 0
    private val topicId: Int = savedStateHandle.get<Int>("topicId") ?: 0

    private val _uiState = MutableStateFlow(UiState())
    val uiState: StateFlow<UiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            val lesson = lessonRepository.getLessonById(lessonId).first()
            val lessons = lessonRepository.getLessonsByTopic(topicId).first()
            val next = lesson?.let { current ->
                lessons.filter { it.orderIndex > current.orderIndex }.minByOrNull { it.orderIndex }
            }
            _uiState.value = UiState(
                lessonTitle = lesson?.title.orEmpty(),
                xpReward = lesson?.xpReward ?: 0,
                nextLessonId = next?.id
            )
        }
    }

    data class UiState(
        val lessonTitle: String = "",
        val xpReward: Int = 0,
        val nextLessonId: Int? = null
    )
}
