package com.typolock.feature.habits

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TimePicker
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.unit.dp
import com.typolock.designsystem.component.TypoChip
import com.typolock.designsystem.component.TypoPrimaryButton
import com.typolock.designsystem.component.TypoSwitch
import com.typolock.designsystem.icons.BookOpen
import com.typolock.designsystem.icons.Briefcase
import com.typolock.designsystem.icons.Coffee
import com.typolock.designsystem.icons.Droplet
import com.typolock.designsystem.icons.Dumbbell
import com.typolock.designsystem.icons.Moon
import com.typolock.designsystem.icons.Zap
import com.typolock.designsystem.theme.Spacing
import com.typolock.domain.model.Habit
import java.util.Calendar

/**
 * S10 — Add / edit habit. Name is the only required field; everything
 * else has a smart default (Daily, Yes/No, no reminder, no focus link).
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddHabitSheet(
    editing: Habit?,
    onDismiss: () -> Unit,
    onSave: (Habit) -> Unit,
) {
    var name by remember(editing?.id) { mutableStateOf(editing?.title ?: "") }
    var iconKey by remember(editing?.id) { mutableStateOf(editing?.iconKey ?: "droplet") }
    var repeatDays by remember(editing?.id) {
        mutableStateOf(
            com.typolock.domain.habit.StreakCalculator.parseSchedule(editing?.scheduleJson ?: "[0,1,2,3,4,5,6]"),
        )
    }
    var targetType by remember(editing?.id) { mutableStateOf(editing?.targetType ?: Habit.TARGET_YES_NO) }
    var targetValue by remember(editing?.id) { mutableStateOf(editing?.targetValue ?: 1) }
    var reminderHour by remember(editing?.id) {
        mutableStateOf(editing?.reminderAt?.let { Calendar.getInstance().apply { timeInMillis = it }.get(Calendar.HOUR_OF_DAY) } ?: 7)
    }
    var reminderMinute by remember(editing?.id) {
        mutableStateOf(editing?.reminderAt?.let { Calendar.getInstance().apply { timeInMillis = it }.get(Calendar.MINUTE) } ?: 30)
    }
    var hasReminder by remember(editing?.id) { mutableStateOf(editing?.reminderAt != null) }
    var linked by remember(editing?.id) { mutableStateOf(editing?.linkedFocusMode != null) }
    var linkedMode by remember(editing?.id) { mutableStateOf(editing?.linkedFocusMode ?: "study") }
    var showTimePicker by remember { mutableStateOf(false) }
    val timePickerState = rememberTimePickerState(
        initialHour = reminderHour,
        initialMinute = reminderMinute,
        is24Hour = false,
    )

    val focusRequester = remember { FocusRequester() }
    val focusManager = LocalFocusManager.current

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
                text = if (editing == null) "NEW HABIT" else "EDIT HABIT",
                style = MaterialTheme.typography.headlineLarge,
                color = MaterialTheme.colorScheme.onBackground,
            )
            Spacer(modifier = Modifier.height(Spacing.lg))

            OutlinedTextField(
                value = name,
                onValueChange = { name = it },
                label = { Text("Name") },
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .focusRequester(focusRequester),
            )
            androidx.compose.runtime.LaunchedEffect(Unit) { focusRequester.requestFocus() }
            Spacer(modifier = Modifier.height(Spacing.sm))
            Row(horizontalArrangement = Arrangement.spacedBy(Spacing.sm)) {
                listOf("3L Water", "Read 10 pages", "20 Pushups", "Phone off 11 PM").forEach { suggestion ->
                    TypoChip(label = suggestion, selected = name == suggestion, onClick = { name = suggestion })
                }
            }

            Spacer(modifier = Modifier.height(Spacing.lg))
            Text(text = "ICON", style = MaterialTheme.typography.labelLarge)
            Row(horizontalArrangement = Arrangement.spacedBy(Spacing.md)) {
                ICON_OPTIONS.forEach { (key, icon) ->
                    // Phase 13: 48dp touch target, 24dp glyph.
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .size(48.dp)
                            .clickable { iconKey = key },
                    ) {
                        Icon(
                            imageVector = icon,
                            contentDescription = key,
                            tint = if (key == iconKey) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(24.dp),
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(Spacing.lg))
            Text(text = "REPEAT", style = MaterialTheme.typography.labelLarge)
            Row(
                horizontalArrangement = Arrangement.spacedBy(Spacing.xs),
                modifier = Modifier.horizontalScroll(rememberScrollState()),
            ) {
                listOf("M", "T", "W", "T", "F", "S", "S").forEachIndexed { day, label ->
                    Box(
                        modifier = Modifier
                            .size(48.dp)
                            .clickable {
                                repeatDays = if (day in repeatDays) repeatDays - day else repeatDays + day
                            },
                        contentAlignment = Alignment.Center,
                    ) {
                        Surface(
                            shape = CircleShape,
                            color = if (day in repeatDays) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.onSurface.copy(alpha = 0.2f)),
                        ) {
                            Box(contentAlignment = Alignment.Center, modifier = Modifier.size(36.dp)) {
                                Text(
                                    text = label,
                                    style = MaterialTheme.typography.labelLarge,
                                    color = if (day in repeatDays) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(Spacing.lg))
            Text(text = "TARGET", style = MaterialTheme.typography.labelLarge)
            Row(horizontalArrangement = Arrangement.spacedBy(Spacing.sm)) {
                TypoChip(label = "Yes / No", selected = targetType == Habit.TARGET_YES_NO, onClick = { targetType = Habit.TARGET_YES_NO })
                TypoChip(label = "Count", selected = targetType == Habit.TARGET_COUNT, onClick = { targetType = Habit.TARGET_COUNT })
                TypoChip(label = "Duration", selected = targetType == Habit.TARGET_DURATION, onClick = { targetType = Habit.TARGET_DURATION })
            }
            if (targetType == Habit.TARGET_COUNT) {
                Spacer(modifier = Modifier.height(Spacing.sm))
                StepperRow(
                    label = "Target count",
                    value = targetValue,
                    onValueChange = { targetValue = it.coerceIn(1, 20) },
                )
            }
            if (targetType == Habit.TARGET_DURATION) {
                Spacer(modifier = Modifier.height(Spacing.sm))
                StepperRow(
                    label = "Target minutes",
                    value = targetValue,
                    step = 5,
                    onValueChange = { targetValue = it.coerceIn(5, 120) },
                )
            }

            Spacer(modifier = Modifier.height(Spacing.lg))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = if (hasReminder) "Reminder · ${"%d:%02d".format(reminderHour, reminderMinute)}" else "Reminder · off",
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onBackground,
                )
                TypoSwitch(
                    checked = hasReminder,
                    onCheckedChange = {
                        hasReminder = it
                        if (it) showTimePicker = true
                    },
                )
            }
            if (hasReminder) {
                TextButton(onClick = { showTimePicker = true }) {
                    Text("Change time")
                }
            }

            Spacer(modifier = Modifier.height(Spacing.md))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column {
                    Text(text = "Link to Focus session", style = MaterialTheme.typography.titleLarge)
                    Text(
                        text = "Session complete hone par auto-tick",
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                TypoSwitch(checked = linked, onCheckedChange = { linked = it })
            }
            if (linked) {
                Row(horizontalArrangement = Arrangement.spacedBy(Spacing.sm)) {
                    listOf("study" to "Study", "work" to "Work", "sleep" to "Sleep").forEach { (id, label) ->
                        TypoChip(label = label, selected = id == linkedMode, onClick = { linkedMode = id })
                    }
                }
            }

            Spacer(modifier = Modifier.height(Spacing.xl))
            TypoPrimaryButton(
                onClick = {
                    focusManager.clearFocus()
                    val reminderMillis = if (hasReminder) {
                        Calendar.getInstance().apply {
                            set(Calendar.HOUR_OF_DAY, reminderHour)
                            set(Calendar.MINUTE, reminderMinute)
                            set(Calendar.SECOND, 0)
                            set(Calendar.MILLISECOND, 0)
                        }.timeInMillis
                    } else null
                    onSave(
                        Habit(
                            id = editing?.id ?: 0,
                            title = name.trim(),
                            iconKey = iconKey,
                            scheduleJson = repeatDays.sorted().joinToString(",", prefix = "[", postfix = "]"),
                            targetType = targetType,
                            targetValue = if (targetType == Habit.TARGET_YES_NO) 1 else targetValue,
                            reminderAt = reminderMillis,
                            linkedFocusMode = if (linked) linkedMode else null,
                            sortOrder = editing?.sortOrder ?: 0,
                        ),
                    )
                },
                enabled = name.isNotBlank() && repeatDays.isNotEmpty(),
            ) {
                Text(if (editing == null) "Create habit" else "Save habit")
            }
            Spacer(modifier = Modifier.height(Spacing.lg))
        }
    }

    if (showTimePicker) {
        AlertDialog(
            onDismissRequest = { showTimePicker = false },
            text = { TimePicker(state = timePickerState) },
            confirmButton = {
                TextButton(
                    onClick = {
                        reminderHour = timePickerState.hour
                        reminderMinute = timePickerState.minute
                        hasReminder = true
                        showTimePicker = false
                    },
                ) { Text("OK") }
            },
            dismissButton = {
                TextButton(onClick = { showTimePicker = false }) { Text("Cancel") }
            },
        )
    }
}

private val ICON_OPTIONS: List<Pair<String, ImageVector>> = listOf(
    "droplet" to Droplet,
    "book-open" to BookOpen,
    "dumbbell" to Dumbbell,
    "coffee" to Coffee,
    "moon" to Moon,
    "zap" to Zap,
)

@Composable
private fun StepperRow(
    label: String,
    value: Int,
    step: Int = 1,
    onValueChange: (Int) -> Unit,
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(Spacing.md),
    ) {
        Text(text = label, style = MaterialTheme.typography.titleLarge)
        TextButton(onClick = { onValueChange(value - step) }) { Text("−") }
        Text(
            text = value.toString(),
            fontFamily = com.typolock.designsystem.theme.JetBrainsMono,
            style = MaterialTheme.typography.titleLarge,
        )
        TextButton(onClick = { onValueChange(value + step) }) { Text("+") }
    }
}
