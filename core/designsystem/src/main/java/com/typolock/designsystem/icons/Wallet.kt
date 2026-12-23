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

public val Wallet: ImageVector = run {
    val vector = ImageVector.Builder("Wallet", defaultWidth = 24.dp, defaultHeight = 24.dp, viewportWidth = 24f, viewportHeight = 24f)
    vector.path(
        pathFillType = PathFillType.NonZero,
        fill = null,
        stroke = SolidColor(Color.Black),
        strokeLineWidth = 2f,
        strokeLineCap = StrokeCap.Round,
        strokeLineJoin = StrokeJoin.Round,
    ) {
        moveTo(19f, 7f)
        verticalLineTo(4f)
        arcTo(Rect(17f, 3f, 19f, 5f), 0f, -90f, forceMoveTo = true)
        horizontalLineTo(5f)
        arcTo(Rect(3f, 3f, 7f, 7f), -90f, -180f, forceMoveTo = true)
        relativeHorizontalLineTo(15f)
        arcTo(Rect(19f, 7f, 21f, 9f), -90f, 90f, forceMoveTo = true)
        relativeVerticalLineTo(4f)
        relativeHorizontalLineTo(-3f)
        arcTo(Rect(16f, 12f, 20f, 16f), -90f, -180f, forceMoveTo = true)
        relativeHorizontalLineTo(3f)
        arcTo(Rect(20f, 14f, 22f, 16f), 90f, -90f, forceMoveTo = true)
        relativeVerticalLineTo(-2f)
        arcTo(Rect(20f, 12f, 22f, 14f), 0f, -90f, forceMoveTo = true)
    }
    vector.path(
        pathFillType = PathFillType.NonZero,
        fill = null,
        stroke = SolidColor(Color.Black),
        strokeLineWidth = 2f,
        strokeLineCap = StrokeCap.Round,
        strokeLineJoin = StrokeJoin.Round,
    ) {
        moveTo(3f, 5f)
        relativeVerticalLineTo(14f)
        arcTo(Rect(3f, 17f, 7f, 21f), 180f, -90f, forceMoveTo = true)
        relativeHorizontalLineTo(15f)
        arcTo(Rect(19f, 19f, 21f, 21f), 90f, -90f, forceMoveTo = true)
        relativeVerticalLineTo(-4f)
    }
    vector.build()
}
