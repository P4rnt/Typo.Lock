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

public val Coffee: ImageVector = run {
    val vector = ImageVector.Builder("Coffee", defaultWidth = 24.dp, defaultHeight = 24.dp, viewportWidth = 24f, viewportHeight = 24f)
    vector.path(
        pathFillType = PathFillType.NonZero,
        fill = null,
        stroke = SolidColor(Color.Black),
        strokeLineWidth = 2f,
        strokeLineCap = StrokeCap.Round,
        strokeLineJoin = StrokeJoin.Round,
    ) {
        moveTo(10f, 2f)
        relativeVerticalLineTo(2f)
    }
    vector.path(
        pathFillType = PathFillType.NonZero,
        fill = null,
        stroke = SolidColor(Color.Black),
        strokeLineWidth = 2f,
        strokeLineCap = StrokeCap.Round,
        strokeLineJoin = StrokeJoin.Round,
    ) {
        moveTo(14f, 2f)
        relativeVerticalLineTo(2f)
    }
    vector.path(
        pathFillType = PathFillType.NonZero,
        fill = null,
        stroke = SolidColor(Color.Black),
        strokeLineWidth = 2f,
        strokeLineCap = StrokeCap.Round,
        strokeLineJoin = StrokeJoin.Round,
    ) {
        moveTo(16f, 8f)
        arcTo(Rect(15f, 8f, 17f, 10f), -90f, 90f, forceMoveTo = true)
        relativeVerticalLineTo(8f)
        arcTo(Rect(9f, 13f, 17f, 21f), 0f, 90f, forceMoveTo = true)
        horizontalLineTo(7f)
        arcTo(Rect(3f, 13f, 11f, 21f), 90f, 90f, forceMoveTo = true)
        verticalLineTo(9f)
        arcTo(Rect(3f, 8f, 5f, 10f), 180f, 90f, forceMoveTo = true)
        relativeHorizontalLineTo(14f)
        arcTo(Rect(14f, 8f, 22f, 16f), -90f, 180f, forceMoveTo = true)
        relativeHorizontalLineTo(-1f)
    }
    vector.path(
        pathFillType = PathFillType.NonZero,
        fill = null,
        stroke = SolidColor(Color.Black),
        strokeLineWidth = 2f,
        strokeLineCap = StrokeCap.Round,
        strokeLineJoin = StrokeJoin.Round,
    ) {
        moveTo(6f, 2f)
        relativeVerticalLineTo(2f)
    }
    vector.build()
}
