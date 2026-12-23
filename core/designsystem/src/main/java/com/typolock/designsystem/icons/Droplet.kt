package com.typolock.designsystem.icons

import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathFillType
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp

/** Lucide icon (2px stroke, 24dp grid). Generated from lucide-icons/lucide - do not hand-edit. */

public val Droplet: ImageVector = run {
    val vector = ImageVector.Builder("Droplet", defaultWidth = 24.dp, defaultHeight = 24.dp, viewportWidth = 24f, viewportHeight = 24f)
    vector.path(
        pathFillType = PathFillType.NonZero,
        fill = null,
        stroke = SolidColor(Color.Black),
        strokeLineWidth = 2f,
        strokeLineCap = StrokeCap.Round,
        strokeLineJoin = StrokeJoin.Round,
    ) {
        moveTo(12f, 22f)
        arcTo(Rect(5f, 8f, 19f, 22f), 90f, -90f, forceMoveTo = true)
        relativeCurveTo(0f, -2f, -1f, -3.9f, -3f, -5.5f)
        curveTo(-2f, -1.6f, -3.5f, -4f, -4f, -6.5f)
        relativeCurveTo(-0.5f, 2.5f, -2f, 4.9f, -4f, 6.5f)
        curveTo(6f, 11.1f, 5f, 13f, 5f, 15f)
        arcTo(Rect(5f, 8f, 19f, 22f), 180f, -90f, forceMoveTo = true)
    }
    vector.build()
}
