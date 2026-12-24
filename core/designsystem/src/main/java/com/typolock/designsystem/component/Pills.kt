package com.typolock.designsystem.component

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.typolock.designsystem.icons.Flame
import com.typolock.designsystem.theme.JetBrainsMono
import com.typolock.designsystem.theme.Radii
import com.typolock.designsystem.theme.Sizes
import com.typolock.designsystem.theme.Spacing
import com.typolock.designsystem.theme.heatmapColor

/** Streak pill — flame + mono days, e.g. "14d". 24dp pill. */
@Composable
fun StreakPill(
    days: Int,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier
            .height(Sizes.pillHeight)
            .semantics { contentDescription = "Streak $days days" },
        shape = RoundedCornerShape(Radii.pill),
        color = MaterialTheme.colorScheme.primary.copy(alpha = 0.12f),
        contentColor = MaterialTheme.colorScheme.primary,
    ) {
        Row(
            modifier = Modifier.padding(horizontal = Spacing.sm),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(
                imageVector = Flame,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(14.dp),
            )
            Spacer(modifier = Modifier.size(4.dp))
            Text(
                text = "${days}d",
                fontFamily = JetBrainsMono,
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.primary,
            )
        }
    }
}

/** Mono tag pill, e.g. "#exam-notes". */
@Composable
fun TagPill(
    label: String,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier.height(Sizes.pillHeight),
        shape = RoundedCornerShape(Radii.pill),
        color = MaterialTheme.colorScheme.surfaceVariant,
        contentColor = MaterialTheme.colorScheme.onSurfaceVariant,
    ) {
        Row(
            modifier = Modifier.padding(horizontal = Spacing.sm),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = label,
                fontFamily = JetBrainsMono,
                style = MaterialTheme.typography.labelLarge,
            )
        }
    }
}

/** Single heatmap cell — level 0..3, colour-blind safe via [number] tooltip data. */
@Composable
fun HeatmapCell(
    level: Int,
    isDark: Boolean,
    modifier: Modifier = Modifier,
    cellSize: androidx.compose.ui.unit.Dp = 14.dp,
    valueDescription: String? = null,
) {
    val color: Color = heatmapColor(level, isDark)
    androidx.compose.foundation.layout.Box(
        modifier = modifier
            .size(cellSize)
            .clip(RoundedCornerShape(3.dp))
            .background(color)
            .semantics {
                if (valueDescription != null) contentDescription = valueDescription
            },
    )
}
