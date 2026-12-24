package com.typolock.feature.planner

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.typolock.designsystem.component.AppTopBar
import com.typolock.designsystem.component.BentoCard
import com.typolock.designsystem.component.ContextPill
import com.typolock.designsystem.component.EmptyState
import com.typolock.designsystem.component.TypoChip
import com.typolock.designsystem.icons.CalendarDays
import com.typolock.designsystem.icons.Clock
import com.typolock.designsystem.icons.Lock
import com.typolock.designsystem.icons.Plus
import com.typolock.designsystem.theme.SignalOrange
import com.typolock.designsystem.theme.Spacing
import com.typolock.domain.planner.PlannerEvent
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.DateTimeFormatter

/**
 * S11 — Plan Day Timeline (Phase 8). Month title + week strip,
 * time blocks as rounded bento (Auto-Block gets an orange
 * left-border + lock tag), now line, + Block FAB. Week and Month
 * views are Plan additions (PDF specced Day only).
 */
@Composable
fun PlannerScreen(
    viewModel: PlannerViewModel,
    onProfileClick: () -> Unit,
) {
    val state by viewModel.state.collectAsState()
    val zone = ZoneId.systemDefault()

    Column(modifier = Modifier.fillMaxSize()) {
        AppTopBar(
            title = "PLAN",
            contextPill = { ContextPill(text = state.selectedDate.format(PlannerViewModel.MonthFormatter)) },
            quickActionIcon = Clock,
            quickActionDescription = "Today",
            onQuickAction = { viewModel.selectDate(LocalDate.now()) },
            onProfileClick = onProfileClick,
        )

        ViewModeRow(
            current = state.viewMode,
            onSelect = viewModel::setViewMode,
            modifier = Modifier.padding(horizontal = Spacing.xl),
        )

        when (state.viewMode) {
            PlannerViewMode.DAY -> DayTimeline(
                state = state,
                zone = zone,
                onSelectDate = viewModel::selectDate,
                onOpenCreate = viewModel::openCreate,
                onOpenEdit = viewModel::openEdit,
                modifier = Modifier.weight(1f),
            )
            PlannerViewMode.WEEK -> WeekTimeline(
                state = state,
                zone = zone,
                onSelectDate = viewModel::selectDate,
                modifier = Modifier.weight(1f),
            )
            PlannerViewMode.MONTH -> MonthGrid(
                state = state,
                onSelectDate = viewModel::selectDate,
                modifier = Modifier.weight(1f),
            )
        }
    }

    if (state.isCreating || state.editingEvent != null) {
        NewBlockSheet(
            initial = state.editingEvent,
            selectedDate = state.selectedDate,
            titleSuggestions = state.titleSuggestions,
            overlapWarning = state.overlapWarning,
            onSave = viewModel::saveEvent,
            onDelete = viewModel::deleteEvent,
            onDismiss = viewModel::closeSheet,
        )
    }
}

@Composable
private fun ViewModeRow(
    current: PlannerViewMode,
    onSelect: (PlannerViewMode) -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(Spacing.sm),
    ) {
        TypoChip(
            label = "Day",
            selected = current == PlannerViewMode.DAY,
            onClick = { onSelect(PlannerViewMode.DAY) },
        )
        TypoChip(
            label = "Week",
            selected = current == PlannerViewMode.WEEK,
            onClick = { onSelect(PlannerViewMode.WEEK) },
        )
        TypoChip(
            label = "Month",
            selected = current == PlannerViewMode.MONTH,
            onClick = { onSelect(PlannerViewMode.MONTH) },
        )
    }
}

@Composable
private fun WeekStrip(
    selected: LocalDate,
    hasEventOn: (LocalDate) -> Boolean,
    onSelect: (LocalDate) -> Unit,
) {
    val monday = selected.minusDays(selected.dayOfWeek.value - 1L)
    val today = LocalDate.now()
    val weekdayFormatter = DateTimeFormatter.ofPattern("EEE")
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = Spacing.xl, vertical = Spacing.md),
        horizontalArrangement = Arrangement.spacedBy(Spacing.sm),
    ) {
        for (offset in 0L..6L) {
            val day = monday.plusDays(offset)
            val isSelected = day == selected
            Column(
                modifier = Modifier
                    .size(48.dp)
                    .clip(CircleShape)
                    .background(
                        if (isSelected) SignalOrange
                        else if (day == today) MaterialTheme.colorScheme.surfaceVariant
                        else Color.Transparent,
                    )
                    .border(
                        if (isSelected) 0.dp else 1.dp,
                        MaterialTheme.colorScheme.outline.copy(alpha = 0.4f),
                    )
                    .clickable { onSelect(day) }
                    .padding(4.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Text(
                    text = day.format(weekdayFormatter),
                    style = MaterialTheme.typography.labelSmall,
                    color = if (isSelected) Color.White else MaterialTheme.colorScheme.onSurface,
                )
                Text(
                    text = day.dayOfMonth.toString(),
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = if (isSelected) Color.White else MaterialTheme.colorScheme.onSurface,
                )
                Box(
                    modifier = Modifier
                        .size(4.dp)
                        .clip(CircleShape)
                        .background(
                            if (hasEventOn(day)) SignalOrange
                            else Color.Transparent,
                        ),
                )
            }
        }
    }
}

