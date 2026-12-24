package com.typolock.app.ui.navigation

import kotlinx.serialization.Serializable

/**
 * Type-safe navigation routes (Navigation Compose 2.9).
 * The 4 bottom tabs are the shell; Profile is a detail destination opened
 * from the top-right avatar (never a 5th tab — PLAN §2 / blueprint §08).
 * Feature phases add nested routes under their tabs (e.g. FocusLock,
 * HabitDetail) — this file grows, the shell does not change.
 */
sealed interface AppRoute {

    @Serializable
    data object Focus : AppRoute

    @Serializable
    data object Habits : AppRoute

    @Serializable
    data object Plan : AppRoute

    @Serializable
    data object Write : AppRoute

    @Serializable
    data object Profile : AppRoute

    /** Settings (S16) — pushed from Profile, hides bottom nav. */
    @Serializable
    data object Settings : AppRoute

    /** Typewriter editor for one note (Phase 9) — pushed from Write, hides bottom nav. */
    @Serializable
    data class NoteEditor(val noteId: Long) : AppRoute
}

/** Routes that get a bottom-nav entry. */
val AppRoute.isTab: Boolean
    get() = this is AppRoute.Focus ||
        this is AppRoute.Habits ||
        this is AppRoute.Plan ||
        this is AppRoute.Write
