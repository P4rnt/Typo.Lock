package com.typolock.data.widget

import android.content.Context
import android.content.Intent
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.glance.GlanceId
import androidx.glance.GlanceModifier
import androidx.glance.action.ActionParameters
import androidx.glance.action.actionParametersOf
import androidx.glance.appwidget.action.actionRunCallback
import androidx.glance.action.clickable
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.GlanceAppWidgetReceiver
import androidx.glance.appwidget.SizeMode
import androidx.glance.appwidget.action.ActionCallback
import androidx.glance.appwidget.action.actionStartActivity
import androidx.glance.appwidget.provideContent
import androidx.glance.background
import androidx.glance.layout.Alignment
import androidx.glance.layout.Box
import androidx.glance.layout.size
import androidx.glance.layout.Column
import androidx.glance.layout.Row
import androidx.glance.layout.Spacer
import androidx.glance.layout.fillMaxSize
import androidx.glance.layout.height
import androidx.glance.layout.padding
import androidx.glance.layout.width
import androidx.glance.text.Text
import androidx.glance.text.FontWeight
import androidx.glance.text.TextStyle
import androidx.glance.unit.ColorProvider
import com.typolock.data.session.AppServices
import kotlinx.coroutines.flow.first
import java.time.LocalDate

/** Action parameters shared between the Habits widget UI and its callback. */
val HabitIdKey = ActionParameters.Key<Long>("habit_id")
val HabitTargetKey = ActionParameters.Key<Int>("habit_target")

/** 2×2 Habits widget (S17.2): today's checkboxes, tick from the widget itself. */
class HabitsWidget : GlanceAppWidget() {

    override val sizeMode: SizeMode = SizeMode.Exact

    override suspend fun provideGlance(context: Context, id: GlanceId) {
        val app = context.applicationContext as AppServices
        val palette = paletteFor(app.settingsRepository.settings.first().widgetStyle)
        val today = LocalDate.now()
        val scheduled = scheduledToday(app.database.habitDao().getActive(), today)
        val completedIds = scheduled.mapNotNull { habit ->
            if (app.database.habitLogDao().getForDate(habit.id, today.toString()) != null) {
                habit.id
            } else {
                null
            }
        }.toSet()
        val rows = buildHabitRows(scheduled, completedIds)
        val openAppIntent = mainActivityIntent(context)
        provideContent {
            HabitsWidgetContent(
                rows = rows,
                palette = palette,
                openAppIntent = openAppIntent,
            )
        }
    }
}

class HabitsWidgetReceiver : GlanceAppWidgetReceiver() {
    override val glanceAppWidget: GlanceAppWidget = HabitsWidget()
}

@Composable
private fun HabitsWidgetContent(
    rows: List<HabitWidgetRow>,
    palette: WidgetPalette,
    openAppIntent: Intent,
) {
    Column(
        modifier = GlanceModifier
            .fillMaxSize()
            .background(palette.background)
            .padding(12.dp)
            .clickable(actionStartActivity(openAppIntent)),
    ) {
        Text(
            text = "AAJ KE HABITS",
            style = TextStyle(color = ColorProvider(palette.muted), fontSize = 11.sp),
        )
        Spacer(GlanceModifier.height(6.dp))
        if (rows.isEmpty()) {
            Text(
                text = "Aaj koi habit nahi",
                style = TextStyle(color = ColorProvider(palette.foreground), fontSize = 15.sp),
            )
        } else {
            rows.take(3).forEach { row ->
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = GlanceModifier
                            .size(24.dp)
                            .background(if (row.completed) palette.accent else palette.muted)
                            .clickable(
                                actionRunCallback<ToggleHabitAction>(
                                    actionParametersOf(
                                        HabitIdKey to row.habitId,
                                        HabitTargetKey to row.targetValue,
                                    ),
                                ),
                            ),
                        contentAlignment = Alignment.Center,
                    ) {
                        if (row.completed) {
                            Text(
                                text = "\u2713",
                                style = TextStyle(
                                    color = ColorProvider(palette.onAccent),
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.Bold,
                                ),
                            )
                        }
                    }
                    Spacer(GlanceModifier.width(8.dp))
                    Text(
                        text = row.title,
                        style = TextStyle(
                            color = ColorProvider(
                                if (row.completed) palette.muted else palette.foreground,
                            ),
                            fontSize = 14.sp,
                        ),
                        maxLines = 1,
                    )
                }
            }
            if (rows.size > 3) {
                Text(
                    text = "+${rows.size - 3} aur",
                    style = TextStyle(color = ColorProvider(palette.muted), fontSize = 12.sp),
                )
            }
        }
    }
}

/** Ticks/unticks today's habit in Room, then refreshes the widgets. */
class ToggleHabitAction : ActionCallback {
    override suspend fun onAction(
        context: Context,
        glanceId: GlanceId,
        parameters: ActionParameters,
    ) {
        val habitId = parameters[HabitIdKey] ?: return
        val targetValue = parameters[HabitTargetKey] ?: 1
        val app = context.applicationContext as AppServices
        app.habitRepository.toggleToday(
            habitId = habitId,
            localDate = LocalDate.now().toString(),
            targetValue = targetValue,
        )
        WidgetUpdater.updateHabitWidgets(context)
    }
}
