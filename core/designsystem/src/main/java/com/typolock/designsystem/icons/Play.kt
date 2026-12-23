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

public val Play: ImageVector = run {
    val vector = ImageVector.Builder("Play", defaultWidth = 24.dp, defaultHeight = 24.dp, viewportWidth = 24f, viewportHeight = 24f)
    vector.path(
        pathFillType = PathFillType.NonZero,
        fill = null,
        stroke = SolidColor(Color.Black),
        strokeLineWidth = 2f,
        strokeLineCap = StrokeCap.Round,
        strokeLineJoin = StrokeJoin.Round,
    ) {
        moveTo(5f, 5f)
        arcTo(Rect(5f, 2.9994f, 9f, 6.9994f), 179.983f, 120.282f, forceMoveTo = true)
        relativeLineTo(11.997f, 6.998f)
        arcTo(Rect(17.0012f, 9.9999f, 21.0012f, 13.9999f), -59.8754f, 119.651f, forceMoveTo = true)
        relativeLineTo(-12f, 7f)
        arcTo(Rect(5f, 17.0006f, 9f, 21.0006f), 59.735f, 120.282f, forceMoveTo = true)
        close()
    }
    vector.build()
}
