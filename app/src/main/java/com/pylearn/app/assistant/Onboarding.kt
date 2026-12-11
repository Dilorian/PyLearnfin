package com.pylearn.app.assistant

import android.content.Context
import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.ViewModel
import com.pylearn.app.ui.components.PrimaryButton
import com.pylearn.app.ui.theme.Ink
import com.pylearn.app.ui.theme.InkSoft
import com.pylearn.app.ui.theme.Line
import com.pylearn.app.ui.theme.Marker
import com.pylearn.app.ui.theme.PaperWhite
import com.pylearn.app.ui.theme.PyBlue
import com.pylearn.app.ui.theme.PyBlueSoft
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton

/** Запоминает, какие подсказки уже показаны. SharedPreferences — новых зависимостей не нужно. */
@Singleton
class OnboardingPrefs @Inject constructor(@ApplicationContext context: Context) {
    private val sp = context.getSharedPreferences("onboarding", Context.MODE_PRIVATE)
    fun isDone(key: String) = sp.getBoolean(key, false)
    fun markDone(key: String) = sp.edit().putBoolean(key, true).apply()
    fun reset() = sp.edit().clear().apply()
}

@HiltViewModel
class OnboardingViewModel @Inject constructor(val prefs: OnboardingPrefs) : ViewModel()

@Composable
fun rememberOnboardingPrefs(): OnboardingPrefs = hiltViewModel<OnboardingViewModel>().prefs

data class TipStep(val badge: String, val title: String, val text: String)

val DefaultTips = listOf(
    TipStep(">>>", "Добро пожаловать в PyLearn", "Здесь вы шаг за шагом выучите Python. Начните с первой темы — программировать можно уже сегодня."),
    TipStep("1", "Читайте урок", "Каждый урок — короткая теория с примером кода. Прочитайте пример и повторите его в задании."),
    TipStep("2", "Решайте задания", "Если застряли, нажмите «Нужна подсказка»: она открывается по шагам — от намёка к почти готовому ответу."),
    TipStep("?", "Помощник без интернета", "Спросите про любую тему или вставьте текст ошибки — помощник объяснит простыми словами. Он работает офлайн."),
    TipStep("✓", "Проходите тесты", "После темы проверьте себя тестом. XP и прогресс сохраняются в профиле.")
)

/** Приветственный тур при первом запуске. Больше не показывается после «Пропустить» или «Начать». */
@Composable
fun FirstRunTips(
    prefs: OnboardingPrefs,
    key: String = "welcome_tour",
    steps: List<TipStep> = DefaultTips
) {
    var visible by rememberSaveable { mutableStateOf(!prefs.isDone(key)) }
    var index by remember { mutableIntStateOf(0) }
    if (!visible) return

    fun close() {
        prefs.markDone(key)
        visible = false
    }

    Dialog(onDismissRequest = { close() }) {
        Surface(shape = RoundedCornerShape(24.dp), color = PaperWhite) {
            Column(
                Modifier.padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                val s = steps[index]
                Box(
                    Modifier
                        .clip(RoundedCornerShape(14.dp))
                        .background(Ink)
                        .padding(horizontal = 18.dp, vertical = 10.dp)
                ) {
                    Text(s.badge, fontSize = 24.sp, color = Marker, style = MaterialTheme.typography.titleLarge)
                }
                Text(s.title, style = MaterialTheme.typography.titleLarge, textAlign = TextAlign.Center)
                Text(
                    s.text,
                    style = MaterialTheme.typography.bodyMedium,
                    color = InkSoft,
                    textAlign = TextAlign.Center
                )
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                    steps.indices.forEach { i ->
                        Box(
                            Modifier
                                .size(if (i == index) 10.dp else 6.dp)
                                .background(if (i == index) PyBlue else Line, CircleShape)
                        )
                    }
                }
                Row(
                    Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    TextButton(onClick = { close() }) { Text("Пропустить", color = InkSoft) }
                    PrimaryButton(
                        text = if (index < steps.lastIndex) "Далее" else "Начать",
                        onClick = { if (index < steps.lastIndex) index++ else close() }
                    )
                }
            }
        }
    }
}

/** Разовая подсказка на экране. Исчезает навсегда после «Понятно». */
@Composable
fun OneTimeHint(prefs: OnboardingPrefs, key: String, text: String, modifier: Modifier = Modifier) {
    var visible by rememberSaveable { mutableStateOf(!prefs.isDone(key)) }
    if (!visible) return
    Row(
        modifier
            .fillMaxWidth()
            .clip(MaterialTheme.shapes.medium)
            .background(PyBlueSoft)
            .padding(start = 14.dp, top = 4.dp, bottom = 4.dp, end = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(Icons.Default.Lightbulb, contentDescription = null, tint = PyBlue, modifier = Modifier.size(20.dp))
        Text(
            text,
            Modifier
                .weight(1f)
                .padding(horizontal = 10.dp),
            style = MaterialTheme.typography.bodyMedium
        )
        TextButton(onClick = { prefs.markDone(key); visible = false }) { Text("Понятно", color = PyBlue) }
    }
}

/** Лестница подсказок: каждое нажатие открывает следующий уровень. */
@Composable
fun HintLadder(levels: List<String>, modifier: Modifier = Modifier) {
    if (levels.isEmpty()) return
    var shown by rememberSaveable { mutableIntStateOf(0) }
    Column(modifier.animateContentSize(), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        levels.take(shown).forEachIndexed { i, text ->
            Row(Modifier.height(IntrinsicSize.Min)) {
                Box(
                    Modifier
                        .width(4.dp)
                        .fillMaxHeight()
                        .background(Marker)
                )
                Column(Modifier.padding(start = 12.dp)) {
                    Text("Подсказка ${i + 1} из ${levels.size}", style = MaterialTheme.typography.labelMedium, color = InkSoft)
                    Text(text, style = MaterialTheme.typography.bodyMedium)
                }
            }
        }
        if (shown < levels.size) {
            Row(
                Modifier
                    .clip(MaterialTheme.shapes.small)
                    .clickable { shown++ }
                    .padding(vertical = 8.dp, horizontal = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(Icons.Default.Lightbulb, contentDescription = null, tint = InkSoft, modifier = Modifier.size(20.dp))
                Text(
                    if (shown == 0) "Нужна подсказка" else "Ещё подсказка",
                    style = MaterialTheme.typography.titleSmall,
                    color = InkSoft
                )
            }
        }
    }
}
