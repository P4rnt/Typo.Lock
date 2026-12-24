package com.typolock.feature.notes

import android.content.Intent
import android.media.AudioAttributes
import android.media.SoundPool
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.tween
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.core.content.FileProvider
import com.typolock.data.notes.NoteExporter
import com.typolock.designsystem.icons.ArrowLeft
import com.typolock.designsystem.icons.Hash
import com.typolock.designsystem.icons.ListChecks
import com.typolock.designsystem.icons.Share2
import com.typolock.designsystem.icons.Volume2
import com.typolock.designsystem.theme.JetBrainsMono
import com.typolock.designsystem.theme.SignalOrange
import com.typolock.designsystem.theme.Spacing
import com.typolock.domain.model.Note
import com.typolock.domain.model.SoundPack
import com.typolock.domain.notes.NoteText
import com.typolock.platform.shouldPlaySound
import com.typolock.platform.Haptics
import java.io.File
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter

/**
 * S14 — Typewriter Editor (Phase 9, signature screen). Courier paper,
 * current line highlighted (other lines at 85% opacity), SoundPool
 * keypress feel (clack / softer backspace / carriage ding on Enter),
 * 8ms haptics throttled to 40ms, typewriter auto-scroll that keeps the
 * cursor line in a comfort band, format bar above the keyboard, 2s
 * debounced autosave (see [EditorViewModel]).
 *
 * Voice input and shared-element open transition are deferred to
 * Phase 12 polish.
 */
