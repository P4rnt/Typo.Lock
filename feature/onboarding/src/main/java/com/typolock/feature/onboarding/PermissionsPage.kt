package com.typolock.feature.onboarding

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.ActivityResultLauncher
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import com.typolock.designsystem.component.TypoPrimaryButton
import com.typolock.designsystem.component.TypoTextButton
import com.typolock.designsystem.component.VideoGuideDialog
import com.typolock.designsystem.icons.Bell
import com.typolock.designsystem.icons.ChartColumn
import com.typolock.designsystem.icons.Check
import com.typolock.designsystem.icons.Clock
import com.typolock.designsystem.icons.Lock
import com.typolock.designsystem.icons.ShieldCheck
import com.typolock.designsystem.theme.Radii
import com.typolock.designsystem.theme.Spacing
import com.typolock.platform.PermissionChecker
import com.typolock.platform.PermissionIntents

/**
 * Permission trust flow with an explicit required/optional split.
 * Blocking needs Accessibility only. Usage Access is optional for stats;
 * notifications and exact alarms are optional for reminders/Auto-Block.
 * Timer, notes, habits and planner remain available when any permission
 * is denied or incomplete.
 */
@Composable
fun PermissionsPage(
    onFinish: () -> Unit,
    onNotNow: () -> Unit,
    guideVideoResId: Int = 0,
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    var status by remember { mutableStateOf(PermissionChecker.checkAll(context)) }
    var showDisclosure by remember { mutableStateOf(false) }
    var showGuide by remember { mutableStateOf(false) }

    fun refresh() {
        status = PermissionChecker.checkAll(context)
    }

    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) refresh()
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    val notificationLauncher: ActivityResultLauncher<String> = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission(),
    ) { refresh() }

    fun requestNotifications() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS)
            != PackageManager.PERMISSION_GRANTED
        ) {
            notificationLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        } else {
            PermissionIntents.notifications(context)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = Spacing.xl, vertical = Spacing.md),
    ) {
        Text(
            text = "Blocking ke liye\n1 access chahiye",
            style = MaterialTheme.typography.headlineSmall,
            color = MaterialTheme.colorScheme.onBackground,
        )
        Spacer(modifier = Modifier.height(Spacing.sm))
        Text(
            text = "Timer, notes, habits aur planner bina permission ke bhi kaam karenge. Blocking sirf Accessibility access ke saath ON hogi.",
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Spacer(modifier = Modifier.height(Spacing.lg))

        // Privacy promise — always on top.
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(Radii.card),
            color = MaterialTheme.colorScheme.primary.copy(alpha = 0.08f),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.35f)),
        ) {
            Row(
                modifier = Modifier.padding(Spacing.lg),
                horizontalArrangement = Arrangement.spacedBy(Spacing.md),
            ) {
                Icon(
                    imageVector = ShieldCheck,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(28.dp),
                )
                Column {
                    Text(
                        text = "100% On-Device",
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onBackground,
                    )
                    Text(
                        text = "Blocker sirf foreground app ka package name use karta hai. Screen ka content, messages, passwords — kabhi read, store ya upload nahi.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(Spacing.xl))
        SectionLabel("ACCESS STATUS")
        Spacer(modifier = Modifier.height(Spacing.sm))
        PermissionRow(
            icon = ChartColumn,
            name = "Usage Access",
            reason = "Screen-time stats aur insights ke liye app activity. Blocking ke liye zaroori nahi.",
            granted = status.usageAccess,
            required = false,
            onAllow = { PermissionIntents.usageAccess(context) },
        )
        Spacer(modifier = Modifier.height(Spacing.sm))
        PermissionRow(
            icon = Lock,
            name = "Accessibility",
            reason = "Blocklisted app khulte hi Lock / Friction Pause dikhe.",
            granted = status.accessibility,
            required = true,
            onAllow = { showDisclosure = true },
        )

        Spacer(modifier = Modifier.height(Spacing.xl))
        SectionLabel("OPTIONAL · JEE AUR KARNA")
        Spacer(modifier = Modifier.height(Spacing.sm))
        PermissionRow(
            icon = Bell,
            name = "Notifications",
            reason = "Focus reminders. Iske bina timer bhi chalega.",
            granted = status.notifications,
            required = false,
            onAllow = ::requestNotifications,
        )
        Spacer(modifier = Modifier.height(Spacing.sm))
        PermissionRow(
            icon = Clock,
            name = "Exact Alarms",
            reason = "Planner Auto-Block ka exact start. Baaki features optional.",
            granted = status.exactAlarms,
            required = false,
            onAllow = { PermissionIntents.exactAlarms(context) },
        )

        if (!status.hasBlockingPermissions) {
            Spacer(modifier = Modifier.height(Spacing.lg))
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(Radii.card),
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.35f)),
            ) {
                Column(modifier = Modifier.padding(Spacing.lg)) {
                    Text(
                        text = "Abhi blocking OFF hai",
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onBackground,
                    )
                    Spacer(modifier = Modifier.height(Spacing.xs))
                    Text(
                        text = "Sirf timer ke saath continue kar sakte ho. Notes, habits aur planner bhi available rahenge; koi app secretly lock nahi hogi.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(Spacing.md))
        TypoTextButton(
            text = "15-sec guide + quick steps",
            onClick = { showGuide = true },
        )

        Spacer(modifier = Modifier.height(Spacing.lg))
        if (status.hasBlockingPermissions) {
            TypoPrimaryButton(onClick = onFinish) {
                Text("Let's go")
            }
        } else {
            // Keep the explicit timer-only continuation from main, while
            // leaving a separate, visible path to enable blocking.
            TypoPrimaryButton(onClick = onNotNow) {
                Text("Continue without permissions")
            }
            Spacer(modifier = Modifier.height(Spacing.xs))
            Text(
                text = "Timer aur notes abhi use kar sakte ho. App ke Settings se blocking baad mein enable kar lena.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(modifier = Modifier.height(Spacing.sm))
            TypoTextButton(
                text = "Enable permissions for app blocking",
                onClick = {
                    // Usage Access is optional (stats only). Do not send users
                    // there before the actual blocker permission.
                    if (!status.accessibility) {
                        showDisclosure = true
                    } else {
                        onFinish()
                    }
                },
            )
        }
    }

    if (showDisclosure) {
        AlertDialog(
            onDismissRequest = { showDisclosure = false },
            title = { Text("Accessibility permission kyun?") },
            text = {
                Text(
                    "Blocking ke liye TYPO·LOCK ko foreground app ka package name janna hota hai. " +
                        "Hum screen ka content, messages, photos ya passwords read, store ya upload nahi karte. " +
                        "Sab kuch 100% aapke phone par rehta hai.",
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    showDisclosure = false
                    PermissionIntents.accessibility(context)
                }) { Text("Settings kholo") }
            },
            dismissButton = {
                TextButton(onClick = { showDisclosure = false }) { Text("Cancel") }
            },
        )
    }

    if (showGuide) {
        VideoGuideDialog(
            title = "Blocking kaise ON karein?",
            steps = listOf(
                "Allow tap karo — system Settings khulegi.",
                "TYPO·LOCK dhoondho aur required access ON karo.",
                "Wapas Typo.Lock mein aao — status khud refresh hoga.",
                "Accessibility ON hone par blocking chalegi; warna sirf timer use kar sakte ho.",
            ),
            videoResId = guideVideoResId,
            onDismiss = { showGuide = false },
        )
    }
}

@Composable
private fun SectionLabel(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.labelLarge,
        color = MaterialTheme.colorScheme.primary,
    )
}

@Composable
private fun PermissionRow(
    icon: ImageVector,
    name: String,
    reason: String,
    granted: Boolean,
    required: Boolean,
    onAllow: () -> Unit,
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(Radii.card),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f),
        border = BorderStroke(
            1.dp,
            if (granted) MaterialTheme.colorScheme.primary.copy(alpha = 0.45f)
            else MaterialTheme.colorScheme.outline.copy(alpha = 0.3f),
        ),
    ) {
        Column(modifier = Modifier.padding(Spacing.lg)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(Spacing.md),
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = if (granted) MaterialTheme.colorScheme.primary
                    else MaterialTheme.colorScheme.onBackground,
                    modifier = Modifier.size(24.dp),
                )
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = name,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onBackground,
                    )
                    Text(
                        text = reason,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                if (granted) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(Spacing.xs),
                    ) {
                        Icon(
                            imageVector = Check,
                            contentDescription = "$name granted",
                            tint = MaterialTheme.colorScheme.primary,
                        )
                        Text(
                            text = "ON",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.primary,
                        )
                    }
                } else {
                    TextButton(onClick = onAllow) { Text("Allow") }
                }
            }
            if (required && !granted) {
                Spacer(modifier = Modifier.height(Spacing.xs))
                Text(
                    text = "Blocking ke liye zaroori",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}
