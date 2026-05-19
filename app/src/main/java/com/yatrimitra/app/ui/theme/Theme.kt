package com.yatrimitra.app.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

private val Light = lightColorScheme(
    primary = Color(0xFF0F6B4F),
    onPrimary = Color.White,
    secondary = Color(0xFF1177D7),
    tertiary = Color(0xFFF4B000),
    background = Color(0xFFF4F7F5),
    surface = Color(0xFFFFFFFF),
    surfaceVariant = Color(0xFFE7EEE9),
    onSurface = Color(0xFF17211D)
)
private val Dark = darkColorScheme(
    primary = Color(0xFF62D6A0),
    onPrimary = Color(0xFF062018),
    secondary = Color(0xFF7CC2FF),
    tertiary = Color(0xFFFFD166),
    background = Color(0xFF07110D),
    surface = Color(0xFF101A16),
    surfaceVariant = Color(0xFF1C2823),
    onSurface = Color(0xFFEAF2ED)
)

private val AppTypography = Typography(
    headlineLarge = Typography().headlineLarge.copy(fontFamily = FontFamily.SansSerif, fontWeight = FontWeight.Black, fontSize = 32.sp),
    headlineMedium = Typography().headlineMedium.copy(fontFamily = FontFamily.SansSerif, fontWeight = FontWeight.ExtraBold, fontSize = 26.sp),
    titleLarge = Typography().titleLarge.copy(fontFamily = FontFamily.SansSerif, fontWeight = FontWeight.Bold),
    titleMedium = Typography().titleMedium.copy(fontFamily = FontFamily.SansSerif, fontWeight = FontWeight.SemiBold),
    bodyLarge = Typography().bodyLarge.copy(fontFamily = FontFamily.SansSerif, fontSize = 16.sp),
    labelLarge = Typography().labelLarge.copy(fontFamily = FontFamily.SansSerif, fontWeight = FontWeight.Bold)
)

@Composable
fun YatriMitraTheme(darkTheme: Boolean = isSystemInDarkTheme(), content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = if (darkTheme) Dark else Light, typography = AppTypography, content = content)
}
