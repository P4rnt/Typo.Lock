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

public val FileDown: ImageVector = run {
    val vector = ImageVector.Builder("FileDown", defaultWidth = 24.dp, defaultHeight = 24.dp, viewportWidth = 24f, viewportHeight = 24f)
    vector.path(
        pathFillType = PathFillType.NonZero,
        fill = null,
        stroke = SolidColor(Color.Black),
        strokeLineWidth = 2f,
        strokeLineCap = StrokeCap.Round,
        strokeLineJoin = StrokeJoin.Round,
    ) {
        moveTo(6f, 22f)
        arcTo(Rect(4f, 18f, 8f, 22f), 90f, 90f, forceMoveTo = true)
        verticalLineTo(4f)
        arcTo(Rect(4f, 2f, 8f, 6f), 180f, 90f, forceMoveTo = true)
        relativeHorizontalLineTo(8f)
        arcTo(Rect(11.6039f, 2f, 16.4039f, 6.8f), -90.0929f, 45.1961f, forceMoveTo = true)
        relativeLineTo(3.588f, 3.588f)
        arcTo(Rect(15.2f, 5.5961f, 20f, 10.3961f), -45.1706f, 45.2637f, forceMoveTo = true)
        relativeVerticalLineTo(12f)
        arcTo(Rect(16f, 18f, 20f, 22f), 0f, 90f, forceMoveTo = true)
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
        moveTo(14f, 2f)
        relativeVerticalLineTo(5f)
        arcTo(Rect(14f, 6f, 16f, 8f), 180f, -90f, forceMoveTo = true)
        relativeHorizontalLineTo(5f)
    }
    vector.path(
        pathFillType = PathFillType.NonZero,
        fill = null,
        stroke = SolidColor(Color.Black),
        strokeLineWidth = 2f,
        strokeLineCap = StrokeCap.Round,
        strokeLineJoin = StrokeJoin.Round,
    ) {
        moveTo(12f, 18f)
        relativeVerticalLineTo(-6f)
    }
    vector.path(
        pathFillType = PathFillType.NonZero,
        fill = null,
        stroke = SolidColor(Color.Black),
        strokeLineWidth = 2f,
        strokeLineCap = StrokeCap.Round,
        strokeLineJoin = StrokeJoin.Round,
    ) {
        relativeMoveTo(9f, 15f)
        relativeLineTo(3f, 3f)
        relativeLineTo(3f, -3f)
    }
    vector.build()
}
