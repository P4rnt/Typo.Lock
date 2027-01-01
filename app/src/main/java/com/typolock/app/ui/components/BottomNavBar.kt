package com.typolock.app.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.typolock.app.ui.navigation.AppRoute
import com.typolock.designsystem.icons.CalendarDays
import com.typolock.designsystem.icons.CircleCheck
import com.typolock.designsystem.icons.NotebookPen
import com.typolock.designsystem.icons.Timer
import com.typolock.designsystem.theme.Radii
import com.typolock.designsystem.theme.Sizes
import com.typolock.designsystem.theme.Spacing

/**
 * 80dp bottom navigation — 4 tabs, thumb reach.
 * Active tab: orange icon + tonal pill. Hidden on Active Lock and the
 * Typewriter editor (PLAN §2 / blueprint §08) — MainActivity owns that.
 */
@Composable
fun BottomNavBar(
    selected: AppRoute,
    onRouteSelected: (AppRoute) -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(Sizes.bottomNavHeight)
            .navigationBarsPadding()
            .background(MaterialTheme.colorScheme.surface)
            .padding(horizontal = Spacing.sm, vertical = Spacing.sm),
    ) {
        BottomNavItem(
            label = "Focus",
            icon = Timer,
            selected = selected is AppRoute.Focus,
            onClick = { onRouteSelected(AppRoute.Focus) },
            modifier = Modifier.weight(1f),
        )
        BottomNavItem(
            label = "Habits",
            icon = CircleCheck,
            selected = selected is AppRoute.Habits,
            onClick = { onRouteSelected(AppRoute.Habits) },
            modifier = Modifier.weight(1f),
        )
        BottomNavItem(
            label = "Plan",
            icon = CalendarDays,
            selected = selected is AppRoute.Plan,
            onClick = { onRouteSelected(AppRoute.Plan) },
            modifier = Modifier.weight(1f),
        )
        BottomNavItem(
            label = "Write",
            icon = NotebookPen,
            selected = selected is AppRoute.Write,
            onClick = { onRouteSelected(AppRoute.Write) },
            modifier = Modifier.weight(1f),
        )
    }
}

@Composable
private fun RowScope.BottomNavItem(
    label: String,
    icon: ImageVector,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .fillMaxHeight()
            .clip(RoundedCornerShape(Radii.pill))
            .clickable(role = Role.Tab, onClick = onClick)
            .semantics {
                this.selected = selected
                contentDescription = label
            }
            .background(
                if (selected) MaterialTheme.colorScheme.primary.copy(alpha = 0.12f)
                else androidx.compose.ui.graphics.Color.Transparent,
            ),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = androidx.compose.foundation.layout.Arrangement.Center,
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelLarge,
            color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(top = 2.dp),
        )
    }
}
