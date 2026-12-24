package com.typolock.data.widget

import android.content.Context
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.glance.GlanceId
import androidx.glance.GlanceModifier
import androidx.glance.action.ActionParameters
import androidx.glance.appwidget.action.actionRunCallback
import androidx.glance.action.clickable
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.GlanceAppWidgetReceiver
import androidx.glance.appwidget.SizeMode
import androidx.glance.appwidget.action.ActionCallback
import androidx.glance.appwidget.provideContent
import androidx.glance.background
import androidx.glance.layout.Alignment
import androidx.glance.layout.Column
import androidx.glance.layout.fillMaxSize
import androidx.glance.layout.padding
import androidx.glance.text.FontStyle
import androidx.glance.text.Text
import androidx.glance.text.TextStyle
import androidx.glance.unit.ColorProvider
import com.typolock.data.session.AppServices
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.time.LocalDate

/** 4×1 Quote / Quick-Note widget (S17.4): typewriter quote, tap = new note. */
class QuoteWidget : GlanceAppWidget() {

    override val sizeMode: SizeMode = SizeMode.Exact

    override suspend fun provideGlance(context: Context, id: GlanceId) {
        val app = context.applicationContext as AppServices
        val settings = app.settingsRepository.settings.first()
        val palette = paletteFor(settings.widgetStyle)
        val quote = quoteForDay(LocalDate.now().dayOfYear, settings.language)
        provideContent {
            QuoteWidgetContent(quote = quote, palette = palette)
        }
    }
}

class QuoteWidgetReceiver : GlanceAppWidgetReceiver() {
    override val glanceAppWidget: GlanceAppWidget = QuoteWidget()
}

@Composable
private fun QuoteWidgetContent(quote: String, palette: WidgetPalette) {
    Column(
        modifier = GlanceModifier
            .fillMaxSize()
            .background(palette.background)
            .padding(horizontal = 16.dp, vertical = 10.dp)
            .clickable(actionRunCallback<NewNoteAction>()),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = "\u201C$quote\u201D",
            style = TextStyle(
                color = ColorProvider(palette.foreground),
                fontSize = 16.sp,
                fontStyle = FontStyle.Italic,
            ),
            maxLines = 2,
        )
        Text(
            text = "Tap karo — naya note likho",
            style = TextStyle(color = ColorProvider(palette.muted), fontSize = 11.sp),
        )
    }
}

/** Creates a blank note and deep-links to the editor (S17.4). */
class NewNoteAction : ActionCallback {
    override suspend fun onAction(
        context: Context,
        glanceId: GlanceId,
        parameters: ActionParameters,
    ) {
        val app = context.applicationContext as AppServices
        val noteId = withContext(Dispatchers.IO) {
            app.noteRepository.createNote()
        }
        val intent = mainActivityIntent(context).apply {
            putExtra(EXTRA_OPEN_NOTE_ID, noteId)
        }
        intent.addFlags(android.content.Intent.FLAG_ACTIVITY_NEW_TASK)
        context.startActivity(intent)
    }
}
