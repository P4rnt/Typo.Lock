package com.typolock.designsystem.icons

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathFillType
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp

/** Lucide icon (2px stroke, 24dp grid). Generated from lucide-icons/lucide - do not hand-edit. */

public val Smartphone: ImageVector = run {
    val vector = ImageVector.Builder("Smartphone", defaultWidth = 24.dp, defaultHeight = 24.dp, viewportWidth = 24f, viewportHeight = 24f)
    vector.addPath(
        pathData = "M 8,2 L 16,2 A 2,2 0 0 1 18,4 L 18,20 A 2,2 0 0 1 16,22 L 8,22 A 2,2 0 0 1 6,20 L 6,4 A 2,2 0 0 1 8,2 Z",
        pathFillType = PathFillType.NonZero,
        fill = null,
        stroke = SolidColor(Color.Black),
        strokeLineWidth = 2f,
        strokeLineCap = StrokeCap.Round,
        strokeLineJoin = StrokeJoin.Round,
        strokeMiterLimit = 4f,
    )
    vector.addPath(
        pathData = "M12 18h.01",
        pathFillType = PathFillType.NonZero,
        fill = null,
        stroke = SolidColor(Color.Black),
        strokeLineWidth = 2f,
        strokeLineCap = StrokeCap.Round,
        strokeLineJoin = StrokeJoin.Round,
        strokeMiterLimit = 4f,
    )
    vector.build()
}
