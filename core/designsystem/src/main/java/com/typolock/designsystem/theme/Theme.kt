package com.typolock.designsystem.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

/**
 * Phase 0 themes: minimal light/dark Material 3 schemes on the brand palette.
 * Phase 1 replaces these with the full token system (typography, shapes,
 * dynamic-colour opt-in, reduced-motion aware variants).
 */
private val DarkColorScheme = darkColorScheme(
    primary = NeonOrange,
    onPrimary = OffWhite,
    background = CarbonInk,
    onBackground = OffWhite,
    surface = CarbonElevated,
    onSurface = OffWhite,
    surfaceVariant = Graphite,
    onSurfaceVariant = AshGray,
    error = DarkRed,
)

private val LightColorScheme = lightColorScheme(
    primary = SignalOrange,
    onPrimary = CrispWhite,
    background = WarmPaper,
    onBackground = InkBlack,
    surface = CrispWhite,
    onSurface = InkBlack,
    surfaceVariant = PaperLine,
    onSurfaceVariant = MutedSlate,
    error = LockRed,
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
