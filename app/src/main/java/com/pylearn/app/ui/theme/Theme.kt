package com.pylearn.app.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.pylearn.app.R

// ---- Палитра ----
// Paper — холодная бумага вместо белого фона; Ink — глубокий сине-чёрный, цвет «терминала».
// Marker — жёлтый «маркер»: отмечает только ваше текущее место (текущая тема, главное действие).
val Paper = Color(0xFFF1F5F8)
val PaperWhite = Color(0xFFFFFFFF)
val Ink = Color(0xFF12202E)
val InkSoft = Color(0xFF5A6B7B)
val PyBlue = Color(0xFF2A5F9E)
val PyBlueSoft = Color(0xFFDCE8F5)
val Marker = Color(0xFFFFD43B)
val Pass = Color(0xFF1F7A52)
val PassSoft = Color(0xFFE2F3EA)
val Miss = Color(0xFFB83A44)
val MissSoft = Color(0xFFFBE6E8)
val Line = Color(0xFFD3DCE5)

// Цвета подсветки кода (на фоне Ink)
val CodeText = Color(0xFFDCE6F0)
val CodeKeyword = Color(0xFFFFD43B)
val CodeBuiltin = Color(0xFFB8A7FF)
val CodeString = Color(0xFF7FD6A4)
val CodeNumber = Color(0xFF8EC9FF)
val CodeComment = Color(0xFF7D90A3)
val CodePrompt = Color(0xFF7D90A3)

// ---- Шрифты ----
val Onest = FontFamily(
    Font(R.font.onest_regular, FontWeight.Normal),
    Font(R.font.onest_medium, FontWeight.Medium),
    Font(R.font.onest_bold, FontWeight.Bold)
)
val Unbounded = FontFamily(Font(R.font.unbounded_semibold, FontWeight.SemiBold))
val JetBrainsMono = FontFamily(Font(R.font.jetbrains_mono_regular, FontWeight.Normal))

private val AppTypography = Typography(
    // Заголовки экранов и крупные числа — Unbounded, только для коротких строк
    displayLarge = TextStyle(fontFamily = Unbounded, fontWeight = FontWeight.SemiBold, fontSize = 56.sp, lineHeight = 60.sp, letterSpacing = (-1).sp),
    headlineLarge = TextStyle(fontFamily = Unbounded, fontWeight = FontWeight.SemiBold, fontSize = 28.sp, lineHeight = 34.sp, letterSpacing = (-0.5).sp),
    headlineMedium = TextStyle(fontFamily = Unbounded, fontWeight = FontWeight.SemiBold, fontSize = 22.sp, lineHeight = 28.sp, letterSpacing = (-0.3).sp),
    // Всё остальное — Onest
    titleLarge = TextStyle(fontFamily = Onest, fontWeight = FontWeight.Bold, fontSize = 22.sp, lineHeight = 28.sp),
    titleMedium = TextStyle(fontFamily = Onest, fontWeight = FontWeight.Bold, fontSize = 17.sp, lineHeight = 23.sp),
    titleSmall = TextStyle(fontFamily = Onest, fontWeight = FontWeight.Medium, fontSize = 15.sp, lineHeight = 20.sp),
    bodyLarge = TextStyle(fontFamily = Onest, fontWeight = FontWeight.Normal, fontSize = 17.sp, lineHeight = 26.sp),
    bodyMedium = TextStyle(fontFamily = Onest, fontWeight = FontWeight.Normal, fontSize = 15.sp, lineHeight = 22.sp),
    bodySmall = TextStyle(fontFamily = Onest, fontWeight = FontWeight.Normal, fontSize = 13.sp, lineHeight = 18.sp),
    labelLarge = TextStyle(fontFamily = Onest, fontWeight = FontWeight.Bold, fontSize = 16.sp, lineHeight = 20.sp),
    labelMedium = TextStyle(fontFamily = Onest, fontWeight = FontWeight.Medium, fontSize = 13.sp, lineHeight = 16.sp),
    labelSmall = TextStyle(fontFamily = Onest, fontWeight = FontWeight.Medium, fontSize = 12.sp, lineHeight = 16.sp)
)

// Разные радиусы для разных ролей: чипы < строки < кнопки < блоки кода
private val AppShapes = Shapes(
    extraSmall = RoundedCornerShape(6.dp),
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(14.dp),
    large = RoundedCornerShape(20.dp)
)

private val LightColors = lightColorScheme(
    primary = PyBlue,
    onPrimary = Color.White,
    primaryContainer = PyBlueSoft,
    onPrimaryContainer = Ink,
    secondary = Marker,
    onSecondary = Ink,
    secondaryContainer = Marker,
    onSecondaryContainer = Ink,
    tertiary = Pass,
    onTertiary = Color.White,
    tertiaryContainer = PassSoft,
    onTertiaryContainer = Ink,
    error = Miss,
    onError = Color.White,
    errorContainer = MissSoft,
    onErrorContainer = Ink,
    background = Paper,
    onBackground = Ink,
    surface = PaperWhite,
    onSurface = Ink,
    surfaceVariant = PyBlueSoft,
    onSurfaceVariant = InkSoft,
    outline = Line,
    outlineVariant = Line
)

@Composable
fun PyLearnTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = LightColors,
        typography = AppTypography,
        shapes = AppShapes,
        content = content
    )
}
