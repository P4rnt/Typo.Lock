package com.typolock.feature.notes

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.typolock.designsystem.component.AppTopBar
import com.typolock.designsystem.component.BentoCard
import com.typolock.designsystem.component.ContextPill
import com.typolock.designsystem.component.EmptyState
import com.typolock.designsystem.component.TypoChip
import com.typolock.designsystem.icons.NotebookPen
import com.typolock.designsystem.icons.PenLine
import com.typolock.designsystem.icons.Pin
import com.typolock.designsystem.icons.Search
import com.typolock.designsystem.icons.Trash
import com.typolock.designsystem.icons.X
import com.typolock.designsystem.theme.JetBrainsMono
import com.typolock.designsystem.theme.SignalOrange
import com.typolock.designsystem.theme.Spacing
import com.typolock.domain.model.Note
import kotlinx.coroutines.launch
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter

/**
 * S13 — Notes List (Phase 9). Search (FTS4, 300ms debounce in the VM),
 * hashtag filter chips, paper cards (Courier preview, mono date,
 * orange pin), pen FAB. Delete goes through an Undo snackbar; swipe
 * gestures are deferred to Phase 12 polish.
 */
@Composable
fun NotesListScreen(
    viewModel: NotesViewModel,
    onOpenEditor: (Long) -> Unit,
    onProfileClick: () -> Unit,
) {
    val state by viewModel.state.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val zone = ZoneId.systemDefault()
    val dateFormatter = DateTimeFormatter.ofPattern("d MMM")

    Box(modifier = Modifier.fillMaxSize()) {
        Column(modifier = Modifier.fillMaxSize()) {
            AppTopBar(
                title = "WRITE",
                contextPill = { ContextPill(text = "${state.notes.size} notes") },
                quickActionIcon = Search,
                quickActionDescription = "Search notes",
                onQuickAction = { viewModel.setSearchOpen(!state.isSearchOpen) },
                onProfileClick = onProfileClick,
            )

            if (state.isSearchOpen) {
                OutlinedTextField(
                    value = state.searchQuery,
                    onValueChange = viewModel::onSearchQueryChange,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = Spacing.xl, vertical = Spacing.sm),
                    placeholder = { Text("Notes khojho…") },
                    leadingIcon = { Icon(Search, contentDescription = null) },
                    trailingIcon = if (state.searchQuery.isNotEmpty()) {
                        {
                            IconButton(onClick = { viewModel.onSearchQueryChange("") }) {
                                Icon(X, contentDescription = "Clear search")
                            }
                        }
                    } else {
                        null
                    },
                    singleLine = true,
                )
            }

            if (state.tags.isNotEmpty()) {
                LazyRow(
                    modifier = Modifier.padding(
                        horizontal = Spacing.xl,
                        vertical = Spacing.md,
                    ),
                    horizontalArrangement = Arrangement.spacedBy(Spacing.sm),
                ) {
                    item {
                        TypoChip(
                            label = "All",
                            selected = state.selectedTagId == null,
                            onClick = { viewModel.selectTag(null) },
                        )
                    }
                    items(state.tags) { tag ->
                        TypoChip(
                            label = "#${tag.label}",
                            selected = state.selectedTagId == tag.tagId,
                            onClick = { viewModel.selectTag(tag.tagId) },
                        )
                    }
                }
            }

            if (!state.isLoading && state.notes.isEmpty()) {
                Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
                    if (state.searchQuery.isNotBlank() || state.selectedTagId != null) {
                        EmptyState(
                            icon = Search,
                            title = "Kuch nahi mila",
                            message = "Dusri khoj try karo — ya naya note banao.",
                        )
                    } else {
                        EmptyState(
                            icon = NotebookPen,
                            title = "Khaali kaagaz",
                            message = "Pehla shabd likho_",
                        )
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier
                        .weight(1f)
                        .padding(horizontal = Spacing.xl),
                    verticalArrangement = Arrangement.spacedBy(Spacing.md),
                    contentPadding = PaddingValues(bottom = 96.dp),
                ) {
                    items(state.notes, key = { it.id }) { note ->
                        NoteCard(
                            note = note,
                            dateText = Instant.ofEpochMilli(note.updatedAt)
                                .atZone(zone)
                                .format(dateFormatter),
                            onClick = { onOpenEditor(note.id) },
                            onTogglePin = { viewModel.togglePin(note) },
                            onDelete = {
                                viewModel.deleteNote(note)
                                scope.launch {
                                    val result = snackbarHostState.showSnackbar(
                                        message = "Note uda di gayi",
                                        actionLabel = "Undo",
                                        withDismissAction = true,
                                    )
                                    if (result == SnackbarResult.ActionPerformed) {
                                        viewModel.restoreNote(note)
                                    }
                                }
                            },
                        )
                    }
                }
            }
        }

        SnackbarHost(
            hostState = snackbarHostState,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 96.dp, start = Spacing.xl, end = Spacing.xl),
        )

        Box(
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(Spacing.xl)
                .size(56.dp)
                .clip(CircleShape)
                .background(SignalOrange)
                .clickable { viewModel.createNote(onOpenEditor) },
            contentAlignment = Alignment.Center,
        ) {
            Icon(PenLine, contentDescription = "Nayi note", tint = Color.White)
        }
    }
}

/** Paper card: heading, two-line Courier preview, mono footer, pin/delete. */
@Composable
private fun NoteCard(
    note: Note,
    dateText: String,
    onClick: () -> Unit,
    onTogglePin: () -> Unit,
    onDelete: () -> Unit,
) {
    val lines = note.body.lines()
    val firstContentIdx = lines.indexOfFirst { it.isNotBlank() }
    val heading = note.title.trim().ifBlank {
        if (firstContentIdx >= 0) lines[firstContentIdx].trim() else "Khaali note"
    }
    val previewSource = if (note.title.isBlank() && firstContentIdx >= 0) {
        lines.drop(firstContentIdx + 1).joinToString("\n")
    } else {
        note.body
    }
    val preview = previewSource.replace(Regex("\\s+"), " ").trim()

    BentoCard(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
    ) {
        Row(modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = heading,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                if (preview.isNotEmpty()) {
                    Spacer(Modifier.height(Spacing.sm))
                    Text(
                        text = preview,
                        style = MaterialTheme.typography.bodySmall.copy(
                            fontSize = 14.sp,
                            lineHeight = 20.sp,
                        ),
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                Spacer(Modifier.height(Spacing.md))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = dateText,
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontFamily = JetBrainsMono,
                        ),
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Text(
                        text = " · ${note.wordCount} words",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontFamily = JetBrainsMono,
                        ),
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
            Spacer(Modifier.width(Spacing.sm))
            Column {
                IconButton(onClick = onTogglePin, modifier = Modifier.size(40.dp)) {
                    Icon(
                        Pin,
                        contentDescription = if (note.pinned) "Unpin karo" else "Pin karo",
                        tint = if (note.pinned) {
                            SignalOrange
                        } else {
                            MaterialTheme.colorScheme.onSurfaceVariant
                        },
                        modifier = Modifier.size(20.dp),
                    )
                }
                IconButton(onClick = onDelete, modifier = Modifier.size(40.dp)) {
                    Icon(
                        Trash,
                        contentDescription = "Delete karo",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(20.dp),
                    )
                }
            }
        }
    }
}
