package com.typolock.designsystem.component

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.typolock.designsystem.theme.Radii
import com.typolock.designsystem.theme.Spacing

/**
 * Bento card — white (light) / elevated (dark), 1px border, 16dp radius,
 * no heavy shadow. The default container for every content block.
 */
@Composable
fun BentoCard(
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(Radii.card),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(
            1.dp,
            MaterialTheme.colorScheme.onSurface.copy(alpha = 0.10f),
        ),
    ) {
        Box(modifier = Modifier.padding(Spacing.lg)) {
            content()
        }
    }
}
