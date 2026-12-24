package com.typolock.feature.profile

import android.content.Intent
import android.widget.Toast
import androidx.compose.animation.core.Animatable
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.FileProvider
import com.typolock.data.profile.ShareCardRenderer
import com.typolock.designsystem.component.BentoCard
import com.typolock.designsystem.icons.ArrowLeft
import com.typolock.designsystem.icons.Building
import com.typolock.designsystem.icons.ChartColumn
import com.typolock.designsystem.icons.Clock
import com.typolock.designsystem.icons.Flame
import com.typolock.designsystem.icons.LifeBuoy
import com.typolock.designsystem.icons.PenLine
import com.typolock.designsystem.icons.Pencil
import com.typolock.designsystem.icons.Settings
import com.typolock.designsystem.icons.Share2
import com.typolock.designsystem.icons.ShieldCheck
import com.typolock.designsystem.theme.JetBrainsMono
import com.typolock.designsystem.theme.SignalOrange
import com.typolock.designsystem.theme.Spacing
import com.typolock.domain.profile.StatsCalculator
import com.typolock.domain.profile.TowerFloor
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale
import kotlin.math.roundToInt

/**
 * S15 — Profile & Tower (Phase 10). Identity with level badge, tower
 * hero (floors stack in with a 40ms stagger, share → 9:16 story card),
 * 2×2 stats bento with a one-time 600ms count-up, and the backup card
 * that appears after the third session.
 */
