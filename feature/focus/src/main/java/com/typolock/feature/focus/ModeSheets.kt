package com.typolock.feature.focus

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import com.typolock.designsystem.component.TypoChip
import com.typolock.designsystem.component.TypoPrimaryButton
import com.typolock.designsystem.component.TypoSwitch
import com.typolock.designsystem.icons.BookOpen
import com.typolock.designsystem.icons.Briefcase
import com.typolock.designsystem.icons.Flame
import com.typolock.designsystem.icons.Moon
import com.typolock.designsystem.icons.Pencil
import com.typolock.designsystem.icons.Sparkles
import com.typolock.designsystem.icons.Timer
import com.typolock.designsystem.icons.Trash
import com.typolock.designsystem.theme.Spacing
import com.typolock.domain.model.FocusMode

/** Icon key → Lucide icon used by mode chips and the mode form. */
fun iconForModeKey(iconKey: String): ImageVector = when (iconKey) {
    "briefcase" -> Briefcase
    "moon" -> Moon
    "timer" -> Timer
    "flame" -> Flame
    "sparkles" -> Sparkles
    else -> BookOpen
}

private val MODE_ICON_OPTIONS = listOf(
    "book-open" to BookOpen,
    "briefcase" to Briefcase,
    "moon" to Moon,
    "timer" to Timer,
    "flame" to Flame,
    "sparkles" to Sparkles,
)

/** Phase 14 exam-mode presets: JEE/NEET/UPSC rhythms (Pomodoro focus
 *  blocks, long mock tests, night lock). Pure data — applied into the
 *  mode form below. */
private data class ExamPreset(
    val name: String,
    val iconKey: String,
    val durationMinutes: Int,
    val strict: Boolean,
) {
    companion object {
        val all: List<ExamPreset> = listOf(
            ExamPreset("JEE Sprint", "timer", 50, strict = true),
            ExamPreset("NEET Mock", "book-open", 180, strict = true),
            ExamPreset("UPSC Deep", "flame", 90, strict = true),
            ExamPreset("Night Lock", "moon", 480, strict = true),
        )
    }
}

/** Add / edit a mode: name, icon, default duration, strict, friction type. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ModeFormSheet(
    editing: FocusMode?,
    onDismiss: () -> Unit,
    onSave: (name: String, iconKey: String, durationMinutes: Int, strict: Boolean, frictionType: String) -> Unit,
) {
    var name by remember(editing?.id) { mutableStateOf(editing?.name ?: "") }
    var iconKey by remember(editing?.id) { mutableStateOf(editing?.iconKey ?: "book-open") }
    var duration by remember(editing?.id) { mutableStateOf(editing?.defaultDurationMin ?: 45) }
    var strict by remember(editing?.id) { mutableStateOf(editing?.strictDefault ?: false) }
    var friction by remember(editing?.id) { mutableStateOf(editing?.frictionType ?: "breathing") }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = Spacing.xl, vertical = Spacing.md),
        ) {
            Text(
                text = if (editing == null) "New mode" else "Edit mode",
                style = MaterialTheme.typography.headlineLarge,
                color = MaterialTheme.colorScheme.onBackground,
            )
            Spacer(modifier = Modifier.height(Spacing.lg))
            // Phase 14: exam-mode presets — one tap fills the form below.
            if (editing == null) {
                Text(text = "EXAM PRESETS", style = MaterialTheme.typography.labelLarge)
                Spacer(modifier = Modifier.height(Spacing.sm))
                Row(
                    horizontalArrangement = Arrangement.spacedBy(Spacing.sm),
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                ) {
                    ExamPreset.all.forEach { preset ->
                        TypoChip(
                            label = "${preset.name} · ${preset.durationMinutes}m",
                            selected = name == preset.name,
                            onClick = {
                                name = preset.name
                                iconKey = preset.iconKey
                                duration = preset.durationMinutes
                                strict = preset.strict
                                friction = "breathing"
                            },
                        )
                    }
                }
                Spacer(modifier = Modifier.height(Spacing.lg))
            }
            OutlinedTextField(
                value = name,
                onValueChange = { name = it },
                label = { Text("Mode name") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
            )
            Spacer(modifier = Modifier.height(Spacing.lg))
            Text(text = "Icon", style = MaterialTheme.typography.titleLarge)
            Row(horizontalArrangement = Arrangement.spacedBy(Spacing.sm)) {
                MODE_ICON_OPTIONS.forEach { (key, icon) ->
                    TypoChip(
                        label = key,
                        selected = key == iconKey,
                        onClick = { iconKey = key },
                    )
                }
            }
            Spacer(modifier = Modifier.height(Spacing.lg))
            Text(text = "Default duration", style = MaterialTheme.typography.titleLarge)
            Row(horizontalArrangement = Arrangement.spacedBy(Spacing.sm)) {
                listOf(25, 45, 60, 90).forEach { minutes ->
                    TypoChip(
                        label = "${minutes}m",
                        selected = minutes == duration,
                        onClick = { duration = minutes },
                    )
                }
            }
            Spacer(modifier = Modifier.height(Spacing.lg))
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Text(text = "Strict by default", style = MaterialTheme.typography.titleLarge)
                TypoSwitch(checked = strict, onCheckedChange = { strict = it })
            }
            Spacer(modifier = Modifier.height(Spacing.lg))
            Text(text = "Friction pause", style = MaterialTheme.typography.titleLarge)
            Row(horizontalArrangement = Arrangement.spacedBy(Spacing.sm)) {
                TypoChip(label = "Breathing", selected = friction == "breathing", onClick = { friction = "breathing" })
                TypoChip(label = "Math puzzle", selected = friction == "math", onClick = { friction = "math" })
            }
            Spacer(modifier = Modifier.height(Spacing.lg))
            TypoPrimaryButton(
                onClick = {
                    if (name.isNotBlank()) {
                        onSave(name, iconKey, duration, strict, friction)
                    }
                },
                enabled = name.isNotBlank(),
            ) {
                Text(if (editing == null) "Create mode" else "Save mode")
            }
            Spacer(modifier = Modifier.height(Spacing.lg))
        }
    }
}

/** List of modes with edit / delete. Built-ins can be edited, never deleted. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ModeListSheet(
    modes: List<FocusMode>,
    onDismiss: () -> Unit,
    onEdit: (FocusMode) -> Unit,
    onDelete: (FocusMode) -> Unit,
) {
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = Spacing.xl, vertical = Spacing.md),
        ) {
            Text(
                text = "Modes",
                style = MaterialTheme.typography.headlineLarge,
                color = MaterialTheme.colorScheme.onBackground,
            )
            Spacer(modifier = Modifier.height(Spacing.md))
            modes.forEach { mode ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = Spacing.sm),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(
                        imageVector = iconForModeKey(mode.iconKey),
                        contentDescription = null,
                        modifier = Modifier.padding(end = Spacing.md),
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = mode.name,
                            style = MaterialTheme.typography.titleLarge,
                            color = MaterialTheme.colorScheme.onBackground,
                        )
                        Text(
                            text = "${mode.defaultDurationMin}m default${if (mode.isBuiltIn) " · built-in" else ""}",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    IconButton(onClick = { onEdit(mode) }) {
                        Icon(Pencil, contentDescription = "Edit ${mode.name}")
                    }
                    if (!mode.isBuiltIn) {
                        IconButton(onClick = { onDelete(mode) }) {
                            Icon(Trash, contentDescription = "Delete ${mode.name}")
                        }
                    }
                }
            }
            Spacer(modifier = Modifier.height(Spacing.lg))
        }
    }
}
