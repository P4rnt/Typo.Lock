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

public val Pin: ImageVector = run {
    val vector = ImageVector.Builder("Pin", defaultWidth = 24.dp, defaultHeight = 24.dp, viewportWidth = 24f, viewportHeight = 24f)
    vector.path(
        pathFillType = PathFillType.NonZero,
        fill = null,
        stroke = SolidColor(Color.Black),
        strokeLineWidth = 2f,
        strokeLineCap = StrokeCap.Round,
        strokeLineJoin = StrokeJoin.Round,
    ) {
        moveTo(12f, 17f)
        relativeVerticalLineTo(5f)
    }
    vector.path(
        pathFillType = PathFillType.NonZero,
        fill = null,
        stroke = SolidColor(Color.Black),
        strokeLineWidth = 2f,
        strokeLineCap = StrokeCap.Round,
        strokeLineJoin = StrokeJoin.Round,
    ) {
        moveTo(9f, 10.76f)
        arcTo(Rect(5f, 8.7589f, 9f, 12.7589f), 0.0304f, 63.5463f, forceMoveTo = true)
        relativeLineTo(-1.78f, 0.9f)
        arcTo(Rect(5f, 13.2411f, 9f, 17.2411f), -116.423f, -63.5463f, forceMoveTo = true)
        verticalLineTo(16f)
        arcTo(Rect(5f, 15f, 7f, 17f), 180f, -90f, forceMoveTo = true)
        relativeHorizontalLineTo(12f)
        arcTo(Rect(17f, 15f, 19f, 17f), 90f, -90f, forceMoveTo = true)
        relativeVerticalLineTo(-0.76f)
        arcTo(Rect(15f, 13.2411f, 19f, 17.2411f), -0.0304f, -63.5463f, forceMoveTo = true)
        relativeLineTo(-1.78f, -0.9f)
        arcTo(Rect(15f, 8.7589f, 19f, 12.7589f), 116.423f, 63.5463f, forceMoveTo = true)
        verticalLineTo(7f)
        arcTo(Rect(15f, 6f, 17f, 8f), 180f, 90f, forceMoveTo = true)
        arcTo(Rect(14f, 2f, 18f, 6f), 90f, -180f, forceMoveTo = true)
        horizontalLineTo(8f)
        arcTo(Rect(6f, 2f, 10f, 6f), -90f, -180f, forceMoveTo = true)
        arcTo(Rect(7f, 6f, 9f, 8f), -90f, 90f, forceMoveTo = true)
        close()
    }
    vector.build()
}
