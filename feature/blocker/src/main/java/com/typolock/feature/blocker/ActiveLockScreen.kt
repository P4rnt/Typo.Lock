package com.typolock.feature.blocker

import android.content.Intent
import android.view.HapticFeedbackConstants
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.typolock.platform.Haptics
import com.typolock.designsystem.icons.LifeBuoy
import com.typolock.designsystem.icons.Lock
import com.typolock.designsystem.theme.CarbonInk
import com.typolock.designsystem.theme.CourierPrime
import com.typolock.designsystem.theme.JetBrainsMono
import com.typolock.designsystem.theme.NeonOrange
import com.typolock.designsystem.theme.OffWhite
import com.typolock.designsystem.theme.Spacing
import com.typolock.platform.ActiveSession
import kotlinx.coroutines.delay

/**
 * S06 — Active Lock. Pure AMOLED black, zero distraction: ring timer,
 * tower preview, suitcase dock and the Parachute (3-second hold, bottom
 * right, always in a different position from the suitcase).
 */
@Composable
fun ActiveLockScreen(
    session: ActiveSession,
    towerFloorCount: Int,
    parachutesLeft: Int,
    onComplete: () -> Unit,
    onParachute: () -> Unit,
) {
    var remainingMs by remember { mutableStateOf(session.endsAt - System.currentTimeMillis()) }
    LaunchedEffect(session.sessionId) {
        while (true) {
            val left = session.endsAt - System.currentTimeMillis()
            remainingMs = left
            if (left <= 0) {
                onComplete()
                break
            }
            delay(250)
        }
    }

    val fraction = (remainingMs.toFloat() / (session.plannedMin * 60_000f)).coerceIn(0f, 1f)
    val animatedFraction by animateFloatAsState(
        targetValue = fraction,
        animationSpec = tween(durationMillis = 300),
        label = "ring",
    )
    val minutes = (remainingMs / 60_000).coerceAtLeast(0)
    val seconds = ((remainingMs % 60_000) / 1_000).coerceAtLeast(0)
    val percent = (fraction * 100).toInt()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(CarbonInk)
            .padding(horizontal = Spacing.xl, vertical = Spacing.xl),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(Lock, contentDescription = null, tint = NeonOrange, modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.size(Spacing.sm))
            Text(
                text = "${session.modeName.uppercase()} ACTIVE",
                fontFamily = JetBrainsMono,
                fontSize = 13.sp,
                color = NeonOrange,
            )
        }
        Spacer(modifier = Modifier.height(Spacing.md))
        Text(
            text = "\"Don't break Floor ${towerFloorCount + 1}.\"",
            fontFamily = CourierPrime,
            fontSize = 16.sp,
            color = OffWhite.copy(alpha = 0.85f),
        )

        Spacer(modifier = Modifier.weight(1f))
        Box(
            modifier = Modifier
                .size(240.dp)
                .align(Alignment.CenterHorizontally),
            contentAlignment = Alignment.Center,
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val radius = size.minDimension / 2 - 8.dp.toPx()
                drawCircle(
                    color = OffWhite.copy(alpha = 0.12f),
                    radius = radius,
                    style = Stroke(width = 6.dp.toPx()),
                )
                drawArc(
                    color = NeonOrange,
                    startAngle = -90f,
                    sweepAngle = 360f * animatedFraction,
                    useCenter = false,
                    style = Stroke(width = 6.dp.toPx(), cap = androidx.compose.ui.graphics.StrokeCap.Round),
                )
            }
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = "%02d:%02d".format(minutes, seconds),
                    fontFamily = JetBrainsMono,
                    fontWeight = FontWeight.W700,
                    fontSize = 46.sp,
                    color = OffWhite,
                )
                Text(
                    text = "REMAINING · $percent%",
                    fontFamily = JetBrainsMono,
                    fontSize = 12.sp,
                    color = OffWhite.copy(alpha = 0.7f),
                )
            }
        }
        Spacer(modifier = Modifier.weight(1f))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Bottom,
        ) {
            // Suitcase dock — only allowed apps launch.
            SuitcaseDock(session = session)
            ParachuteButton(
                enabled = parachutesLeft > 0,
                parachutesLeft = parachutesLeft,
                onUsed = onParachute,
            )
        }
        Spacer(modifier = Modifier.height(Spacing.md))
        TowerPreview(floorCount = towerFloorCount, buildingFloor = true)
    }
}

