package com.pylearn.app.assistant

import androidx.lifecycle.ViewModel
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import javax.inject.Inject

data class ChatMessage(val text: String, val fromUser: Boolean)

@HiltViewModel
class AssistantViewModel @Inject constructor(
    private val provider: AssistantProvider
) : ViewModel() {

    private val _messages = MutableStateFlow(
        listOf(
            ChatMessage(
                "Привет! Я помощник по Python и работаю без интернета. " +
                    "Спросите про тему из курса или вставьте текст ошибки — объясню простыми словами.",
                fromUser = false
            )
        )
    )
    val messages: StateFlow<List<ChatMessage>> = _messages.asStateFlow()

    // Состояние анализа кода
    private val _codeAnalysis = MutableStateFlow<CodeAnalysis?>(null)
    val codeAnalysis: StateFlow<CodeAnalysis?> = _codeAnalysis.asStateFlow()

    private val _codeInput = MutableStateFlow("")
    val codeInput: StateFlow<String> = _codeInput.asStateFlow()

    fun ask(question: String) {
        val q = question.trim()
        if (q.isEmpty()) return
        _messages.update { it + ChatMessage(q, true) }
        val answer = provider.assistant.reply(q).text
        _messages.update { it + ChatMessage(answer, false) }
    }

    /** Анализ пользовательского кода */
    fun analyzeCode(code: String) {
        _codeInput.value = code
        val analysis = provider.assistant.analyzeCode(code)
        _codeAnalysis.value = analysis
    }

    fun clearCodeAnalysis() {
        _codeAnalysis.value = null
        _codeInput.value = ""
    }

    fun getCodeInput(): String = _codeInput.value
}
