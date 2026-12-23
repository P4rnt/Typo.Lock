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

public val Briefcase: ImageVector = run {
    val vector = ImageVector.Builder("Briefcase", defaultWidth = 24.dp, defaultHeight = 24.dp, viewportWidth = 24f, viewportHeight = 24f)
    vector.path(
        pathFillType = PathFillType.NonZero,
        fill = null,
        stroke = SolidColor(Color.Black),
        strokeLineWidth = 2f,
        strokeLineCap = StrokeCap.Round,
        strokeLineJoin = StrokeJoin.Round,
    ) {
        moveTo(16f, 20f)
        verticalLineTo(4f)
        arcTo(Rect(12f, 2f, 16f, 6f), 0f, -90f, forceMoveTo = true)
        relativeHorizontalLineTo(-4f)
        arcTo(Rect(8f, 2f, 12f, 6f), -90f, -90f, forceMoveTo = true)
        relativeVerticalLineTo(16f)
    }
    vector.path(
        pathFillType = PathFillType.NonZero,
        fill = null,
        stroke = SolidColor(Color.Black),
        strokeLineWidth = 2f,
        strokeLineCap = StrokeCap.Round,
        strokeLineJoin = StrokeJoin.Round,
    ) {
        moveTo(4f, 6f)
        lineTo(20f, 6f)
        arcTo(Rect(18f, 6f, 22f, 10f), -90f, 90f, forceMoveTo = true)
        lineTo(22f, 18f)
        arcTo(Rect(18f, 16f, 22f, 20f), 0f, 90f, forceMoveTo = true)
        lineTo(4f, 20f)
        arcTo(Rect(2f, 16f, 6f, 20f), 90f, 90f, forceMoveTo = true)
        lineTo(2f, 8f)
        arcTo(Rect(2f, 6f, 6f, 10f), 180f, 90f, forceMoveTo = true)
        close()
    }
    vector.build()
}
