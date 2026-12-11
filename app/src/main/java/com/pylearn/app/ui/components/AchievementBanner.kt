package com.pylearn.app.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Flag
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.TaskAlt
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material.icons.filled.WorkspacePremium
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.ViewModel
import com.pylearn.app.data.entity.Achievement
import com.pylearn.app.data.repository.UserProgressRepository
import com.pylearn.app.ui.theme.CodeText
import com.pylearn.app.ui.theme.Ink
import com.pylearn.app.ui.theme.Marker
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.SharedFlow
import javax.inject.Inject

@HiltViewModel
class AchievementViewModel @Inject constructor(
    repository: UserProgressRepository
) : ViewModel() {
    val unlocked: SharedFlow<Achievement> = repository.unlocked
}

/** Иконка достижения. Живёт в UI-слое, чтобы data-слой не знал про Compose. */
fun Achievement.icon(): ImageVector = when (this) {
    Achievement.FIRST_LESSON -> Icons.Default.MenuBook
    Achievement.LESSONS_10 -> Icons.Default.School
    Achievement.FIRST_EXERCISE -> Icons.Default.TaskAlt
    Achievement.EXERCISES_10 -> Icons.Default.Flag
    Achievement.STREAK_3 -> Icons.Default.LocalFireDepartment
    Achievement.STREAK_7 -> Icons.Default.LocalFireDepartment
    Achievement.TEST_PASSED -> Icons.Default.Verified
    Achievement.TEST_PERFECT -> Icons.Default.Star
    Achievement.XP_200 -> Icons.Default.WorkspacePremium
    Achievement.COURSE_COMPLETE -> Icons.Default.EmojiEvents
}

/** Баннер «Достижение открыто» поверх любого экрана. Показывает новые достижения по очереди. */
@Composable
fun AchievementBannerHost(
    modifier: Modifier = Modifier,
    viewModel: AchievementViewModel = hiltViewModel()
) {
    var current by remember { mutableStateOf<Achievement?>(null) }
    var visible by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        viewModel.unlocked.collect { achievement ->
            current = achievement
            visible = true
            delay(3_500)
            visible = false
            delay(400) // пауза, чтобы следующий баннер не «слипался» с предыдущим
        }
    }

    AnimatedVisibility(
        visible = visible,
        enter = slideInVertically { -it } + fadeIn(),
        exit = slideOutVertically { -it } + fadeOut(),
        modifier = modifier.statusBarsPadding()
    ) {
        current?.let { achievement ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(MaterialTheme.shapes.large)
                    .background(Ink)
                    .padding(horizontal = 16.dp, vertical = 12.dp)
                    .semantics { liveRegion = LiveRegionMode.Polite },
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .background(Marker, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(achievement.icon(), contentDescription = null, tint = Ink, modifier = Modifier.size(26.dp))
                }
                Spacer(modifier = Modifier.width(14.dp))
                Column {
                    Text(
                        text = "Достижение открыто",
                        style = MaterialTheme.typography.labelMedium,
                        color = CodeText.copy(alpha = 0.7f)
                    )
                    Text(
                        text = achievement.title,
                        style = MaterialTheme.typography.titleMedium,
                        color = Color.White
                    )
                }
            }
        }
    }
}
