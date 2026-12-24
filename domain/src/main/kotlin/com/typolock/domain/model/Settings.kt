package com.typolock.domain.model

/** App-wide preferences persisted in Jetpack DataStore (Phase 3). */
enum class ThemeMode { SYSTEM, LIGHT, DARK }

enum class SoundPack { CLASSIC, SOFT, MECHANICAL }

enum class WidgetStyle { PAPER, CARBON, ORANGE }

enum class FrictionType { BREATHING, MATH }

enum class AppLanguage { EN, HINGLISH, HINDI }

data class Settings(
    val themeMode: ThemeMode = ThemeMode.SYSTEM,
    val soundPack: SoundPack = SoundPack.CLASSIC,
    val soundEnabled: Boolean = false,
    val hapticsEnabled: Boolean = true,
    val strictDefault: Boolean = false,
    val frictionType: FrictionType = FrictionType.BREATHING,
    val language: AppLanguage = AppLanguage.EN,
    val onboardingCompleted: Boolean = false,
    /** Onboarding goal ids, e.g. "study", "work", "less_scrolling". */
    val goals: List<String> = emptyList(),
    /** Onboarding step 2 defaults (PLAN Phase 4). */
    val defaultDurationMin: Int = 45,
    val defaultModeId: String = "study",
    val parachutesPerMonth: Int = 2,
    /** Display name on the Profile (S15); blank shows a placeholder identity. */
    val userName: String = "",
    /** Home-screen widget color style (S17, Phase 11). */
    val widgetStyle: WidgetStyle = WidgetStyle.PAPER,
)
