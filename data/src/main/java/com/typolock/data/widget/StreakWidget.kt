package com.typolock.data.widget

import android.content.Context
import android.content.Intent
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.glance.GlanceId
import androidx.glance.GlanceModifier
import androidx.glance.Image
import androidx.glance.ImageProvider
import androidx.glance.action.clickable
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.GlanceAppWidgetReceiver
import androidx.glance.appwidget.SizeMode
import androidx.glance.appwidget.action.actionStartActivity
import androidx.glance.appwidget.provideContent
import androidx.glance.background
import androidx.glance.layout.Alignment
import androidx.glance.layout.Column
import androidx.glance.layout.Row
import androidx.glance.layout.Spacer
import androidx.glance.layout.fillMaxSize
import androidx.glance.layout.height
import androidx.glance.layout.padding
import androidx.glance.layout.size
import androidx.glance.layout.width
import androidx.glance.text.FontWeight
import androidx.glance.text.Text
import androidx.glance.text.TextStyle
import androidx.glance.unit.ColorProvider
import com.typolock.data.R
import com.typolock.data.session.AppServices
import com.typolock.domain.habit.StreakCalculator
import kotlinx.coroutines.flow.first
import java.time.LocalDate

/** Best current streak across active habits (pure-ish helper, also JVM-tested via models). */
suspend fun bestCurrentStreak(app: AppServices): Int {
    val today = LocalDate.now()
    val allLogs = app.database.habitLogDao().getAll()
    var best = 0
    for (habit in app.database.habitDao().getActive()) {
        val completed = allLogs
            .filter { it.habitId == habit.id }
            .mapNotNull { runCatching { LocalDate.parse(it.localDate) }.getOrNull() }
            .toSet()
        val frozen = app.database.streakFreezeDao().getFreezeDates(habit.id)
            .mapNotNull { runCatching { LocalDate.parse(it) }.getOrNull() }
            .toSet()
        val streak = StreakCalculator.computeStreak(today, completed, frozen, habit.scheduleJson)
        if (streak > best) best = streak
    }
    return best
}

/** 2×2 Streak widget (S17.3): dark card, flame + best streak days. */
class StreakWidget : GlanceAppWidget() {

    override val sizeMode: SizeMode = SizeMode.Exact

    override suspend fun provideGlance(context: Context, id: GlanceId) {
        val app = context.applicationContext as AppServices
        val palette = paletteFor(app.settingsRepository.settings.first().widgetStyle)
        val days = bestCurrentStreak(app)
        val openAppIntent = mainActivityIntent(context)
        provideContent {
            StreakWidgetContent(
                days = days,
                palette = palette,
                openAppIntent = openAppIntent,
            )
        }
    }
}

class StreakWidgetReceiver : GlanceAppWidgetReceiver() {
    override val glanceAppWidget: GlanceAppWidget = StreakWidget()
}

@Composable
private fun StreakWidgetContent(
    days: Int,
    palette: WidgetPalette,
    openAppIntent: Intent,
) {
    Column(
        modifier = GlanceModifier
            .fillMaxSize()
            .background(palette.background)
            .padding(12.dp)
            .clickable(actionStartActivity(openAppIntent)),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Image(
            provider = ImageProvider(R.drawable.ic_flame_widget),
            contentDescription = "Streak",
            modifier = GlanceModifier.size(40.dp),
        )
        Spacer(GlanceModifier.height(4.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = days.toString(),
                style = TextStyle(
                    color = ColorProvider(palette.foreground),
                    fontSize = 26.sp,
                    fontWeight = FontWeight.Bold,
                ),
            )
            Spacer(GlanceModifier.width(6.dp))
            Text(
                text = if (days == 1) "din" else "din streak",
                style = TextStyle(color = ColorProvider(palette.muted), fontSize = 14.sp),
            )
        }
        Text(
            text = "Roz ka wada",
            style = TextStyle(color = ColorProvider(palette.muted), fontSize = 12.sp),
        )
    }
}
