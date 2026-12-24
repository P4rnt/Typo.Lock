package com.typolock.feature.profile

import android.content.Intent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import android.os.Build
import android.widget.Toast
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.FileProvider
import com.typolock.designsystem.component.BentoCard
import com.typolock.designsystem.component.TypoSwitch
import com.typolock.designsystem.icons.ArrowLeft
import com.typolock.designsystem.icons.ChevronRight
import com.typolock.designsystem.icons.FileDown
import com.typolock.designsystem.icons.Info
import com.typolock.designsystem.icons.LifeBuoy
import com.typolock.designsystem.icons.Minus
import com.typolock.designsystem.icons.Moon
import com.typolock.designsystem.icons.Plus
import com.typolock.designsystem.icons.ShieldCheck
import com.typolock.designsystem.icons.Smartphone
import com.typolock.designsystem.icons.Sparkles
import com.typolock.designsystem.icons.Trash
import com.typolock.designsystem.icons.Volume2
import com.typolock.designsystem.icons.Wind
import com.typolock.designsystem.icons.Zap
import com.typolock.designsystem.theme.Radii
import com.typolock.designsystem.theme.SignalOrange
import com.typolock.designsystem.theme.Spacing
import com.typolock.designsystem.theme.Wordmark
import com.typolock.domain.export.ImportResult
import com.typolock.domain.model.AppLanguage
import com.typolock.domain.model.FrictionType
import com.typolock.domain.model.SoundPack
import com.typolock.domain.model.ThemeMode
import com.typolock.domain.model.WidgetStyle
import com.typolock.platform.PermissionIntents
import com.typolock.platform.detectBatteryBrand
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File

/**
 * S16 — Settings (Phase 10). Grouped rows: Focus & Blocking · Feel ·
 * Privacy & Data · Help · About. Strict Mode asks for confirmation
 * before enabling; the honesty card states plainly that Strict is a
 * commitment tool, not a lock.
 */
