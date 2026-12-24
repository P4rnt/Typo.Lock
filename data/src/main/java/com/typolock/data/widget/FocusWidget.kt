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
import androidx.glance.action.ActionParameters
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
import com.typolock.data.session.AppServices
import com.typolock.platform.SessionStore
import kotlinx.coroutines.flow.first

/** 4×2 Focus widget (S17.1): running/next session + one-tap Start. */
class FocusWidget : GlanceAppWidget() {

    override val sizeMode: SizeMode = SizeMode.Exact

    override suspend fun provideGlance(context: Context, id: GlanceId) {
        val app = context.applicationContext as AppServices
        val palette = paletteFor(app.settingsRepository.settings.first().widgetStyle)
        val running = SessionStore(context).load()
        val nextEvent = if (running == null) {
            app.database.plannerEventDao().getNextUpcoming(System.currentTimeMillis())
        } else {
            null
        }
        val state = resolveFocusState(
            runningModeName = running?.modeName,
            runningEndsAtEpochMs = running?.endsAt,
            nextEventTitle = nextEvent?.title,
            nextEventStartAtEpochMs = nextEvent?.startAt,
        )
        val openAppIntent = mainActivityIntent(context)
        provideContent {
            FocusWidgetContent(
                state = state,
                palette = palette,
                openAppIntent = openAppIntent,
            )
        }
    }
}

class FocusWidgetReceiver : GlanceAppWidgetReceiver() {
    override val glanceAppWidget: GlanceAppWidget = FocusWidget()
}

@Composable
private fun FocusWidgetContent(
    state: FocusWidgetState,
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
            text = "TYPO·LOCK FOCUS",
            style = TextStyle(color = ColorProvider(palette.muted), fontSize = 11.sp),
        )
        Spacer(GlanceModifier.height(6.dp))
        when (state) {
            is FocusWidgetState.Running -> {
                Text(
                    text = state.modeName,
                    style = TextStyle(
                        color = ColorProvider(palette.foreground),
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                    ),
                    maxLines = 1,
                )
                Text(
                    text = "Khatam hoga ${formatWidgetTime(state.endsAtEpochMs)}",
                    style = TextStyle(color = ColorProvider(palette.muted), fontSize = 13.sp),
                )
            }
            is FocusWidgetState.NextEvent -> {
                Text(
                    text = state.title,
                    style = TextStyle(
                        color = ColorProvider(palette.foreground),
                        fontSize = 19.sp,
                        fontWeight = FontWeight.Bold,
                    ),
                    maxLines = 1,
                )
                Text(
                    text = "Agla session · ${formatWidgetTime(state.startAtEpochMs)}",
                    style = TextStyle(color = ColorProvider(palette.muted), fontSize = 13.sp),
                )
            }
            FocusWidgetState.Idle -> {
                Text(
                    text = "Koi session nahi",
                    style = TextStyle(
                        color = ColorProvider(palette.foreground),
                        fontSize = 19.sp,
                        fontWeight = FontWeight.Bold,
                    ),
                )
                Text(
                    text = "Play dabao, dhyaan shuru karo",
                    style = TextStyle(color = ColorProvider(palette.muted), fontSize = 13.sp),
                )
            }
        }
        if (state !is FocusWidgetState.Running) {
            Spacer(GlanceModifier.height(10.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = GlanceModifier
                        .size(40.dp)
                        .background(palette.accent)
                        .clickable(actionRunCallback<StartFocusAction>()),
                    contentAlignment = Alignment.Center,
                ) {
                    Image(
                        provider = ImageProvider(android.R.drawable.ic_media_play),
                        contentDescription = "Session shuru karo",
                        modifier = GlanceModifier.size(20.dp),
                    )
                }
                Spacer(GlanceModifier.width(10.dp))
                Text(
                    text = "Shuru karo",
                    style = TextStyle(
                        color = ColorProvider(palette.accent),
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                    ),
                )
            }
        }
    }
}

/** One-tap Start: begins a session with the default mode/duration from Settings. */
class StartFocusAction : ActionCallback {
    override suspend fun onAction(
        context: Context,
        glanceId: GlanceId,
        parameters: ActionParameters,
    ) {
        val app = context.applicationContext as AppServices
        val settings = app.settingsRepository.settings.first()
        val mode = app.focusRepository.getMode(settings.defaultModeId) ?: return
        val allowlist = app.focusRepository.observeAllowlist(mode.id).first()
        val blocklist = app.focusRepository.observeBlocklist(mode.id).first()
        app.sessionManager.startSession(
            modeId = mode.id,
            modeName = mode.name,
            durationMin = settings.defaultDurationMin,
            strict = settings.strictDefault,
            allowlist = allowlist,
            blocklist = blocklist,
        )
        WidgetUpdater.updateFocusWidget(context)
    }
}
