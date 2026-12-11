package com.pylearn.app.assistant

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.Icon
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.foundation.layout.ColumnScope
import androidx.hilt.navigation.compose.hiltViewModel
import com.pylearn.app.ui.components.CodeBlock
import com.pylearn.app.ui.components.CodeTextStyle
import com.pylearn.app.ui.components.Hairline
import com.pylearn.app.ui.components.PrimaryButton
import com.pylearn.app.ui.components.ScreenTopBar
import com.pylearn.app.ui.theme.CodeComment
import com.pylearn.app.ui.theme.Ink
import com.pylearn.app.ui.theme.InkSoft
import com.pylearn.app.ui.theme.Line
import com.pylearn.app.ui.theme.Miss
import com.pylearn.app.ui.theme.MissSoft
import com.pylearn.app.ui.theme.PaperWhite
import com.pylearn.app.ui.theme.Pass
import com.pylearn.app.ui.theme.PassSoft
import com.pylearn.app.ui.theme.PyBlue
import com.pylearn.app.ui.theme.PyBlueSoft

private val Suggestions = listOf(
    "Что такое переменная?",
    "Как работает цикл for?",
    "Как объявить функцию?",
    "Что такое список?",
    "NameError: name 'x' is not defined"
)

@Composable
fun AssistantScreen(
    onBack: () -> Unit,
    viewModel: AssistantViewModel = hiltViewModel()
) {
    val messages by viewModel.messages.collectAsState()
    val codeAnalysis by viewModel.codeAnalysis.collectAsState()
    val codeInput by viewModel.codeInput.collectAsState()
    var input by remember { mutableStateOf("") }
    var showCodeDialog by remember { mutableStateOf(false) }
    var codeDialogInput by remember { mutableStateOf("") }
    val listState = rememberLazyListState()

    LaunchedEffect(messages.size) {
        if (messages.isNotEmpty()) listState.animateScrollToItem(messages.lastIndex)
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = { ScreenTopBar(title = "Помощник", subtitle = "Работает без интернета", onBack = onBack) },
        bottomBar = {
            Column(
                Modifier
                    .background(PaperWhite)
                    .navigationBarsPadding()
                    .imePadding()
            ) {
                Hairline()
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(Suggestions) { q ->
                        Surface(
                            shape = RoundedCornerShape(20.dp),
                            color = Color.Transparent,
                            border = BorderStroke(1.dp, Line),
                            modifier = Modifier.clickable { viewModel.ask(q) }
                        ) {
                            Text(
                                q,
                                style = MaterialTheme.typography.labelLarge,
                                color = PyBlue,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                            )
                        }
                    }
                }
                Row(
                    Modifier
                        .fillMaxWidth()
                        .padding(start = 16.dp, end = 16.dp, bottom = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(
                        value = input,
                        onValueChange = { input = it },
                        modifier = Modifier.weight(1f),
                        placeholder = { Text("Вопрос или текст ошибки") },
                        maxLines = 4
                    )
                    PrimaryButton(
                        text = "Спросить",
                        enabled = input.isNotBlank(),
                        onClick = { viewModel.ask(input); input = "" }
                    )
                }
            }
        }
    ) { padding ->
        LazyColumn(
            state = listState,
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(messages) { Bubble(it) }

            // Кнопка для анализа кода
            item {
                PrimaryButton(
                    text = "🔍 Анализировать свой код",
                    onClick = { showCodeDialog = true; codeDialogInput = codeInput },
                    modifier = Modifier.fillMaxWidth()
                )
            }

            // Результат анализа кода
            codeAnalysis?.let { analysis ->
                item {
                    CodeAnalysisCard(analysis = analysis, onDismiss = { viewModel.clearCodeAnalysis() })
                }
            }
        }
    }

    // Диалог ввода кода для анализа
    if (showCodeDialog) {
        CodeInputDialog(
            onConfirm = { code ->
                viewModel.analyzeCode(code)
                showCodeDialog = false
            },
            onDismiss = { showCodeDialog = false },
            initialValue = codeDialogInput
        )
    }
}

