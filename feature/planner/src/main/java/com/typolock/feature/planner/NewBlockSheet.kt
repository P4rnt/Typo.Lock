package com.typolock.feature.planner

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.typolock.designsystem.component.TypoChip
import com.typolock.designsystem.component.TypoPrimaryButton
import com.typolock.designsystem.component.TypoSwitch
import com.typolock.designsystem.icons.Bell
import com.typolock.designsystem.icons.Lock
import com.typolock.designsystem.icons.Trash
import com.typolock.designsystem.icons.X
import com.typolock.designsystem.theme.SignalOrange
import com.typolock.designsystem.theme.Spacing
import com.typolock.domain.planner.PlannerColour
import com.typolock.domain.planner.PlannerEvent
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.ZoneId
import java.time.format.DateTimeFormatter

/**
 * S12 — New Block sheet. Title + start/end time pickers, 5 category
 * colours (orange = study default) and the Auto-Block card (orange
 * tint): toggle + mode/strict/suitcase chips. Saving an Auto-Block
 * event is the consent record (PLAN S12).
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NewBlockSheet(
    initial: PlannerEvent?,
    selectedDate: LocalDate,
    titleSuggestions: List<String>,
    overlapWarning: String?,
    onSave: (PlannerEvent) -> Unit,
    onDelete: (Long) -> Unit,
    onDismiss: () -> Unit,
) {
    val sheetState = rememberModalBottomSheetState()
    val now = LocalDateTime.now()
    var title by remember(initial) { mutableStateOf(initial?.title ?: "") }
    var colour by remember(initial) {
        mutableStateOf(PlannerColour.fromKey(initial?.colourKey))
    }
    var autoBlock by remember(initial) { mutableStateOf(initial?.autoBlock ?: false) }
    var modeId by remember(initial) { mutableStateOf(initial?.modeId ?: "") }
    var startHour by remember(initial) {
        mutableStateOf(
            initial?.startAt?.let {
                java.time.Instant.ofEpochMilli(it).atZone(ZoneId.systemDefault()).hour
            } ?: now.hour,
        )
    }
    var startMinute by remember(initial) {
        mutableStateOf(
            initial?.startAt?.let {
                java.time.Instant.ofEpochMilli(it).atZone(ZoneId.systemDefault()).minute
            } ?: 0,
        )
    }
    var endHour by remember(initial) {
        mutableStateOf(
            initial?.endAt?.let {
                java.time.Instant.ofEpochMilli(it).atZone(ZoneId.systemDefault()).hour
            } ?: (now.hour + 1).coerceAtMost(23),
        )
    }
    var endMinute by remember(initial) {
        mutableStateOf(
            initial?.endAt?.let {
                java.time.Instant.ofEpochMilli(it).atZone(ZoneId.systemDefault()).minute
            } ?: 0,
        )
    }
    var pickingStart by remember { mutableStateOf(false) }
    var pickingEnd by remember { mutableStateOf(false) }

    val timeFormatter = DateTimeFormatter.ofPattern("HH:mm")
    val zone = ZoneId.systemDefault()
    val startAt = selectedDate.atTime(startHour, startMinute).atZone(zone).toInstant().toEpochMilli()
    val endAt = selectedDate.atTime(endHour, endMinute).atZone(zone).toInstant().toEpochMilli()
    val isValid = title.isNotBlank() && endAt > startAt

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = Spacing.xl, vertical = Spacing.lg),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = if (initial != null) "Block edit karo" else "Naya block",
                    style = MaterialTheme.typography.headlineSmall,
                )
                Spacer(Modifier.weight(1f))
                if (initial != null) {
                    IconButton(onClick = { onDelete(initial.id) }) {
                        Icon(Trash, contentDescription = "Block delete karo")
                    }
                }
                IconButton(onClick = onDismiss) {
                    Icon(X, contentDescription = "Band karo")
                }
            }

            Spacer(Modifier.height(Spacing.md))
            OutlinedTextField(
                value = title,
                onValueChange = { title = it },
                label = { Text("Title") },
                placeholder = { Text("DSA, Mock Test…") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
            )

            if (titleSuggestions.isNotEmpty()) {
                Spacer(Modifier.height(Spacing.sm))
                Row(horizontalArrangement = Arrangement.spacedBy(Spacing.sm)) {
                    titleSuggestions.forEach { suggestion ->
                        TypoChip(label = suggestion, selected = false, onClick = { title = suggestion })
                    }
                }
            }

            Spacer(Modifier.height(Spacing.md))
            Row(horizontalArrangement = Arrangement.spacedBy(Spacing.lg)) {
                TimeField(
                    label = "Start",
                    value = LocalDateTime.of(0, 1, 1, startHour, startMinute).format(timeFormatter),
                    onClick = { pickingStart = true },
                )
                TimeField(
                    label = "End",
                    value = LocalDateTime.of(0, 1, 1, endHour, endMinute).format(timeFormatter),
                    onClick = { pickingEnd = true },
                )
            }

            Spacer(Modifier.height(Spacing.md))
            Text(text = "Colour", style = MaterialTheme.typography.titleMedium)
            Spacer(Modifier.height(Spacing.sm))
            Row(horizontalArrangement = Arrangement.spacedBy(Spacing.md)) {
                PlannerColour.entries.forEach { c ->
                    ColourSwatch(
                        selected = c == colour,
                        color = c.toColor(),
                        onClick = { colour = c },
                    )
                }
            }

            Spacer(Modifier.height(Spacing.lg))
            // Auto-Block card — orange tint (PLAN S12).
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(SignalOrange.copy(alpha = 0.12f))
                    .padding(Spacing.lg),
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Lock, contentDescription = null)
                    Spacer(Modifier.padding(horizontal = Spacing.sm))
                    Text(
                        text = "Auto-Block",
                        style = MaterialTheme.typography.titleMedium,
                    )
                    Spacer(Modifier.weight(1f))
                    TypoSwitch(checked = autoBlock, onCheckedChange = { autoBlock = it })
                }
                Text(
                    text = "Time par lock khud shuru hoga. Yeh toggle hi consent hai.",
                    style = MaterialTheme.typography.bodySmall,
                    modifier = Modifier.padding(top = Spacing.sm),
                )
                if (autoBlock) {
                    Spacer(Modifier.height(Spacing.sm))
                    Row(horizontalArrangement = Arrangement.spacedBy(Spacing.sm)) {
                        TypoChip(label = "Strict", selected = false, onClick = { /* mode sheet in Focus */ })
                        TypoChip(label = "Suitcase", selected = false, onClick = { /* mode sheet in Focus */ })
                        TypoChip(
                            label = if (modeId.isBlank()) "Mode: pehla" else "Mode: $modeId",
                            selected = false,
                            onClick = { /* mode sheet in Focus */ },
                        )
                    }
                }
            }

            Spacer(Modifier.height(Spacing.lg))
            if (overlapWarning != null) {
                Text(
                    text = overlapWarning,
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodySmall,
                    modifier = Modifier.padding(bottom = Spacing.sm),
                )
            }
            TypoPrimaryButton(
                onClick = {
                    onSave(
                        PlannerEvent(
                            id = initial?.id ?: 0L,
                            title = title.trim(),
                            startAt = startAt,
                            endAt = endAt,
                            colourKey = colour.key,
                            autoBlock = autoBlock,
                            modeId = modeId.ifBlank { null },
                        ),
                    )
                },
                enabled = isValid,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text(text = if (initial != null) "Save karo" else "Block banao")
            }
            Spacer(Modifier.height(Spacing.lg))
        }
    }

    if (pickingStart) {
        TimeStepperDialog(
            title = "Shuru",
            hour = startHour,
            minute = startMinute,
            onDismiss = { pickingStart = false },
            onConfirm = { h, m ->
                startHour = h
                startMinute = m
                pickingStart = false
            },
        )
    }
    if (pickingEnd) {
        TimeStepperDialog(
            title = "Khatam",
            hour = endHour,
            minute = endMinute,
            onDismiss = { pickingEnd = false },
            onConfirm = { h, m ->
                endHour = h
                endMinute = m
                pickingEnd = false
            },
        )
    }
}

