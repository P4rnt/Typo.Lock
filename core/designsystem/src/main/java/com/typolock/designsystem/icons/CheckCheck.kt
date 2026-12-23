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

public val CheckCheck: ImageVector = run {
    val vector = ImageVector.Builder("CheckCheck", defaultWidth = 24.dp, defaultHeight = 24.dp, viewportWidth = 24f, viewportHeight = 24f)
    vector.path(
        pathFillType = PathFillType.NonZero,
        fill = null,
        stroke = SolidColor(Color.Black),
        strokeLineWidth = 2f,
        strokeLineCap = StrokeCap.Round,
        strokeLineJoin = StrokeJoin.Round,
    ) {
        moveTo(18f, 6f)
        lineTo(7f, 17f)
        relativeLineTo(-5f, -5f)
    }
    vector.path(
        pathFillType = PathFillType.NonZero,
        fill = null,
        stroke = SolidColor(Color.Black),
        strokeLineWidth = 2f,
        strokeLineCap = StrokeCap.Round,
        strokeLineJoin = StrokeJoin.Round,
    ) {
        relativeMoveTo(22f, 10f)
        relativeLineTo(-7.5f, 7.5f)
        lineTo(13f, 16f)
    }
    vector.build()
}
