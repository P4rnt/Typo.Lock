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

public val CircleUserRound: ImageVector = run {
    val vector = ImageVector.Builder("CircleUserRound", defaultWidth = 24.dp, defaultHeight = 24.dp, viewportWidth = 24f, viewportHeight = 24f)
    vector.path(
        pathFillType = PathFillType.NonZero,
        fill = null,
        stroke = SolidColor(Color.Black),
        strokeLineWidth = 2f,
        strokeLineCap = StrokeCap.Round,
        strokeLineJoin = StrokeJoin.Round,
    ) {
        moveTo(17.925f, 20.056f)
        arcTo(Rect(5.9996f, 14.9991f, 17.9996f, 26.9991f), -9.0432f, -161.923f, forceMoveTo = true)
    }
    vector.path(
        pathFillType = PathFillType.NonZero,
        fill = null,
        stroke = SolidColor(Color.Black),
        strokeLineWidth = 2f,
        strokeLineCap = StrokeCap.Round,
        strokeLineJoin = StrokeJoin.Round,
    ) {
        moveTo(8f, 11f)
        arcTo(Rect(8f, 7f, 16f, 15f), 180f, 180f, forceMoveTo = true)
        arcTo(Rect(8f, 7f, 16f, 15f), 0f, 180f, forceMoveTo = true)
    }
    vector.path(
        pathFillType = PathFillType.NonZero,
        fill = null,
        stroke = SolidColor(Color.Black),
        strokeLineWidth = 2f,
        strokeLineCap = StrokeCap.Round,
        strokeLineJoin = StrokeJoin.Round,
    ) {
        moveTo(2f, 12f)
        arcTo(Rect(2f, 2f, 22f, 22f), 180f, 180f, forceMoveTo = true)
        arcTo(Rect(2f, 2f, 22f, 22f), 0f, 180f, forceMoveTo = true)
    }
    vector.build()
}
