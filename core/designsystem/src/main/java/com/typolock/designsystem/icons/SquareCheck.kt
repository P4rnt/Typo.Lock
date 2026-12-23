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

public val SquareCheck: ImageVector = run {
    val vector = ImageVector.Builder("SquareCheck", defaultWidth = 24.dp, defaultHeight = 24.dp, viewportWidth = 24f, viewportHeight = 24f)
    vector.path(
        pathFillType = PathFillType.NonZero,
        fill = null,
        stroke = SolidColor(Color.Black),
        strokeLineWidth = 2f,
        strokeLineCap = StrokeCap.Round,
        strokeLineJoin = StrokeJoin.Round,
    ) {
        moveTo(5f, 3f)
        lineTo(19f, 3f)
        arcTo(Rect(17f, 3f, 21f, 7f), -90f, 90f, forceMoveTo = true)
        lineTo(21f, 19f)
        arcTo(Rect(17f, 17f, 21f, 21f), 0f, 90f, forceMoveTo = true)
        lineTo(5f, 21f)
        arcTo(Rect(3f, 17f, 7f, 21f), 90f, 90f, forceMoveTo = true)
        lineTo(3f, 5f)
        arcTo(Rect(3f, 3f, 7f, 7f), 180f, 90f, forceMoveTo = true)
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
        relativeMoveTo(16f, 9f)
        relativeLineTo(-5.5f, 5.5f)
        lineTo(8f, 12f)
    }
    vector.build()
}
