package com.typolock.data.widget

import android.content.Context
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.GlanceAppWidgetManager

/**
 * Single funnel for refreshing home-screen widgets (Phase 11).
 * Called from the data layer whenever Room state changes that a
 * widget displays: session start/end, habit writes, planner changes.
 */
object WidgetUpdater {

    suspend fun updateAll(context: Context) {
        val appContext = context.applicationContext
        updateFocusWidget(appContext)
        updateHabitWidgets(appContext)
        QuoteWidget().updateAll(appContext)
    }

    suspend fun updateFocusWidget(context: Context) {
        refresh(context.applicationContext, FocusWidget())
    }

    suspend fun updateHabitWidgets(context: Context) {
        val appContext = context.applicationContext
        refresh(appContext, HabitsWidget())
        refresh(appContext, StreakWidget())
    }

    private suspend fun refresh(context: Context, widget: GlanceAppWidget) {
        val manager = GlanceAppWidgetManager(context)
        val ids = manager.getGlanceIds(widget::class.java)
        ids.forEach { widget.update(context, it) }
    }
}

private suspend fun QuoteWidget.updateAll(context: Context) {
    val manager = GlanceAppWidgetManager(context)
    manager.getGlanceIds(QuoteWidget::class.java).forEach { update(context, it) }
}
