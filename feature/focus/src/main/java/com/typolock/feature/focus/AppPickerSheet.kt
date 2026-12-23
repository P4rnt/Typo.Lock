package com.typolock.feature.focus

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.dp
import com.typolock.designsystem.component.TypoPrimaryButton
import com.typolock.designsystem.component.TypoSwitch
import com.typolock.designsystem.icons.Search
import com.typolock.designsystem.theme.Spacing
import com.typolock.domain.model.AppEntry
import com.typolock.platform.Haptics
import com.typolock.platform.InstalledApps

/**
 * Shared app picker for the Suitcase (max 5, PLAN S05) and the
 * Blocklist (no cap). Local selection state, persisted on Done.
 * Hitting the cap shakes the row twice and fires a REJECT haptic.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AppPickerSheet(
    title: String,
    subtitle: String,
    apps: List<AppEntry>,
    initialSelected: List<AppEntry>,
    maxItems: Int?,
    doneLabel: String,
    onDone: (List<AppEntry>) -> Unit,
    onDismiss: () -> Unit,
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var query by remember { mutableStateOf("") }
    var selected by remember(initialSelected) {
        mutableStateOf(initialSelected.associate { it.packageName to it })
    }
    var shakingPackage by remember { mutableStateOf<String?>(null) }
    val context = LocalContext.current

    val filtered = remember(apps, query) {
        if (query.isBlank()) apps else apps.filter { it.label.contains(query, ignoreCase = true) }
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = Spacing.xl, vertical = Spacing.md),
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.headlineLarge,
                color = MaterialTheme.colorScheme.onBackground,
            )
            Spacer(modifier = Modifier.height(Spacing.xs))
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(modifier = Modifier.height(Spacing.lg))
            OutlinedTextField(
                value = query,
                onValueChange = { query = it },
                placeholder = { Text("Search apps") },
                leadingIcon = { Icon(Search, contentDescription = null) },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
            )
            Spacer(modifier = Modifier.height(Spacing.md))
            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(360.dp),
            ) {
                items(filtered, key = { it.packageName }) { app ->
                    AppRow(
                        app = app,
                        checked = selected.containsKey(app.packageName),
                        shaking = shakingPackage == app.packageName,
                        onToggle = { wantOn ->
                            if (wantOn && maxItems != null && !AllowlistRules.canAdd(selected.size)) {
                                shakingPackage = app.packageName
                                Haptics.reject(context)
                            } else if (wantOn) {
                                selected = selected + (app.packageName to app)
                            } else {
                                selected = selected - app.packageName
                            }
                        },
                    )
                }
            }
            Spacer(modifier = Modifier.height(Spacing.lg))
            TypoPrimaryButton(onClick = { onDone(selected.values.toList()) }) {
                Text("$doneLabel · ${selected.size}")
            }
            Spacer(modifier = Modifier.height(Spacing.lg))
        }
    }
}

@Composable
private fun AppRow(
    app: AppEntry,
    checked: Boolean,
    shaking: Boolean,
    onToggle: (Boolean) -> Unit,
) {
    val density = LocalDensity.current
    val offsetX = remember { Animatable(0f) }
    LaunchedEffect(shaking) {
        if (shaking) {
            val step = with(density) { 8.dp.toPx() }
            offsetX.animateTo(-step, tween(50))
            offsetX.animateTo(step, tween(50))
            offsetX.animateTo(-step, tween(50))
            offsetX.animateTo(step, tween(50))
            offsetX.animateTo(0f, tween(50))
        }
    }
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(56.dp)
            .offset { androidx.compose.ui.unit.IntOffset(offsetX.value.toInt(), 0) }
            .clickable { onToggle(!checked) }
            .padding(horizontal = Spacing.sm),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        AppIcon(app)
        Spacer(modifier = Modifier.size(Spacing.md))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = app.label,
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onBackground,
            )
            Text(
                text = app.packageName,
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        TypoSwitch(checked = checked, onCheckedChange = onToggle)
    }
}

/** App icon from PackageManager, first-letter fallback if unavailable. */
@Composable
private fun AppIcon(app: AppEntry) {
    val context = LocalContext.current
    val bitmap = remember(app.packageName) {
        InstalledApps.loadIcon(context, app.packageName)
    }
    Box(
        modifier = Modifier.size(40.dp),
        contentAlignment = Alignment.Center,
    ) {
        if (bitmap != null) {
            androidx.compose.foundation.Image(
                bitmap = bitmap.asImageBitmap(),
                contentDescription = null,
                modifier = Modifier.size(40.dp),
            )
        } else {
            Text(
                text = app.label.firstOrNull()?.toString() ?: "?",
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}
