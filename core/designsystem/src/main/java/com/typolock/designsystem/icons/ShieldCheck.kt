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

public val ShieldCheck: ImageVector = run {
    val vector = ImageVector.Builder("ShieldCheck", defaultWidth = 24.dp, defaultHeight = 24.dp, viewportWidth = 24f, viewportHeight = 24f)
    vector.path(
        pathFillType = PathFillType.NonZero,
        fill = null,
        stroke = SolidColor(Color.Black),
        strokeLineWidth = 2f,
        strokeLineCap = StrokeCap.Round,
        strokeLineJoin = StrokeJoin.Round,
    ) {
        moveTo(20f, 13f)
        relativeCurveTo(0f, 5f, -3.5f, 7.5f, -7.66f, 8.95f)
        arcTo(Rect(11.0191f, 20.0029f, 13.0191f, 22.0029f), 71.2803f, 39.1496f, forceMoveTo = true)
        curveTo(7.5f, 20.5f, 4f, 18f, 4f, 13f)
        verticalLineTo(6f)
        arcTo(Rect(4f, 5f, 6f, 7f), 180f, 90f, forceMoveTo = true)
        relativeCurveTo(2f, 0f, 4.5f, -1.2f, 6.24f, -2.72f)
        arcTo(Rect(10.83f, 1.9996f, 13.17f, 4.3396f), -130.509f, 81.0188f, forceMoveTo = true)
        curveTo(14.51f, 3.81f, 17f, 5f, 19f, 5f)
        arcTo(Rect(18f, 5f, 20f, 7f), -90f, 90f, forceMoveTo = true)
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
        relativeMoveTo(9f, 12f)
        relativeLineTo(2f, 2f)
        relativeLineTo(4f, -4f)
    }
    vector.build()
}
