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

public val Zap: ImageVector = run {
    val vector = ImageVector.Builder("Zap", defaultWidth = 24.dp, defaultHeight = 24.dp, viewportWidth = 24f, viewportHeight = 24f)
    vector.path(
        pathFillType = PathFillType.NonZero,
        fill = null,
        stroke = SolidColor(Color.Black),
        strokeLineWidth = 2f,
        strokeLineCap = StrokeCap.Round,
        strokeLineJoin = StrokeJoin.Round,
    ) {
        moveTo(15.914f, 4f)
        arcTo(Rect(12.9995f, 2.0008f, 15.9995f, 5.0008f), 19.4379f, -154.375f, forceMoveTo = true)
        relativeLineTo(-9f, 9f)
        arcTo(Rect(4.0003f, 11f, 7.0003f, 14f), -134.982f, -135.006f, forceMoveTo = true)
        relativeHorizontalLineTo(4.002f)
        arcTo(Rect(9.0014f, 14f, 10.0014f, 15f), -89.9267f, 109.317f, forceMoveTo = true)
        lineTo(8.086f, 20f)
        arcTo(Rect(8.0005f, 18.9992f, 11.0005f, 21.9992f), -160.562f, -154.429f, forceMoveTo = true)
        relativeLineTo(9f, -9f)
        arcTo(Rect(16.9997f, 10f, 19.9997f, 13f), 44.9644f, -134.952f, forceMoveTo = true)
        relativeHorizontalLineTo(-3.997f)
        arcTo(Rect(14.0023f, 9f, 15.0023f, 10f), 89.9182f, 109.594f, forceMoveTo = true)
        close()
    }
    vector.build()
}
