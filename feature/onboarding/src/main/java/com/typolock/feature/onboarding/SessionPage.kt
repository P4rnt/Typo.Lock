package com.typolock.feature.onboarding

import android.media.MediaPlayer
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import com.typolock.designsystem.component.TypoChip
import com.typolock.designsystem.component.TypoSwitch
import com.typolock.designsystem.component.TypoTextButton
import com.typolock.designsystem.theme.Spacing

/**
 * S02 page 2 — default session (PLAN fix: PDF mein detail missing tha).
 * Duration + default mode + Strict default OFF + one-time sound demo.
 */
@Composable
fun SessionPage(
    durationMinutes: Int,
    onDurationChange: (Int) -> Unit,
    modeId: String,
    onModeChange: (String) -> Unit,
    strictDefault: Boolean,
    onStrictChange: (Boolean) -> Unit,
) {
    val context = LocalContext.current
    val player = remember { MediaPlayer() }
    DisposableEffect(Unit) {
        onDispose { player.release() }
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = Spacing.xl, vertical = Spacing.md),
    ) {
        Text(
            text = "Default session kitna lamba?",
            style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.onBackground,
        )
        Spacer(modifier = Modifier.height(Spacing.md))
        Row(horizontalArrangement = Arrangement.spacedBy(Spacing.sm)) {
            listOf(25, 45, 60, 90).forEach { minutes ->
                TypoChip(
                    label = "${minutes}m",
                    selected = minutes == durationMinutes,
                    onClick = { onDurationChange(minutes) },
                )
            }
        }

        Spacer(modifier = Modifier.height(Spacing.xl))
        Text(
            text = "Default mode",
            style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.onBackground,
        )
        Spacer(modifier = Modifier.height(Spacing.md))
        Row(horizontalArrangement = Arrangement.spacedBy(Spacing.sm)) {
            listOf("study" to "Study", "work" to "Work", "sleep" to "Sleep").forEach { (id, label) ->
                TypoChip(
                    label = label,
                    selected = id == modeId,
                    onClick = { onModeChange(id) },
                )
            }
        }

        Spacer(modifier = Modifier.height(Spacing.xl))
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Strict Mode",
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onBackground,
                )
                Text(
                    text = if (strictDefault) {
                        "ON — blocked app par seedha Lock; exit sirf Parachute se"
                    } else {
                        "OFF — blocked app par 5-second Friction Pause"
                    },
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            TypoSwitch(checked = strictDefault, onCheckedChange = onStrictChange)
        }

        Spacer(modifier = Modifier.height(Spacing.xl))
        Text(
            text = "Typewriter sound demo",
            style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.onBackground,
        )
        Spacer(modifier = Modifier.height(Spacing.xs))
        Text(
            text = "Ek baar sun lo — default OFF hai, baad mein Settings se ON kar sakte ho.",
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        TypoTextButton(
            text = "Sound demo suno",
            onClick = {
                runCatching {
                    player.reset()
                    val afd = context.resources.openRawResourceFd(
                        com.typolock.designsystem.R.raw.sound_clack,
                    )
                    try {
                        player.setDataSource(afd)
                        player.prepare()
                        player.start()
                    } finally {
                        afd.close()
                    }
                }
            },
        )
    }
}
