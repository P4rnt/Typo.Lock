package com.typolock.designsystem.icons

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathFillType
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.PathNode
import androidx.compose.ui.unit.dp

/** Lucide icon (2px stroke, 24dp grid). Generated from lucide-icons/lucide - do not hand-edit. */

public val CheckCheck: ImageVector = run {
    val vector = ImageVector.Builder("CheckCheck", defaultWidth = 24.dp, defaultHeight = 24.dp, viewportWidth = 24f, viewportHeight = 24f)
    vector.addPath(
        pathData = listOf(
            PathNode.MoveTo(18f, 6f, false),
            PathNode.LineTo(7f, 17f, false),
            PathNode.LineTo(2f, 12f, false),
        ),
        pathFillType = PathFillType.NonZero,
        fill = null,
        stroke = SolidColor(Color.Black),
        strokeLineWidth = 2f,
        strokeLineCap = StrokeCap.Round,
        strokeLineJoin = StrokeJoin.Round,
    )
    vector.addPath(
        pathData = listOf(
            PathNode.MoveTo(22f, 10f, false),
            PathNode.LineTo(14.5f, 17.5f, false),
            PathNode.LineTo(13f, 16f, false),
        ),
        pathFillType = PathFillType.NonZero,
        fill = null,
        stroke = SolidColor(Color.Black),
        strokeLineWidth = 2f,
        strokeLineCap = StrokeCap.Round,
        strokeLineJoin = StrokeJoin.Round,
    )
    vector.build()
}