@Composable
private fun TimeStepperDialog(
    title: String,
    hour: Int,
    minute: Int,
    onDismiss: () -> Unit,
    onConfirm: (Int, Int) -> Unit,
) {
    var h by remember { mutableStateOf(hour) }
    var m by remember { mutableStateOf(minute) }
    androidx.compose.ui.window.Dialog(onDismissRequest = onDismiss) {
        Surface(shape = RoundedCornerShape(24.dp)) {
            Column(
                modifier = Modifier.padding(Spacing.xl),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Text(title, style = MaterialTheme.typography.titleMedium)
                Spacer(Modifier.height(Spacing.lg))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(Spacing.md),
                ) {
                    StepperValue(
                        value = h.toString().padStart(2, '0'),
                        onMinus = { h = (h + 23) % 24 },
                        onPlus = { h = (h + 1) % 24 },
                    )
                    Text(":", style = MaterialTheme.typography.headlineMedium)
                    StepperValue(
                        value = m.toString().padStart(2, '0'),
                        onMinus = { m = ((m + 45) % 60) },
                        onPlus = { m = ((m + 15) % 60) },
                    )
                }
                Spacer(Modifier.height(Spacing.lg))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End,
                ) {
                    TextButton(onClick = onDismiss) { Text("Cancel") }
                    TextButton(onClick = { onConfirm(h, m) }) { Text("Theek hai") }
                }
            }
        }
    }
}

@Composable
private fun StepperValue(value: String, onMinus: () -> Unit, onPlus: () -> Unit) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        TextButton(onClick = onPlus) { Text("+", style = MaterialTheme.typography.titleLarge) }
        Text(value, style = MaterialTheme.typography.headlineLarge)
        TextButton(onClick = onMinus) { Text("−", style = MaterialTheme.typography.titleLarge) }
    }
}

@Composable
private fun TimeField(label: String, value: String, onClick: () -> Unit) {
    Column {
        Text(label, style = MaterialTheme.typography.labelLarge)
        Spacer(Modifier.height(Spacing.xs))
        Text(
            text = value,
            style = MaterialTheme.typography.headlineSmall,
            modifier = Modifier
                .clip(RoundedCornerShape(12.dp))
                .border(1.dp, MaterialTheme.colorScheme.outline)
                .clickable(onClick = onClick)
                .padding(horizontal = Spacing.md, vertical = Spacing.sm),
        )
    }
}

@Composable
private fun ColourSwatch(selected: Boolean, color: Color, onClick: () -> Unit) {
    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .size(48.dp)
            .clickable(onClick = onClick),
    ) {
        Box(
            modifier = Modifier
                .size(36.dp)
                .clip(RoundedCornerShape(18.dp))
                .background(color)
                .then(
                    if (selected) Modifier.border(2.dp, MaterialTheme.colorScheme.onBackground)
                    else Modifier,
                ),
        )
    }
}

private fun PlannerColour.toColor(): Color = when (this) {
    PlannerColour.ORANGE -> SignalOrange
    PlannerColour.BLUE -> Color(0xFF2563EB)
    PlannerColour.GREEN -> Color(0xFF16A34A)
    PlannerColour.PURPLE -> Color(0xFF7C3AED)
    PlannerColour.GRAY -> Color(0xFF9CA3AF)
}
