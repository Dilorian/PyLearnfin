package com.pylearn.app.ui.profile

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.pylearn.app.ui.components.AppProgressBar
import com.pylearn.app.ui.components.CodeTextStyle
import com.pylearn.app.ui.components.Hairline
import com.pylearn.app.ui.components.ScreenTopBar
import com.pylearn.app.ui.theme.CodeBuiltin
import com.pylearn.app.ui.theme.CodeNumber
import com.pylearn.app.ui.theme.CodeText
import com.pylearn.app.ui.theme.Ink
import com.pylearn.app.ui.theme.InkSoft
import com.pylearn.app.ui.theme.Marker
import com.pylearn.app.ui.theme.Pass

@Composable
fun ProfileScreen(
    onBackClick: () -> Unit,
    viewModel: ProfileViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    val level = uiState.totalXp / XP_PER_LEVEL + 1
    val xpInLevel = uiState.totalXp % XP_PER_LEVEL

    Column(modifier = Modifier.fillMaxSize()) {
        ScreenTopBar(title = "Профиль", onBack = onBackClick)

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(28.dp)
        ) {
            // Уровень и путь до следующего
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(text = "Уровень $level", style = MaterialTheme.typography.headlineLarge)
                AppProgressBar(
                    fraction = xpInLevel / XP_PER_LEVEL.toFloat(),
                    color = Marker,
                    height = 10.dp
                )
                Text(
                    text = "$xpInLevel из $XP_PER_LEVEL XP до следующего уровня",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            // Статистика в виде переменных
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(MaterialTheme.shapes.large)
                    .background(Ink)
                    .padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                StatVariable("xp", uiState.totalXp)
                StatVariable("streak", uiState.currentStreak)
                StatVariable("lessons", uiState.completedLessons)
                StatVariable("exercises", uiState.completedExercises)
            }

            Column {
                Text(
                    text = "Тесты по темам",
                    style = MaterialTheme.typography.headlineMedium,
                    modifier = Modifier.padding(bottom = 8.dp)
                )
                Hairline()
                uiState.topicProgress.forEach { progress ->
                    TopicScoreRow(progress)
                    Hairline()
                }
            }
        }
    }
}

@Composable
private fun StatVariable(name: String, value: Int) {
    Text(
        text = buildAnnotatedString {
            withStyle(SpanStyle(color = CodeBuiltin)) { append(name) }
            withStyle(SpanStyle(color = CodeText)) { append(" = ") }
            withStyle(SpanStyle(color = CodeNumber)) { append(value.toString()) }
        },
        style = CodeTextStyle
    )
}

@Composable
private fun TopicScoreRow(progress: ProfileViewModel.TopicProgress) {
    Column(
        modifier = Modifier.padding(vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = progress.topicName,
                style = MaterialTheme.typography.titleSmall,
                modifier = Modifier.weight(1f)
            )
            Text(
                text = when {
                    progress.isPassed -> "${progress.score}%, зачёт"
                    progress.isAttempted -> "${progress.score}%"
                    else -> "не сдавался"
                },
                style = MaterialTheme.typography.labelMedium,
                color = if (progress.isPassed) Pass else InkSoft
            )
        }
        AppProgressBar(
            fraction = progress.score / 100f,
            color = if (progress.isPassed) Pass else MaterialTheme.colorScheme.primary,
            tick = 0.6f
        )
    }
}

/** Сколько XP нужно на один уровень (используется в профиле и на главном экране). */
const val XP_PER_LEVEL = 100