@Composable
fun ProfileScreen(
    viewModel: ProfileViewModel,
    onBack: () -> Unit,
    onOpenSettings: () -> Unit,
) {
    val state by viewModel.state.collectAsState()
    val stats = state.stats
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var showNameDialog by remember { mutableStateOf(false) }
    var showInsights by remember { mutableStateOf(false) }
    var nameDraft by remember { mutableStateOf("") }

    val countAnim = remember { Animatable(0f) }
    LaunchedEffect(Unit) { countAnim.animateTo(1f, tween(600)) }

    fun shareIntent(file: java.io.File, mimeType: String, chooser: String) {
        val uri = FileProvider.getUriForFile(
            context,
            "${context.packageName}.fileprovider",
            file,
        )
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = mimeType
            putExtra(Intent.EXTRA_STREAM, uri)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        context.startActivity(Intent.createChooser(intent, chooser))
    }

    fun shareTowerCard() {
        runCatching {
            val file = ShareCardRenderer.writeShareCard(
                context = context,
                name = stats.userName.ifBlank { "Focus Yodha" },
                levelLabel = stats.level.displayName,
                floors = stats.floors,
                hoursSavedLabel = stats.hoursSaved,
                bestStreakDays = stats.bestStreakDays,
                wordsTyped = stats.wordsTyped,
            )
            shareIntent(file, "image/png", "Tower share karo")
        }.onFailure {
            Toast.makeText(context, "Share nahi hua", Toast.LENGTH_SHORT).show()
        }
    }

    fun exportBackup() {
        scope.launch {
            runCatching {
                val file = viewModel.exportBackupFile()
                shareIntent(file, "application/json", "Backup share karo")
            }.onFailure {
                Toast.makeText(context, "Backup nahi bana", Toast.LENGTH_SHORT).show()
            }
        }
    }

    if (showInsights) {
        InsightsScreen(viewModel = viewModel, onBack = { showInsights = false })
        return
    }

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
                text = "PROFILE & TOWER",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.weight(1f),
            )
            IconButton(onClick = { showInsights = true }) {
                Icon(ChartColumn, contentDescription = "Insights")
            }
            IconButton(onClick = onOpenSettings) {
                Icon(Settings, contentDescription = "Settings")
            }
        }

        // Identity card: avatar, name, level badge, weekly hours, progress.
        BentoCard(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = Spacing.xl),
        ) {
            Column {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(56.dp)
                            .clip(CircleShape)
                            .background(SignalOrange),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = StatsCalculator.initialsOf(stats.userName),
                            color = Color.White,
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                        )
                    }
                    Spacer(Modifier.width(Spacing.lg))
                    Column(modifier = Modifier.weight(1f)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = stats.userName.ifBlank { "Focus Yodha" },
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                modifier = Modifier.weight(1f, fill = false),
                            )
                            IconButton(
                                onClick = {
                                    nameDraft = stats.userName
                                    showNameDialog = true
                                },
                                modifier = Modifier.size(48.dp),
                            ) {
                                Icon(
                                    Pencil,
                                    contentDescription = "Naam badlo",
                                    modifier = Modifier.size(18.dp),
                                )
                            }
                        }
                        Text(
                            text = "${stats.weeklyHoursSaved} hrs saved is hafte",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    Column(horizontalAlignment = Alignment.End) {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(50))
                                .border(1.dp, SignalOrange, RoundedCornerShape(50))
                                .padding(horizontal = Spacing.md, vertical = Spacing.xs),
                        ) {
                            Text(
                                text = stats.level.displayName.uppercase(Locale.US),
                                color = SignalOrange,
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                            )
                        }
                        Spacer(Modifier.height(Spacing.xs))
                        Text(
                            text = "${stats.floors} floors",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontFamily = JetBrainsMono,
                            ),
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
                Spacer(Modifier.height(Spacing.lg))
                if (stats.floorsToNextLevel != null) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(8.dp)
                            .clip(RoundedCornerShape(50))
                            .background(MaterialTheme.colorScheme.surfaceVariant),
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth(stats.progressToNextLevel.coerceAtLeast(0.02f))
                                .height(8.dp)
                                .clip(RoundedCornerShape(50))
                                .background(SignalOrange),
                        )
                    }
                    Spacer(Modifier.height(Spacing.sm))
                    Text(
                        text = "Agla level tak ${stats.floorsToNextLevel} floors",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                } else {
                    Text(
                        text = "Sabse uncha level — Zen Master",
                        style = MaterialTheme.typography.labelSmall,
                        color = SignalOrange,
                    )
                }
            }
        }

        Spacer(Modifier.height(Spacing.lg))

        // Tower hero card.
        BentoCard(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = Spacing.xl),
        ) {
            Column {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = "TOWER",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.weight(1f),
                    )
                    Text(
                        text = "${stats.floors} floors",
                        style = MaterialTheme.typography.labelMedium.copy(
                            fontFamily = JetBrainsMono,
                        ),
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    IconButton(onClick = { shareTowerCard() }) {
                        Icon(
                            Share2,
                            contentDescription = "Tower share karo",
                            tint = SignalOrange,
                        )
                    }
                }
                Spacer(Modifier.height(Spacing.md))
                TowerVisual(floors = state.floors)
            }
        }

        Spacer(Modifier.height(Spacing.lg))

        // Stats bento 2×2 with one-time count-up.
        val targetHours = stats.hoursSaved.toDoubleOrNull() ?: 0.0
        Column(
            modifier = Modifier.padding(horizontal = Spacing.xl),
            verticalArrangement = Arrangement.spacedBy(Spacing.md),
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(Spacing.md)) {
                StatTile(
                    icon = Clock,
                    label = "Hours saved",
                    value = String.format(
                        Locale.US,
                        "%.1f",
                        targetHours * countAnim.value,
                    ),
                    modifier = Modifier.weight(1f),
                )
                StatTile(
                    icon = LifeBuoy,
                    label = "Parachutes left",
                    value = "${stats.parachutesLeft} / ${stats.parachutesPerMonth}",
                    modifier = Modifier.weight(1f),
                )
            }
            Row(horizontalArrangement = Arrangement.spacedBy(Spacing.md)) {
                StatTile(
                    icon = Flame,
                    label = "Best streak",
                    value = "${(stats.bestStreakDays * countAnim.value).roundToInt()} din",
                    modifier = Modifier.weight(1f),
                )
                StatTile(
                    icon = PenLine,
                    label = "Words typed",
                    value = String.format(
                        Locale.US,
                        "%,d",
                        (stats.wordsTyped * countAnim.value).roundToInt(),
                    ),
                    modifier = Modifier.weight(1f),
                )
            }
        }

        // Backup card — the "apni streak safe rakho" soft prompt (3+ sessions).
        if (stats.floors >= 3) {
            Spacer(Modifier.height(Spacing.lg))
            BentoCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = Spacing.xl),
            ) {
                Row(verticalAlignment = Alignment.Top) {
                    Icon(
                        ShieldCheck,
                        contentDescription = null,
                        tint = SignalOrange,
                        modifier = Modifier.size(28.dp),
                    )
                    Spacer(Modifier.width(Spacing.md))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Apni streak safe rakho",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold,
                        )
                        Spacer(Modifier.height(Spacing.sm))
                        Text(
                            text = "Poori progress ka JSON backup kabhi bhi export kar sakte ho.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        TextButton(onClick = { exportBackup() }) {
                            Text("Backup export karo")
                        }
                    }
                }
            }
        }

        Spacer(Modifier.height(Spacing.xl))
    }

    if (showNameDialog) {
        AlertDialog(
            onDismissRequest = { showNameDialog = false },
            title = { Text("Apna naam") },
            text = {
                OutlinedTextField(
                    value = nameDraft,
                    onValueChange = { nameDraft = it },
                    singleLine = true,
                    placeholder = { Text("Naam likho") },
                    modifier = Modifier.fillMaxWidth(),
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        viewModel.saveName(nameDraft)
                        showNameDialog = false
                    },
                ) {
                    Text("Save karo")
                }
            },
            dismissButton = {
                TextButton(onClick = { showNameDialog = false }) { Text("Cancel") }
            },
        )
    }
}

