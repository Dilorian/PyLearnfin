package com.pylearn.app.ui.exercise

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.OffsetMapping
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.input.TransformedText
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.pylearn.app.data.entity.Exercise
import com.pylearn.app.data.entity.ExerciseType
import com.pylearn.app.data.entity.optionList
import com.pylearn.app.ui.components.CodeBlock
import com.pylearn.app.ui.components.CodeTextStyle
import com.pylearn.app.ui.components.Hairline
import com.pylearn.app.ui.components.PrimaryButton
import com.pylearn.app.ui.components.ScreenTopBar
import com.pylearn.app.ui.components.highlightPython
import com.pylearn.app.ui.theme.CodeComment
import com.pylearn.app.ui.theme.Ink
import com.pylearn.app.ui.theme.InkSoft
import com.pylearn.app.ui.theme.Line
import com.pylearn.app.ui.theme.Marker
import com.pylearn.app.ui.theme.PaperWhite
import com.pylearn.app.ui.theme.Pass
import com.pylearn.app.ui.theme.PassSoft
import com.pylearn.app.assistant.HintLadder
import com.pylearn.app.assistant.OneTimeHint
import com.pylearn.app.assistant.rememberOnboardingPrefs
import com.pylearn.app.ui.theme.PyBlue
import com.pylearn.app.ui.theme.PyBlueSoft
import com.pylearn.app.ui.theme.Miss
import com.pylearn.app.ui.theme.MissSoft

@Composable
fun ExerciseScreen(
    onBack: () -> Unit,
    viewModel: ExerciseViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    val exercise = uiState.exercise
    val result = uiState.result
    val isSolved = uiState.isCompleted || result?.isCorrect == true

    var inputDialogOpen by remember { mutableStateOf(false) }
    var inputValue by remember { mutableStateOf("") }

    // Показываем диалог ввода, когда программа ждёт input()
    if (result?.needsInput == true && !isSolved) {
        inputDialogOpen = true
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            ScreenTopBar(
                title = if (exercise != null) "Задание ${exercise.orderIndex}" else "Задание",
                subtitle = exercise?.let { "${typeLabel(it.type)}, +${it.xpReward} XP" },
                onBack = onBack
            )
        },
        bottomBar = {
            if (exercise != null) {
                FeedbackBar(
                    isCompleted = uiState.isCompleted,
                    result = result,
                    canCheck = uiState.userCode.isNotBlank(),
                    onCheck = viewModel::checkAnswer,
                    onBack = onBack
                )
            }
        }
    ) { padding ->
        if (exercise == null) {
            Text(
                text = "Загружаем задание…",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier
                    .padding(padding)
                    .padding(20.dp)
            )
        } else {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(20.dp)
            ) {
                OneTimeHint(
                    prefs = rememberOnboardingPrefs(),
                    key = "hint_exercise",
                    text = "Напишите ответ и нажмите «Проверить». Не получается — откройте подсказку: она раскрывается по шагам."
                )
                val (prose, codePart) = splitQuestion(exercise.question)
                Text(text = prose, style = MaterialTheme.typography.titleLarge)
                if (codePart != null) CodeBlock(code = codePart)

                ExerciseInputArea(
                    exercise = exercise,
                    answer = uiState.userCode,
                    onAnswerChange = viewModel::onAnswerChange,
                    enabled = !uiState.isCompleted
                )

                if (!isSolved) {
                    val hintLevels = remember(exercise.id) { viewModel.hintLevels(exercise) }
                    HintLadder(levels = hintLevels)
                }

                if (isSolved && exercise.explanation.isNotBlank()) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(MaterialTheme.shapes.medium)
                            .background(PassSoft)
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(text = "Разбор", style = MaterialTheme.typography.titleSmall, color = Pass)
                        Text(text = exercise.explanation, style = MaterialTheme.typography.bodyMedium)
                    }
                }
            }
        }
    }

    // Диалог ввода для input()
    if (inputDialogOpen) {
        InputDialog(
            prompt = result?.inputPrompt ?: "Ввод:",
            onConfirm = { value ->
                inputValue = value
                viewModel.submitInput(value)
                inputDialogOpen = false
            },
            onDismiss = { inputDialogOpen = false },
            initialValue = inputValue
        )
    }
}

/** Первая часть вопроса — текст, всё после пустой строки — код. */
private fun splitQuestion(question: String): Pair<String, String?> {
    val index = question.indexOf("\n\n")
    return if (index < 0) question to null
    else question.substring(0, index).trim() to question.substring(index + 2).trim().ifEmpty { null }
}

