package com.pylearn.app.ui.lesson

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BugReport
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Code
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Quiz
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.pylearn.app.data.entity.Exercise
import com.pylearn.app.data.entity.ExerciseType
import com.pylearn.app.ui.components.CodeBlock
import com.pylearn.app.ui.components.Hairline
import com.pylearn.app.ui.components.PrimaryButton
import com.pylearn.app.ui.components.ScreenTopBar
import com.pylearn.app.ui.components.SecondaryButton
import com.pylearn.app.ui.theme.InkSoft
import com.pylearn.app.ui.theme.PaperWhite
import com.pylearn.app.ui.theme.Pass
import com.pylearn.app.ui.theme.PyBlue

@Composable
fun LessonScreen(
    onBack: () -> Unit,
    onExerciseClick: (Int) -> Unit,
    onTestClick: (Int) -> Unit,
    onLessonComplete: (lessonId: Int, topicId: Int) -> Unit,
    viewModel: LessonViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    val lesson = uiState.lesson

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            ScreenTopBar(
                title = lesson?.title ?: "Урок",
                subtitle = if (lesson != null) "+${lesson.xpReward} XP за урок" else null,
                onBack = onBack
            )
        },
        bottomBar = {
            if (lesson != null) {
                Column(modifier = Modifier.background(PaperWhite)) {
                    Hairline()
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 12.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        SecondaryButton(
                            text = "Тест",
                            onClick = { onTestClick(lesson.topicId) },
                            modifier = Modifier.weight(1f)
                        )
                        PrimaryButton(
                            text = if (uiState.isCompleted) "Продолжить" else "Завершить урок",
                            onClick = {
                                viewModel.completeLesson { onLessonComplete(lesson.id, lesson.topicId) }
                            },
                            modifier = Modifier.weight(2f)
                        )
                    }
                }
            }
        }
    ) { padding ->
        if (lesson == null) {
            Text(
                text = "Загружаем урок…",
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
                if (lesson.theory.isNotBlank()) {
                    Text(text = lesson.theory, style = MaterialTheme.typography.bodyLarge)
                }

                if (lesson.codeExample.isNotBlank()) {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            text = "Пример кода",
                            style = MaterialTheme.typography.titleSmall,
                            color = InkSoft
                        )
                        CodeBlock(code = lesson.codeExample)
                    }
                }

                if (uiState.exercises.isNotEmpty()) {
                    Column {
                        Text(
                            text = "Практика",
                            style = MaterialTheme.typography.headlineMedium,
                            modifier = Modifier.padding(bottom = 8.dp)
                        )
                        Hairline()
                        uiState.exercises.forEach { exercise ->
                            ExerciseRow(
                                exercise = exercise,
                                isCompleted = exercise.id in uiState.completedExerciseIds,
                                onClick = { onExerciseClick(exercise.id) }
                            )
                            Hairline()
                        }
                    }
                }
                Box(modifier = Modifier.height(8.dp))
            }
        }
    }
}

@Composable
private fun ExerciseRow(
    exercise: Exercise,
    isCompleted: Boolean,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .padding(vertical = 14.dp),
        horizontalArrangement = Arrangement.spacedBy(14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = when (exercise.type) {
                ExerciseType.CODE_OUTPUT -> Icons.Default.Code
                ExerciseType.FILL_BLANK -> Icons.Default.Edit
                ExerciseType.MULTIPLE_CHOICE -> Icons.Default.Quiz
                ExerciseType.DEBUG_CODE -> Icons.Default.BugReport
            },
            contentDescription = null,
            tint = PyBlue,
            modifier = Modifier.size(24.dp)
        )
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = exercise.question.lineSequence().first(),
                style = MaterialTheme.typography.titleSmall,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = "+${exercise.xpReward} XP",
                style = MaterialTheme.typography.bodySmall,
                color = InkSoft
            )
        }
        if (isCompleted) {
            Icon(
                imageVector = Icons.Default.Check,
                contentDescription = "Выполнено",
                tint = Pass,
                modifier = Modifier.size(22.dp)
            )
        }
    }
}
