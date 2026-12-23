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

public val Moon: ImageVector = run {
    val vector = ImageVector.Builder("Moon", defaultWidth = 24.dp, defaultHeight = 24.dp, viewportWidth = 24f, viewportHeight = 24f)
    vector.path(
        pathFillType = PathFillType.NonZero,
        fill = null,
        stroke = SolidColor(Color.Black),
        strokeLineWidth = 2f,
        strokeLineCap = StrokeCap.Round,
        strokeLineJoin = StrokeJoin.Round,
    ) {
        moveTo(20.985f, 12.486f)
        arcTo(Rect(2.9981f, 3.0009f, 20.9981f, 21.0009f), 3.09f, 263.814f, forceMoveTo = true)
        relativeCurveTo(0.405f, -0.022f, 0.617f, 0.46f, 0.402f, 0.803f)
        arcTo(Rect(11.002f, 0.997f, 23.002f, 12.997f), -147.994f, -154.012f, forceMoveTo = true)
        relativeCurveTo(0.344f, -0.215f, 0.825f, -0.004f, 0.803f, 0.401f)
    }
    vector.build()
}
