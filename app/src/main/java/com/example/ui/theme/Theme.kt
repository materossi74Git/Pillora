package com.example.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

@Immutable
data class PilloraExtendedColors(
    val isDark: Boolean,
    val headerBg: Color,
    val headerOnBg: Color,
    val headerChipBg: Color,
    val cardElevated: Color,
    val success: Color,
    val successContainer: Color,
    val onSuccessContainer: Color,
    val warning: Color,
    val warningContainer: Color,
    val onWarningContainer: Color,
    val danger: Color,
    val dangerContainer: Color,
    val infoAccent: Color,
    val mutedText: Color,
    val subtleBg: Color
)

private val LightExtendedColors = PilloraExtendedColors(
    isDark = false,
    headerBg = Color(0xFF0C2D48),
    headerOnBg = Color.White,
    headerChipBg = Color(0xFF144268),
    cardElevated = Color(0xFFFFFFFF),
    success = Color(0xFF047857),
    successContainer = Color(0xFFD1FAE5),
    onSuccessContainer = Color(0xFF064E3B),
    warning = Color(0xFFB45309),
    warningContainer = Color(0xFFFEF3C7),
    onWarningContainer = Color(0xFF78350F),
    danger = Color(0xFFDC2626),
    dangerContainer = Color(0xFFFEE2E2),
    infoAccent = Color(0xFF0369A1),
    mutedText = Color(0xFF475569),
    subtleBg = Color(0xFFEAF0F6)
)

private val DarkExtendedColors = PilloraExtendedColors(
    isDark = true,
    headerBg = Color(0xFF072744),
    headerOnBg = Color.White,
    headerChipBg = Color(0xFF0C3860),
    cardElevated = Color(0xFF1B2636),
    success = Color(0xFF34D399),
    successContainer = Color(0xFF064E3B),
    onSuccessContainer = Color(0xFF6EE7B7),
    warning = Color(0xFFFBBF24),
    warningContainer = Color(0xFF451A03),
    onWarningContainer = Color(0xFFFDE68A),
    danger = Color(0xFFF87171),
    dangerContainer = Color(0xFF450A0A),
    infoAccent = Color(0xFF38BDF8),
    mutedText = Color(0xFF94A3B8),
    subtleBg = Color(0xFF0F2033)
)

val LocalPilloraColors = staticCompositionLocalOf { LightExtendedColors }

object PilloraTheme {
    val colors: PilloraExtendedColors
        @Composable
        get() = LocalPilloraColors.current
}

private val DarkColorScheme = darkColorScheme(
    primary = MedicalBlueBright,
    onPrimary = Color.White,
    primaryContainer = Color(0xFF0C4A6E),
    onPrimaryContainer = Color(0xFFBAE6FD),
    secondary = AccentGreenBright,
    onSecondary = Color.White,
    secondaryContainer = Color(0xFF064E3B),
    onSecondaryContainer = Color(0xFFA7F3D0),
    tertiary = AccentPink,
    onTertiary = Color.White,
    background = DarkBg,
    onBackground = TextWhite,
    surface = DarkSurface,
    onSurface = TextWhite,
    surfaceVariant = DarkCard,
    onSurfaceVariant = TextMuted,
    outline = DarkCardBorder,
    error = Color(0xFFF87171),
    onError = Color(0xFF450A0A)
)

private val LightColorScheme = lightColorScheme(
    primary = MedicalBluePrimary,
    onPrimary = Color.White,
    primaryContainer = Color(0xFFE0F2FE),
    onPrimaryContainer = Color(0xFF0C4A6E),
    secondary = AccentGreen,
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFD1FAE5),
    onSecondaryContainer = Color(0xFF064E3B),
    tertiary = AccentPink,
    onTertiary = Color.White,
    background = LightBg,
    onBackground = LightTextPrimary,
    surface = LightSurface,
    onSurface = LightTextPrimary,
    surfaceVariant = LightSurfaceVariant,
    onSurfaceVariant = LightTextSecondary,
    outline = LightCardBorder,
    error = AccentRed,
    onError = Color.White
)

@Composable
fun MyApplicationTheme(
    darkTheme: Boolean = false,
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme
    val extendedColors = if (darkTheme) DarkExtendedColors else LightExtendedColors

    CompositionLocalProvider(LocalPilloraColors provides extendedColors) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = Typography,
            content = content
        )
    }
}
