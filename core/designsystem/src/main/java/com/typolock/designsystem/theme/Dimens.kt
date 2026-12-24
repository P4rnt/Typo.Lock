package com.typolock.designsystem.theme

import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/**
 * Spacing / size tokens (PLAN §1 / blueprint §07).
 * 4dp grid. Screen padding 20dp · card padding 16dp · card radius 16dp ·
 * button height 56dp · min touch target 48×48dp.
 */
object Spacing {
    val xs: Dp = 4.dp
    val sm: Dp = 8.dp
    val md: Dp = 12.dp
    val lg: Dp = 16.dp
    val xl: Dp = 20.dp
    val xxl: Dp = 24.dp
    val xxxl: Dp = 32.dp
}

object Radii {
    val small: Dp = 8.dp
    val medium: Dp = 12.dp
    val card: Dp = 16.dp
    val pill: Dp = 999.dp
}

object Sizes {
    val touchTarget: Dp = 48.dp
    val buttonHeight: Dp = 56.dp
    val fabSize: Dp = 56.dp
    /** Phase 13: chips are real controls — 48dp minimum touch target. */
    val chipHeight: Dp = 48.dp
    val pillHeight: Dp = 24.dp
    val avatarSize: Dp = 32.dp
    val bottomNavHeight: Dp = 80.dp
    val checkboxVisual: Dp = 28.dp
    val cardGap: Dp = 12.dp
}
