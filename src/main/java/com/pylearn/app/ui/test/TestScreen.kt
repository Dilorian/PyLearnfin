package com.pylearn.app.ui.test

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.pylearn.app.data.entity.TestQuestion
import com.pylearn.app.ui.components.AppProgressBar
import com.pylearn.app.ui.components.CodeTextStyle
import com.pylearn.app.ui.components.Hairline
import com.pylearn.app.ui.components.PrimaryButton
import com.pylearn.app.ui.components.SecondaryButton
import com.pylearn.app.ui.components.SegmentedProgress
import com.pylearn.app.ui.theme.Ink
import com.pylearn.app.ui.theme.InkSoft
import com.pylearn.app.ui.theme.Line
import com.pylearn.app.ui.theme.Miss
import com.pylearn.app.ui.theme.PaperWhite
import com.pylearn.app.ui.theme.Pass
import com.pylearn.app.ui.theme.PyBlue
import com.pylearn.app.ui.theme.PyBlueSoft

private fun TestQuestion.options(): List<String> = listOf(optionA, optionB, optionC, optionD)

@Composable
fun TestScreen(
    onClose: () -> Unit,
    onFinish: () -> Unit,
    viewModel: TestViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()

    if (uiState.isSubmitted) {
        TestResultScreen(
            uiState = uiState,
            onRetry = viewModel::retry,
            onFinish = onFinish
        )
    } else {
        TestContentScreen(
            uiState = uiState,
            onClose = onClose,
            onSelect = viewModel::selectOption,
            onNext = viewModel::nextQuestion,
            onPrevious = viewModel::previousQuestion,
            onSubmit = viewModel::submitTest
        )
    }
}

