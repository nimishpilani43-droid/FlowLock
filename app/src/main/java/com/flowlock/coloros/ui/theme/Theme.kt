package com.flowlock.coloros.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

@Immutable
data class FlowPalette(
    val isDark: Boolean,
    val canvas: Color,
    val surfaceGlass: Color,
    val surfaceElevated: Color,
    val stroke: Color,
    val textPrimary: Color,
    val textSecondary: Color,
    val textMuted: Color,
    val accent: Color,
    val accentAlt: Color,
    val ok: Color,
    val warn: Color,
    val danger: Color,
    val navPillBg: Color,
)

val DarkFlowPalette = FlowPalette(
    isDark = true,
    canvas = Color(0xFF070A10),
    surfaceGlass = Color(0xFF101622),
    surfaceElevated = Color(0xFF161F30),
    stroke = Color(0x28FFFFFF),
    textPrimary = Color(0xFFF3F6FC),
    textSecondary = Color(0xFFB1BCD0),
    textMuted = Color(0xFF728099),
    accent = Color(0xFF2DD4BF),
    accentAlt = Color(0xFF38BDF8),
    ok = Color(0xFF34D399),
    warn = Color(0xFFFBBF24),
    danger = Color(0xFFFB7185),
    navPillBg = Color(0xEE111827),
)

val LightFlowPalette = FlowPalette(
    isDark = false,
    canvas = Color(0xFFF3F6FB),
    surfaceGlass = Color(0xFFFFFFFF),
    surfaceElevated = Color(0xFFEAF0FA),
    stroke = Color(0x1C0F172A),
    textPrimary = Color(0xFF0B1220),
    textSecondary = Color(0xFF475569),
    textMuted = Color(0xFF64748B),
    accent = Color(0xFF0D9488),
    accentAlt = Color(0xFF0284C7),
    ok = Color(0xFF059669),
    warn = Color(0xFFD97706),
    danger = Color(0xFFE11D48),
    navPillBg = Color(0xEEFFFFFF),
)

val LocalFlowPalette = staticCompositionLocalOf { DarkFlowPalette }

private val FlowTypography = Typography(
    displaySmall = TextStyle(fontSize = 30.sp, fontWeight = FontWeight.Bold, letterSpacing = (-0.8).sp),
    headlineMedium = TextStyle(fontSize = 24.sp, fontWeight = FontWeight.Bold, letterSpacing = (-0.5).sp),
    titleLarge = TextStyle(fontSize = 19.sp, fontWeight = FontWeight.SemiBold, letterSpacing = (-0.3).sp),
    titleMedium = TextStyle(fontSize = 15.5.sp, fontWeight = FontWeight.SemiBold, letterSpacing = (-0.1).sp),
    bodyMedium = TextStyle(fontSize = 13.5.sp, fontWeight = FontWeight.Normal, lineHeight = 19.sp),
    bodySmall = TextStyle(fontSize = 12.sp, fontWeight = FontWeight.Normal, lineHeight = 16.sp),
    labelMedium = TextStyle(fontSize = 11.5.sp, fontWeight = FontWeight.SemiBold, letterSpacing = 0.2.sp),
    labelSmall = TextStyle(fontSize = 10.5.sp, fontWeight = FontWeight.Medium, letterSpacing = 0.25.sp),
)

@Composable
fun FlowLockTheme(
    darkTheme: Boolean = true,
    content: @Composable () -> Unit,
) {
    val palette = if (darkTheme) DarkFlowPalette else LightFlowPalette
    val scheme = if (darkTheme) {
        darkColorScheme(
            primary = palette.accent,
            secondary = palette.accentAlt,
            background = palette.canvas,
            surface = palette.surfaceGlass,
            surfaceVariant = palette.surfaceElevated,
            onPrimary = Color(0xFF042F2E),
            onBackground = palette.textPrimary,
            onSurface = palette.textPrimary,
            onSurfaceVariant = palette.textSecondary,
            outline = palette.stroke,
        )
    } else {
        lightColorScheme(
            primary = palette.accent,
            secondary = palette.accentAlt,
            background = palette.canvas,
            surface = palette.surfaceGlass,
            surfaceVariant = palette.surfaceElevated,
            onPrimary = Color.White,
            onBackground = palette.textPrimary,
            onSurface = palette.textPrimary,
            onSurfaceVariant = palette.textSecondary,
            outline = palette.stroke,
        )
    }

    CompositionLocalProvider(LocalFlowPalette provides palette) {
        MaterialTheme(
            colorScheme = scheme,
            typography = FlowTypography,
            content = content,
        )
    }
}
