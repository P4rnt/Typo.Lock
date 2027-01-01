package com.typolock.feature.blocker

import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.layout.size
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
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.typolock.designsystem.component.TypoLockLogo
import com.typolock.designsystem.component.TypoPrimaryButton
import com.typolock.designsystem.component.TypoTextButton
import com.typolock.designsystem.theme.CarbonInk
import com.typolock.designsystem.theme.JetBrainsMono
import com.typolock.designsystem.theme.NeonOrange
import com.typolock.designsystem.theme.OffWhite
import com.typolock.designsystem.theme.Spacing
import com.typolock.platform.ActiveSession
import kotlinx.coroutines.delay

/**
 * Permission-denied fallback: a real, visible timer with no lock UI and
 * no blocking claim. The session remains active when the user leaves.
 */
@Composable
fun TimerSessionScreen(
    session: ActiveSession,
    onComplete: () -> Unit,
    onEnd: () -> Unit,
    onExit: () -> Unit,
) {
    var remainingMs by remember(session.sessionId) {
        mutableStateOf((session.endsAt - System.currentTimeMillis()).coerceAtLeast(0L))
    }
    LaunchedEffect(session.sessionId) {
        while (true) {
            val left = session.endsAt - System.currentTimeMillis()
            remainingMs = left.coerceAtLeast(0L)
            if (left <= 0L) {
                onComplete()
                break
            }
            delay(250L)
        }
    }

    val fraction = (remainingMs.toFloat() / (session.plannedMin * 60_000f)).coerceIn(0f, 1f)
    val minutes = (remainingMs / 60_000L).coerceAtLeast(0L)
    val seconds = ((remainingMs % 60_000L) / 1_000L).coerceAtLeast(0L)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(CarbonInk)
            .padding(horizontal = Spacing.xl, vertical = Spacing.xl),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(Spacing.sm),
        ) {
            TypoLockLogo(modifier = Modifier.size(38.dp))
            Text(
                text = "TIMER ONLY · BLOCKING OFF",
                fontFamily = JetBrainsMono,
                fontSize = 12.sp,
                color = NeonOrange,
            )
        }
        Spacer(modifier = Modifier.weight(1f))
        Text(
            text = session.modeName,
            style = MaterialTheme.typography.headlineMedium,
            color = OffWhite,
        )
        Spacer(modifier = Modifier.height(Spacing.sm))
        Text(
            text = "Timer chal raha hai. Aap dusre apps bhi use kar sakte ho.",
            style = MaterialTheme.typography.bodyLarge,
            color = OffWhite.copy(alpha = 0.72f),
        )
        Spacer(modifier = Modifier.height(Spacing.xl))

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
                    sweepAngle = 360f * fraction,
                    useCenter = false,
                    style = Stroke(width = 6.dp.toPx(), cap = StrokeCap.Round),
                )
            }
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = "%02d:%02d".format(minutes, seconds),
                    fontFamily = JetBrainsMono,
                    fontSize = 46.sp,
                    color = OffWhite,
                )
                Text(
                    text = "REMAINING",
                    fontFamily = JetBrainsMono,
                    fontSize = 12.sp,
                    color = OffWhite.copy(alpha = 0.65f),
                )
            }
        }
        Spacer(modifier = Modifier.weight(1f))
        TypoPrimaryButton(onClick = onEnd) {
            Text("End session")
        }
        Spacer(modifier = Modifier.height(Spacing.xs))
        TypoTextButton(
            text = "Back to Focus · timer continues",
            onClick = onExit,
        )
    }
}