@Composable
private fun DayTimeline(
    state: PlannerUiState,
    zone: ZoneId,
    onSelectDate: (LocalDate) -> Unit,
    onOpenCreate: () -> Unit,
    onOpenEdit: (PlannerEvent) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier) {
        WeekStrip(
            selected = state.selectedDate,
            hasEventOn = state.hasEventOn,
            onSelect = onSelectDate,
        )
        Text(
            text = state.selectedDate.format(PlannerViewModel.DayFormatter),
            style = MaterialTheme.typography.titleMedium,
            modifier = Modifier.padding(horizontal = Spacing.xl, vertical = Spacing.sm),
        )
        if (state.eventsForSelectedDay.isEmpty() && !state.isLoading) {
            EmptyState(
                icon = CalendarDays,
                title = "Aaj koi block nahi",
                message = "Ek time block banao — phone khud discipline rakhega.",
            )
        } else {
            // Phase 14: live "now" line at its chronological slot when
            // viewing today (refreshes every 30s while visible).
            var nowMs by remember { mutableLongStateOf(System.currentTimeMillis()) }
            val isToday = state.selectedDate == LocalDate.now(zone)
            LaunchedEffect(isToday) {
                while (isToday) {
                    nowMs = System.currentTimeMillis()
                    kotlinx.coroutines.delay(30_000L)
                }
            }
            val nowIndex = if (isToday) {
                state.eventsForSelectedDay
                    .indexOfFirst { it.startAt > nowMs }
                    .let { if (it == -1) state.eventsForSelectedDay.size else it }
            } else {
                -1
            }
            LazyColumn(
                modifier = Modifier
                    .weight(1f)
                    .padding(horizontal = Spacing.xl),
                verticalArrangement = Arrangement.spacedBy(Spacing.md),
            ) {
                itemsIndexed(state.eventsForSelectedDay, key = { _, event -> event.id }) { index, event ->
                    if (isToday && index == nowIndex) {
                        NowLine(nowMs = nowMs, zone = zone)
                    }
                    EventBlock(event = event, zone = zone, onClick = { onOpenEdit(event) })
                }
                if (isToday && nowIndex == state.eventsForSelectedDay.size &&
                    state.eventsForSelectedDay.isNotEmpty()
                ) {
                    item {
                        NowLine(nowMs = nowMs, zone = zone)
                    }
                }
            }
        }
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(Spacing.xl)
                .clip(RoundedCornerShape(28.dp))
                .background(SignalOrange)
                .clickable(onClick = onOpenCreate)
                .padding(vertical = Spacing.md),
            contentAlignment = Alignment.Center,
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Plus, contentDescription = null, tint = Color.White)
                Spacer(Modifier.width(Spacing.sm))
                Text(
                    text = "+ Block",
                    color = Color.White,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                )
            }
        }
    }
}

/** Phase 14: current-time indicator row for today's timeline. */
@Composable
private fun NowLine(nowMs: Long, zone: ZoneId) {
    val timeText = Instant.ofEpochMilli(nowMs).atZone(zone)
        .format(DateTimeFormatter.ofPattern("HH:mm"))
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .width(10.dp)
                .height(10.dp)
                .clip(RoundedCornerShape(5.dp))
                .background(SignalOrange),
        )
        Spacer(Modifier.width(Spacing.sm))
        Box(
            modifier = Modifier
                .weight(1f)
                .height(2.dp)
                .background(SignalOrange),
        )
        Spacer(Modifier.width(Spacing.sm))
        Text(
            text = timeText,
            style = MaterialTheme.typography.labelMedium,
            color = SignalOrange,
            fontWeight = FontWeight.Bold,
        )
    }
}

