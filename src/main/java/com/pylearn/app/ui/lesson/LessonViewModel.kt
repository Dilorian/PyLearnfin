package com.pylearn.app.ui.lesson

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.pylearn.app.data.entity.Exercise
import com.pylearn.app.data.entity.Lesson
import com.pylearn.app.data.entity.completedExerciseIds
import com.pylearn.app.data.entity.completedLessonIds
import com.pylearn.app.data.repository.ExerciseRepository
import com.pylearn.app.data.repository.LessonRepository
import com.pylearn.app.data.repository.UserProgressRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class LessonViewModel @Inject constructor(
    lessonRepository: LessonRepository,
    exerciseRepository: ExerciseRepository,
    private val userProgressRepository: UserProgressRepository,
    savedStateHandle: SavedStateHandle
) : ViewModel() {

    private val lessonId: Int = savedStateHandle.get<Int>("lessonId") ?: 1

    val uiState: StateFlow<UiState> = combine(
        lessonRepository.getLessonById(lessonId),
        exerciseRepository.getExercisesByLesson(lessonId),
        userProgressRepository.getProgress()
    ) { lesson, exercises, progress ->
        UiState(
            lesson = lesson,
            exercises = exercises,
            isCompleted = progress?.completedLessonIds()?.contains(lessonId) ?: false,
            completedExerciseIds = progress?.completedExerciseIds() ?: emptyList()
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), UiState())

    /** Отмечает урок пройденным (если ещё не отмечен) и вызывает onDone после записи в БД. */
    fun completeLesson(onDone: () -> Unit) {
        val lesson = uiState.value.lesson ?: return
        viewModelScope.launch {
            if (!uiState.value.isCompleted) {
                userProgressRepository.completeLesson(lesson.id, lesson.topicId, lesson.xpReward)
            }
            onDone()
        }
    }

    data class UiState(
        val lesson: Lesson? = null,
        val exercises: List<Exercise> = emptyList(),
        val isCompleted: Boolean = false,
        val completedExerciseIds: List<Int> = emptyList()
    )
}
