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

public val Tag: ImageVector = run {
    val vector = ImageVector.Builder("Tag", defaultWidth = 24.dp, defaultHeight = 24.dp, viewportWidth = 24f, viewportHeight = 24f)
    vector.path(
        pathFillType = PathFillType.NonZero,
        fill = null,
        stroke = SolidColor(Color.Black),
        strokeLineWidth = 2f,
        strokeLineCap = StrokeCap.Round,
        strokeLineJoin = StrokeJoin.Round,
    ) {
        moveTo(12.586f, 2.586f)
        arcTo(Rect(9.1716f, 2f, 13.1716f, 6f), -44.9913f, -44.9964f, forceMoveTo = true)
        horizontalLineTo(4f)
        arcTo(Rect(2f, 2f, 6f, 6f), -90f, -90f, forceMoveTo = true)
        relativeVerticalLineTo(7.172f)
        arcTo(Rect(2f, 9.1716f, 6f, 13.1716f), 179.988f, -44.9964f, forceMoveTo = true)
        relativeLineTo(8.704f, 8.704f)
        arcTo(Rect(10.574f, 17.1431f, 15.426f, 21.9951f), 134.819f, -89.6371f, forceMoveTo = true)
        relativeLineTo(6.58f, -6.58f)
        arcTo(Rect(17.1431f, 10.574f, 21.9951f, 15.426f), 44.8186f, -89.6371f, forceMoveTo = true)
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
        moveTo(7f, 7.5f)
        arcTo(Rect(7f, 7f, 8f, 8f), 180f, 180f, forceMoveTo = true)
        arcTo(Rect(7f, 7f, 8f, 8f), 0f, 180f, forceMoveTo = true)
    }
    vector.build()
}
