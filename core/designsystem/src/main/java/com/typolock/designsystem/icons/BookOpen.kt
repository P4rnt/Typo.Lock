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

public val BookOpen: ImageVector = run {
    val vector = ImageVector.Builder("BookOpen", defaultWidth = 24.dp, defaultHeight = 24.dp, viewportWidth = 24f, viewportHeight = 24f)
    vector.path(
        pathFillType = PathFillType.NonZero,
        fill = null,
        stroke = SolidColor(Color.Black),
        strokeLineWidth = 2f,
        strokeLineCap = StrokeCap.Round,
        strokeLineJoin = StrokeJoin.Round,
    ) {
        moveTo(12f, 5f)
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
        moveTo(20.001f, 19f)
        arcTo(Rect(18f, 15f, 22f, 19f), 89.9714f, -89.9714f, forceMoveTo = true)
        verticalLineTo(5f)
        arcTo(Rect(18f, 3f, 22f, 7f), 0f, -89.9714f, forceMoveTo = true)
        lineTo(16f, 3.002f)
        arcTo(Rect(10.9985f, 3.002f, 20.9985f, 13.002f), -89.9828f, -53.1186f, forceMoveTo = true)
        arcTo(Rect(3f, 3f, 13f, 13f), -36.8699f, -53.1301f, forceMoveTo = true)
        horizontalLineTo(4f)
        arcTo(Rect(2f, 3f, 6f, 7f), -90f, -90f, forceMoveTo = true)
        relativeVerticalLineTo(12f)
        arcTo(Rect(2f, 15f, 6f, 19f), -180f, -89.9714f, forceMoveTo = true)
        horizontalLineTo(8f)
        arcTo(Rect(3f, 19f, 13f, 29f), -90f, 53.1301f, forceMoveTo = true)
        arcTo(Rect(11f, 19f, 21f, 29f), -143.13f, 53.1301f, forceMoveTo = true)
        close()
    }
    vector.build()
}
