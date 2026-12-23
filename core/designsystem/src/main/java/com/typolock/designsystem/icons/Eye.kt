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

public val Eye: ImageVector = run {
    val vector = ImageVector.Builder("Eye", defaultWidth = 24.dp, defaultHeight = 24.dp, viewportWidth = 24f, viewportHeight = 24f)
    vector.path(
        pathFillType = PathFillType.NonZero,
        fill = null,
        stroke = SolidColor(Color.Black),
        strokeLineWidth = 2f,
        strokeLineCap = StrokeCap.Round,
        strokeLineJoin = StrokeJoin.Round,
    ) {
        moveTo(2.062f, 12.348f)
        arcTo(Rect(1.9995f, 11f, 3.9995f, 13f), 159.635f, 40.7301f, forceMoveTo = true)
        arcTo(Rect(1.25f, 5.0006f, 22.75f, 26.5006f), -157.588f, 135.176f, forceMoveTo = true)
        arcTo(Rect(20.0005f, 11f, 22.0005f, 13f), -20.365f, 40.7301f, forceMoveTo = true)
        arcTo(Rect(1.25f, -2.5006f, 22.75f, 18.9994f), 22.4122f, 135.176f, forceMoveTo = true)
    }
    vector.path(
        pathFillType = PathFillType.NonZero,
        fill = null,
        stroke = SolidColor(Color.Black),
        strokeLineWidth = 2f,
        strokeLineCap = StrokeCap.Round,
        strokeLineJoin = StrokeJoin.Round,
    ) {
        moveTo(9f, 12f)
        arcTo(Rect(9f, 9f, 15f, 15f), 180f, 180f, forceMoveTo = true)
        arcTo(Rect(9f, 9f, 15f, 15f), 0f, 180f, forceMoveTo = true)
    }
    vector.build()
}