@OptIn(ExperimentalFoundationApi::class)
@Composable
fun TypewriterEditorScreen(
    viewModel: EditorViewModel,
    onBack: () -> Unit,
) {
    val state by viewModel.state.collectAsState()
    val settings by viewModel.settings.collectAsState()
    val context = LocalContext.current
    val note = state.note

    // Sound engine — SoundPool, preloaded for per-keypress latency.
    val pool = remember {
        SoundPool.Builder()
            .setMaxStreams(4)
            .setAudioAttributes(
                AudioAttributes.Builder()
                    .setUsage(AudioAttributes.USAGE_MEDIA)
                    .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                    .build(),
            )
            .build()
    }
    val clackId = remember(pool) {
        pool.load(context, com.typolock.designsystem.R.raw.sound_clack, 1)
    }
    val dingId = remember(pool) {
        pool.load(context, com.typolock.designsystem.R.raw.sound_ding, 1)
    }
    DisposableEffect(pool) { onDispose { pool.release() } }

    var titleValue by remember(note?.id) {
        mutableStateOf(TextFieldValue(note?.title ?: ""))
    }
    var bodyValue by remember(note?.id) {
        mutableStateOf(TextFieldValue(note?.body ?: ""))
    }
    val undoStack = remember(note?.id) { mutableStateListOf<TextFieldValue>() }
    var lastSnapshotAt by remember(note?.id) { mutableLongStateOf(0L) }
    var lastTickAt by remember { mutableLongStateOf(0L) }
    var showPackDialog by remember { mutableStateOf(false) }
    var showExportMenu by remember { mutableStateOf(false) }

    fun playKeypress(old: TextFieldValue, new: TextFieldValue) {
        if (!settings.soundEnabled) return
        // Phase 12: silent mode auto-mutes (same gate as AppSoundPlayer).
        val ringerMode = (context.getSystemService(android.content.Context.AUDIO_SERVICE)
            as? android.media.AudioManager)?.ringerMode ?: 2
        if (!shouldPlaySound(true, ringerMode)) return
        val (volume, rate) = when (settings.soundPack) {
            SoundPack.SOFT -> 0.55f to 0.82f
            SoundPack.MECHANICAL -> 1.0f to 1.28f
            SoundPack.CLASSIC -> 0.9f to 1.0f
        }
        val delta = new.text.length - old.text.length
        val insertedChar = new.text.getOrNull(new.selection.start - 1)
        when {
            delta == 1 && insertedChar == '\n' ->
                pool.play(dingId, volume, volume, 1, 0, 1.0f)
            delta > 0 ->
                pool.play(clackId, volume, volume, 1, 0, rate)
            delta < 0 ->
                pool.play(clackId, volume * 0.7f, volume * 0.7f, 1, 0, rate * 0.85f)
        }
    }

    fun tickHaptic() {
        if (!settings.hapticsEnabled) return
        val now = System.currentTimeMillis()
        if (now - lastTickAt >= 40) {
            lastTickAt = now
            Haptics.tick(context, 8)
        }
    }

    fun pushUndoSnapshot() {
        undoStack.add(bodyValue)
        if (undoStack.size > 50) undoStack.removeAt(0)
    }

    fun onBodyChanged(newValue: TextFieldValue) {
        if (newValue.text == bodyValue.text) {
            bodyValue = newValue // cursor move only — no sound, no save
            return
        }
        playKeypress(bodyValue, newValue)
        tickHaptic()
        val now = System.currentTimeMillis()
        if (now - lastSnapshotAt > 800) {
            lastSnapshotAt = now
            pushUndoSnapshot()
        }
        bodyValue = newValue
        viewModel.onEdited(titleValue.text, newValue.text)
    }

    fun applyBodyTransform(transform: (TextFieldValue) -> TextFieldValue) {
        pushUndoSnapshot()
        val updated = transform(bodyValue)
        bodyValue = updated
        viewModel.onEdited(titleValue.text, updated.text)
    }

    fun shareFile(file: File, mimeType: String) {
        val uri = FileProvider.getUriForFile(
            context,
            "${context.packageName}.fileprovider",
            file,
        )
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = mimeType
            putExtra(Intent.EXTRA_STREAM, uri)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        context.startActivity(Intent.createChooser(intent, "Share note"))
    }

    fun currentNote(): Note? =
        note?.copy(title = titleValue.text, body = bodyValue.text)

    fun exportPdf() {
        val current = currentNote() ?: return
        runCatching {
            shareFile(NoteExporter.writePdfFile(context, current), "application/pdf")
        }.onFailure {
            Toast.makeText(context, "PDF nahi bana", Toast.LENGTH_SHORT).show()
        }
    }

    fun exportMarkdown() {
        val current = currentNote() ?: return
        runCatching {
            shareFile(NoteExporter.writeMarkdownFile(context, current), "text/markdown")
        }.onFailure {
            Toast.makeText(context, "Markdown nahi bana", Toast.LENGTH_SHORT).show()
        }
    }

    fun shareText() {
        val current = currentNote() ?: return
        viewModel.flushSave()
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_TEXT, "${current.title}\n\n${current.body}")
        }
        runCatching {
            context.startActivity(Intent.createChooser(intent, "Share note"))
        }
    }

    // Typewriter scroll: keep the cursor line inside a comfort band.
    val scrollState = rememberScrollState()
    var textLayout by remember { mutableStateOf<TextLayoutResult?>(null) }
    LaunchedEffect(bodyValue.selection.start, textLayout) {
        val layout = textLayout ?: return@LaunchedEffect
        val cursor = bodyValue.selection.start.coerceIn(0, bodyValue.text.length)
        val lineTop = layout.getLineTop(layout.getLineForOffset(cursor))
        val viewport = scrollState.viewportSize.toFloat()
        if (viewport <= 0f) return@LaunchedEffect
        val current = scrollState.value.toFloat()
        if (lineTop < current + viewport * 0.28f ||
            lineTop > current + viewport * 0.72f
        ) {
            val target = (lineTop - viewport * 0.4f).coerceAtLeast(0f).toInt()
            scrollState.animateScrollTo(target, tween(220))
        }
    }

    BackHandler {
        viewModel.flushSave()
        onBack()
    }

    if (note == null) {
        Box(modifier = Modifier.fillMaxSize())
        return
    }

    val dateText = DateTimeFormatter.ofPattern("d MMM yyyy")
        .format(Instant.ofEpochMilli(note.createdAt).atZone(ZoneId.systemDefault()))
    val saveText = when (state.saveState) {
        SaveState.EDITING -> "Editing…"
        SaveState.SAVING -> "Saving…"
        SaveState.SAVED -> "Saved"
    }
    val styledBody = styledBodyValue(bodyValue)
    val wordCount = NoteText.countWords(titleValue.text) +
        NoteText.countWords(bodyValue.text)
    val titleStyle = MaterialTheme.typography.titleLarge.copy(
        fontWeight = FontWeight.Bold,
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .imePadding(),
    ) {
        // Top bar: back · date + save state · sound (long-press = pack) · export
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = Spacing.sm, vertical = Spacing.sm),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            IconButton(
                onClick = {
                    viewModel.flushSave()
                    onBack()
                },
            ) {
                Icon(ArrowLeft, contentDescription = "Wapas")
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = dateText,
                    style = MaterialTheme.typography.labelMedium.copy(
                        fontFamily = JetBrainsMono,
                    ),
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Text(
                    text = saveText,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .combinedClickable(
                        onClick = { viewModel.toggleSound() },
                        onLongClick = { showPackDialog = true },
                    ),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    Volume2,
                    contentDescription = "Typewriter awaaz",
                    tint = if (settings.soundEnabled) {
                        SignalOrange
                    } else {
                        MaterialTheme.colorScheme.onSurfaceVariant
                    },
                )
            }
            Box {
                IconButton(onClick = { showExportMenu = true }) {
                    Icon(Share2, contentDescription = "Export karo")
                }
                DropdownMenu(
                    expanded = showExportMenu,
                    onDismissRequest = { showExportMenu = false },
                ) {
                    DropdownMenuItem(
                        text = { Text("PDF banao") },
                        onClick = {
                            showExportMenu = false
                            exportPdf()
                        },
                    )
                    DropdownMenuItem(
                        text = { Text("Markdown (.md)") },
                        onClick = {
                            showExportMenu = false
                            exportMarkdown()
                        },
                    )
                    DropdownMenuItem(
                        text = { Text("Text share karo") },
                        onClick = {
                            showExportMenu = false
                            shareText()
                        },
                    )
                }
            }
        }

        // Title + paper divider
        Column(modifier = Modifier.padding(horizontal = Spacing.xl)) {
            BasicTextField(
                value = titleValue,
                onValueChange = { newValue ->
                    val cleaned = if (newValue.text.contains('\n')) {
                        newValue.copy(text = newValue.text.replace("\n", " "))
                    } else {
                        newValue
                    }
                    titleValue = cleaned
                    viewModel.onEdited(cleaned.text, bodyValue.text)
                },
                textStyle = titleStyle.copy(
                    color = MaterialTheme.colorScheme.onSurface,
                ),
                cursorBrush = SolidColor(SignalOrange),
                decorationBox = { innerTextField ->
                    Box {
                        if (titleValue.text.isEmpty()) {
                            Text(
                                "Title",
                                style = titleStyle,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                        innerTextField()
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = Spacing.md),
            )
            HorizontalDivider(
                color = MaterialTheme.colorScheme.outline.copy(alpha = 0.25f),
            )
        }

        // Body — the paper. Scrolls typewriter-style with the cursor line.
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(scrollState)
                .padding(horizontal = Spacing.xl),
        ) {
            BasicTextField(
                value = styledBody,
                onValueChange = { newValue -> onBodyChanged(newValue) },
                textStyle = MaterialTheme.typography.bodySmall.copy(
                    color = MaterialTheme.colorScheme.onSurface,
                ),
                cursorBrush = SolidColor(SignalOrange),
                onTextLayout = { textLayout = it },
                decorationBox = { innerTextField ->
                    Box {
                        if (bodyValue.text.isEmpty()) {
                            Text(
                                "Pehla shabd likho_",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                        innerTextField()
                    }
                },
                modifier = Modifier.fillMaxWidth(),
            )
            Spacer(Modifier.height(Spacing.xl))
        }

        // Format bar — rides above the keyboard via imePadding on the root.
        HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.25f))
        FormatBar(
            wordCount = wordCount,
            canUndo = undoStack.isNotEmpty(),
            onBold = { applyBodyTransform { wrapSelection(it, "**") } },
            onItalic = { applyBodyTransform { wrapSelection(it, "*") } },
            onHashTag = { applyBodyTransform { insertHashtagTemplate(it) } },
            onChecklist = { applyBodyTransform { insertChecklistAtLineStart(it) } },
            onUndo = {
                if (undoStack.isNotEmpty()) {
                    val previous = undoStack.removeAt(undoStack.lastIndex)
                    bodyValue = previous
                    viewModel.onEdited(titleValue.text, previous.text)
                }
            },
        )
    }

    if (showPackDialog) {
        AlertDialog(
            onDismissRequest = { showPackDialog = false },
            title = { Text("Sound pack") },
            text = {
                Column {
                    SoundPack.entries.forEach { pack ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    viewModel.setSoundPack(pack)
                                    showPackDialog = false
                                }
                                .padding(vertical = Spacing.md),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            RadioButton(
                                selected = settings.soundPack == pack,
                                onClick = {
                                    viewModel.setSoundPack(pack)
                                    showPackDialog = false
                                },
                            )
                            Spacer(Modifier.width(Spacing.md))
                            Text(soundPackLabel(pack))
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showPackDialog = false }) { Text("Band karo") }
            },
        )
    }
}

