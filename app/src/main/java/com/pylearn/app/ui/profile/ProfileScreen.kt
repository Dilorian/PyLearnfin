package com.pylearn.app.ui.profile

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material3.Icon
import androidx.compose.ui.graphics.Color
import com.pylearn.app.ui.components.icon
import com.pylearn.app.ui.theme.Line
import com.pylearn.app.ui.theme.PaperWhite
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

            // Достижения
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                val earned = uiState.achievements.count { it.earned }
                Text(
                    text = "Достижения",
                    style = MaterialTheme.typography.headlineMedium
                )
                Text(
                    text = "Открыто $earned из ${uiState.achievements.size}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                AchievementGrid(uiState.achievements)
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
private fun AchievementGrid(items: List<ProfileViewModel.AchievementItem>) {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        items.chunked(2).forEach { row ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(IntrinsicSize.Min),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                row.forEach { item ->
                    AchievementCard(item, Modifier.weight(1f).fillMaxHeight())
                }
                if (row.size == 1) Spacer(modifier = Modifier.weight(1f))
            }
        }
    }
}

@Composable
private fun AchievementCard(item: ProfileViewModel.AchievementItem, modifier: Modifier = Modifier) {
    val shape = MaterialTheme.shapes.medium
    val earned = item.earned
    Column(
        modifier = modifier
            .clip(shape)
            .background(if (earned) PaperWhite else Color.Transparent)
            .border(if (earned) 1.5.dp else 1.dp, if (earned) Marker else Line, shape)
            .padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Box(
            modifier = Modifier
                .size(36.dp)
                .background(if (earned) Marker else Line, CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = if (earned) item.achievement.icon() else Icons.Default.Lock,
                contentDescription = if (earned) "Получено" else "Закрыто",
                tint = if (earned) Ink else InkSoft,
                modifier = Modifier.size(20.dp)
            )
        }
        Text(
            text = item.achievement.title,
            style = MaterialTheme.typography.titleSmall,
            color = if (earned) Ink else InkSoft
        )
        Text(
            text = item.achievement.description,
            style = MaterialTheme.typography.bodySmall,
            color = InkSoft
        )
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
