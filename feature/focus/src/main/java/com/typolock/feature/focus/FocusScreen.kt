package com.typolock.feature.focus

import android.view.HapticFeedbackConstants
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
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
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.typolock.platform.Haptics
import com.typolock.platform.PermissionChecker
import com.typolock.platform.PermissionIntents
import com.typolock.designsystem.component.AppTopBar
import com.typolock.feature.blocker.LockActivity
import com.typolock.designsystem.component.BentoCard
import com.typolock.designsystem.component.RotaryDial
import com.typolock.designsystem.component.StreakPill
import com.typolock.designsystem.component.TypoChip
import com.typolock.designsystem.component.TypoPrimaryButton
import com.typolock.designsystem.component.TypoTextButton
import com.typolock.designsystem.component.VideoGuideDialog
import com.typolock.designsystem.icons.Building
import com.typolock.designsystem.theme.JetBrainsMono
import com.typolock.designsystem.theme.Spacing
import com.typolock.domain.model.FocusMode
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private enum class FocusSheet { None, Suitcase, Blocklist, Modes, ModeForm }

/**
 * S04 — Focus & Blocker Hub. One dominant action (LOCK PHONE NOW); the
 * dial, presets and mode chips are setup, not competing CTAs. LOCK
 * starts a real session (Phase 6) and opens LockActivity.
 */