/**
 * Active-line styling: the cursor's line gets a paper-tint background,
 * every other line renders at 85% opacity (PLAN S14).
 */
@Composable
private fun styledBodyValue(value: TextFieldValue): TextFieldValue {
    val text = value.text
    val base = MaterialTheme.colorScheme.onSurface
    val faded = base.copy(alpha = 0.85f)
    val highlight = MaterialTheme.colorScheme.surfaceVariant
    val cursor = value.selection.start.coerceIn(0, text.length)
    val lineStart = (text.lastIndexOf('\n', cursor - 1) + 1).coerceIn(0, text.length)
    val nextNewline = text.indexOf('\n', cursor)
    val lineEnd = if (nextNewline == -1) text.length else nextNewline
    val styled = buildAnnotatedString {
        if (lineStart > 0) {
            withStyle(SpanStyle(color = faded)) { append(text, 0, lineStart) }
        }
        withStyle(SpanStyle(color = base, background = highlight)) {
            append(text, lineStart, lineEnd)
        }
        if (lineEnd < text.length) {
            withStyle(SpanStyle(color = faded)) { append(text, lineEnd, text.length) }
        }
    }
    return TextFieldValue(annotatedString = styled, selection = value.selection)
}

@Composable
private fun FormatBar(
    wordCount: Int,
    canUndo: Boolean,
    onBold: () -> Unit,
    onItalic: () -> Unit,
    onHashTag: () -> Unit,
    onChecklist: () -> Unit,
    onUndo: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.surface)
            .padding(horizontal = Spacing.lg, vertical = Spacing.sm),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Row(horizontalArrangement = Arrangement.spacedBy(Spacing.xs)) {
            FormatTextButton("B", bold = true, onClick = onBold)
            FormatTextButton("I", italic = true, onClick = onItalic)
            IconButton(onClick = onHashTag) {
                Icon(Hash, contentDescription = "Hashtag lagao")
            }
            IconButton(onClick = onChecklist) {
                Icon(ListChecks, contentDescription = "Checklist banao")
            }
            FormatTextButton("Undo", enabled = canUndo, onClick = onUndo)
        }
        Text(
            "$wordCount words",
            style = MaterialTheme.typography.labelSmall.copy(fontFamily = JetBrainsMono),
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@Composable
private fun FormatTextButton(
    label: String,
    enabled: Boolean = true,
    bold: Boolean = false,
    italic: Boolean = false,
    onClick: () -> Unit,
) {
    Box(
        modifier = Modifier
            .size(width = 44.dp, height = 44.dp)
            .clickable(enabled = enabled, onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.titleSmall.copy(
                fontWeight = if (bold) FontWeight.Bold else FontWeight.Normal,
                fontStyle = if (italic) FontStyle.Italic else FontStyle.Normal,
            ),
            color = if (enabled) {
                MaterialTheme.colorScheme.onSurface
            } else {
                MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.4f)
            },
        )
    }
}

