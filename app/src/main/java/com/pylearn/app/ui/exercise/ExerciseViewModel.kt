package com.pylearn.app.ui.exercise

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.pylearn.app.assistant.AssistantProvider
import com.pylearn.app.assistant.ExerciseHints
import com.pylearn.app.data.entity.Exercise
import com.pylearn.app.data.entity.completedExerciseIds
import com.pylearn.app.data.repository.ExerciseRepository
import com.pylearn.app.data.repository.UserProgressRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ExerciseViewModel @Inject constructor(
    private val exerciseRepository: ExerciseRepository,
    private val userProgressRepository: UserProgressRepository,
    private val assistantProvider: AssistantProvider,
    savedStateHandle: SavedStateHandle
) : ViewModel() {

    private val exerciseId: Int = savedStateHandle.get<Int>("exerciseId") ?: 1

    private val _uiState = MutableStateFlow(UiState())
    val uiState: StateFlow<UiState> = _uiState.asStateFlow()

    init {
        // Само задание: ответ пользователя инициализируем только при первой загрузке
        viewModelScope.launch {
            exerciseRepository.getExerciseById(exerciseId).collect { exercise ->
                _uiState.update { state ->
                    state.copy(
                        exercise = exercise,
                        userCode = if (state.exercise == null) exercise?.starterCode.orEmpty() else state.userCode
                    )
                }
            }
        }
        // Выполнено ли задание
        viewModelScope.launch {
            userProgressRepository.getProgress().collect { progress ->
                val completed = progress?.completedExerciseIds()?.contains(exerciseId) ?: false
                _uiState.update { it.copy(isCompleted = completed) }
            }
        }
    }

    fun onAnswerChange(value: String) {
        _uiState.update { it.copy(userCode = value, result = null) }
    }

    fun checkAnswer() {
        val state = _uiState.value
        val exercise = state.exercise ?: return
        val result = ExerciseChecker.check(exercise, state.userCode, state.pendingInput)
        _uiState.update { it.copy(result = result, pendingInput = null) }
        if (result.isCorrect && !state.isCompleted) {
            viewModelScope.launch {
                userProgressRepository.completeExercise(exercise.id, exercise.xpReward)
            }
        }
    }

    /** Отправка ввода пользователя, когда программа ждёт input() */
    fun submitInput(input: String) {
        val state = _uiState.value
        val exercise = state.exercise ?: return
        val result = ExerciseChecker.check(exercise, state.userCode, input)
        _uiState.update { it.copy(result = result, pendingInput = null) }
        if (result.isCorrect && !state.isCompleted) {
            viewModelScope.launch {
                userProgressRepository.completeExercise(exercise.id, exercise.xpReward)
            }
        }
    }

    /** Три уровня подсказки: тема → авторская подсказка → почти ответ. Работает офлайн. */
    fun hintLevels(exercise: Exercise): List<String> =
        ExerciseHints.build(exercise, assistantProvider.assistant)

    fun dismissResult() {
        _uiState.update { it.copy(result = null) }
    }

    data class UiState(
        val exercise: Exercise? = null,
        val isCompleted: Boolean = false,
        val userCode: String = "",
        val result: CheckResult? = null,
        val pendingInput: String? = null  // Ввод, который ждёт отправки при повторной проверке
    )
}
