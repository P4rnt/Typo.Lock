package com.typolock.designsystem.component

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.typolock.designsystem.theme.Radii
import com.typolock.designsystem.theme.Sizes
import com.typolock.designsystem.theme.Spacing

/**
 * Top bar pattern for every tab (PLAN §2 / blueprint §08):
 *  A) top-left: screen title + context pill
 *  B) top-right: one quick action + 32dp avatar (always rightmost)
 * Avatar tap opens Profile — Profile is never a 5th tab.
 */
@Composable
fun AppTopBar(
    title: String,
    modifier: Modifier = Modifier,
    contextPill: (@Composable () -> Unit)? = null,
    quickActionIcon: ImageVector? = null,
    quickActionDescription: String = "",
    onQuickAction: () -> Unit = {},
    onProfileClick: () -> Unit,
    avatarInitials: String = "AK",
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .statusBarsPadding()
            .padding(horizontal = Spacing.xl, vertical = Spacing.md),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.headlineLarge,
            color = MaterialTheme.colorScheme.onBackground,
        )
        if (contextPill != null) {
            Spacer(modifier = Modifier.size(Spacing.sm))
            contextPill()
        }
        Spacer(modifier = Modifier.weight(1f))
        if (quickActionIcon != null) {
            IconButton(onClick = onQuickAction) {
                Icon(
                    imageVector = quickActionIcon,
                    contentDescription = quickActionDescription,
                    tint = MaterialTheme.colorScheme.onBackground,
                )
            }
        }
        Box(
            modifier = Modifier
                .size(Sizes.avatarSize)
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.onBackground)
                .clickable(onClick = onProfileClick)
                .semantics { contentDescription = "Profile" },
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = avatarInitials,
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.background,
            )
        }
    }
}

/** Small mono context pill, e.g. "75% today", "DEC 2026", "48 notes". */
@Composable
fun ContextPill(
    text: String,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(Radii.pill),
        color = MaterialTheme.colorScheme.surfaceVariant,
        contentColor = MaterialTheme.colorScheme.onSurfaceVariant,
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelLarge,
            modifier = Modifier.padding(horizontal = Spacing.sm, vertical = 4.dp),
        )
    }
}
