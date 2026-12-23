package com.typolock.app.ui.profile

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.typolock.designsystem.component.EmptyState
import com.typolock.designsystem.icons.ArrowLeft
import com.typolock.designsystem.icons.Building
import com.typolock.designsystem.theme.Spacing
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size

/**
 * Phase 2 Profile shell. Real identity, Tower, stats bento and backup
 * card land in Phase 10. Shared-axis slide comes from the NavHost
 * transitions in MainActivity.
 */
@Composable
fun ProfileScreen(onBack: () -> Unit) {
    Column(modifier = Modifier.fillMaxSize()) {
        Row(
            modifier = Modifier.padding(horizontal = Spacing.xl, vertical = Spacing.md),
            verticalAlignment = androidx.compose.ui.Alignment.CenterVertically,
        ) {
            IconButton(onClick = onBack) {
                androidx.compose.material3.Icon(
                    imageVector = ArrowLeft,
                    contentDescription = "Back",
                    tint = MaterialTheme.colorScheme.onBackground,
                )
            }
            Spacer(modifier = Modifier.size(Spacing.sm))
            Text(
                text = "PROFILE & TOWER",
                style = MaterialTheme.typography.headlineLarge,
                color = MaterialTheme.colorScheme.onBackground,
            )
        }
        EmptyState(
            icon = Building,
            title = "Aarav · Student",
            message = "Monk · Lvl 4 — Tower, stats aur backup Phase 10 mein aayenge.",
        )
    }
}
