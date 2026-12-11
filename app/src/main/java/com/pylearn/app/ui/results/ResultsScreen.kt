package com.pylearn.app.ui.results

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.pylearn.app.ui.components.Hairline
import com.pylearn.app.ui.components.PrimaryButton
import com.pylearn.app.ui.components.ReplInput
import com.pylearn.app.ui.components.SecondaryButton
import com.pylearn.app.ui.theme.Ink
import com.pylearn.app.ui.theme.PaperWhite

/** Экран «Урок пройден». Результаты теста показывает TestResultScreen. */
@Composable
fun ResultsScreen(
    onNextLesson: (Int) -> Unit,
    onTakeTest: () -> Unit,
    onBackToTopics: () -> Unit,
    viewModel: ResultsViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    val nextLessonId = uiState.nextLessonId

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
                    if (nextLessonId != null) {
                        PrimaryButton(
                            text = "Следующий урок",
                            onClick = { onNextLesson(nextLessonId) },
                            modifier = Modifier.fillMaxWidth()
                        )
                    } else {
                        PrimaryButton(
                            text = "Пройти тест по теме",
                            onClick = onTakeTest,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                    SecondaryButton(
                        text = "К темам",
                        onClick = onBackToTopics,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 32.dp),
            verticalArrangement = Arrangement.spacedBy(24.dp)
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(text = "Урок пройден", style = MaterialTheme.typography.headlineLarge)
                if (uiState.lessonTitle.isNotEmpty()) {
                    Text(
                        text = uiState.lessonTitle,
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(MaterialTheme.shapes.large)
                    .background(Ink)
                    .padding(20.dp)
            ) {
                ReplInput(code = "xp += ${uiState.xpReward}")
            }

            Text(
                text = if (nextLessonId != null) "Дальше — следующий урок этой темы."
                else "Уроки темы закончились. Пройдите тест: при результате от 60% откроется следующая тема.",
                style = MaterialTheme.typography.bodyLarge
            )
        }
    }
}
