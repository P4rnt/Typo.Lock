package com.typolock.designsystem.component

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathMeasure
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import com.typolock.designsystem.theme.Sizes
import com.typolock.designsystem.theme.SignalOrange

/**
 * Habit checkbox — 28dp visual / 48dp hit target. Check path draws in
 * 200ms (blueprint §11: check draw 200ms). Habit cards own the card tint.
 */
@Composable
fun TypoCheckbox(
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
) {
    val progress by animateFloatAsState(
        targetValue = if (checked) 1f else 0f,
        animationSpec = tween(durationMillis = 200),
        label = "checkbox-check",
    )
    Box(
        modifier = modifier
            .size(Sizes.touchTarget)
            .clickable(role = Role.Checkbox, onClick = { onCheckedChange(!checked) }),
        contentAlignment = Alignment.Center,
    ) {
        Box(
            modifier = Modifier
                .size(Sizes.checkboxVisual)
                .clip(RoundedCornerShape(6.dp))
                .background(
                    if (checked) MaterialTheme.colorScheme.primary.copy(alpha = 0.14f)
                    else MaterialTheme.colorScheme.surface,
                )
                .border(
                    2.dp,
                    if (checked) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.35f),
                    RoundedCornerShape(6.dp),
                ),
        ) {
            if (progress > 0f) {
                val primaryColor = MaterialTheme.colorScheme.primary
                Canvas(modifier = Modifier.matchParentSize()) {
                    val check = Path().apply {
                        moveTo(6.dp.toPx(), 14.dp.toPx())
                        lineTo(11.dp.toPx(), 20.dp.toPx())
                        lineTo(23.dp.toPx(), 7.dp.toPx())
                    }
                    val measure = PathMeasure().apply { setPath(check, true) }
                    val visible = Path()
                    measure.getSegment(0f, progress * measure.length, visible)
                    drawPath(
                        path = visible,
                        color = primaryColor,
                        style = Stroke(
                            width = 2.5.dp.toPx(),
                            cap = StrokeCap.Round,
                            join = StrokeJoin.Round,
                        ),
                    )
                }
            }
        }
    }
}

/** Brand switch — orange track when on. */
@Composable
fun TypoSwitch(
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
) {
    Switch(
        checked = checked,
        onCheckedChange = onCheckedChange,
        modifier = modifier,
        colors = SwitchDefaults.colors(
            checkedTrackColor = SignalOrange,
            checkedThumbColor = MaterialTheme.colorScheme.onPrimary,
            uncheckedTrackColor = MaterialTheme.colorScheme.surfaceVariant,
            uncheckedThumbColor = MaterialTheme.colorScheme.onSurfaceVariant,
        ),
    )
}
