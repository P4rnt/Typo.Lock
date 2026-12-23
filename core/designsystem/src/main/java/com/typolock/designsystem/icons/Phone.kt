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

public val Phone: ImageVector = run {
    val vector = ImageVector.Builder("Phone", defaultWidth = 24.dp, defaultHeight = 24.dp, viewportWidth = 24f, viewportHeight = 24f)
    vector.path(
        pathFillType = PathFillType.NonZero,
        fill = null,
        stroke = SolidColor(Color.Black),
        strokeLineWidth = 2f,
        strokeLineCap = StrokeCap.Round,
        strokeLineJoin = StrokeJoin.Round,
    ) {
        moveTo(13.832f, 16.568f)
        arcTo(Rect(13.2493f, 14.6593f, 15.2493f, 16.6593f), 114.667f, -77.3843f, forceMoveTo = true)
        relativeLineTo(0.355f, -0.465f)
        arcTo(Rect(15f, 15f, 19f, 19f), -143.13f, 53.1301f, forceMoveTo = true)
        relativeHorizontalLineTo(3f)
        arcTo(Rect(18f, 15f, 22f, 19f), -90f, 90f, forceMoveTo = true)
        relativeVerticalLineTo(3f)
        arcTo(Rect(18f, 18f, 22f, 22f), 0f, 90f, forceMoveTo = true)
        arcTo(Rect(2f, -14f, 38f, 22f), 90f, 90f, forceMoveTo = true)
        arcTo(Rect(2f, 2f, 6f, 6f), 180f, 90f, forceMoveTo = true)
        relativeHorizontalLineTo(3f)
        arcTo(Rect(5f, 2f, 9f, 6f), -90f, 90f, forceMoveTo = true)
        relativeVerticalLineTo(3f)
        arcTo(Rect(5f, 5f, 9f, 9f), 0f, 53.1301f, forceMoveTo = true)
        relativeLineTo(-0.468f, 0.351f)
        arcTo(Rect(7.3389f, 8.7458f, 9.3389f, 10.7458f), -127.364f, -78.6254f, forceMoveTo = true)
        arcTo(Rect(6.0002f, -9.9999f, 34.0002f, 18.0001f), 153.787f, -37.6456f, forceMoveTo = true)
    }
    vector.build()
}