private fun typeLabel(type: ExerciseType): String = when (type) {
    ExerciseType.CODE_OUTPUT -> "Напишите код"
    ExerciseType.FILL_BLANK -> "Заполните пропуск"
    ExerciseType.MULTIPLE_CHOICE -> "Выберите ответ"
    ExerciseType.DEBUG_CODE -> "Исправьте ошибку"
}

/** Нижняя панель: кнопка проверки и результат. Цвет панели сообщает итог. */
@Composable
private fun FeedbackBar(
    isCompleted: Boolean,
    result: CheckResult?,
    canCheck: Boolean,
    onCheck: () -> Unit,
    onBack: () -> Unit
) {
    val solved = isCompleted || result?.isCorrect == true
    val wrong = !solved && result != null
    val target = when {
        solved -> PassSoft
        wrong -> MissSoft
        else -> PaperWhite
    }
    val background by animateColorAsState(target, tween(250), label = "feedback")

    Column(modifier = Modifier.background(background)) {
        Hairline()
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .animateContentSize(tween(200))
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            when {
                solved -> {
                    Text(
                        text = if (result?.isCorrect == true) "Верно" else "Задание выполнено",
                        style = MaterialTheme.typography.titleMedium,
                        color = Pass
                    )
                    if (result?.isCorrect == true && result.message.isNotBlank()) {
                        Text(text = result.message, style = MaterialTheme.typography.bodyMedium)
                    }
                    PrimaryButton(
                        text = "К уроку",
                        onClick = onBack,
                        modifier = Modifier.fillMaxWidth(),
                        container = Pass
                    )
                }
                else -> {
                    if (wrong && result != null) {
                        Text(text = "Не совпало", style = MaterialTheme.typography.titleMedium, color = Miss)
                        Text(text = result.message, style = MaterialTheme.typography.bodyMedium, maxLines = 6)
                    }
                    PrimaryButton(
                        text = "Проверить",
                        onClick = onCheck,
                        enabled = canCheck,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }
    }
}

@Composable
fun ExerciseInputArea(
    exercise: Exercise,
    answer: String,
    onAnswerChange: (String) -> Unit,
    enabled: Boolean
) {
    when (exercise.type) {
        ExerciseType.CODE_OUTPUT, ExerciseType.DEBUG_CODE -> CodeEditor(
            code = answer,
            onCodeChange = onAnswerChange,
            enabled = enabled
        )
        ExerciseType.FILL_BLANK -> FillBlankInput(
            value = answer,
            onValueChange = onAnswerChange,
            enabled = enabled
        )
        ExerciseType.MULTIPLE_CHOICE -> MultipleChoiceInput(
            options = exercise.optionList(),
            selectedLetter = answer,
            correctLetter = exercise.correctAnswer.trim().uppercase(),
            onSelect = onAnswerChange,
            enabled = enabled
        )
    }
}

private val PythonVisualTransformation = VisualTransformation { text ->
    TransformedText(highlightPython(text.text), OffsetMapping.Identity)
}

private class QuickKey(val label: String, val insert: String, val cursorBack: Int = 0)

private val quickKeys = listOf(
    QuickKey("Tab", "    "),
    QuickKey("( )", "()", 1),
    QuickKey("\" \"", "\"\"", 1),
    QuickKey(":", ":"),
    QuickKey("=", "="),
    QuickKey("[ ]", "[]", 1),
    QuickKey("{ }", "{}", 1),
    QuickKey("'", "'"),
    QuickKey("#", "#"),
    QuickKey(".", ".")
)

/** Редактор кода с подсветкой Python и панелью быстрых символов. */
@Composable
fun CodeEditor(
    code: String,
    onCodeChange: (String) -> Unit,
    enabled: Boolean
) {
    var value by remember { mutableStateOf(TextFieldValue(code, TextRange(code.length))) }

    fun insert(key: QuickKey) {
        val selection = value.selection
        val newText = value.text.replaceRange(selection.min, selection.max, key.insert).toString()
        val cursor = selection.min + key.insert.length - key.cursorBack
        value = TextFieldValue(newText, TextRange(cursor))
        onCodeChange(newText)
    }

    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(MaterialTheme.shapes.large)
                .background(Ink)
                .padding(16.dp)
        ) {
            BasicTextField(
                value = value,
                onValueChange = {
                    value = it
                    onCodeChange(it.text)
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 160.dp),
                enabled = enabled,
                textStyle = CodeTextStyle,
                cursorBrush = SolidColor(Marker),
                visualTransformation = PythonVisualTransformation,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Text),
                decorationBox = { inner ->
                    Box {
                        if (value.text.isEmpty()) {
                            Text(
                                text = "# Напишите код здесь",
                                style = CodeTextStyle.copy(color = CodeComment)
                            )
                        }
                        inner()
                    }
                }
            )
        }

        if (enabled) {
            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                quickKeys.forEach { key ->
                    Box(
                        modifier = Modifier
                            .height(40.dp)
                            .widthIn(min = 44.dp)
                            .clip(MaterialTheme.shapes.small)
                            .background(PyBlueSoft)
                            .clickable { insert(key) }
                            .padding(horizontal = 12.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = key.label,
                            style = CodeTextStyle.copy(color = Ink)
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun FillBlankInput(
    value: String,
    onValueChange: (String) -> Unit,
    enabled: Boolean
) {
    var focused by remember { mutableStateOf(false) }
    val borderColor = if (focused) PyBlue else Line

    BasicTextField(
        value = value,
        onValueChange = onValueChange,
        modifier = Modifier
            .fillMaxWidth()
            .onFocusChanged { focused = it.isFocused },
        enabled = enabled,
        singleLine = true,
        textStyle = CodeTextStyle.copy(color = Ink),
        cursorBrush = SolidColor(PyBlue),
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Text),
        decorationBox = { inner ->
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(MaterialTheme.shapes.medium)
                    .background(PaperWhite)
                    .border(2.dp, borderColor, MaterialTheme.shapes.medium)
                    .padding(horizontal = 16.dp, vertical = 16.dp)
            ) {
                if (value.isEmpty()) {
                    Text(
                        text = "Введите ответ",
                        style = CodeTextStyle.copy(color = InkSoft)
                    )
                }
                inner()
            }
        }
    )
}

/** Варианты вроде print() или student["name"] набираем моноширинным шрифтом, обычные слова — основным. */
private fun looksLikeCode(text: String): Boolean =
    text.any { it in "()[]{}=\"'<>_.+-*/%&|:" } || text.all { it.isDigit() }

@Composable
fun MultipleChoiceInput(
    options: List<String>,
    selectedLetter: String,
    correctLetter: String,
    onSelect: (String) -> Unit,
    enabled: Boolean
) {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        options.forEachIndexed { index, optionText ->
            val letter = ('A' + index).toString()
            val isSelected = selectedLetter == letter
            // После выполнения задания подсвечиваем верный вариант
            val isCorrectShown = !enabled && letter == correctLetter
            val border = when {
                isCorrectShown -> Pass
                isSelected -> PyBlue
                else -> Line
            }
            val fill = when {
                isCorrectShown -> PassSoft
                isSelected -> PyBlueSoft
                else -> PaperWhite
            }
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(MaterialTheme.shapes.medium)
                    .background(fill)
                    .border(if (isSelected || isCorrectShown) 2.dp else 1.5.dp, border, MaterialTheme.shapes.medium)
                    .clickable(enabled = enabled) { onSelect(letter) }
                    .padding(14.dp),
                horizontalArrangement = Arrangement.spacedBy(14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(32.dp)
                        .background(
                            color = if (isCorrectShown) Pass else if (isSelected) PyBlue else Line,
                            shape = CircleShape
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    if (isCorrectShown) {
                        Icon(Icons.Default.Check, contentDescription = null, tint = Color.White, modifier = Modifier.size(18.dp))
                    } else {
                        Text(
                            text = letter,
                            style = MaterialTheme.typography.labelLarge,
                            color = if (isSelected) Color.White else Ink
                        )
                    }
                }
                Text(
                    text = optionText,
                    style = if (looksLikeCode(optionText)) CodeTextStyle.copy(color = Ink)
                    else MaterialTheme.typography.bodyLarge,
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

/** Диалог ввода для функции input() */
@Composable
fun InputDialog(
    prompt: String,
    onConfirm: (String) -> Unit,
    onDismiss: () -> Unit,
    initialValue: String = ""
) {
    var text by remember { mutableStateOf(initialValue) }
    var isFirstRender by remember { mutableStateOf(true) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(text = "Программа ждёт ввод") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.padding(vertical = 8.dp)) {
                Text(text = prompt, style = MaterialTheme.typography.bodyMedium, color = InkSoft)
                OutlinedTextField(
                    value = text,
                    onValueChange = { text = it },
                    label = { Text("Ваш ввод") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Text),
                    textStyle = CodeTextStyle
                )
            }
        },
        confirmButton = {
            Button(onClick = { onConfirm(text) }) {
                Text("OK")
            }
        },
        dismissButton = {
            androidx.compose.material3.TextButton(onClick = onDismiss) {
                Text("Отмена")
            }
        }
    )
}
