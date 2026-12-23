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

public val Hourglass: ImageVector = run {
    val vector = ImageVector.Builder("Hourglass", defaultWidth = 24.dp, defaultHeight = 24.dp, viewportWidth = 24f, viewportHeight = 24f)
    vector.path(
        pathFillType = PathFillType.NonZero,
        fill = null,
        stroke = SolidColor(Color.Black),
        strokeLineWidth = 2f,
        strokeLineCap = StrokeCap.Round,
        strokeLineJoin = StrokeJoin.Round,
    ) {
        moveTo(5f, 22f)
        relativeHorizontalLineTo(14f)
    }
    vector.path(
        pathFillType = PathFillType.NonZero,
        fill = null,
        stroke = SolidColor(Color.Black),
        strokeLineWidth = 2f,
        strokeLineCap = StrokeCap.Round,
        strokeLineJoin = StrokeJoin.Round,
    ) {
        moveTo(5f, 2f)
        relativeHorizontalLineTo(14f)
    }
    vector.path(
        pathFillType = PathFillType.NonZero,
        fill = null,
        stroke = SolidColor(Color.Black),
        strokeLineWidth = 2f,
        strokeLineCap = StrokeCap.Round,
        strokeLineJoin = StrokeJoin.Round,
    ) {
        moveTo(17f, 22f)
        relativeVerticalLineTo(-4.172f)
        arcTo(Rect(13f, 15.8284f, 17f, 19.8284f), -0.0122f, -44.9964f, forceMoveTo = true)
        lineTo(12f, 12f)
        relativeLineTo(-4.414f, 4.414f)
        arcTo(Rect(7f, 15.8284f, 11f, 19.8284f), -134.991f, -44.9964f, forceMoveTo = true)
        verticalLineTo(22f)
    }
    vector.path(
        pathFillType = PathFillType.NonZero,
        fill = null,
        stroke = SolidColor(Color.Black),
        strokeLineWidth = 2f,
        strokeLineCap = StrokeCap.Round,
        strokeLineJoin = StrokeJoin.Round,
    ) {
        moveTo(7f, 2f)
        relativeVerticalLineTo(4.172f)
        arcTo(Rect(7f, 4.1716f, 11f, 8.1716f), 179.988f, -44.9964f, forceMoveTo = true)
        lineTo(12f, 12f)
        relativeLineTo(4.414f, -4.414f)
        arcTo(Rect(13f, 4.1716f, 17f, 8.1716f), 45.0087f, -44.9964f, forceMoveTo = true)
        verticalLineTo(2f)
    }
    vector.build()
}