@Composable
private fun Bubble(m: ChatMessage) {
    Row(
        Modifier.fillMaxWidth(),
        horizontalArrangement = if (m.fromUser) Arrangement.End else Arrangement.Start
    ) {
        Surface(
            shape = RoundedCornerShape(16.dp),
            color = if (m.fromUser) PyBlue else PaperWhite,
            border = if (m.fromUser) null else BorderStroke(1.dp, Line),
            modifier = Modifier.widthIn(max = 340.dp)
        ) {
            Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                // Нечётные сегменты после разбиения по ``` — это код
                m.text.split("```").forEachIndexed { i, part ->
                    val chunk = part.trim('\n')
                    if (chunk.isBlank()) return@forEachIndexed
                    if (i % 2 == 1 && !m.fromUser) {
                        CodeBlock(code = chunk)
                    } else {
                        Text(
                            text = chunk.replace("**", "").replace("`", ""),
                            style = MaterialTheme.typography.bodyMedium,
                            color = if (m.fromUser) Color.White else Ink
                        )
                    }
                }
            }
        }
    }
}

/** Карточка с результатом анализа кода */
@Composable
fun CodeAnalysisCard(
    analysis: CodeAnalysis,
    onDismiss: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(MaterialTheme.shapes.medium)
            .background(if (analysis.hasErrors) MissSoft else PassSoft)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = if (analysis.hasErrors) "⚠ Найдены ошибки" else "✓ Код выглядит хорошо",
                style = MaterialTheme.typography.titleMedium,
                color = if (analysis.hasErrors) Miss else Pass
            )
            androidx.compose.material3.IconButton(onClick = onDismiss) {
                Icon(
                    imageVector = Icons.Default.Close,
                    contentDescription = "Закрыть",
                    tint = if (analysis.hasErrors) Miss else Pass
                )
            }
        }

        if (analysis.errors.isNotEmpty()) {
            VStack(spacing = 8.dp) {
                analysis.errors.forEach { error ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.Start,
                        verticalAlignment = Alignment.Top
                    ) {
                        Text("● ", style = MaterialTheme.typography.bodyMedium, color = Miss)
                        Text(text = error, style = MaterialTheme.typography.bodyMedium, color = Miss, modifier = Modifier.weight(1f))
                    }
                }
            }
        }

        if (analysis.warnings.isNotEmpty()) {
            VStack(spacing = 8.dp) {
                analysis.warnings.forEach { warning ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.Start,
                        verticalAlignment = Alignment.Top
                    ) {
                        Text("⚠ ", style = MaterialTheme.typography.bodyMedium, color = InkSoft)
                        Text(text = warning, style = MaterialTheme.typography.bodyMedium, color = InkSoft, modifier = Modifier.weight(1f))
                    }
                }
            }
        }

        if (analysis.suggestions.isNotEmpty()) {
            VStack(spacing = 8.dp) {
                Text("💡 Советы:", style = MaterialTheme.typography.labelLarge, color = PyBlue)
                analysis.suggestions.forEach { suggestion ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.Start,
                        verticalAlignment = Alignment.Top
                    ) {
                        Text("→ ", style = MaterialTheme.typography.bodyMedium, color = PyBlue)
                        Text(text = suggestion, style = MaterialTheme.typography.bodyMedium, color = PyBlue, modifier = Modifier.weight(1f))
                    }
                }
            }
        }

        // Показываем исправленный код, если есть
        analysis.correctedCode?.let { corrected ->
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text("🔧 Исправленная версия:", style = MaterialTheme.typography.labelLarge, color = Pass)
                CodeBlock(code = corrected)
            }
        }
    }
}

@Composable
private fun VStack(
    modifier: Modifier = Modifier,
    spacing: androidx.compose.ui.unit.Dp = 0.dp,
    content: @Composable ColumnScope.() -> Unit
) {
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(spacing), content = content)
}

/** Диалог для ввода кода пользователя */
@Composable
fun CodeInputDialog(
    onConfirm: (String) -> Unit,
    onDismiss: () -> Unit,
    initialValue: String = ""
) {
    var text by remember { mutableStateOf(initialValue) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(text = "Вставьте код для анализа") },
        text = {
            Column(modifier = Modifier.padding(vertical = 8.dp).width(320.dp)) {
                Text(
                    text = "Я проверю синтаксис, поищу частые ошибки и предложу улучшения.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = InkSoft
                )
                androidx.compose.material3.TextField(
                    value = text,
                    onValueChange = { text = it },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(200.dp)
                        .padding(top = 12.dp),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Text),
                    textStyle = CodeTextStyle,
                    singleLine = false,
                    maxLines = 20,
                    label = { Text("Ваш Python код") }
                )
            }
        },
        confirmButton = {
            Button(onClick = { onConfirm(text) }) {
                Text("Анализировать")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Отмена")
            }
        }
    )
}
