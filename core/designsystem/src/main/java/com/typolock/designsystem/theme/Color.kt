package com.typolock.designsystem.theme

import androidx.compose.ui.graphics.Color

/**
 * TYPO·LOCK palette (PLAN.md §1 / blueprint §06).
 * Phase 0/1 baseline — Phase 1 expands this into full light/dark tokens.
 *
 * Light "Warm Paper" (60% surface) and Dark "Carbon Ink" (AMOLED).
 * One accent only: Signal Orange. Red is reserved for Parachute / delete.
 */
val WarmPaper = Color(0xFFF4F3EE)
val CrispWhite = Color(0xFFFFFFFF)
val PaperLine = Color(0xFFE5E4DF)
val SignalOrange = Color(0xFFFF4D00)
val InkBlack = Color(0xFF141414)
val MutedSlate = Color(0xFF6E6E73)
val HabitGreen = Color(0xFF2E7D32)
val LockRed = Color(0xFFD32F2F)

val CarbonInk = Color(0xFF0E0E10)
val CarbonElevated = Color(0xFF1A1A1D)
val Graphite = Color(0xFF2C2C30)
val NeonOrange = Color(0xFFFF5E1A)
val OffWhite = Color(0xFFF5F5F7)
val AshGray = Color(0xFF8E8E93)
val DarkGreen = Color(0xFF4CAF50)
val DarkRed = Color(0xFFEF5350)

val KeycapShadow = Color(0xFFB33600)

// Semantic brand-mark tokens — shared by launcher, cinematic reveal and lock UI.
val BrandMarkKeycap = Color(0xFF1A1A1D)
val BrandMarkRim = Color(0xFF343438)
val BrandMarkPlate = Color(0xFFF5F5F7)
val BrandMarkLock = Color(0xFF141414)
val BrandMarkCursor = Color(0xFFFF4D00)

/** Heatmap scale — light: #E5E4DF → #FFC9AE → #FF9466 → #FF4D00 (PLAN §1). */
val HeatmapLevel0Light = PaperLine
val HeatmapLevel1Light = Color(0xFFFFC9AE)
val HeatmapLevel2Light = Color(0xFFFF9466)
val HeatmapLevel3Light = SignalOrange

/** Heatmap scale — dark (Carbon Ink). */
val HeatmapLevel0Dark = Graphite
val HeatmapLevel1Dark = Color(0xFF8A4A2A)
val HeatmapLevel2Dark = Color(0xFFFF8A4D)
val HeatmapLevel3Dark = NeonOrange

/** Level 0..3 → cell colour. Use [isDark] to pick the Carbon Ink ramp. */
fun heatmapColor(level: Int, isDark: Boolean): Color = when (level.coerceIn(0, 3)) {
    0 -> if (isDark) HeatmapLevel0Dark else HeatmapLevel0Light
    1 -> if (isDark) HeatmapLevel1Dark else HeatmapLevel1Light
    2 -> if (isDark) HeatmapLevel2Dark else HeatmapLevel2Light
    else -> if (isDark) HeatmapLevel3Dark else HeatmapLevel3Light
}
