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

public val Lock: ImageVector = run {
    val vector = ImageVector.Builder("Lock", defaultWidth = 24.dp, defaultHeight = 24.dp, viewportWidth = 24f, viewportHeight = 24f)
    vector.path(
        pathFillType = PathFillType.NonZero,
        fill = null,
        stroke = SolidColor(Color.Black),
        strokeLineWidth = 2f,
        strokeLineCap = StrokeCap.Round,
        strokeLineJoin = StrokeJoin.Round,
    ) {
        moveTo(5f, 11f)
        lineTo(19f, 11f)
        arcTo(Rect(17f, 11f, 21f, 15f), -90f, 90f, forceMoveTo = true)
        lineTo(21f, 20f)
        arcTo(Rect(17f, 18f, 21f, 22f), 0f, 90f, forceMoveTo = true)
        lineTo(5f, 22f)
        arcTo(Rect(3f, 18f, 7f, 22f), 90f, 90f, forceMoveTo = true)
        lineTo(3f, 13f)
        arcTo(Rect(3f, 11f, 7f, 15f), 180f, 90f, forceMoveTo = true)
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
        moveTo(7f, 11f)
        verticalLineTo(7f)
        arcTo(Rect(7f, 2f, 17f, 12f), 180f, 180f, forceMoveTo = true)
        relativeVerticalLineTo(4f)
    }
    vector.build()
}
