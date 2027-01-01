package com.typolock.designsystem.component

import android.net.Uri
import android.widget.MediaController
import android.widget.VideoView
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import com.typolock.designsystem.theme.Radii
import com.typolock.designsystem.theme.Spacing

/**
 * A trust guide with a real, captioned video and a text equivalent.
 * The text remains visible if a device cannot play the video, so the
 * guide never becomes a reason to get stuck in onboarding.
 */
@Composable
fun VideoGuideDialog(
    title: String,
    steps: List<String>,
    videoResId: Int,
    onDismiss: () -> Unit,
) {
    val context = LocalContext.current
    val videoUri = remember(videoResId, context) {
        if (videoResId == 0) {
            null
        } else {
            Uri.parse("android.resource://${context.packageName}/$videoResId")
        }
    }
    var playbackError by remember(videoUri) { mutableStateOf(false) }
    val player = remember { arrayOfNulls<VideoView>(1) }

    DisposableEffect(videoUri) {
        onDispose {
            player[0]?.stopPlayback()
            player[0] = null
        }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title) },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(Spacing.md),
            ) {
                if (videoUri != null) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(220.dp)
                            .clip(RoundedCornerShape(Radii.card))
                            .background(Color.Black)
                            .semantics { contentDescription = "Permission setup video guide" },
                        contentAlignment = Alignment.Center,
                    ) {
                        AndroidView(
                            modifier = Modifier.fillMaxSize(),
                            factory = { viewContext ->
                                VideoView(viewContext).apply {
                                    player[0] = this
                                    val controls = MediaController(viewContext)
                                    controls.setAnchorView(this)
                                    setMediaController(controls)
                                    setVideoURI(videoUri)
                                    setOnPreparedListener { mediaPlayer ->
                                        mediaPlayer.isLooping = false
                                        start()
                                    }
                                    setOnErrorListener { _, _, _ ->
                                        playbackError = true
                                        true
                                    }
                                }
                            },
                        )
                        if (playbackError) {
                            Text(
                                text = "Video nahi chala. Neeche ke steps follow karo.",
                                color = Color.White,
                                style = MaterialTheme.typography.bodyMedium,
                                modifier = Modifier.padding(Spacing.lg),
                            )
                        }
                    }
                    Text(
                        text = "Short vertical guide · captions included",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }

                steps.forEachIndexed { index, step ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(Spacing.md),
                        verticalAlignment = Alignment.Top,
                    ) {
                        Box(
                            modifier = Modifier
                                .size(28.dp)
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.primary),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(
                                text = (index + 1).toString(),
                                color = MaterialTheme.colorScheme.onPrimary,
                                style = MaterialTheme.typography.labelLarge,
                            )
                        }
                        Text(
                            text = step,
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.weight(1f),
                        )
                    }
                }
                Spacer(modifier = Modifier.height(Spacing.xs))
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) { Text("Samajh gaya") }
        },
    )
}
