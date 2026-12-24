package com.typolock.feature.habits

import android.view.HapticFeedbackConstants
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SwipeToDismissBox
import androidx.compose.material3.SwipeToDismissBoxValue
import androidx.compose.material3.Text
import androidx.compose.material3.rememberSwipeToDismissBoxState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.withTimeoutOrNull
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.typolock.designsystem.component.AppTopBar
import com.typolock.designsystem.component.ContextPill
import com.typolock.designsystem.component.EmptyState
import com.typolock.designsystem.component.TypoCheckbox
import com.typolock.designsystem.component.TypoFab
import com.typolock.designsystem.component.TypoSwitch
import com.typolock.designsystem.icons.Briefcase
import com.typolock.designsystem.icons.Clock
import com.typolock.designsystem.icons.CircleCheck
import com.typolock.designsystem.icons.Coffee
import com.typolock.designsystem.icons.Droplet
import com.typolock.designsystem.icons.Moon
import com.typolock.designsystem.icons.Plus
import com.typolock.designsystem.icons.Zap
import com.typolock.designsystem.theme.JetBrainsMono
import com.typolock.designsystem.theme.Spacing
import com.typolock.designsystem.theme.heatmapColor
import com.typolock.domain.model.Habit
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import kotlin.math.roundToInt

/**
 * S09 — Habits. 12-week heatmap, swipe-to-check cards, long-press
 * reorder. The FAB and the header (+) both open the Add Habit sheet.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HabitsScreen(
    viewModel: HabitsViewModel,
    onProfileClick: () -> Unit,
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    var showAddSheet by remember { mutableStateOf(false) }
    var editingHabit by remember { mutableStateOf<Habit?>(null) }

    val selected = state.habits.firstOrNull { it.id == state.selectedHabitId }
    if (selected != null) {
        HabitDetailScreen(
            habit = selected,
            viewModel = viewModel,
            onBack = { viewModel.selectHabit(null) },
            onEdit = { habit ->
                editingHabit = habit
                showAddSheet = true
            },
        )
        if (showAddSheet) {
            AddHabitSheet(
                editing = editingHabit,
                onDismiss = { showAddSheet = false; editingHabit = null },
                onSave = { habit ->
                    if (habit.id != 0L) viewModel.updateHabit(habit) else viewModel.createHabit(habit)
                    showAddSheet = false
                    editingHabit = null
                },
            )
        }
        return
    }

    Column(modifier = Modifier.fillMaxSize()) {
        AppTopBar(
            title = "HABITS",
            contextPill = { ContextPill(text = "${state.completionPercent}% today") },
            quickActionIcon = Plus,
            quickActionDescription = "Add habit",
            onQuickAction = { showAddSheet = true },
            onProfileClick = onProfileClick,
        )

        HeatmapCard(heatmap = state.heatmap)

        if (state.habits.isEmpty()) {
            EmptyState(
                icon = CircleCheck,
                title = "Abhi koi habit nahi",
                message = "Ek chhoti si shuru karo — 1 glass paani?",
            )
        } else {
            ReorderableHabitList(
                habits = state.habits,
                todayLogIds = state.todayLogs.map { it.habitId }.toSet(),
                streaks = state.streaks,
                onToggle = viewModel::toggleToday,
                onOpen = { viewModel.selectHabit(it.id) },
                onReordered = viewModel::persistOrder,
                modifier = Modifier.weight(1f),
            )
        }

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(end = Spacing.lg, bottom = Spacing.lg),
            contentAlignment = Alignment.BottomEnd,
        ) {
            TypoFab(
                onClick = { showAddSheet = true },
                icon = Plus,
                contentDescription = "Add habit",
            )
        }
    }

    if (showAddSheet) {
        AddHabitSheet(
            editing = editingHabit,
            onDismiss = { showAddSheet = false; editingHabit = null },
            onSave = { habit ->
                if (habit.id != 0L) viewModel.updateHabit(habit) else viewModel.createHabit(habit)
                showAddSheet = false
                editingHabit = null
            },
        )
    }
}

@Composable
private fun HeatmapCard(heatmap: List<HeatmapDay>) {
    var selectedDate by remember { mutableStateOf<LocalDate?>(null) }
    val selectedDay = heatmap.firstOrNull { it.date == selectedDate }
    val isDark = androidx.compose.foundation.isSystemInDarkTheme()
    Column(modifier = Modifier.padding(horizontal = Spacing.xl, vertical = Spacing.sm)) {
        Text(
            text = "CONSISTENCY · 12 WEEKS",
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Spacer(modifier = Modifier.height(Spacing.sm))
        // Phase 13: TalkBack gets numbers, not just colours — total
        // completions in the visible window + today's count.
        val totalDone = heatmap.sumOf { it.count }
        val todayDay = heatmap.maxByOrNull { it.date }
        val heatmapSummary = "12 week habit heatmap. $totalDone habits completed " +
            "in the last 12 weeks." +
            (todayDay?.let { " Today: ${it.count} done." } ?: "")
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(119.dp)
                .semantics { contentDescription = heatmapSummary },
        ) {
            val cellSize = 14.dp.toPx()
            val gap = 3.dp.toPx()
            heatmap.forEachIndexed { index, day ->
                val col = index / 7
                val row = index % 7
                val x = col * (cellSize + gap)
                val y = row * (cellSize + gap)
                drawRoundRect(
                    color = heatmapColor(day.level, isDark),
                    topLeft = Offset(x, y),
                    size = androidx.compose.ui.geometry.Size(cellSize, cellSize),
                    cornerRadius = androidx.compose.ui.geometry.CornerRadius(3.dp.toPx()),
                )
                // Phase 13 colour-blind redundancy: shape, not colour alone.
                // Level 2 gets an inner ring; level 3 gets a centre dot.
                when (day.level) {
                    2 -> drawRoundRect(
                        color = androidx.compose.ui.graphics.Color.White.copy(alpha = 0.55f),
                        topLeft = Offset(x + 3.dp.toPx(), y + 3.dp.toPx()),
                        size = androidx.compose.ui.geometry.Size(
                            cellSize - 6.dp.toPx(),
                            cellSize - 6.dp.toPx(),
                        ),
                        cornerRadius = androidx.compose.ui.geometry.CornerRadius(2.dp.toPx()),
                        style = Stroke(width = 1.5.dp.toPx()),
                    )
                    3 -> drawCircle(
                        color = androidx.compose.ui.graphics.Color.White.copy(alpha = 0.9f),
                        radius = 2.5.dp.toPx(),
                        center = Offset(x + cellSize / 2, y + cellSize / 2),
                    )
                }
            }
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Text(
                text = "Less",
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Text(
                text = if (selectedDay != null) {
                    "${selectedDay.date.format(DateTimeFormatter.ofPattern("MMM d"))} · ${selectedDay.count} done"
                } else "0 · 1 · 2 · 3 done",
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Text(
                text = "More",
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ReorderableHabitList(
    habits: List<Habit>,
    todayLogIds: Set<Long>,
    streaks: Map<Long, Int>,
    onToggle: (Habit) -> Unit,
    onOpen: (Habit) -> Unit,
    onReordered: (List<Habit>) -> Unit,
    modifier: Modifier = Modifier,
) {
    var ordered by remember(habits) { mutableStateOf(habits) }
    var draggedIndex by remember { mutableStateOf<Int?>(null) }
    var dragOffsetPx by remember { mutableStateOf(0f) }
    val density = LocalDensity.current
    val itemHeightPx = with(density) { 88.dp.toPx() }
    val listState = rememberLazyListState()
    val view = LocalView.current

    LazyColumn(
        state = listState,
        modifier = modifier.fillMaxWidth(),
        contentPadding = androidx.compose.foundation.layout.PaddingValues(
            horizontal = Spacing.xl,
            vertical = Spacing.sm,
        ),
        verticalArrangement = Arrangement.spacedBy(Spacing.md),
    ) {
        itemsIndexed(ordered, key = { _, habit -> habit.id }) { index, habit ->
            val isDragging = draggedIndex == index
            val swipeState = rememberSwipeToDismissBoxState(
                confirmValueChange = { value ->
                    if (value == SwipeToDismissBoxValue.StartToEnd) {
                        onToggle(habit)
                        view.performHapticFeedback(HapticFeedbackConstants.CONFIRM)
                    }
                    false // never dismiss — the card stays in place
                },
            )
            SwipeToDismissBox(
                state = swipeState,
                backgroundContent = {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Color(0xFF2E7D32),
                                RoundedCornerShape(16.dp),
                            ),
                        contentAlignment = Alignment.CenterStart,
                    ) {
                        Icon(
                            CircleCheck,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.padding(start = Spacing.lg),
                        )
                    }
                },
                content = {
                    HabitCard(
                        habit = habit,
                        streak = streaks[habit.id] ?: 0,
                        checked = todayLogIds.contains(habit.id),
                        modifier = Modifier
                            .offset { IntOffset(0, if (isDragging) dragOffsetPx.toInt() else 0) }
                            .shadow(if (isDragging) 8.dp else 0.dp, RoundedCornerShape(16.dp))
                            .pointerInput(habit.id) {
                                // Long-press drag reorder (manual, since
                                // foundation.gesture is unavailable here).
                                awaitPointerEventScope {
                                    while (true) {
                                        val downEvent = awaitPointerEvent()
                                        val down = downEvent.changes.firstOrNull { it.pressed }
                                            ?: continue
                                        // Wait up to 400ms for release; if the
                                        // pointer stays down, it's a long-press.
                                        var released = false
                                        withTimeoutOrNull(400) {
                                            while (true) {
                                                val e = awaitPointerEvent()
                                                if (e.changes.none { it.pressed }) {
                                                    released = true
                                                    break
                                                }
                                            }
                                        }
                                        if (released) continue
                                        draggedIndex = index
                                        var lastY = down.position.y
                                        while (true) {
                                            val e = awaitPointerEvent()
                                            val change = e.changes.firstOrNull { it.pressed }
                                            if (change == null) break
                                            dragOffsetPx += change.position.y - lastY
                                            lastY = change.position.y
                                            val current = draggedIndex ?: break
                                            val shift = (dragOffsetPx / itemHeightPx).roundToInt()
                                            if (shift != 0) {
                                                val target = (current + shift).coerceIn(0, ordered.lastIndex)
                                                if (target != current) {
                                                    ordered = ordered.toMutableList().apply {
                                                        add(target, removeAt(current))
                                                    }
                                                    draggedIndex = target
                                                    dragOffsetPx -= shift * itemHeightPx
                                                }
                                            }
                                        }
                                        draggedIndex = null
                                        dragOffsetPx = 0f
                                        onReordered(ordered)
                                    }
                                }
                            },
                        onToggle = {
                            onToggle(habit)
                            view.performHapticFeedback(HapticFeedbackConstants.CONFIRM)
                        },
                        onOpen = { onOpen(habit) },
                    )
                },
            )
        }
    }
}

@Composable
private fun HabitCard(
    habit: Habit,
    streak: Int,
    checked: Boolean,
    modifier: Modifier = Modifier,
    onToggle: () -> Unit,
    onOpen: () -> Unit,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(88.dp)
            .clickable(onClick = onOpen)
            .background(
                if (checked) MaterialTheme.colorScheme.primary.copy(alpha = 0.08f)
                else MaterialTheme.colorScheme.surface,
                RoundedCornerShape(16.dp),
            )
            .padding(horizontal = Spacing.lg, vertical = Spacing.md),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(
            imageVector = iconForHabitKey(habit.iconKey),
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onBackground,
            modifier = Modifier.size(28.dp),
        )
        Spacer(modifier = Modifier.size(Spacing.md))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = habit.title,
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onBackground,
            )
            Row(horizontalArrangement = Arrangement.spacedBy(Spacing.sm)) {
                Text(
                    text = "${streak}d streak",
                    fontFamily = JetBrainsMono,
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                if (habit.linkedFocusMode != null) {
                    Text(
                        text = "Auto · Focus",
                        fontFamily = JetBrainsMono,
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.primary,
                    )
                }
            }
        }
        TypoCheckbox(checked = checked, onCheckedChange = { onToggle() })
    }
}

fun iconForHabitKey(iconKey: String) = when (iconKey) {
    "droplet" -> Droplet
    "book-open" -> com.typolock.designsystem.icons.BookOpen
    "dumbbell" -> com.typolock.designsystem.icons.Dumbbell
    "coffee" -> Coffee
    "moon" -> Moon
    "zap" -> Zap
    "flame" -> com.typolock.designsystem.icons.Flame
    "briefcase" -> Briefcase
    else -> Clock
}
