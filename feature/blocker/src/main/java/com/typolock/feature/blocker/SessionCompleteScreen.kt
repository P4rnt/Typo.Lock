package com.typolock.feature.blocker

import android.content.Intent
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathMeasure
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.typolock.data.session.SessionSummary
import com.typolock.designsystem.component.BentoCard
import com.typolock.designsystem.component.TypoPrimaryButton
import com.typolock.designsystem.icons.Check
import com.typolock.designsystem.icons.PenLine
import com.typolock.designsystem.icons.Share2
import com.typolock.designsystem.icons.Zap
import com.typolock.designsystem.theme.Motion
import com.typolock.designsystem.theme.CourierPrime
import com.typolock.designsystem.theme.JetBrainsMono
import com.typolock.designsystem.theme.NeonOrange
import com.typolock.designsystem.theme.OffWhite
import com.typolock.designsystem.theme.Spacing

/**
 * S08 — Session Complete. Calm reward, cross-pillar magic: the linked
 * habit is already auto-ticked and the tower floor is built. Share uses
 * a text intent here; the 9:16 Bitmap story card lands in Phase 10.
 */
@Composable
fun SessionCompleteScreen(
    summary: SessionSummary,
    onWriteBrainDump: () -> Unit,
    onBreak: () -> Unit,
) {
    val context = LocalContext.current
    val checkProgress by animateFloatAsState(
        targetValue = 1f,
        animationSpec = tween(durationMillis = Motion.detailMs),
        label = "check-draw",
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF0E0E10))
            .padding(horizontal = Spacing.xl, vertical = Spacing.xl),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Box(
            modifier = Modifier
                .size(72.dp)
                .background(NeonOrange, CircleShape),
            contentAlignment = Alignment.Center,
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val check = Path().apply {
                    moveTo(size.width * 0.28f, size.height * 0.52f)
                    lineTo(size.width * 0.44f, size.height * 0.68f)
                    lineTo(size.width * 0.74f, size.height * 0.34f)
                }
                val measure = PathMeasure().apply { setPath(check, true) }
                val visible = Path()
                measure.getSegment(0f, checkProgress * measure.length, visible)
                drawPath(
                    visible,
                    color = Color.White,
                    style = Stroke(width = 5.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round),
                )
            }
        }
        Spacer(modifier = Modifier.height(Spacing.lg))
        Text(
            text = "Session done.",
            style = MaterialTheme.typography.headlineLarge,
            color = OffWhite,
        )
        Text(
            text = "${summary.focusedMin}m focused · Floor built",
            fontFamily = JetBrainsMono,
            color = OffWhite.copy(alpha = 0.7f),
        )

        Spacer(modifier = Modifier.height(Spacing.xl))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(Spacing.md),
        ) {
            BentoCard(modifier = Modifier.weight(1f)) {
                Column {
                    Text(
                        text = "${summary.focusedMin}m",
                        fontFamily = JetBrainsMono,
                        fontSize = 22.sp,
                        color = androidx.compose.material3.MaterialTheme.colorScheme.onBackground,
                    )
                    Text(
                        text = "Focused",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
            BentoCard(modifier = Modifier.weight(1f)) {
                Column {
                    Text(
                        text = summary.distractionCount.toString(),
                        fontFamily = JetBrainsMono,
                        fontSize = 22.sp,
                        color = androidx.compose.material3.MaterialTheme.colorScheme.onBackground,
                    )
                    Text(
                        text = "Distractions",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }

        if (summary.habitAutoTicked) {
            Spacer(modifier = Modifier.height(Spacing.md))
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color(0xFF2E7D32).copy(alpha = 0.15f), RoundedCornerShape(16.dp))
                    .border(1.dp, Color(0xFF2E7D32).copy(alpha = 0.4f), RoundedCornerShape(16.dp))
                    .padding(Spacing.lg),
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Zap, contentDescription = null, tint = Color(0xFF4CAF50))
                    Spacer(modifier = Modifier.size(Spacing.sm))
                    Text(
                        text = "Deep Study auto-ticked",
                        style = MaterialTheme.typography.titleLarge,
                        color = OffWhite,
                    )
                }
            }
        }

        Spacer(modifier = Modifier.weight(1f))
        BentoCard(modifier = Modifier.fillMaxWidth()) {
            Column {
                Text(
                    text = "Kuch note karna hai?_",
                    fontFamily = CourierPrime,
                    fontSize = 18.sp,
                    color = MaterialTheme.colorScheme.onBackground,
                )
                Spacer(modifier = Modifier.height(Spacing.xs))
                Text(
                    text = "Fresh dimaag ka brain dump — 2 min.",
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
        Spacer(modifier = Modifier.height(Spacing.lg))
        TypoPrimaryButton(onClick = onWriteBrainDump) {
            Icon(PenLine, contentDescription = null)
            Spacer(modifier = Modifier.size(Spacing.sm))
            Text("Write brain dump")
        }
        Spacer(modifier = Modifier.height(Spacing.sm))
        Row(horizontalArrangement = Arrangement.spacedBy(Spacing.md)) {
            TextButton(onClick = onBreak) {
                Text("Break 5m", color = OffWhite.copy(alpha = 0.8f))
            }
            TextButton(
                onClick = {
                    val intent = Intent(Intent.ACTION_SEND).apply {
                        type = "text/plain"
                        putExtra(
                            Intent.EXTRA_TEXT,
                            "TYPO·LOCK · ${summary.focusedMin}m focused · Floor built 🔥\n" +
                                "Take back your brain. Type. Plan. Focus.",
                        )
                        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                    }
                    context.startActivity(Intent.createChooser(intent, "Share"))
                },
            ) {
                Icon(Share2, contentDescription = null, tint = OffWhite.copy(alpha = 0.8f))
                Spacer(modifier = Modifier.size(Spacing.xs))
                Text("Share", color = OffWhite.copy(alpha = 0.8f))
            }
        }
    }
}
