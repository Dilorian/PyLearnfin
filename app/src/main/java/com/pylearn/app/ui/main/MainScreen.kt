package com.pylearn.app.ui.main

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.animateIntAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.pylearn.app.assistant.FirstRunTips
import com.pylearn.app.assistant.rememberOnboardingPrefs
import com.pylearn.app.ui.components.AppProgressBar
import com.pylearn.app.ui.components.CodeTextStyle
import com.pylearn.app.ui.theme.CodePrompt
import com.pylearn.app.ui.theme.CodeText
import com.pylearn.app.ui.theme.Ink
import com.pylearn.app.ui.theme.InkSoft
import com.pylearn.app.ui.theme.Line
import com.pylearn.app.ui.theme.Marker
import com.pylearn.app.ui.profile.XP_PER_LEVEL
import com.pylearn.app.ui.theme.PyBlue
import com.pylearn.app.ui.theme.PyBlueSoft

@Composable
fun MainScreen(
    onTopicClick: (Int) -> Unit,
    onContinue: (topicId: Int, lessonId: Int) -> Unit,
    onProfileClick: () -> Unit,
    onAssistantClick: () -> Unit,
    viewModel: MainViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()

    // Приветственный тур: только при первом запуске
    FirstRunTips(prefs = rememberOnboardingPrefs())

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(bottom = 32.dp)
    ) {
        item {
            HomeHeader(
                uiState = uiState,
                onContinue = onContinue,
                onProfileClick = onProfileClick
            )
        }
        item { AssistantCard(onClick = onAssistantClick) }
        item {
            Text(
                text = "Курс",
                style = MaterialTheme.typography.headlineMedium,
                modifier = Modifier.padding(start = 20.dp, top = 28.dp, bottom = 12.dp)
            )
        }
        if (uiState.topics.isEmpty()) {
            item {
                Text(
                    text = "Загружаем темы…",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(horizontal = 20.dp)
                )
            }
        }
        items(uiState.topics, key = { it.topic.id }) { item ->
            val index = uiState.topics.indexOf(item)
            TopicRow(
                item = item,
                isFirst = index == 0,
                isLast = index == uiState.topics.lastIndex,
                onClick = { if (item.isUnlocked) onTopicClick(item.topic.id) }
            )
        }
    }
}

/** Вход в офлайн-помощника. */
@Composable
private fun AssistantCard(onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .padding(horizontal = 20.dp)
            .padding(top = 20.dp)
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(PyBlueSoft)
            .clickable(role = Role.Button, onClick = onClick)
            .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(text = "Помощник Python", style = MaterialTheme.typography.titleMedium)
            Text(
                text = "Объяснит тему или ошибку. Работает без интернета.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = null, tint = PyBlue)
    }
}

/** Тёмная панель в духе интерпретатора Python: статистика как значения переменных + главное действие. */
@Composable
private fun HomeHeader(
    uiState: MainViewModel.UiState,
    onContinue: (Int, Int) -> Unit,
    onProfileClick: () -> Unit
) {
    // Числа один раз «набираются» при открытии экрана
    var started by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { started = true }
    val xp by animateIntAsState(if (started) uiState.totalXp else 0, tween(700), label = "xp")
    val streak by animateIntAsState(if (started) uiState.currentStreak else 0, tween(700), label = "streak")
    val lessons by animateIntAsState(if (started) uiState.lessonsDone else 0, tween(700), label = "lessons")

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(bottomStart = 28.dp, bottomEnd = 28.dp))
            .background(Ink)
            .padding(horizontal = 20.dp)
            .padding(top = 12.dp, bottom = 24.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "PyLearn",
                style = MaterialTheme.typography.headlineMedium,
                color = Color.White
            )
            ProfileChip(
                level = uiState.totalXp / XP_PER_LEVEL + 1,
                levelFraction = (uiState.totalXp % XP_PER_LEVEL) / XP_PER_LEVEL.toFloat(),
                onClick = onProfileClick
            )
        }

        Spacer(modifier = Modifier.height(20.dp))

        Row(modifier = Modifier.fillMaxWidth()) {
            ReplStat(name = "xp", value = "$xp", modifier = Modifier.weight(1f))
            ReplStat(name = "streak", value = "$streak", modifier = Modifier.weight(1f))
            ReplStat(
                name = "done",
                value = "$lessons/${uiState.lessonsTotal}",
                modifier = Modifier.weight(1f)
            )
        }

        if (uiState.lessonsTotal > 0) {
            Spacer(modifier = Modifier.height(16.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(text = ">>> course", style = CodeTextStyle.copy(color = CodePrompt))
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "${uiState.lessonsDone * 100 / uiState.lessonsTotal}%",
                    style = CodeTextStyle.copy(color = CodeText)
                )
            }
            Spacer(modifier = Modifier.height(6.dp))
            AppProgressBar(
                fraction = uiState.lessonsDone / uiState.lessonsTotal.toFloat(),
                color = Marker,
                trackColor = Color.White.copy(alpha = 0.15f)
            )
        }

        Spacer(modifier = Modifier.height(24.dp))

        val next = uiState.nextLesson
        if (next != null) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(MaterialTheme.shapes.medium)
                    .background(Marker)
                    .clickable { onContinue(next.topicId, next.id) }
                    .padding(horizontal = 18.dp, vertical = 14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Продолжить",
                        style = MaterialTheme.typography.labelMedium,
                        color = Ink.copy(alpha = 0.7f)
                    )
                    Text(
                        text = next.title,
                        style = MaterialTheme.typography.titleMedium,
                        color = Ink,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                    contentDescription = null,
                    tint = Ink
                )
            }
        } else if (uiState.isCourseComplete) {
            Text(
                text = "Курс пройден. Повторите любую тему или загляните в профиль.",
                style = MaterialTheme.typography.bodyMedium,
                color = CodeText
            )
        }
    }
}

