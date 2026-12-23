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

public val Flame: ImageVector = run {
    val vector = ImageVector.Builder("Flame", defaultWidth = 24.dp, defaultHeight = 24.dp, viewportWidth = 24f, viewportHeight = 24f)
    vector.path(
        pathFillType = PathFillType.NonZero,
        fill = null,
        stroke = SolidColor(Color.Black),
        strokeLineWidth = 2f,
        strokeLineCap = StrokeCap.Round,
        strokeLineJoin = StrokeJoin.Round,
    ) {
        moveTo(12f, 3f)
        relativeQuadraticBezierTo(1f, 4f, 4f, 6.5f)
        quadraticBezierTo(3f, 2.5f, 3f, 5.5f)
        arcTo(Rect(5f, 8f, 19f, 22f), 0f, 180f, forceMoveTo = true)
        arcTo(Rect(5f, 10f, 15f, 20f), 180f, 36.8699f, forceMoveTo = true)
        arcTo(Rect(6f, 9.5f, 11f, 14.5f), 180f, -180f, forceMoveTo = true)
        relativeCurveTo(0f, -2f, -1.5f, -3f, -1.5f, -5f)
        relativeQuadraticBezierTo(0f, -2f, 2.5f, -4f)
    }
    vector.build()
}
