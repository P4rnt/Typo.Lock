package com.typolock.data.widget

import android.content.Context

/**
 * Single funnel for refreshing home-screen widgets (Phase 11).
 * Called from the data layer whenever Room state changes that a
 * widget displays: session start/end, habit writes, planner changes.
 */
object WidgetUpdater {

    suspend fun updateAll(context: Context) {
        val appContext = context.applicationContext
        FocusWidget().updateAll(appContext)
        HabitsWidget().updateAll(appContext)
        StreakWidget().updateAll(appContext)
        QuoteWidget().updateAll(appContext)
    }

    suspend fun updateFocusWidget(context: Context) {
        FocusWidget().updateAll(context.applicationContext)
    }

    suspend fun updateHabitWidgets(context: Context) {
        val appContext = context.applicationContext
        HabitsWidget().updateAll(appContext)
        StreakWidget().updateAll(appContext)
    }
}