@Composable
fun SettingsScreen(
    viewModel: SettingsViewModel,
    onBack: () -> Unit,
) {
    val settings by viewModel.settings.collectAsState()
    val permissions = viewModel.permissions
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }

    var showStrictDialog by remember { mutableStateOf(false) }
    var showFrictionDialog by remember { mutableStateOf(false) }
    var showThemeDialog by remember { mutableStateOf(false) }
    var showSoundDialog by remember { mutableStateOf(false) }
    var showParachutesDialog by remember { mutableStateOf(false) }
    var parachuteDraft by remember { mutableIntStateOf(settings.parachutesPerMonth) }
    var showPermissionsDialog by remember { mutableStateOf(false) }
    var showDeleteDialog by remember { mutableStateOf(false) }
    var showHelpDialog by remember { mutableStateOf(false) }
    var showWidgetStyleDialog by remember { mutableStateOf(false) }
    var showLanguageDialog by remember { mutableStateOf(false) }
    var showImportConfirm by remember { mutableStateOf(false) }
    var pendingImportText by remember { mutableStateOf<String?>(null) }

    // Phase 14: backup import — pick JSON, confirm destructive replace,
    // then restore via ProfileRepository (FTS rebuild + reschedule inside).
    val importLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.OpenDocument(),
    ) { uri ->
        if (uri != null) {
            scope.launch {
                val text = runCatching {
                    withContext(Dispatchers.IO) {
                        context.contentResolver.openInputStream(uri)
                            ?.bufferedReader()?.use { it.readText() }
                    }
                }.getOrNull()
                if (text.isNullOrBlank()) {
                    Toast.makeText(context, "File padh nahi paye", Toast.LENGTH_LONG).show()
                } else {
                    pendingImportText = text
                    showImportConfirm = true
                }
            }
        }
    }
    var showBatteryGuide by remember { mutableStateOf(false) }

    val detectedBrand = remember {
        detectBatteryBrand(Build.MANUFACTURER, Build.BRAND)
    }

    if (showBatteryGuide) {
        BatteryGuideScreen(onBack = { showBatteryGuide = false })
        return
    }

    LaunchedEffect(Unit) { viewModel.refreshPermissions() }
    LaunchedEffect(showPermissionsDialog) {
        if (showPermissionsDialog) viewModel.refreshPermissions()
    }

    fun shareJsonFile(file: File) {
        val uri = FileProvider.getUriForFile(
            context,
            "${context.packageName}.fileprovider",
            file,
        )
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "application/json"
            putExtra(Intent.EXTRA_STREAM, uri)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        context.startActivity(Intent.createChooser(intent, "Backup share karo"))
    }

    val grantedCore = listOf(
        permissions.usageAccess,
        permissions.accessibility,
        permissions.notifications,
    ).count { it }

    Box(modifier = Modifier.fillMaxSize()) {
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
                    text = "SETTINGS",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                )
            }

            // ── Focus & Blocking ──────────────────────────────────────
            SectionTitle("Focus & Blocking")
            SettingsGroup {
                SettingRow(
                    icon = ShieldCheck,
                    title = "Strict Mode",
                    value = "Session ke beech exit sirf Parachute se",
                    trailing = {
                        TypoSwitch(
                            checked = settings.strictDefault,
                            onCheckedChange = { enabled ->
                                if (enabled) {
                                    showStrictDialog = true
                                } else {
                                    viewModel.setStrict(false)
                                }
                            },
                        )
                    },
                )
                RowDivider()
                SettingRow(
                    icon = Wind,
                    title = "Friction type",
                    value = frictionLabel(settings.frictionType),
                    trailing = { ChevronTrailing() },
                    onClick = { showFrictionDialog = true },
                )
                RowDivider()
                SettingRow(
                    icon = LifeBuoy,
                    title = "Parachutes / month",
                    value = "${settings.parachutesPerMonth} parachutes",
                    trailing = { ChevronTrailing() },
                    onClick = {
                        parachuteDraft = settings.parachutesPerMonth
                        showParachutesDialog = true
                    },
                )
            }

            // Strict honesty card (red tint).
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = Spacing.xl, vertical = Spacing.md),
                shape = RoundedCornerShape(Radii.card),
                color = MaterialTheme.colorScheme.errorContainer,
            ) {
                Row(
                    modifier = Modifier.padding(Spacing.lg),
                    verticalAlignment = Alignment.Top,
                ) {
                    Icon(
                        Info,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onErrorContainer,
                        modifier = Modifier.size(22.dp),
                    )
                    Spacer(Modifier.width(Spacing.md))
                    Text(
                        text = "Strict Mode commitment tool hai — phone unlock karke app band karna hamesha mumkin hai. Emergency calls hamesha kaam karengi.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onErrorContainer,
                    )
                }
            }

            // ── Feel ──────────────────────────────────────────────────
            SectionTitle("Feel")
            SettingsGroup {
                SettingRow(
                    icon = Volume2,
                    title = "Typewriter sound",
                    value = "${soundPackLabel(settings.soundPack)} · " +
                        if (settings.soundEnabled) "ON" else "OFF",
                    trailing = { ChevronTrailing() },
                    onClick = { showSoundDialog = true },
                )
                RowDivider()
                SettingRow(
                    icon = Zap,
                    title = "Haptics",
                    value = "Keys par halka sa feel",
                    trailing = {
                        TypoSwitch(
                            checked = settings.hapticsEnabled,
                            onCheckedChange = viewModel::setHaptics,
                        )
                    },
                )
                RowDivider()
                SettingRow(
                    icon = Moon,
                    title = "Theme",
                    value = themeLabel(settings.themeMode),
                    trailing = { ChevronTrailing() },
                    onClick = { showThemeDialog = true },
                )
                RowDivider()
                SettingRow(
                    icon = Sparkles,
                    title = "Widget style",
                    value = widgetStyleLabel(settings.widgetStyle),
                    trailing = { ChevronTrailing() },
                    onClick = { showWidgetStyleDialog = true },
                )
                RowDivider()
                SettingRow(
                    icon = Info,
                    title = "Language",
                    value = languageLabel(settings.language),
                    trailing = { ChevronTrailing() },
                    onClick = { showLanguageDialog = true },
                )
            }

            // ── Privacy & Data ────────────────────────────────────────
            SectionTitle("Privacy & Data")
            SettingsGroup {
                SettingRow(
                    icon = Smartphone,
                    title = "Permissions",
                    value = "$grantedCore of 3 granted",
                    trailing = { ChevronTrailing() },
                    onClick = { showPermissionsDialog = true },
                )
                RowDivider()
                SettingRow(
                    icon = Zap,
                    title = "Battery & autostart guide",
                    value = "${detectedBrand.displayName} par Auto-Block sahi rakho",
                    trailing = { ChevronTrailing() },
                    onClick = { showBatteryGuide = true },
                )
                RowDivider()
                SettingRow(
                    icon = FileDown,
                    title = "Export all data",
                    value = "JSON backup download karo",
                    trailing = { ChevronTrailing() },
                    onClick = {
                        scope.launch {
                            runCatching {
                                shareJsonFile(viewModel.exportBackupFile())
                            }.onFailure {
                                Toast.makeText(
                                    context,
                                    "Backup nahi bana",
                                    Toast.LENGTH_SHORT,
                                ).show()
                            }
                        }
                    },
                )
                RowDivider()
                SettingRow(
                    icon = FileDown,
                    title = "Import backup",
                    value = "JSON backup se restore (replace)",
                    onClick = { importLauncher.launch(arrayOf("application/json")) },
                    trailing = {},
                )
                RowDivider()
                SettingRow(
                    icon = Trash,
                    iconTint = MaterialTheme.colorScheme.error,
                    title = "Delete everything",
                    value = "Sab data hamesha ke liye mitao",
                    danger = true,
                    trailing = { ChevronTrailing() },
                    onClick = { showDeleteDialog = true },
                )
            }

            // ── Help ──────────────────────────────────────────────────
            SectionTitle("Help")
            SettingsGroup {
                SettingRow(
                    icon = Info,
                    title = "Blocking kaise kaam karta hai?",
                    trailing = { ChevronTrailing() },
                    onClick = { showHelpDialog = true },
                )
            }

            // ── About ─────────────────────────────────────────────────
            SectionTitle("About")
            SettingsGroup {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = Spacing.lg),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Wordmark(fontSize = 26.sp)
                    Spacer(Modifier.height(Spacing.md))
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = SignalOrange.copy(alpha = 0.12f),
                    ) {
                        Text(
                            text = "Version ${appVersionName(context)}",
                            style = MaterialTheme.typography.labelMedium,
                            color = SignalOrange,
                            modifier = Modifier.padding(
                                horizontal = Spacing.md,
                                vertical = Spacing.xs,
                            ),
                        )
                    }
                    Spacer(Modifier.height(Spacing.sm))
                    Text(
                        text = "Analog Tactile Minimalism",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }

            Spacer(Modifier.height(Spacing.xl))
        }

        SnackbarHost(
            hostState = snackbarHostState,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(Spacing.xl),
        )
    }

    if (showStrictDialog) {
        AlertDialog(
            onDismissRequest = { showStrictDialog = false },
            title = { Text("Strict Mode ON karein?") },
            text = {
                Text(
                    "Session ke beech exit sirf Parachute (3-second hold) se hoga. " +
                        "Yeh commitment tool hai, taala nahi — phone hamesha tumhare haath mein rahega.",
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        viewModel.setStrict(true)
                        showStrictDialog = false
                    },
                ) { Text("ON karo") }
            },
            dismissButton = {
                TextButton(onClick = { showStrictDialog = false }) { Text("Rehne do") }
            },
        )
    }

    if (showFrictionDialog) {
        ChoiceDialog(
            title = "Friction type",
            options = listOf(
                "Breathing" to (settings.frictionType == FrictionType.BREATHING),
                "Math" to (settings.frictionType == FrictionType.MATH),
            ),
            onPick = { index ->
                viewModel.setFrictionType(FrictionType.entries[index])
                showFrictionDialog = false
            },
            onDismiss = { showFrictionDialog = false },
        )
    }

    if (showThemeDialog) {
        ChoiceDialog(
            title = "Theme",
            options = ThemeMode.entries.map { mode ->
                themeLabel(mode) to (settings.themeMode == mode)
            },
            onPick = { index ->
                viewModel.setThemeMode(ThemeMode.entries[index])
                showThemeDialog = false
            },
            onDismiss = { showThemeDialog = false },
        )
    }

    if (showSoundDialog) {
        AlertDialog(
            onDismissRequest = { showSoundDialog = false },
            title = { Text("Typewriter sound") },
            text = {
                Column {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = Spacing.sm),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = "Sound ON",
                            style = MaterialTheme.typography.titleSmall,
                            modifier = Modifier.weight(1f),
                        )
                        TypoSwitch(
                            checked = settings.soundEnabled,
                            onCheckedChange = viewModel::setSoundEnabled,
                        )
                    }
                    SoundPack.entries.forEach { pack ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { viewModel.setSoundPack(pack) }
                                .padding(vertical = Spacing.sm),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            RadioButton(
                                selected = settings.soundPack == pack,
                                onClick = { viewModel.setSoundPack(pack) },
                            )
                            Spacer(Modifier.width(Spacing.md))
                            Text(soundPackLabel(pack))
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showSoundDialog = false }) { Text("Theek hai") }
            },
        )
    }

    if (showWidgetStyleDialog) {
        ChoiceDialog(
            title = "Widget style",
            options = WidgetStyle.entries.map { style ->
                widgetStyleLabel(style) to (settings.widgetStyle == style)
            },
            onPick = { index ->
                viewModel.setWidgetStyle(WidgetStyle.entries[index])
                showWidgetStyleDialog = false
            },
            onDismiss = { showWidgetStyleDialog = false },
        )
    }

    if (showLanguageDialog) {
        ChoiceDialog(
            title = "Language",
            options = AppLanguage.entries.map { lang ->
                languageLabel(lang) to (settings.language == lang)
            },
            onPick = { index ->
                viewModel.setLanguage(AppLanguage.entries[index])
                showLanguageDialog = false
            },
            onDismiss = { showLanguageDialog = false },
        )
    }

    if (showParachutesDialog) {
        AlertDialog(
            onDismissRequest = { showParachutesDialog = false },
            title = { Text("Parachutes per month") },
            text = {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = "Har mahine itni baar session beech mein parachute se nikal sakte ho.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Spacer(Modifier.height(Spacing.lg))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(
                            onClick = {
                                parachuteDraft =
                                    (parachuteDraft - 1).coerceAtLeast(1)
                            },
                            enabled = parachuteDraft > 1,
                        ) {
                            Icon(Minus, contentDescription = "Kam karo")
                        }
                        Text(
                            text = parachuteDraft.toString(),
                            style = MaterialTheme.typography.headlineLarge,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.width(64.dp),
                        )
                        IconButton(
                            onClick = {
                                parachuteDraft =
                                    (parachuteDraft + 1).coerceAtMost(5)
                            },
                            enabled = parachuteDraft < 5,
                        ) {
                            Icon(Plus, contentDescription = "Badhao")
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        viewModel.setParachutesPerMonth(parachuteDraft)
                        showParachutesDialog = false
                    },
                ) { Text("Save karo") }
            },
            dismissButton = {
                TextButton(onClick = { showParachutesDialog = false }) {
                    Text("Cancel")
                }
            },
        )
    }

    if (showPermissionsDialog) {
        AlertDialog(
            onDismissRequest = { showPermissionsDialog = false },
            title = { Text("Permissions") },
            text = {
                Column {
                    PermissionRow(
                        label = "Usage access",
                        granted = permissions.usageAccess,
                        onRequest = { PermissionIntents.usageAccess(context) },
                    )
                    PermissionRow(
                        label = "Accessibility service",
                        granted = permissions.accessibility,
                        onRequest = { PermissionIntents.accessibility(context) },
                    )
                    PermissionRow(
                        label = "Notifications",
                        granted = permissions.notifications,
                        onRequest = { PermissionIntents.notifications(context) },
                    )
                    PermissionRow(
                        label = "Exact alarms (Auto-Block)",
                        granted = permissions.exactAlarms,
                        onRequest = { PermissionIntents.exactAlarms(context) },
                    )
                }
            },
            confirmButton = {
                TextButton(onClick = { showPermissionsDialog = false }) {
                    Text("Band karo")
                }
            },
        )
    }

    if (showImportConfirm) {
        AlertDialog(
            onDismissRequest = {
                showImportConfirm = false
                pendingImportText = null
            },
            title = { Text("Backup import karein?") },
            text = {
                Text(
                    "Import current saara data REPLACE kar dega — " +
                        "notes, habits, sessions, planner sab backup wala ho jayega. " +
                        "Ye undo nahi hoga. Pehle chaaho to Export se current backup le lo.",
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        showImportConfirm = false
                        val text = pendingImportText
                        pendingImportText = null
                        if (text != null) {
                            scope.launch {
                                val result = viewModel.importBackup(text)
                                val message = when (result) {
                                    is ImportResult.Success ->
                                        "Import ho gaya · ${result.recordCount} records restore"
                                    is ImportResult.Failure ->
                                        "Import fail: ${result.reason}"
                                }
                                Toast.makeText(context, message, Toast.LENGTH_LONG).show()
                            }
                        }
                    },
                ) { Text("Import karo") }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        showImportConfirm = false
                        pendingImportText = null
                    },
                ) { Text("Rehne do") }
            },
        )
    }

    if (showDeleteDialog) {
        AlertDialog(
            onDismissRequest = { showDeleteDialog = false },
            title = { Text("Sab data delete karein?") },
            text = {
                Text(
                    "Notes, habits, sessions aur tower — sab hamesha ke liye ud jayega. " +
                        "Yeh wapas nahi aayega. Pakka?",
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        showDeleteDialog = false
                        viewModel.deleteEverything {
                            scope.launch {
                                snackbarHostState.showSnackbar("Sab data delete ho gaya")
                            }
                        }
                    },
                ) {
                    Text(
                        text = "Delete karo",
                        color = MaterialTheme.colorScheme.error,
                    )
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteDialog = false }) { Text("Cancel") }
            },
        )
    }

    if (showHelpDialog) {
        AlertDialog(
            onDismissRequest = { showHelpDialog = false },
            title = { Text("Blocking kaise kaam karta hai?") },
            text = {
                Text(
                    "Session chalte hi blocklist ke apps Lock screen dikhate hain. " +
                        "Non-strict mein friction pause — saans ya chhota hisaab — ke baad 5-second " +
                        "intezaar. Har mahine parachutes milte hain emergency exit ke liye. " +
                        "Strict Mode commitment tool hai, taala nahi: phone hamesha tumhara hai, " +
                        "aur emergency calls kabhi block nahi hote.",
                )
            },
            confirmButton = {
                TextButton(onClick = { showHelpDialog = false }) { Text("Samajh gaya") }
            },
        )
    }
}

