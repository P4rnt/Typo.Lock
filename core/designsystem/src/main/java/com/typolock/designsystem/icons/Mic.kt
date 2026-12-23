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

public val Mic: ImageVector = run {
    val vector = ImageVector.Builder("Mic", defaultWidth = 24.dp, defaultHeight = 24.dp, viewportWidth = 24f, viewportHeight = 24f)
    vector.path(
        pathFillType = PathFillType.NonZero,
        fill = null,
        stroke = SolidColor(Color.Black),
        strokeLineWidth = 2f,
        strokeLineCap = StrokeCap.Round,
        strokeLineJoin = StrokeJoin.Round,
    ) {
        moveTo(12f, 19f)
        relativeVerticalLineTo(3f)
    }
    vector.path(
        pathFillType = PathFillType.NonZero,
        fill = null,
        stroke = SolidColor(Color.Black),
        strokeLineWidth = 2f,
        strokeLineCap = StrokeCap.Round,
        strokeLineJoin = StrokeJoin.Round,
    ) {
        moveTo(19f, 10f)
        relativeVerticalLineTo(2f)
        arcTo(Rect(5f, 5f, 19f, 19f), 0f, 180f, forceMoveTo = true)
        relativeVerticalLineTo(-2f)
    }
    vector.path(
        pathFillType = PathFillType.NonZero,
        fill = null,
        stroke = SolidColor(Color.Black),
        strokeLineWidth = 2f,
        strokeLineCap = StrokeCap.Round,
        strokeLineJoin = StrokeJoin.Round,
    ) {
        moveTo(12f, 2f)
        lineTo(12f, 2f)
        arcTo(Rect(9f, 2f, 15f, 8f), -90f, 90f, forceMoveTo = true)
        lineTo(15f, 12f)
        arcTo(Rect(9f, 9f, 15f, 15f), 0f, 90f, forceMoveTo = true)
        lineTo(12f, 15f)
        arcTo(Rect(9f, 9f, 15f, 15f), 90f, 90f, forceMoveTo = true)
        lineTo(9f, 5f)
        arcTo(Rect(9f, 2f, 15f, 8f), 180f, 90f, forceMoveTo = true)
        close()
    }
    vector.build()
}
