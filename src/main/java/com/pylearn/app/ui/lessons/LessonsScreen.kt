package com.pylearn.app.ui.lessons

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.pylearn.app.data.entity.Lesson
import com.pylearn.app.ui.components.AppProgressBar
import com.pylearn.app.ui.components.Hairline
import com.pylearn.app.ui.components.ScreenTopBar
import com.pylearn.app.ui.theme.Ink
import com.pylearn.app.ui.theme.InkSoft
import com.pylearn.app.ui.theme.Line
import com.pylearn.app.ui.theme.Marker
import com.pylearn.app.ui.theme.PyBlue

@Composable
fun LessonsScreen(
    onLessonClick: (Int) -> Unit,
    onBack: () -> Unit,
    viewModel: LessonsViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    val total = uiState.lessons.size
    val done = uiState.lessons.count { it.id in uiState.completedLessonIds }
    val currentId = uiState.lessons.firstOrNull { it.id !in uiState.completedLessonIds }?.id

    Column(modifier = Modifier.fillMaxSize()) {
        ScreenTopBar(title = "Курс", onBack = onBack)

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(bottom = 24.dp)
        ) {
            item {
                Column(modifier = Modifier.padding(horizontal = 20.dp, vertical = 8.dp)) {
                    Text(
                        text = uiState.topicTitle,
                        style = MaterialTheme.typography.headlineLarge
                    )
                    if (total > 0) {
                        Text(
                            text = "$done из $total пройдено",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(top = 8.dp, bottom = 12.dp)
                        )
                        AppProgressBar(fraction = done.toFloat() / total)
                    }
                }
                Box(modifier = Modifier.height(16.dp))
            }

            if (total == 0) {
                item {
                    Text(
                        text = "Загружаем уроки…",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(horizontal = 20.dp)
                    )
                }
            }

            itemsIndexed(uiState.lessons, key = { _, lesson -> lesson.id }) { index, lesson ->
                if (index == 0) Hairline()
                LessonRow(
                    number = index + 1,
                    lesson = lesson,
                    isCompleted = lesson.id in uiState.completedLessonIds,
                    isCurrent = lesson.id == currentId,
                    onClick = { onLessonClick(lesson.id) }
                )
                Hairline()
            }
        }
    }
}

@Composable
private fun LessonRow(
    number: Int,
    lesson: Lesson,
    isCompleted: Boolean,
    isCurrent: Boolean,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .height(72.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Метка текущего урока — «маркер» слева
        Box(
            modifier = Modifier
                .width(4.dp)
                .fillMaxHeight()
                .background(if (isCurrent) Marker else Color.Transparent)
        )
        Box(
            modifier = Modifier
                .padding(start = 16.dp)
                .size(32.dp)
                .background(
                    color = if (isCompleted) PyBlue else Line,
                    shape = CircleShape
                ),
            contentAlignment = Alignment.Center
        ) {
            if (isCompleted) {
                Icon(Icons.Default.Check, contentDescription = "Пройдено", tint = Color.White, modifier = Modifier.size(18.dp))
            } else {
                Text(text = "$number", style = MaterialTheme.typography.labelLarge, color = Ink)
            }
        }
        Column(
            modifier = Modifier
                .weight(1f)
                .padding(horizontal = 16.dp)
        ) {
            Text(text = lesson.title, style = MaterialTheme.typography.titleMedium)
            Text(
                text = "+${lesson.xpReward} XP",
                style = MaterialTheme.typography.bodySmall,
                color = InkSoft
            )
        }
        Icon(
            imageVector = Icons.AutoMirrored.Filled.ArrowForward,
            contentDescription = null,
            tint = InkSoft,
            modifier = Modifier.padding(end = 20.dp)
        )
    }
}