@Composable
private fun SectionTitle(text: String) {
    Text(
        text = text.uppercase(),
        style = MaterialTheme.typography.labelMedium,
        fontWeight = FontWeight.Bold,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = Modifier.padding(
            horizontal = Spacing.xl,
            vertical = Spacing.md,
        ),
    )
}

@Composable
private fun SettingsGroup(content: @Composable () -> Unit) {
    BentoCard(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = Spacing.xl),
    ) {
        Column { content() }
    }
}

@Composable
private fun RowDivider() {
    HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.15f))
}

@Composable
private fun ChevronTrailing() {
    Icon(
        ChevronRight,
        contentDescription = null,
        tint = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = Modifier.size(20.dp),
    )
}

@Composable
private fun SettingRow(
    icon: ImageVector,
    title: String,
    value: String? = null,
    iconTint: Color = MaterialTheme.colorScheme.onSurface,
    danger: Boolean = false,
    trailing: @Composable () -> Unit,
    onClick: (() -> Unit)? = null,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier)
            .padding(horizontal = Spacing.sm, vertical = Spacing.md),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(
            icon,
            contentDescription = null,
            tint = iconTint,
            modifier = Modifier.size(22.dp),
        )
        Spacer(Modifier.width(Spacing.md))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall,
                color = if (danger) {
                    MaterialTheme.colorScheme.error
                } else {
                    MaterialTheme.colorScheme.onSurface
                },
            )
            if (value != null) {
                Text(
                    text = value,
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
        trailing()
    }
}

