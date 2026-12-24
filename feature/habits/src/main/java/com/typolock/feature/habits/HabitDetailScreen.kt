package com.typolock.feature.habits

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.typolock.designsystem.component.TypoCheckbox
import com.typolock.designsystem.icons.ArrowLeft
import com.typolock.designsystem.icons.Check
import com.typolock.designsystem.icons.Pencil
import com.typolock.designsystem.icons.Trash
import com.typolock.designsystem.theme.JetBrainsMono
import com.typolock.designsystem.theme.Spacing
import com.typolock.domain.model.Habit
import com.typolock.domain.model.HabitLog
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.format.DateTimeFormatter

/**
 * Habit Detail (PLAN addition — sitemap mein tha, spec nahi thi):
 * streak, today's control, 30-day history, freeze, edit / archive / delete.
 */
@Composable
fun HabitDetailScreen(
    habit: Habit,
    viewModel: HabitsViewModel,
    onBack: () -> Unit,
    onEdit: (Habit) -> Unit,
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val scope = rememberCoroutineScope()
    var history by remember(habit.id) { mutableStateOf<List<HabitLog>>(emptyList()) }
    var showDeleteConfirm by remember { mutableStateOf(false) }
    var freezeMessage by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(habit.id) {
        history = viewModel.getHistory(habit.id)
    }

    val todayLog = state.todayLogs.firstOrNull { it.habitId == habit.id }
    val todayValue = todayLog?.value ?: 0
    val todayDone = todayLog != null && todayLog.value >= habit.targetValue
    val streak = state.streaks[habit.id] ?: 0

    Column(modifier = Modifier.fillMaxSize()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = Spacing.xl, vertical = Spacing.md),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            IconButton(onClick = onBack) {
                Icon(ArrowLeft, contentDescription = "Back", tint = MaterialTheme.colorScheme.onBackground)
            }
            Spacer(modifier = Modifier.size(Spacing.sm))
            Text(
                text = habit.title,
                style = MaterialTheme.typography.headlineLarge,
                color = MaterialTheme.colorScheme.onBackground,
            )
            Spacer(modifier = Modifier.weight(1f))
            IconButton(onClick = { onEdit(habit) }) {
                Icon(Pencil, contentDescription = "Edit habit")
            }
            IconButton(onClick = { showDeleteConfirm = true }) {
                Icon(Trash, contentDescription = "Delete habit")
            }
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = Spacing.xl),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = iconForHabitKey(habit.iconKey),
                    contentDescription = null,
                    modifier = Modifier.size(32.dp),
                )
                Spacer(modifier = Modifier.size(Spacing.md))
                Column {
                    Text(
                        text = "${streak}d streak",
                        fontFamily = JetBrainsMono,
                        style = MaterialTheme.typography.headlineLarge,
                        color = MaterialTheme.colorScheme.onBackground,
                    )
                    Text(
                        text = when (habit.targetType) {
                            Habit.TARGET_YES_NO -> "Yes / No"
                            Habit.TARGET_COUNT -> "Target: ${habit.targetValue}"
                            else -> "Target: ${habit.targetValue} min"
                        },
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }

            Spacer(modifier = Modifier.height(Spacing.xl))
            Text(
                text = "Aaj",
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onBackground,
            )
            Spacer(modifier = Modifier.height(Spacing.md))
            if (habit.targetType == Habit.TARGET_YES_NO) {
                TypoCheckbox(
                    checked = todayDone,
                    onCheckedChange = { viewModel.toggleToday(habit) },
                )
            } else {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    TextButton(
                        onClick = { viewModel.setTodayValue(habit, (todayValue - 1).coerceAtLeast(0)) },
                    ) { Text("−") }
                    Text(
                        text = "$todayValue / ${habit.targetValue}",
                        fontFamily = JetBrainsMono,
                        style = MaterialTheme.typography.headlineLarge,
                        color = MaterialTheme.colorScheme.onBackground,
                    )
                    TextButton(
                        onClick = { viewModel.setTodayValue(habit, todayValue + 1) },
                    ) { Text("+") }
                }
            }

            Spacer(modifier = Modifier.height(Spacing.lg))
            TextButton(
                onClick = {
                    scope.launch {
                        freezeMessage = if (viewModel.useFreeze(habit)) {
                            "Streak freeze use hua — missed day bach gaya."
                        } else {
                            "Is hafte freeze pehle se use ho chuka hai."
                        }
                    }
                },
            ) { Text("Streak freeze use karo (1/week)") }
            if (freezeMessage != null) {
                Text(
                    text = freezeMessage ?: "",
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }

        Spacer(modifier = Modifier.height(Spacing.lg))
        Text(
            text = "History · last 30 days",
            style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.onBackground,
            modifier = Modifier.padding(horizontal = Spacing.xl),
        )
        Spacer(modifier = Modifier.height(Spacing.sm))
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = Spacing.xl),
            verticalArrangement = Arrangement.spacedBy(Spacing.xs),
        ) {
            items(history.take(30)) { log ->
                Row(
                    modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(
                        Check,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(20.dp),
                    )
                    Spacer(modifier = Modifier.size(Spacing.md))
                    Text(
                        text = LocalDate.parse(log.localDate).format(DateTimeFormatter.ofPattern("MMM d")),
                        fontFamily = JetBrainsMono,
                        color = MaterialTheme.colorScheme.onBackground,
                    )
                    Spacer(modifier = Modifier.size(Spacing.md))
                    Text(
                        text = "${log.value}${if (log.source == HabitLog.SOURCE_FOCUS) " · auto" else ""}",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }
    }

    if (showDeleteConfirm) {
        AlertDialog(
            onDismissRequest = { showDeleteConfirm = false },
            title = { Text("Habit delete karein?") },
            text = { Text("History bhi saaf ho jayegi. Ye wapas nahi aayega.") },
            confirmButton = {
                TextButton(
                    onClick = {
                        viewModel.deleteHabit(habit.id)
                        showDeleteConfirm = false
                        onBack()
                    },
                ) { Text("Delete") }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteConfirm = false }) { Text("Cancel") }
            },
        )
    }
}
