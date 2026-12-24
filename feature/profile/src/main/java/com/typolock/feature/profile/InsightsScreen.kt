package com.typolock.feature.profile

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.typolock.designsystem.component.BentoCard
import com.typolock.designsystem.icons.ArrowLeft
import com.typolock.designsystem.theme.SignalOrange
import com.typolock.designsystem.theme.Spacing
import com.typolock.domain.profile.InsightsCalculator
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale

/**
 * Phase 14 Insights (from PLAN §6.2): the small screen-time/focus stats
 * page. All numbers come from [InsightsCalculator] over the last
 * 7/28 days — no new storage, no tracking.
 */
@Composable
fun InsightsScreen(
    viewModel: ProfileViewModel,
    onBack: () -> Unit,
) {
    LaunchedEffect(Unit) { viewModel.refreshInsights() }
    val insights = viewModel.insights

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState()),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = Spacing.sm, vertical = Spacing.sm),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            IconButton(onClick = onBack) {
                Icon(ArrowLeft, contentDescription = "Wapas")
            }
            Text(
                text = "INSIGHTS",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
            )
        }

        Column(
            modifier = Modifier.padding(horizontal = Spacing.xl),
            verticalArrangement = Arrangement.spacedBy(Spacing.md),
        ) {
            if (insights == null) {
                Text(
                    text = "Insights load ho rahe hain…",
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            } else {
                Last7DaysCard(insights)
                StatsCard(insights)
                Text(
                    text = "Sab numbers is phone par hi compute hote hain — " +
                        "koi tracking nahi, koi sharing nahi.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Spacer(Modifier.height(Spacing.xl))
        }
    }
}

@Composable
private fun Last7DaysCard(insights: InsightsCalculator.Insights) {
    BentoCard(modifier = Modifier.fillMaxWidth()) {
        Column {
            Text(
                text = "LAST 7 DAYS · FOCUS MINUTES",
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(Modifier.height(Spacing.md))
            val maxMinutes = insights.last7DaysMinutes.maxOrNull() ?: 0
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Bottom,
            ) {
                insights.last7DaysMinutes.forEachIndexed { index, minutes ->
                    val day = LocalDate.now().minusDays((6 - index).toLong())
                    val isToday = index == insights.last7DaysMinutes.lastIndex
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = minutes.toString(),
                            style = MaterialTheme.typography.labelMedium,
                            color = if (isToday) {
                                MaterialTheme.colorScheme.primary
                            } else {
                                MaterialTheme.colorScheme.onSurfaceVariant
                            },
                        )
                        Spacer(Modifier.height(Spacing.xs))
                        val fraction = if (maxMinutes == 0) {
                            0f
                        } else {
                            (minutes.toFloat() / maxMinutes).coerceIn(0.06f, 1f)
                        }
                        Box(
                            modifier = Modifier
                                .width(28.dp)
                                .height((64 * fraction).dp)
                                .background(
                                    if (isToday) SignalOrange
                                    else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.35f),
                                ),
                        )
                        Spacer(Modifier.height(Spacing.xs))
                        Text(
                            text = day.dayOfWeek.name.take(1),
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun StatsCard(insights: InsightsCalculator.Insights) {
    BentoCard(modifier = Modifier.fillMaxWidth()) {
        Column {
            InsightRow("Focus (28 din)", "${insights.last28Minutes} min")
            InsightDivider()
            InsightRow(
                "Sessions (28 din)",
                "${insights.sessionsLast28} · ${percent(insights.completionRate28)} complete",
            )
            InsightDivider()
            InsightRow("Parachutes (28 din)", insights.parachutesLast28.toString())
            InsightDivider()
            InsightRow(
                "Best day",
                insights.bestDay?.let { "${it.format(BEST_DAY_FORMAT)} · ${insights.bestDayMinutes} min" }
                    ?: "Abhi tak nahi",
            )
            InsightDivider()
            InsightRow(
                "Top mode",
                insights.topModeName?.let { "$it · ${insights.topModeMinutes} min" } ?: "Abhi tak nahi",
            )
            InsightDivider()
            InsightRow(
                "Habit completion (7 din)",
                insights.habitCompletionRate7?.let { percent(it) } ?: "—",
            )
            InsightDivider()
            InsightRow("Words likhe", insights.wordsTyped.toString())
        }
    }
}

@Composable
private fun InsightRow(label: String, value: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = Spacing.sm),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.weight(1f),
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodyLarge,
            fontWeight = FontWeight.SemiBold,
        )
    }
}

@Composable
private fun InsightDivider() {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(1.dp)
            .background(MaterialTheme.colorScheme.onSurface.copy(alpha = 0.08f)),
    )
}

private fun percent(fraction: Float): String =
    "${(fraction * 100).toInt().coerceIn(0, 100)}%"

private val BEST_DAY_FORMAT: DateTimeFormatter =
    DateTimeFormatter.ofPattern("MMM d", Locale.getDefault())
