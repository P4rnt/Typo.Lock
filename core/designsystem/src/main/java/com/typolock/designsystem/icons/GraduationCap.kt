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

public val GraduationCap: ImageVector = run {
    val vector = ImageVector.Builder("GraduationCap", defaultWidth = 24.dp, defaultHeight = 24.dp, viewportWidth = 24f, viewportHeight = 24f)
    vector.path(
        pathFillType = PathFillType.NonZero,
        fill = null,
        stroke = SolidColor(Color.Black),
        strokeLineWidth = 2f,
        strokeLineCap = StrokeCap.Round,
        strokeLineJoin = StrokeJoin.Round,
    ) {
        moveTo(21.42f, 10.922f)
        arcTo(Rect(20.0164f, 9.0071f, 22.0164f, 11.0071f), 66.1952f, -133.575f, forceMoveTo = true)
        lineTo(12.83f, 5.18f)
        arcTo(Rect(10f, 4.9996f, 14f, 8.9996f), -65.4807f, -49.0386f, forceMoveTo = true)
        lineTo(2.6f, 9.08f)
        arcTo(Rect(2.0012f, 8.996f, 4.0012f, 10.996f), -113.652f, -132.696f, forceMoveTo = true)
        relativeLineTo(8.57f, 3.908f)
        arcTo(Rect(10f, 11.0004f, 14f, 15.0004f), 114.519f, -49.0386f, forceMoveTo = true)
        close()
    }
    vector.path(
        pathFillType = PathFillType.NonZero,
        fill = null,
        stroke = SolidColor(Color.Black),
        strokeLineWidth = 2f,
        strokeLineCap = StrokeCap.Round,
        strokeLineJoin = StrokeJoin.Round,
    ) {
        moveTo(22f, 10f)
        relativeVerticalLineTo(6f)
    }
    vector.path(
        pathFillType = PathFillType.NonZero,
        fill = null,
        stroke = SolidColor(Color.Black),
        strokeLineWidth = 2f,
        strokeLineCap = StrokeCap.Round,
        strokeLineJoin = StrokeJoin.Round,
    ) {
        moveTo(6f, 12.5f)
        verticalLineTo(16f)
        arcTo(Rect(6f, 13f, 18f, 19f), 180f, -180f, forceMoveTo = true)
        relativeVerticalLineTo(-3.5f)
    }
    vector.build()
}
