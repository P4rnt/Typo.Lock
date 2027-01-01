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
import com.typolock.platform.PermissionStatus

/**
 * S03 — Permission Trust Flow. Privacy promise first, then one row per
 * permission with a one-line reason. Prominent disclosure BEFORE the
 * Accessibility settings intent (Play policy). Status auto-refreshes on
 * ON_RESUME. "Not now" always lands in Focus Home (timer-only mode).
 */
@Composable
fun PermissionsPage(
    onFinish: () -> Unit,
    onNotNow: () -> Unit,
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    var status by remember { mutableStateOf(PermissionChecker.checkAll(context)) }
    var showDisclosure by remember { mutableStateOf(false) }
    var showHelp by remember { mutableStateOf(false) }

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
            text = "Blocking ON karne ke liye\n2 permissions chahiye",
            style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.onBackground,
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
                        text = "Hum sirf app ka naam dekhte hain (jaise \"Instagram\"). Screen ka content, messages, passwords — kabhi read nahi.",
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(Spacing.lg))
        PermissionRow(
            icon = ChartColumn,
            name = "Usage Access",
            reason = "Screen-time stats",
            granted = status.usageAccess,
            onAllow = { PermissionIntents.usageAccess(context) },
        )
        PermissionRow(
            icon = Lock,
            name = "Accessibility",
            reason = "Blocked app khulte hi Lock",
            granted = status.accessibility,
            onAllow = { showDisclosure = true },
        )
        PermissionRow(
            icon = Bell,
            name = "Notifications",
            reason = "Reminders (optional)",
            granted = status.notifications,
            onAllow = ::requestNotifications,
        )
        PermissionRow(
            icon = Clock,
            name = "Exact Alarms",
            reason = "Auto-Block event par exact start",
            granted = status.exactAlarms,
            onAllow = { PermissionIntents.exactAlarms(context) },
        )

        Spacer(modifier = Modifier.height(Spacing.md))
        TypoTextButton(
            text = "Ye kyun zaroori hai? (30-sec video)",
            onClick = { showHelp = true },
        )

        Spacer(modifier = Modifier.height(Spacing.lg))
        // Permission grants are optional for first-run navigation. Users can
        // always enter the app in timer-only mode and enable blocking later.
        TypoPrimaryButton(
            onClick = onNotNow,
        ) {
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
            text = if (status.hasBlockingPermissions) "Permissions complete — start app" else "Enable permissions for app blocking",
            onClick = {
                when {
                    !status.usageAccess -> PermissionIntents.usageAccess(context)
                    !status.accessibility -> showDisclosure = true
                    else -> onFinish()
                }
            },
        )
    }

    if (showDisclosure) {
        AlertDialog(
            onDismissRequest = { showDisclosure = false },
            title = { Text("Accessibility permission kyun?") },
            text = {
                Text(
                    "TYPO·LOCK ko blocking ke liye sirf ye pata hona chahiye ki kaunsa app " +
                        "abhi khula hai — sirf app ka naam (package name). Hum screen ka " +
                        "content, messages, photos ya passwords kabhi read, store ya " +
                        "upload nahi karte. Ye sab kuch 100% aapke phone par rehta hai.",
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

    if (showHelp) {
        AlertDialog(
            onDismissRequest = { showHelp = false },
            title = { Text("Kaise ON karein?") },
            text = {
                Text(
                    "1. Allow tap karo — system Settings khulegi.\n" +
                        "2. TYPO·LOCK dhoondho aur toggle ON karo.\n" +
                        "3. Wapas aao — yahan status khud refresh ho jayega.\n" +
                        "Video version Phase 10 mein aayega; abhi ye guide hi kaafi hai.",
                )
            },
            confirmButton = {
                TextButton(onClick = { showHelp = false }) { Text("Samajh gaya") }
            },
        )
    }
}

@Composable
private fun PermissionRow(
    icon: ImageVector,
    name: String,
    reason: String,
    granted: Boolean,
    onAllow: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = Spacing.sm),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(Spacing.md),
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onBackground,
            modifier = Modifier.size(24.dp),
        )
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = name,
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onBackground,
            )
            Text(
                text = reason,
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        if (granted) {
            Icon(
                imageVector = Check,
                contentDescription = "$name granted",
                tint = androidx.compose.ui.graphics.Color(0xFF2E7D32),
            )
        } else {
            TextButton(onClick = onAllow) { Text("Allow") }
        }
    }
}
