package com.typolock.feature.blocker

import androidx.compose.animation.core.InfiniteTransition
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.typolock.designsystem.component.TypoLockLogo
import com.typolock.designsystem.component.TypoPrimaryButton
import com.typolock.designsystem.theme.Motion
import com.typolock.designsystem.theme.CarbonInk
import com.typolock.designsystem.theme.CourierPrime
import com.typolock.designsystem.theme.JetBrainsMono
import com.typolock.designsystem.theme.NeonOrange
import com.typolock.designsystem.theme.OffWhite
import com.typolock.designsystem.theme.Spacing
import com.typolock.platform.ActiveSession
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.random.Random

/**
 * S07 — Friction Pause (mindful pause, non-strict mode). A blocked app
 * never opens instantly: breathe (or solve a math puzzle) for 5 seconds,
 * then "Open anyway" unlocks a 5-minute pass. Awareness, never shame.
 */
@Composable
fun FrictionPauseScreen(
    session: ActiveSession,
    blockedPackageName: String,
    frictionType: String,
    distractionCount: Int,
    onBackToFocus: () -> Unit,
    onOpenAnyway: suspend (String) -> Unit,
) {
    var countdown by remember { mutableStateOf(5) }
    var mathAnswer by remember { mutableStateOf("") }
    var mathSolved by remember { mutableStateOf(false) }
    val (mathA, mathB) = remember(blockedPackageName) {
        Random.nextInt(12, 19) to Random.nextInt(3, 6)
    }
    val isMath = frictionType == "math"
    val scope = rememberCoroutineScope()

    LaunchedEffect(Unit) {
        while (countdown > 0) {
            delay(1_000)
            countdown--
        }
    }

    val canOpenAnyway = countdown == 0 && (!isMath || mathSolved)
    val appLabel = blockedPackageName.substringAfterLast('.').replaceFirstChar { it.uppercase() }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(CarbonInk)
            .padding(horizontal = Spacing.xl, vertical = Spacing.xl),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Box(
            modifier = Modifier
                .size(64.dp)
                .background(OffWhite.copy(alpha = 0.08f), CircleShape)
                .border(1.dp, OffWhite.copy(alpha = 0.2f), CircleShape),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = appLabel.take(2),
                fontFamily = JetBrainsMono,
                fontWeight = androidx.compose.ui.text.font.FontWeight.W700,
                fontSize = 20.sp,
                color = OffWhite,
            )
        }
        Spacer(modifier = Modifier.height(Spacing.md))
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center,
        ) {
            TypoLockLogo(modifier = Modifier.size(32.dp))
            Spacer(modifier = Modifier.size(Spacing.sm))
            Text(
                text = "$appLabel is paused",
                style = MaterialTheme.typography.titleLarge,
                color = OffWhite,
            )
        }
        Text(
            text = "Wait ${countdown}s to decide · $countdown",
            fontFamily = JetBrainsMono,
            fontSize = 12.sp,
            color = OffWhite.copy(alpha = 0.7f),
        )
        Spacer(modifier = Modifier.height(Spacing.xl))

        if (isMath) {
            MathPuzzle(
                a = mathA,
                b = mathB,
                answer = mathAnswer,
                onAnswerChange = { mathAnswer = it },
                solved = mathSolved,
                onSolved = { mathSolved = true },
            )
        } else {
            BreathingCircle()
            Spacer(modifier = Modifier.height(Spacing.md))
            Text(
                text = if (countdown > 0) "Breathe in…" else "Breathe out. Ready when you are.",
                fontFamily = CourierPrime,
                fontSize = 18.sp,
                color = OffWhite,
            )
        }

        Spacer(modifier = Modifier.weight(1f))
        Text(
            text = "Aaj aap $distractionCount baar yeh app khol chuke ho.",
            fontFamily = CourierPrime,
            fontSize = 15.sp,
            color = OffWhite.copy(alpha = 0.85f),
            modifier = Modifier.fillMaxWidth(),
        )
        Text(
            text = "Kya ye abhi zaroori hai?",
            fontFamily = CourierPrime,
            fontSize = 15.sp,
            color = OffWhite.copy(alpha = 0.85f),
            modifier = Modifier.fillMaxWidth(),
        )
        Spacer(modifier = Modifier.height(Spacing.lg))

        TypoPrimaryButton(onClick = onBackToFocus) {
            Text("Back to focus")
        }
        Spacer(modifier = Modifier.height(Spacing.sm))
        TextButton(
            onClick = {
                scope.launch { onOpenAnyway(blockedPackageName) }
            },
            enabled = canOpenAnyway,
        ) {
            Text(
                text = if (countdown > 0) "Wait ${countdown}s to decide" else "Open anyway (5 min)",
                color = if (canOpenAnyway) OffWhite.copy(alpha = 0.8f) else OffWhite.copy(alpha = 0.35f),
            )
        }
    }
}

/** 3 concentric circles, scale 0.6 ↔ 1 — 4s in, 4s out. */
@Composable
private fun BreathingCircle() {
    val transition: InfiniteTransition = rememberInfiniteTransition(label = "breathing")
    val scale by transition.animateFloat(
        initialValue = 0.6f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = Motion.breathingMs),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "breath-scale",
    )
    Box(contentAlignment = Alignment.Center, modifier = Modifier.scale(scale)) {
        listOf(0.6f, 0.8f, 1f).forEachIndexed { index, base ->
            Box(
                modifier = Modifier
                    .size(120.dp * base)
                    .background(
                        color = if (index == 2) NeonOrange.copy(alpha = 0.18f) else Color.Transparent,
                        shape = CircleShape,
                    )
                    .border(
                        1.dp,
                        NeonOrange.copy(alpha = if (index == 2) 0.7f else 0.3f),
                        CircleShape,
                    ),
            )
        }
    }
}

@Composable
private fun MathPuzzle(
    a: Int,
    b: Int,
    answer: String,
    onAnswerChange: (String) -> Unit,
    solved: Boolean,
    onSolved: () -> Unit,
) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = "Pehle ye solve karo: $a × $b = ?",
            fontFamily = CourierPrime,
            fontSize = 18.sp,
            color = OffWhite,
        )
        Spacer(modifier = Modifier.height(Spacing.md))
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(Spacing.sm),
        ) {
            OutlinedTextField(
                value = answer,
                onValueChange = { onAnswerChange(it.filter { c -> c.isDigit() }) },
                singleLine = true,
                modifier = Modifier.size(width = 120.dp, height = 56.dp),
            )
            TextButton(
                onClick = { if (answer.toIntOrNull() == a * b) onSolved() },
                enabled = !solved,
            ) {
                Text(if (solved) "✓ Solved" else "Check")
            }
        }
    }
}
