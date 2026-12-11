package com.pylearn.app.ui.test

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.pylearn.app.data.entity.TestQuestion
import com.pylearn.app.data.entity.testScoreMap
import com.pylearn.app.data.repository.TestQuestionRepository
import com.pylearn.app.data.repository.TopicRepository
import com.pylearn.app.data.repository.UserProgressRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class TestViewModel @Inject constructor(
    testQuestionRepository: TestQuestionRepository,
    private val topicRepository: TopicRepository,
    private val userProgressRepository: UserProgressRepository,
    savedStateHandle: SavedStateHandle
) : ViewModel() {

    private val topicId: Int = savedStateHandle.get<Int>("topicId") ?: 1

    private val _uiState = MutableStateFlow(UiState())
    val uiState: StateFlow<UiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            testQuestionRepository.getQuestionsByTopic(topicId).collect { questions ->
                _uiState.update { it.copy(questions = questions) }
            }
        }
        viewModelScope.launch {
            userProgressRepository.getProgress().collect { progress ->
                val best = progress?.testScoreMap()?.get(topicId) ?: 0
                _uiState.update { it.copy(previousScore = best) }
            }
        }
    }

    fun selectOption(optionIndex: Int) {
        val state = _uiState.value
        val question = state.questions.getOrNull(state.currentQuestionIndex) ?: return
        _uiState.update { it.copy(answers = it.answers + (question.id to optionIndex)) }
    }

    fun nextQuestion() {
        _uiState.update {
            if (it.currentQuestionIndex < it.questions.size - 1) it.copy(currentQuestionIndex = it.currentQuestionIndex + 1) else it
        }
    }

    fun previousQuestion() {
        _uiState.update {
            if (it.currentQuestionIndex > 0) it.copy(currentQuestionIndex = it.currentQuestionIndex - 1) else it
        }
    }

    fun submitTest() {
        val state = _uiState.value
        if (state.questions.isEmpty() || state.isSubmitted) return

        val correctCount = state.questions.count { q -> state.answers[q.id] == q.correctOption }
        val score = correctCount * 100 / state.questions.size

        _uiState.update { it.copy(isSubmitted = true, score = score, correctCount = correctCount) }

        viewModelScope.launch {
            userProgressRepository.saveTestScore(topicId, score)
            // Открываем следующую тему при результате >= 60%, если такая тема существует
            if (score >= PASS_SCORE) {
                val nextId = topicId + 1
                val exists = topicRepository.getAllTopics().first().any { it.id == nextId }
                if (exists) userProgressRepository.unlockTopic(nextId)
            }
        }
    }

    fun retry() {
        _uiState.update {
            it.copy(
                currentQuestionIndex = 0,
                answers = emptyMap(),
                isSubmitted = false,
                score = 0,
                correctCount = 0
            )
        }
    }

    data class UiState(
        val questions: List<TestQuestion> = emptyList(),
        val currentQuestionIndex: Int = 0,
        val answers: Map<Int, Int> = emptyMap(), // id вопроса -> выбранный вариант (0..3)
        val previousScore: Int = 0,
        val isSubmitted: Boolean = false,
        val score: Int = 0,
        val correctCount: Int = 0
    ) {
        val totalQuestions: Int get() = questions.size
        val selectedOption: Int
            get() = questions.getOrNull(currentQuestionIndex)?.let { answers[it.id] } ?: -1
        val answeredCount: Int get() = answers.size
    }

    companion object {
        const val PASS_SCORE = 60
    }
}
