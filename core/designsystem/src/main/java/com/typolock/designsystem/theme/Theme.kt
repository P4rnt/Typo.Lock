package com.typolock.designsystem.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

/**
 * Brand color schemes (PLAN §1). Every M3 role is mapped to the brand
 * palette so containers, outlines and scrims never fall back to the
 * default purple M3 values. Single accent: Signal Orange. Red is
 * reserved for Parachute / delete (error role).
 *
 * Contrast fix: dark theme `onPrimary` is Carbon Ink (dark text on the
 * neon-orange keycap reads far better than off-white on orange).
 */
private val DarkColorScheme = darkColorScheme(
    primary = NeonOrange,
    onPrimary = CarbonInk,
    primaryContainer = Color(0xFF5A2A10),
    onPrimaryContainer = Color(0xFFFFC9AE),
    secondary = AshGray,
    onSecondary = CarbonInk,
    secondaryContainer = Graphite,
    onSecondaryContainer = OffWhite,
    tertiary = HeatmapLevel2Dark,
    onTertiary = CarbonInk,
    tertiaryContainer = Color(0xFF3A2415),
    onTertiaryContainer = OffWhite,
    background = CarbonInk,
    onBackground = OffWhite,
    surface = CarbonElevated,
    onSurface = OffWhite,
    surfaceVariant = Graphite,
    onSurfaceVariant = AshGray,
    surfaceTint = NeonOrange,
    surfaceContainerLowest = Color(0xFF080809),
    surfaceContainerLow = Color(0xFF141416),
    surfaceContainer = CarbonElevated,
    surfaceContainerHigh = Graphite,
    surfaceContainerHighest = Color(0xFF3A3A3E),
    outline = Color(0xFF4A4A4F),
    outlineVariant = Color(0xFF343438),
    scrim = Color(0xFF000000),
    error = DarkRed,
    onError = CarbonInk,
    errorContainer = Color(0xFF4A1512),
    onErrorContainer = Color(0xFFFFB4A8),
    inverseSurface = OffWhite,
    inverseOnSurface = CarbonInk,
    inversePrimary = SignalOrange,
)

private val LightColorScheme = lightColorScheme(
    primary = SignalOrange,
    onPrimary = CrispWhite,
    primaryContainer = HeatmapLevel1Light,
    onPrimaryContainer = InkBlack,
    secondary = MutedSlate,
    onSecondary = CrispWhite,
    secondaryContainer = PaperLine,
    onSecondaryContainer = InkBlack,
    tertiary = HeatmapLevel2Light,
    onTertiary = InkBlack,
    tertiaryContainer = Color(0xFFFFE3D6),
    onTertiaryContainer = InkBlack,
    background = WarmPaper,
    onBackground = InkBlack,
    surface = CrispWhite,
    onSurface = InkBlack,
    surfaceVariant = PaperLine,
    onSurfaceVariant = MutedSlate,
    surfaceTint = SignalOrange,
    surfaceContainerLowest = CrispWhite,
    surfaceContainerLow = Color(0xFFFAF9F5),
    surfaceContainer = Color(0xFFF0EFE9),
    surfaceContainerHigh = PaperLine,
    surfaceContainerHighest = Color(0xFFDBDAD3),
    outline = Color(0xFFB9B8B1),
    outlineVariant = PaperLine,
    scrim = Color(0xFF000000),
    error = LockRed,
    onError = CrispWhite,
    errorContainer = Color(0xFFFFDAD6),
    onErrorContainer = InkBlack,
    inverseSurface = CarbonInk,
    inverseOnSurface = OffWhite,
    inversePrimary = NeonOrange,
)

@Composable
fun TypoLockDarkTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = DarkColorScheme,
        typography = TypoLockTypography,
        shapes = TypoLockShapes,
        content = content,
    )
}

@Composable
fun TypoLockLightTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = LightColorScheme,
        typography = TypoLockTypography,
        shapes = TypoLockShapes,
        content = content,
    )
}