@Composable
private fun SuitcaseDock(session: ActiveSession) {
    val context = LocalContext.current
    Column {
        Text(
            text = "SUITCASE",
            fontFamily = JetBrainsMono,
            fontSize = 11.sp,
            color = OffWhite.copy(alpha = 0.6f),
        )
        Spacer(modifier = Modifier.height(Spacing.sm))
        Row(horizontalArrangement = Arrangement.spacedBy(Spacing.sm)) {
            session.allowlist.take(4).forEach { pkg ->
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(CircleShape)
                        .background(OffWhite.copy(alpha = 0.1f))
                        .clickable {
                            runCatching {
                                val intent = Intent(Intent.ACTION_MAIN).apply {
                                    setPackage(pkg)
                                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                                }
                                context.startActivity(intent)
                            }
                        },
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = pkg.substringAfterLast('.').firstOrNull()?.uppercase() ?: "?",
                        fontFamily = JetBrainsMono,
                        color = OffWhite,
                    )
                }
            }
        }
    }
}

@Composable
private fun TowerPreview(floorCount: Int, buildingFloor: Boolean) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.Bottom,
    ) {
        val floorsToDraw = (floorCount.coerceAtMost(12) + if (buildingFloor) 1 else 0)
        repeat(floorsToDraw) { index ->
            Box(
                modifier = Modifier
                    .size(width = 18.dp, height = 14.dp)
                    .padding(end = 3.dp)
                    .background(
                        if (index == floorsToDraw - 1 && buildingFloor) NeonOrange else OffWhite.copy(alpha = 0.35f),
                        RoundedCornerShape(2.dp),
                    ),
            )
        }
        Text(
            text = "Floor ${floorCount + 1} building…",
            fontFamily = JetBrainsMono,
            fontSize = 12.sp,
            color = OffWhite.copy(alpha = 0.7f),
            modifier = Modifier.padding(start = Spacing.md),
        )
    }
}

/** 3-second long-press parachute. Ring fills while held; release cancels. */
@Composable
private fun ParachuteButton(
    enabled: Boolean,
    parachutesLeft: Int,
    onUsed: () -> Unit,
) {
    val view = LocalView.current
    val progress = remember { Animatable(0f) }
    var holding by remember { mutableStateOf(false) }

    LaunchedEffect(holding) {
        if (holding) {
            Haptics.holdTick(view.context)
            progress.snapTo(0f)
            progress.animateTo(1f, tween(durationMillis = 3_000, easing = FastOutSlowInEasing))
            if (Haptics.enabled) view.performHapticFeedback(HapticFeedbackConstants.CONFIRM)
            onUsed()
        } else {
            progress.animateTo(0f, tween(durationMillis = 200))
        }
    }

    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Box(
            modifier = Modifier
                .size(72.dp)
                .pointerInput(enabled) {
                    if (!enabled) return@pointerInput
                    awaitPointerEventScope {
                        while (true) {
                            var event = awaitPointerEvent()
                            if (event.changes.any { it.pressed }) {
                                holding = true
                                // Hold until every pointer is released.
                                while (event.changes.any { it.pressed }) {
                                    event = awaitPointerEvent()
                                }
                                holding = false
                            }
                        }
                    }
                },
            contentAlignment = Alignment.Center,
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                drawCircle(
                    color = OffWhite.copy(alpha = 0.12f),
                    radius = size.minDimension / 2 - 3.dp.toPx(),
                    style = Stroke(width = 4.dp.toPx()),
                )
                if (progress.value > 0f) {
                    drawArc(
                        color = Color(0xFFEF5350),
                        startAngle = -90f,
                        sweepAngle = 360f * progress.value,
                        useCenter = false,
                        style = Stroke(width = 4.dp.toPx(), cap = androidx.compose.ui.graphics.StrokeCap.Round),
                    )
                }
            }
            Icon(
                imageVector = LifeBuoy,
                contentDescription = "Parachute emergency exit",
                tint = if (enabled) OffWhite else OffWhite.copy(alpha = 0.3f),
                modifier = Modifier.size(28.dp),
            )
        }
        Spacer(modifier = Modifier.height(Spacing.xs))
        Text(
            text = if (enabled) {
                "Hold 3s for Parachute"
            } else {
                "Parachutes used up this month"
            },
            fontFamily = JetBrainsMono,
            fontSize = 11.sp,
            color = OffWhite.copy(alpha = if (enabled) 0.8f else 0.4f),
        )
        Text(
            text = "$parachutesLeft left this month",
            fontFamily = JetBrainsMono,
            fontSize = 11.sp,
            color = OffWhite.copy(alpha = 0.5f),
        )
    }
}