@Composable
private fun TestContentScreen(
    uiState: TestViewModel.UiState,
    onClose: () -> Unit,
    onSelect: (Int) -> Unit,
    onNext: () -> Unit,
    onPrevious: () -> Unit,
    onSubmit: () -> Unit
) {
    val questions = uiState.questions
    val currentIndex = uiState.currentQuestionIndex.coerceIn(0, (questions.size - 1).coerceAtLeast(0))
    val isLast = questions.isNotEmpty() && currentIndex == questions.size - 1

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 4.dp, end = 20.dp)
                    .padding(vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onClose) {
                    Icon(Icons.Default.Close, contentDescription = "Закрыть тест", tint = Ink)
                }
                Box(modifier = Modifier.weight(1f)) {
                    SegmentedProgress(
                        answered = questions.map { it.id in uiState.answers },
                        current = currentIndex
                    )
                }
                Text(
                    text = if (questions.isEmpty()) "" else "${currentIndex + 1}/${questions.size}",
                    style = MaterialTheme.typography.labelMedium,
                    color = InkSoft,
                    modifier = Modifier.padding(start = 12.dp)
                )
            }
        },
        bottomBar = {
            if (questions.isNotEmpty()) {
                Column(modifier = Modifier.background(PaperWhite)) {
                    Hairline()
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 12.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        if (isLast && uiState.answeredCount < questions.size) {
                            Text(
                                text = "Без ответа: ${questions.size - uiState.answeredCount}. Неотвеченные вопросы считаются ошибкой.",
                                style = MaterialTheme.typography.bodySmall,
                                color = InkSoft
                            )
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            SecondaryButton(
                                text = "Назад",
                                onClick = onPrevious,
                                enabled = currentIndex > 0,
                                modifier = Modifier.weight(1f)
                            )
                            if (!isLast) {
                                PrimaryButton(
                                    text = "Далее",
                                    onClick = onNext,
                                    modifier = Modifier.weight(2f)
                                )
                            } else {
                                PrimaryButton(
                                    text = "Завершить тест",
                                    onClick = onSubmit,
                                    enabled = uiState.answeredCount > 0,
                                    modifier = Modifier.weight(2f)
                                )
                            }
                        }
                    }
                }
            }
        }
    ) { padding ->
        if (questions.isEmpty()) {
            Text(
                text = "Загружаем тест…",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier
                    .padding(padding)
                    .padding(20.dp)
            )
        } else {
            val question = questions[currentIndex]
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(20.dp)
            ) {
                Text(text = question.question, style = MaterialTheme.typography.headlineMedium)
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    question.options().forEachIndexed { index, text ->
                        ChoiceRow(
                            letter = ('A' + index).toString(),
                            text = text,
                            isSelected = uiState.selectedOption == index,
                            onClick = { onSelect(index) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ChoiceRow(
    letter: String,
    text: String,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(MaterialTheme.shapes.medium)
            .background(if (isSelected) PyBlueSoft else PaperWhite)
            .border(
                width = if (isSelected) 2.dp else 1.5.dp,
                color = if (isSelected) PyBlue else Line,
                shape = MaterialTheme.shapes.medium
            )
            .clickable { onClick() }
            .padding(14.dp),
        horizontalArrangement = Arrangement.spacedBy(14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(32.dp)
                .background(if (isSelected) PyBlue else Line, CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = letter,
                style = MaterialTheme.typography.labelLarge,
                color = if (isSelected) Color.White else Ink
            )
        }
        Text(
            text = text,
            style = if (looksLikeCode(text)) CodeTextStyle.copy(color = Ink) else MaterialTheme.typography.bodyLarge,
            modifier = Modifier.weight(1f)
        )
    }
}

private fun looksLikeCode(text: String): Boolean =
    text.any { it in "()[]{}=\"'<>_.+-*/%&|:" } || text.all { it.isDigit() }

@Composable
private fun TestResultScreen(
    uiState: TestViewModel.UiState,
    onRetry: () -> Unit,
    onFinish: () -> Unit
) {
    val score = uiState.score
    val isPassed = score >= TestViewModel.PASS_SCORE
    val accent = if (isPassed) Pass else Miss
    val mistakes = uiState.questions.filter { uiState.answers[it.id] != it.correctOption }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        bottomBar = {
            Column(modifier = Modifier.background(PaperWhite)) {
                Hairline()
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    if (isPassed) {
                        PrimaryButton(text = "К темам", onClick = onFinish, modifier = Modifier.fillMaxWidth())
                    } else {
                        PrimaryButton(text = "Пройти ещё раз", onClick = onRetry, modifier = Modifier.fillMaxWidth())
                        SecondaryButton(text = "К темам", onClick = onFinish, modifier = Modifier.fillMaxWidth())
                    }
                }
            }
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 24.dp),
            verticalArrangement = Arrangement.spacedBy(24.dp)
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = "$score%",
                    style = MaterialTheme.typography.displayLarge,
                    color = accent
                )
                Text(
                    text = "${uiState.correctCount} из ${uiState.totalQuestions} верно",
                    style = MaterialTheme.typography.titleLarge
                )
                Text(
                    text = if (isPassed) "Тест пройден. Следующая тема открыта."
                    else "Для зачёта нужно ${TestViewModel.PASS_SCORE}%. Повторите уроки и попробуйте ещё раз.",
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                AppProgressBar(
                    fraction = score / 100f,
                    color = accent,
                    height = 10.dp,
                    tick = TestViewModel.PASS_SCORE / 100f
                )
                Text(
                    text = "Черта на шкале — порог зачёта, ${TestViewModel.PASS_SCORE}%",
                    style = MaterialTheme.typography.bodySmall,
                    color = InkSoft
                )
            }

            if (mistakes.isNotEmpty()) {
                Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                    Text(text = "Разбор ошибок", style = MaterialTheme.typography.headlineMedium)
                    mistakes.forEach { question ->
                        MistakeItem(question = question, selected = uiState.answers[question.id])
                    }
                }
            }
        }
    }
}

@Composable
private fun MistakeItem(question: TestQuestion, selected: Int?) {
    val options = question.options()
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Hairline()
        Text(
            text = question.question,
            style = MaterialTheme.typography.titleMedium,
            modifier = Modifier.padding(top = 8.dp)
        )
        Text(
            text = "Ваш ответ: " + (selected?.let { options.getOrNull(it) } ?: "нет ответа"),
            style = MaterialTheme.typography.bodyMedium,
            color = Miss
        )
        Text(
            text = "Верно: ${options[question.correctOption]}",
            style = MaterialTheme.typography.bodyMedium,
            color = Pass
        )
        if (question.explanation.isNotBlank()) {
            Text(
                text = question.explanation,
                style = MaterialTheme.typography.bodyMedium,
                color = InkSoft,
                textAlign = TextAlign.Start
            )
        }
    }
}
