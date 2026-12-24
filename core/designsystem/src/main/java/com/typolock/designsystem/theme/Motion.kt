package com.typolock.designsystem.theme

import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.Easing

/**
 * Motion timing table (PLAN §12 / Phase 12 audit). Durations in ms.
 * Every screen transition, sheet and breathing loop should use these
 * tokens instead of ad-hoc literals.
 */
object Motion {

    /** Quick press feedback. */
    const val buttonPressMs = 120

    /** TAB_FADE: bottom-nav destination crossfade. */
    const val tabFadeMs = 200

    /** Detail screens, rewards, confirmations. */
    const val detailMs = 300

    /** Bottom-sheet enter/exit. */
    const val sheetMs = 290

    /** Lock-screen reveal when a session screen appears. */
    const val lockRevealMs = 350

    /** Breathing loops (4s in / 4s out). */
    const val breathingMs = 4_000

    /** Standard emphasized easing for reveals. */
    val emphasizedEasing: Easing = CubicBezierEasing(0.2f, 0.0f, 0.0f, 1.0f)

    /** Ease-out for the lock reveal. */
    val easeOutEasing: Easing = CubicBezierEasing(0.0f, 0.0f, 0.2f, 1.0f)
}
