package com.typolock.designsystem.component

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.typolock.designsystem.theme.JetBrainsMono
import kotlin.math.PI
import kotlin.math.atan2
import kotlin.math.roundToInt

/** Dial range: 5 minutes – 4 hours, snapped every 5 minutes (blueprint §S04). */
const val DIAL_MIN_MINUTES = 5
const val DIAL_MAX_MINUTES = 240
const val DIAL_STEP_MINUTES = 5
const val DIAL_TICK_COUNT = 48

/** Clamps and rounds a raw minute value to the dial's 5-minute grid. */
fun snapDurationMinutes(rawMinutes: Int): Int =
    ((rawMinutes.toFloat() / DIAL_STEP_MINUTES).roundToInt() * DIAL_STEP_MINUTES)
        .coerceIn(DIAL_MIN_MINUTES, DIAL_MAX_MINUTES)

/**
 * Presentational rotary dial — the tactile Focus control.
 * Drag around the ring to change the duration; every snap fires
 * [onSnap] (wire a CLOCK_TICK haptic in the feature). The caller owns
 * the value; this component never starts a session itself.
 */
@Composable
fun RotaryDial(
    durationMinutes: Int,
    onDurationChange: (Int) -> Unit,
    modifier: Modifier = Modifier,
    size: Dp = 240.dp,
    onSnap: () -> Unit = {},
) {
    val snapped = snapDurationMinutes(durationMinutes)
    val fraction = (snapped - DIAL_MIN_MINUTES).toFloat() / (DIAL_MAX_MINUTES - DIAL_MIN_MINUTES)
    val density = LocalDensity.current.density
    var center by remember { mutableStateOf(Offset.Zero) }

    Box(
        modifier = modifier
            .size(size)
            .semantics { contentDescription = "Duration $snapped minutes" }
            .onSizeChanged { center = Offset(it.width / 2f, it.height / 2f) }
            .pointerInput(snapped) {
                awaitPointerEventScope {
                    var previousAngle: Float? = null
                    while (true) {
                        val event = awaitPointerEvent()
                        val pressed = event.changes.filter { it.pressed }
                        if (pressed.isEmpty()) {
                            previousAngle = null
                            continue
                        }
                        val change = pressed.first()
                        val angle = atan2(change.position.y - center.y, change.position.x - center.x)
                        val prev = previousAngle
                        previousAngle = angle
                        if (prev != null) {
                            var delta = angle - prev
                            if (delta > PI) delta -= 2 * PI
                            if (delta < -PI) delta += 2 * PI
                            val next = snapDurationMinutes(
                                (snapped + delta / (2 * PI) * (DIAL_MAX_MINUTES - DIAL_MIN_MINUTES)).roundToInt(),
                            )
                            if (next != snapped) {
                                onDurationChange(next)
                                onSnap()
                            }
                        }
                        change.consume()
                    }
                }
            },
        contentAlignment = Alignment.Center,
    ) {
        val activeColor = MaterialTheme.colorScheme.primary
        val inactiveColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.25f)
        Canvas(modifier = Modifier.fillMaxSize()) {
            val radius = size.toPx() / 2f
            val tickOuter = radius - 8.dp.toPx()
            val tickInner = tickOuter - 14.dp.toPx()
            for (i in 0 until DIAL_TICK_COUNT) {
                val angle = (i.toFloat() / DIAL_TICK_COUNT) * 2 * PI - PI / 2
                val active = (i.toFloat() / DIAL_TICK_COUNT) <= fraction
                drawLine(
                    color = if (active) activeColor else inactiveColor,
                    start = Offset(
                        center.x + tickInner * kotlin.math.cos(angle),
                        center.y + tickInner * kotlin.math.sin(angle),
                    ),
                    end = Offset(
                        center.x + tickOuter * kotlin.math.cos(angle),
                        center.y + tickOuter * kotlin.math.sin(angle),
                    ),
                    strokeWidth = if (active) 3.dp.toPx() else 2.dp.toPx(),
                    cap = StrokeCap.Round,
                )
            }
            // Needle
            val needleAngle = fraction * 2 * PI - PI / 2
            drawLine(
                color = MaterialTheme.colorScheme.primary,
                start = Offset(center.x, center.y),
                end = Offset(
                    center.x + tickInner * 0.82f * kotlin.math.cos(needleAngle),
                    center.y + tickInner * 0.82f * kotlin.math.sin(needleAngle),
                ),
                strokeWidth = 3.dp.toPx(),
                cap = StrokeCap.Round,
            )
        }
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = snapped.toString(),
                fontFamily = JetBrainsMono,
                fontWeight = androidx.compose.ui.text.font.FontWeight.W700,
                fontSize = 48.sp,
                lineHeight = 52.sp,
                fontFeatureSettings = "tnum",
                color = MaterialTheme.colorScheme.onBackground,
            )
            Text(
                text = "M I N U T E S",
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}