/** Stacked floors, revealed oldest-first with a 40ms stagger on enter. */
@Composable
private fun TowerVisual(floors: List<TowerFloor>) {
    if (floors.isEmpty()) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = Spacing.xl),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Icon(
                Building,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(40.dp),
            )
            Spacer(Modifier.height(Spacing.md))
            Text(
                text = "Pehli floor tab banti hai jab pehla session complete hoga.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
            )
        }
        return
    }

    var revealed by remember(floors.size) { mutableIntStateOf(0) }
    LaunchedEffect(floors.size) {
        revealed = 0
        val stepMs = if (floors.size > 40) 15L else 40L
        while (revealed < floors.size) {
            revealed++
            delay(stepMs)
        }
    }

    val window = floors.takeLast(14)
    val windowStart = floors.size - window.size
    val zone = ZoneId.systemDefault()
    val dateFormatter = DateTimeFormatter.ofPattern("d MMM")

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .height(250.dp),
        verticalArrangement = Arrangement.Bottom,
    ) {
        if (floors.size > window.size) {
            Text(
                text = "+${floors.size - window.size} purani floors",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(bottom = Spacing.sm),
            )
        }
        window.forEachIndexed { index, floor ->
            val globalIndex = windowStart + index
            if (globalIndex < revealed) {
                val isNewest = globalIndex == floors.lastIndex
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 2.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = "#${floor.id}",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontFamily = JetBrainsMono,
                            fontSize = 10.sp,
                        ),
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.width(44.dp),
                    )
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(14.dp)
                            .clip(RoundedCornerShape(6.dp))
                            .background(
                                if (isNewest) {
                                    SignalOrange
                                } else {
                                    MaterialTheme.colorScheme.surfaceVariant
                                },
                            ),
                    )
                    if (isNewest) {
                        Spacer(Modifier.width(Spacing.sm))
                        Text(
                            text = Instant.ofEpochMilli(floor.builtAtEpochMs)
                                .atZone(zone)
                                .format(dateFormatter),
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontFamily = JetBrainsMono,
                                fontSize = 10.sp,
                            ),
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun StatTile(
    icon: ImageVector,
    label: String,
    value: String,
    modifier: Modifier = Modifier,
) {
    BentoCard(modifier = modifier) {
        Column {
            Icon(
                icon,
                contentDescription = null,
                tint = SignalOrange,
                modifier = Modifier.size(22.dp),
            )
            Spacer(Modifier.height(Spacing.sm))
            Text(
                text = value,
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold,
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}