@Composable
private fun PermissionRow(
    label: String,
    granted: Boolean,
    onRequest: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = Spacing.sm),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            modifier = Modifier.weight(1f),
        )
        if (granted) {
            Text(
                text = "ON",
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Bold,
                color = SignalOrange,
            )
        } else {
            TextButton(onClick = onRequest) { Text("Settings kholo") }
        }
    }
}

@Composable
private fun ChoiceDialog(
    title: String,
    options: List<Pair<String, Boolean>>,
    onPick: (Int) -> Unit,
    onDismiss: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title) },
        text = {
            Column {
                options.forEachIndexed { index, (label, selected) ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onPick(index) }
                            .padding(vertical = Spacing.sm),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        RadioButton(
                            selected = selected,
                            onClick = { onPick(index) },
                        )
                        Spacer(Modifier.width(Spacing.md))
                        Text(label)
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) { Text("Band karo") }
        },
    )
}

private fun frictionLabel(type: FrictionType): String = when (type) {
    FrictionType.BREATHING -> "Breathing"
    FrictionType.MATH -> "Math"
}

private fun languageLabel(language: AppLanguage): String = when (language) {
    AppLanguage.EN -> "English"
    AppLanguage.HINGLISH -> "Hinglish"
    AppLanguage.HINDI -> "Hindi (हिन्दी)"
}

private fun widgetStyleLabel(style: WidgetStyle): String = when (style) {
    WidgetStyle.PAPER -> "Paper"
    WidgetStyle.CARBON -> "Carbon"
    WidgetStyle.ORANGE -> "Orange"
}

private fun themeLabel(mode: ThemeMode): String = when (mode) {
    ThemeMode.SYSTEM -> "System"
    ThemeMode.LIGHT -> "Light"
    ThemeMode.DARK -> "Dark"
}

private fun soundPackLabel(pack: SoundPack): String =
    pack.name.lowercase().replaceFirstChar { it.uppercase() }

@Suppress("DEPRECATION")
private fun appVersionName(context: android.content.Context): String =
    runCatching { context.packageManager.getPackageInfo(context.packageName, 0).versionName }
        .getOrNull() ?: "1.0.0"
