package com.snehmatic.mindloop.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

// Mindloop Brand Palette
val Teal600 = Color(0xFF0D9488)
val Teal700 = Color(0xFF0F766E)
val Teal400 = Color(0xFF2DD4BF)
val Teal50 = Color(0xFFF0FDFA)
val Teal100 = Color(0xFFCCFBF1)

val Orange500 = Color(0xFFF97316)
val Amber500 = Color(0xFFF59E0B)
val Emerald500 = Color(0xFF10B981)
val Emerald600 = Color(0xFF059669)
val Red500 = Color(0xFFEF4444)
val Red600 = Color(0xFFDC2626)
val Blue500 = Color(0xFF3B82F6)

// OLED Dark Surfaces
val OledBg = Color(0xFF050B14)
val OledSurface = Color(0xFF0A1120)
val OledSurfaceAlt = Color(0xFF111C33)
val OledBorder = Color(0x1AFFFFFF) // ~10% white hairline

// Light Surfaces
val LightSurface = Color(0xFFFFFFFF)
val LightSurfaceAlt = Color(0xFFF1F5F9)
val LightBorder = Color(0xFFE2E8F0)

data class MindloopExtras(
    val border: Color,
    val surfaceAlt: Color,
    val success: Color,
    val warning: Color,
    val danger: Color,
    val momentum: Color,
    val isDark: Boolean,
)

val LocalMindloopExtras = staticCompositionLocalOf {
    MindloopExtras(
        border = OledBorder,
        surfaceAlt = OledSurfaceAlt,
        success = Emerald500,
        warning = Amber500,
        danger = Red500,
        momentum = Blue500,
        isDark = true,
    )
}

private val DarkColorScheme = darkColorScheme(
    primary = Teal400,
    onPrimary = Color(0xFF042F2E),
    primaryContainer = Color(0xFF134E4A),
    onPrimaryContainer = Teal100,
    secondary = Orange500,
    onSecondary = Color.White,
    tertiary = Amber500,
    background = OledBg,
    onBackground = Color(0xFFF8FAFC),
    surface = OledSurface,
    onSurface = Color(0xFFF8FAFC),
    surfaceVariant = OledSurfaceAlt,
    onSurfaceVariant = Color(0xFF94A3B8),
    outline = OledBorder,
    error = Red500,
    onError = Color.White,
)

private val LightColorScheme = lightColorScheme(
    primary = Teal600,
    onPrimary = Color.White,
    primaryContainer = Teal100,
    onPrimaryContainer = Teal700,
    secondary = Orange500,
    onSecondary = Color.White,
    tertiary = Amber500,
    background = Teal50,
    onBackground = Color(0xFF0F172A),
    surface = LightSurface,
    onSurface = Color(0xFF0F172A),
    surfaceVariant = LightSurfaceAlt,
    onSurfaceVariant = Color(0xFF64748B),
    outline = LightBorder,
    error = Red600,
    onError = Color.White,
)

private val MindloopTypography = Typography(
    displayLarge = TextStyle(
        fontWeight = FontWeight.ExtraBold,
        fontSize = 48.sp,
        lineHeight = 52.sp,
        letterSpacing = (-1.5).sp,
    ),
    headlineLarge = TextStyle(
        fontWeight = FontWeight.ExtraBold,
        fontSize = 28.sp,
        lineHeight = 34.sp,
        letterSpacing = (-0.6).sp,
    ),
    headlineMedium = TextStyle(
        fontWeight = FontWeight.Bold,
        fontSize = 22.sp,
        lineHeight = 28.sp,
        letterSpacing = (-0.4).sp,
    ),
    titleLarge = TextStyle(
        fontWeight = FontWeight.Bold,
        fontSize = 18.sp,
        lineHeight = 24.sp,
        letterSpacing = (-0.2).sp,
    ),
    titleMedium = TextStyle(
        fontWeight = FontWeight.SemiBold,
        fontSize = 16.sp,
        lineHeight = 22.sp,
    ),
    bodyLarge = TextStyle(
        fontWeight = FontWeight.Normal,
        fontSize = 15.sp,
        lineHeight = 22.sp,
    ),
    bodyMedium = TextStyle(
        fontWeight = FontWeight.Normal,
        fontSize = 14.sp,
        lineHeight = 20.sp,
    ),
    labelLarge = TextStyle(
        fontWeight = FontWeight.SemiBold,
        fontSize = 14.sp,
        lineHeight = 20.sp,
    ),
    labelSmall = TextStyle(
        fontWeight = FontWeight.Bold,
        fontSize = 11.sp,
        lineHeight = 14.sp,
        letterSpacing = 0.8.sp,
    ),
)

private val MindloopShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp),
)

enum class ThemeMode { SYSTEM, DARK, LIGHT }

@Composable
fun MindloopTheme(
    themeMode: ThemeMode = ThemeMode.DARK,
    content: @Composable () -> Unit,
) {
    val darkTheme = when (themeMode) {
        ThemeMode.SYSTEM -> isSystemInDarkTheme()
        ThemeMode.DARK -> true
        ThemeMode.LIGHT -> false
    }

    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme
    val extras = if (darkTheme) {
        MindloopExtras(
            border = OledBorder,
            surfaceAlt = OledSurfaceAlt,
            success = Emerald500,
            warning = Amber500,
            danger = Red500,
            momentum = Blue500,
            isDark = true,
        )
    } else {
        MindloopExtras(
            border = LightBorder,
            surfaceAlt = LightSurfaceAlt,
            success = Emerald600,
            warning = Color(0xFFD97706),
            danger = Red600,
            momentum = Blue500,
            isDark = false,
        )
    }

    CompositionLocalProvider(LocalMindloopExtras provides extras) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = MindloopTypography,
            shapes = MindloopShapes,
            content = content,
        )
    }
}
