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

public val PenLine: ImageVector = run {
    val vector = ImageVector.Builder("PenLine", defaultWidth = 24.dp, defaultHeight = 24.dp, viewportWidth = 24f, viewportHeight = 24f)
    vector.path(
        pathFillType = PathFillType.NonZero,
        fill = null,
        stroke = SolidColor(Color.Black),
        strokeLineWidth = 2f,
        strokeLineCap = StrokeCap.Round,
        strokeLineJoin = StrokeJoin.Round,
    ) {
        moveTo(13f, 21f)
        relativeHorizontalLineTo(8f)
    }
    vector.path(
        pathFillType = PathFillType.NonZero,
        fill = null,
        stroke = SolidColor(Color.Black),
        strokeLineWidth = 2f,
        strokeLineCap = StrokeCap.Round,
        strokeLineJoin = StrokeJoin.Round,
    ) {
        moveTo(21.174f, 6.812f)
        arcTo(Rect(16.3621f, 1.9996f, 21.9999f, 7.6374f), 45.0072f, -180f, forceMoveTo = true)
        lineTo(3.842f, 16.174f)
        arcTo(Rect(3.2541f, 15.5903f, 7.2541f, 19.5903f), -134.916f, -28.0378f, forceMoveTo = true)
        relativeLineTo(-1.321f, 4.352f)
        arcTo(Rect(2.0001f, 20.9992f, 3.0001f, 21.9992f), -163.362f, -123.369f, forceMoveTo = true)
        relativeLineTo(4.353f, -1.32f)
        arcTo(Rect(4.415f, 16.7445f, 8.415f, 20.7445f), 73.0831f, -27.9922f, forceMoveTo = true)
        close()
    }
    vector.build()
}