@Composable
fun FocusScreen(
    viewModel: FocusViewModel,
    onProfileClick: () -> Unit,
    onTowerClick: () -> Unit,
    onLockClick: () -> Unit = {},
    guideVideoResId: Int = 0,
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val view = LocalView.current
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current

    // Phase 13: permission status refreshes on every resume, so a
    // permission revoked (or granted) in Settings is reflected here.
    var permissionStatus by remember {
        mutableStateOf(PermissionChecker.checkAll(context))
    }
    var showPermissionHelp by remember { mutableStateOf(false) }
    var showGuide by remember { mutableStateOf(false) }
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                permissionStatus = PermissionChecker.checkAll(context)
                viewModel.refreshActiveSession()
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    var sheet by remember { mutableStateOf<FocusSheet>(FocusSheet.None) }
    var editingMode by remember { mutableStateOf<FocusMode?>(null) }

    fun startSession(timerOnly: Boolean = false) {
        viewModel.startLockSession(
            blockingEnabled = permissionStatus.hasBlockingPermissions && !timerOnly,
        ) { session ->
            LockActivity.start(context, "", session.strict)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState()),
    ) {
        AppTopBar(
            title = "FOCUS",
            contextPill = { StreakPill(days = 14) },
            quickActionIcon = Building,
            quickActionDescription = "Tower",
            onQuickAction = onTowerClick,
            onProfileClick = onProfileClick,
        )

        state.activeSession?.let { active ->
            Spacer(modifier = Modifier.height(Spacing.sm))
            BentoCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = Spacing.xl)
                    .clickable { LockActivity.start(context, "", active.strict) },
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "SESSION RUNNING · ${active.modeName}",
                            style = androidx.compose.material3.MaterialTheme.typography.titleMedium,
                        )
                        Text(
                            text = "Timer/lock chalu hai — resume karne ke liye tap karo",
                            style = androidx.compose.material3.MaterialTheme.typography.bodyMedium,
                            color = androidx.compose.material3.MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    Text(
                        text = "RESUME",
                        style = androidx.compose.material3.MaterialTheme.typography.labelLarge,
                        color = androidx.compose.material3.MaterialTheme.colorScheme.primary,
                    )
                }
            }
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = Spacing.xl),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            val endsAt = Date(System.currentTimeMillis() + state.durationMinutes * 60_000L)
            val endsLabel = SimpleDateFormat("h:mm a", Locale.getDefault()).format(endsAt)
            Text(
                text = "Ends $endsLabel · ${state.blocklist.size} apps blocked",
                fontFamily = JetBrainsMono,
                color = androidx.compose.material3.MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(modifier = Modifier.height(Spacing.md))

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(Spacing.sm),
            ) {
                state.modes.forEach { mode ->
                    TypoChip(
                        label = mode.name,
                        selected = mode.id == state.selectedModeId,
                        onClick = { viewModel.onModeSelected(mode.id) },
                    )
                }
                TypoChip(
                    label = "+ Mode",
                    selected = false,
                    onClick = {
                        editingMode = null
                        sheet = FocusSheet.ModeForm
                    },
                )
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End,
            ) {
                TypoTextButton(
                    text = "Manage modes",
                    onClick = { sheet = FocusSheet.Modes },
                )
            }

            Spacer(modifier = Modifier.height(Spacing.md))
            RotaryDial(
                durationMinutes = state.durationMinutes,
                onDurationChange = viewModel::onDurationChange,
                onSnap = { if (Haptics.enabled) view.performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK) },
            )
            Spacer(modifier = Modifier.height(Spacing.lg))
            Row(horizontalArrangement = Arrangement.spacedBy(Spacing.sm)) {
                listOf(25, 45, 60, 90).forEach { minutes ->
                    TypoChip(
                        label = "${minutes}m",
                        selected = minutes == state.durationMinutes,
                        onClick = { viewModel.onDurationChange(minutes) },
                    )
                }
            }

            Spacer(modifier = Modifier.height(Spacing.xl))
            BentoCard(modifier = Modifier.clickable { sheet = FocusSheet.Suitcase }) {
                Column {
                    Text(
                        text = "Suitcase · ${state.allowlist.size} apps allowed",
                        style = androidx.compose.material3.MaterialTheme.typography.titleLarge,
                    )
                    Spacer(modifier = Modifier.height(Spacing.xs))
                    Text(
                        text = if (state.allowlist.isEmpty()) {
                            "Tap to pack your essential apps"
                        } else {
                            state.allowlist.take(3).joinToString(" · ") { it.label }
                        },
                        style = androidx.compose.material3.MaterialTheme.typography.bodyLarge,
                        color = androidx.compose.material3.MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
            Spacer(modifier = Modifier.height(Spacing.md))
            BentoCard(modifier = Modifier.clickable { sheet = FocusSheet.Blocklist }) {
                Column {
                    Text(
                        text = "Blocked · ${state.blocklist.size} apps",
                        style = androidx.compose.material3.MaterialTheme.typography.titleLarge,
                    )
                    Spacer(modifier = Modifier.height(Spacing.xs))
                    Text(
                        text = if (state.blocklist.isEmpty()) {
                            "Tap to choose apps that stay locked"
                        } else {
                            state.blocklist.take(3).joinToString(" · ") { it.label }
                        },
                        style = androidx.compose.material3.MaterialTheme.typography.bodyLarge,
                        color = androidx.compose.material3.MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }

            Spacer(modifier = Modifier.height(Spacing.xl))
            TypoPrimaryButton(
                onClick = {
                    when {
                        state.activeSession != null -> LockActivity.start(
                            context,
                            "",
                            state.activeSession!!.strict,
                        )
                        !permissionStatus.hasBlockingPermissions -> startSession(timerOnly = true)
                        state.blocklist.isEmpty() -> sheet = FocusSheet.Blocklist
                        else -> startSession()
                    }
                },
            ) {
                Text(
                    when {
                        state.activeSession != null -> "RESUME SESSION"
                        !permissionStatus.hasBlockingPermissions -> "START TIMER"
                        state.blocklist.isEmpty() -> "CHOOSE APPS TO BLOCK"
                        else -> "LOCK PHONE NOW"
                    },
                )
            }
            if (permissionStatus.hasBlockingPermissions &&
                state.blocklist.isEmpty() && state.activeSession == null
            ) {
                TypoTextButton(
                    text = "Sirf timer shuru karo",
                    onClick = { startSession(timerOnly = true) },
                )
            }
            Spacer(modifier = Modifier.height(Spacing.lg))

            // Permission denial never removes the basic timer, notes,
            // habits or planner. Blocking stays honestly switched off.
            if (!permissionStatus.hasBlockingPermissions) {
                Text(
                    text = "Blocking permissions OFF hain — session sirf timer-mode mein chalega. Notes, habits aur planner bhi available hain.",
                    style = androidx.compose.material3.MaterialTheme.typography.bodyMedium,
                    color = androidx.compose.material3.MaterialTheme.colorScheme.onSurfaceVariant,
                )
                TypoTextButton(
                    text = "Permission settings",
                    onClick = { showPermissionHelp = true },
                )
            } else if (state.blocklist.isEmpty() && state.activeSession == null) {
                Text(
                    text = "Blocking ke liye pehle ek app select karo. Sirf timer bhi shuru kar sakte ho.",
                    style = androidx.compose.material3.MaterialTheme.typography.bodyMedium,
                    color = androidx.compose.material3.MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            TypoTextButton(
                text = "15-sec guide + quick steps",
                onClick = { showGuide = true },
            )
        }
    }

    if (showPermissionHelp) {
        AlertDialog(
            onDismissRequest = { showPermissionHelp = false },
            title = { Text("Blocking permission kyun?") },
            text = {
                Text(
                    if (!permissionStatus.usageAccess) {
                        "TYPO·LOCK ko ye pata hona chahiye ki kaunsa app abhi khula hai, " +
                            "taaki session ke beech blocked apps roke ja sakein. " +
                            "Screen ka content hum kabhi nahi padhte — sab kuch 100% phone par rehta hai."
                    } else {
                        "Accessibility service TYPO·LOCK ko sirf khule hue app ka naam (package name) " +
                            "bata sakta hai. Hum screen content, messages ya passwords kabhi read, " +
                            "store ya upload nahi karte — ye sab phone par hi rehta hai."
                    },
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        showPermissionHelp = false
                        if (!permissionStatus.usageAccess) {
                            PermissionIntents.usageAccess(context)
                        } else {
                            PermissionIntents.accessibility(context)
                        }
                    },
                ) { Text("Settings kholo") }
            },
            dismissButton = {
                TextButton(onClick = { showPermissionHelp = false }) { Text("Cancel") }
            },
        )
    }

    if (showGuide) {
        VideoGuideDialog(
            title = "Blocking kaise ON karein?",
            steps = listOf(
                "Allowed apps ke liye Suitcase, blocked apps ke liye Blocklist use karo.",
                "Usage Access aur Accessibility ON karein — dono required hain.",
                "Wapas Focus mein aao; status refresh hone ke baad LOCK PHONE NOW use karo.",
                "Permission na ho to START TIMER use karo; notes, habits aur planner phir bhi kaam karenge.",
            ),
            videoResId = guideVideoResId,
            onDismiss = { showGuide = false },
        )
    }

    when (sheet) {
        FocusSheet.Suitcase -> AppPickerSheet(
            title = "PACK YOUR SUITCASE",
            subtitle = "Sirf ye apps session mein khulengi. Max 5.",
            apps = state.installedApps,
            initialSelected = state.allowlist,
            maxItems = AllowlistRules.MAX,
            doneLabel = "Done",
            onDone = { entries ->
                viewModel.saveAllowlist(entries)
                sheet = FocusSheet.None
            },
            onDismiss = { sheet = FocusSheet.None },
        )
        FocusSheet.Blocklist -> AppPickerSheet(
            title = "BLOCKED APPS",
            subtitle = "Session ke beech ye apps lock rahenge.",
            apps = state.installedApps,
            initialSelected = state.blocklist,
            maxItems = null,
            doneLabel = "Done",
            onDone = { entries ->
                viewModel.saveBlocklist(entries)
                sheet = FocusSheet.None
            },
            onDismiss = { sheet = FocusSheet.None },
        )
        FocusSheet.Modes -> ModeListSheet(
            modes = state.modes,
            onDismiss = { sheet = FocusSheet.None },
            onEdit = { mode ->
                editingMode = mode
                sheet = FocusSheet.ModeForm
            },
            onDelete = { mode -> viewModel.deleteMode(mode.id) },
        )
        FocusSheet.ModeForm -> ModeFormSheet(
            editing = editingMode,
            onDismiss = { sheet = FocusSheet.None },
            onSave = { name, iconKey, duration, strict, friction ->
                if (editingMode == null) {
                    viewModel.createMode(name, iconKey, duration, strict, friction)
                } else {
                    viewModel.updateMode(
                        editingMode!!.copy(
                            name = name,
                            iconKey = iconKey,
                            defaultDurationMin = duration,
                            strictDefault = strict,
                            frictionType = friction,
                        ),
                    )
                }
                sheet = FocusSheet.None
            },
        )
        FocusSheet.None -> Unit
    }
}