private fun soundPackLabel(pack: SoundPack): String =
    pack.name.lowercase().replaceFirstChar { it.uppercase() }

/** Wraps the selection in [marker] (markdown bold/italic); empty selection gets a marker pair. */
private fun wrapSelection(value: TextFieldValue, marker: String): TextFieldValue {
    val start = value.selection.start.coerceIn(0, value.text.length)
    val end = value.selection.end.coerceIn(start, value.text.length)
    val selected = value.text.substring(start, end)
    val replacement = if (selected.isEmpty()) {
        marker + marker
    } else {
        marker + selected + marker
    }
    val newText = value.text.replaceRange(start, end, replacement)
    val newCursor = if (selected.isEmpty()) {
        start + marker.length
    } else {
        end + marker.length * 2
    }
    return value.copy(text = newText, selection = TextRange(newCursor))
}

/** Inserts a "#tag " template with "tag" pre-selected so typing replaces it. */
private fun insertHashtagTemplate(value: TextFieldValue): TextFieldValue {
    val start = value.selection.start.coerceIn(0, value.text.length)
    val end = value.selection.end.coerceIn(start, value.text.length)
    val newText = value.text.replaceRange(start, end, "#tag ")
    return value.copy(
        text = newText,
        selection = TextRange(start + 1, start + 4),
    )
}

/** Inserts a "- [ ] " checklist item at the start of the cursor's line. */
private fun insertChecklistAtLineStart(value: TextFieldValue): TextFieldValue {
    val cursor = value.selection.start.coerceIn(0, value.text.length)
    val lineStart = value.text.lastIndexOf('\n', cursor - 1) + 1
    val prefix = "- [ ] "
    val newText = value.text.replaceRange(lineStart, lineStart, prefix)
    return value.copy(
        text = newText,
        selection = TextRange(cursor + prefix.length),
    )
}