/**
 * Кнопка профиля в шапке. Раньше это была одинокая иконка, и новичок мог не понять, что она нажимается.
 * Теперь это «пилюля» с рамкой: аватар с кольцом прогресса до следующего уровня, подпись и стрелка.
 */
@Composable
private fun ProfileChip(level: Int, levelFraction: Float, onClick: () -> Unit) {
    val shape = RoundedCornerShape(50)
    val ring by animateFloatAsState(levelFraction, tween(700), label = "level-ring")

    Row(
        modifier = Modifier
            .clip(shape)
            .background(Color.White.copy(alpha = 0.12f))
            .border(1.dp, Color.White.copy(alpha = 0.30f), shape)
            .clickable(onClickLabel = "Открыть профиль", role = Role.Button, onClick = onClick)
            .padding(start = 4.dp, end = 8.dp, top = 4.dp, bottom = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(modifier = Modifier.size(40.dp), contentAlignment = Alignment.Center) {
            CircularProgressIndicator(
                progress = { ring },
                modifier = Modifier.fillMaxSize(),
                color = Marker,
                trackColor = Color.White.copy(alpha = 0.22f),
                strokeWidth = 3.dp
            )
            Box(
                modifier = Modifier
                    .size(30.dp)
                    .background(PyBlueSoft, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Person,
                    contentDescription = null,
                    tint = Ink,
                    modifier = Modifier.size(19.dp)
                )
            }
        }

        Spacer(modifier = Modifier.width(8.dp))

        Column {
            Text(
                text = "Профиль",
                style = MaterialTheme.typography.labelLarge,
                color = Color.White
            )
            Text(
                text = "Уровень $level",
                style = MaterialTheme.typography.labelSmall,
                color = CodeText.copy(alpha = 0.8f)
            )
        }

        Icon(
            imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
            contentDescription = null,
            tint = Color.White.copy(alpha = 0.8f)
        )
    }
}

@Composable
private fun ReplStat(name: String, value: String, modifier: Modifier = Modifier) {
    Column(modifier = modifier) {
        Text(
            text = ">>> $name",
            style = CodeTextStyle.copy(color = CodePrompt)
        )
        Text(
            text = value,
            style = MaterialTheme.typography.headlineLarge,
            color = Color.White
        )
    }
}

/** Строка курса: слева «рельс» с узлом состояния, справа название и прогресс. */
@Composable
private fun TopicRow(
    item: MainViewModel.TopicItem,
    isFirst: Boolean,
    isLast: Boolean,
    onClick: () -> Unit
) {
    val railColor = if (item.isDone) PyBlue else Line

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(IntrinsicSize.Min)
            .clickable(enabled = item.isUnlocked) { onClick() }
            .padding(horizontal = 20.dp)
    ) {
        // Рельс
        Column(
            modifier = Modifier
                .width(36.dp)
                .fillMaxHeight(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .width(2.dp)
                    .height(14.dp)
                    .background(if (isFirst) Color.Transparent else Line)
            )
            TopicNode(item)
            Box(
                modifier = Modifier
                    .width(2.dp)
                    .weight(1f)
                    .background(if (isLast) Color.Transparent else railColor)
            )
        }

        Spacer(modifier = Modifier.width(14.dp))

        Column(
            modifier = Modifier
                .weight(1f)
                .padding(top = 12.dp, bottom = 22.dp)
        ) {
            Text(
                text = item.topic.title,
                style = MaterialTheme.typography.titleMedium,
                color = if (item.isUnlocked) MaterialTheme.colorScheme.onBackground else InkSoft
            )
            Text(
                text = when {
                    !item.isUnlocked -> "Откроется после теста по предыдущей теме (от 60%)"
                    else -> item.topic.description
                },
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(top = 2.dp)
            )
            if (item.isUnlocked && item.lessonsTotal > 0) {
                Text(
                    text = "${item.lessonsDone} из ${item.lessonsTotal} ${lessonsWord(item.lessonsTotal)}",
                    style = MaterialTheme.typography.labelMedium,
                    color = if (item.isCurrent) Ink else PyBlue,
                    modifier = Modifier.padding(top = 6.dp)
                )
            }
        }
    }
}

@Composable
private fun TopicNode(item: MainViewModel.TopicItem) {
    val size = 32.dp
    when {
        item.isDone -> Box(
            modifier = Modifier
                .size(size)
                .background(PyBlue, CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Icon(Icons.Default.Check, contentDescription = "Пройдено", tint = Color.White, modifier = Modifier.size(18.dp))
        }
        item.isCurrent -> Box(
            modifier = Modifier
                .size(size)
                .background(Marker, CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "${item.topic.orderIndex}",
                style = MaterialTheme.typography.labelLarge,
                color = Ink
            )
        }
        item.isUnlocked -> Box(
            modifier = Modifier
                .size(size)
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.primaryContainer),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "${item.topic.orderIndex}",
                style = MaterialTheme.typography.labelLarge,
                color = PyBlue
            )
        }
        else -> Box(
            modifier = Modifier
                .size(size)
                .background(Line, CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Icon(Icons.Default.Lock, contentDescription = "Закрыто", tint = InkSoft, modifier = Modifier.size(16.dp))
        }
    }
}

private fun lessonsWord(n: Int): String {
    val mod100 = n % 100
    val mod10 = n % 10
    return when {
        mod100 in 11..14 -> "уроков"
        mod10 == 1 -> "урока"
        else -> "уроков"
    }
}