@Composable
private fun EventBlock(
    event: PlannerEvent,
    zone: ZoneId,
    onClick: () -> Unit,
) {
    val start = Instant.ofEpochMilli(event.startAt).atZone(zone)
    val end = Instant.ofEpochMilli(event.endAt).atZone(zone)
    val timeFormatter = DateTimeFormatter.ofPattern("HH:mm")
    BentoCard(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.Top,
        ) {
            Box(
                modifier = Modifier
                    .width(4.dp)
                    .height(40.dp)
                    .clip(RoundedCornerShape(2.dp))
                    .background(
                        if (event.autoBlock) SignalOrange
                        else MaterialTheme.colorScheme.outline,
                    ),
            )
            Spacer(Modifier.width(Spacing.md))
            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = event.title,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold,
                    )
                    if (event.autoBlock) {
                        Spacer(Modifier.width(Spacing.sm))
                        Icon(
                            Lock,
                            contentDescription = "Auto-Block",
                            tint = SignalOrange,
                            modifier = Modifier.size(16.dp),
                        )
                    }
                }
                Text(
                    text = "${start.format(timeFormatter)} – ${end.format(timeFormatter)}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

@Composable
private fun WeekTimeline(
    state: PlannerUiState,
    zone: ZoneId,
    onSelectDate: (LocalDate) -> Unit,
    modifier: Modifier = Modifier,
) {
    val monday = state.selectedDate.minusDays(state.selectedDate.dayOfWeek.value - 1L)
    Column(modifier = modifier) {
        WeekStrip(
            selected = state.selectedDate,
            hasEventOn = state.hasEventOn,
            onSelect = onSelectDate,
        )
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = Spacing.xl),
            horizontalArrangement = Arrangement.spacedBy(Spacing.sm),
        ) {
            for (offset in 0L..6L) {
                val day = monday.plusDays(offset)
                val dayEvents = state.events.filter {
                    Instant.ofEpochMilli(it.startAt).atZone(zone).toLocalDate() == day
                }
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(12.dp))
                        .background(
                            if (day == state.selectedDate) SignalOrange.copy(alpha = 0.12f)
                            else MaterialTheme.colorScheme.surface,
                        )
                        .border(
                            1.dp,
                            MaterialTheme.colorScheme.outline.copy(alpha = 0.15f),
                        )
                        .clickable { onSelectDate(day) }
                        .padding(Spacing.sm),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Text(
                        text = day.dayOfMonth.toString(),
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                    )
                    Spacer(Modifier.height(Spacing.xs))
                    dayEvents.forEach { event ->
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(8.dp)
                                .clip(RoundedCornerShape(4.dp))
                                .background(
                                    if (event.autoBlock) SignalOrange
                                    else MaterialTheme.colorScheme.outline,
                                ),
                        )
                        Spacer(Modifier.height(Spacing.xs))
                    }
                }
            }
        }
    }
}

@Composable
private fun MonthGrid(
    state: PlannerUiState,
    onSelectDate: (LocalDate) -> Unit,
    modifier: Modifier = Modifier,
) {
    val first = state.selectedDate.withDayOfMonth(1)
    val startCell = first.minusDays(first.dayOfWeek.value - 1L)
    Column(modifier = modifier.padding(horizontal = Spacing.xl, vertical = Spacing.md)) {
        for (row in 0 until 6) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(Spacing.sm),
            ) {
                for (col in 0 until 7) {
                    val day = startCell.plusDays((row * 7 + col).toLong())
                    val inMonth = day.month == first.month
                    val isSelected = day == state.selectedDate
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(52.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(
                                if (isSelected) SignalOrange
                                else if (inMonth) MaterialTheme.colorScheme.surface
                                else Color.Transparent,
                            )
                            .border(
                                1.dp,
                                MaterialTheme.colorScheme.outline.copy(alpha = 0.15f),
                            )
                            .clickable { onSelectDate(day) },
                        contentAlignment = Alignment.Center,
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = day.dayOfMonth.toString(),
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = if (inMonth) FontWeight.SemiBold else FontWeight.Normal,
                                color = if (isSelected) Color.White
                                else if (inMonth) MaterialTheme.colorScheme.onSurface
                                else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f),
                            )
                            if (state.hasEventOn(day)) {
                                Box(
                                    modifier = Modifier
                                        .size(4.dp)
                                        .clip(CircleShape)
                                        .background(
                                            if (isSelected) Color.White else SignalOrange,
                                        ),
                                )
                            }
                        }
                    }
                }
            }
            Spacer(Modifier.height(Spacing.sm))
        }
    }
}
