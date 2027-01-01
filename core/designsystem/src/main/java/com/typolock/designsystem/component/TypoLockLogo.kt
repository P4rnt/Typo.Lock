package com.typolock.designsystem.component

import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.graphicsLayer
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import com.typolock.designsystem.theme.CarbonElevated
import com.typolock.designsystem.theme.Graphite
import com.typolock.designsystem.theme.InkBlack
import com.typolock.designsystem.theme.NeonOrange
import com.typolock.designsystem.theme.OffWhite

/**
 * TYPO·LOCK brand mark: a tactile keycap, a light inner tile, a padlock
 * and the orange typewriter cursor. Kept as Compose drawing so the same
 * mark can animate in the cinematic reveal without a raster asset.
 */
@Composable
fun TypoLockLogo(
    modifier: Modifier = Modifier,
    keyScale: Float = 1f,
    shackleRotationDeg: Float = 0f,
    cursorAlpha: Float = 1f,
    keycapColor: Color = CarbonElevated,
    innerColor: Color = OffWhite,
    lockColor: Color = InkBlack,
    cursorColor: Color = NeonOrange,
) {
    Canvas(
        modifier = modifier.graphicsLayer {
            scaleX = keyScale.coerceAtLeast(0f)
            scaleY = keyScale.coerceAtLeast(0f)
        },
    ) {
        val unit = size.minDimension / 108f
        fun point(x: Float, y: Float) = Offset(x * unit, y * unit)
        fun box(x: Float, y: Float, width: Float, height: Float) =
            Size(width * unit, height * unit)

        // Soft keycap shadow and the dark outer key.
        drawRoundRect(
            color = Color(0xFF050505),
            topLeft = point(24f, 29f),
            size = box(60f, 60f),
            cornerRadius = CornerRadius(17f * unit),
        )
        drawRoundRect(
            color = keycapColor,
            topLeft = point(24f, 24f),
            size = box(60f, 60f),
            cornerRadius = CornerRadius(17f * unit),
        )
        drawRoundRect(
            color = Graphite,
            topLeft = point(24f, 24f),
            size = box(60f, 60f),
            cornerRadius = CornerRadius(17f * unit),
            style = Stroke(width = 1.5f * unit),
        )

        // Light inner tile gives the mark the reference's keycap depth.
        drawRoundRect(
            color = innerColor,
            topLeft = point(34f, 34f),
            size = box(40f, 40f),
            cornerRadius = CornerRadius(10f * unit),
        )
        drawRoundRect(
            color = Color(0xFFD8D8DC),
            topLeft = point(39f, 68f),
            size = box(30f, 3f),
            cornerRadius = CornerRadius(1.5f * unit),
        )

        // Padlock shackle rotates open during the reveal.
        rotate(degrees = shackleRotationDeg, pivot = point(54f, 52f)) {
            drawArc(
                color = lockColor,
                startAngle = 180f,
                sweepAngle = 180f,
                useCenter = false,
                topLeft = point(46f, 39f),
                size = box(16f, 19f),
                style = Stroke(
                    width = 4f * unit,
                    cap = StrokeCap.Round,
                ),
            )
        }
        drawRoundRect(
            color = lockColor,
            topLeft = point(43f, 51f),
            size = box(22f, 18f),
            cornerRadius = CornerRadius(4f * unit),
        )
        drawCircle(
            color = cursorColor.copy(alpha = cursorAlpha),
            radius = 2.2f * unit,
            center = point(54f, 58f),
        )
        drawRoundRect(
            color = cursorColor.copy(alpha = cursorAlpha),
            topLeft = point(54f, 61f),
            size = box(2.5f, 4f),
            cornerRadius = CornerRadius(1.25f * unit),
        )

        // Orange cursor is the writing/focus accent, not a second logo.
        drawRoundRect(
            color = cursorColor.copy(alpha = cursorAlpha),
            topLeft = point(67f, 42f),
            size = box(4f, 25f),
            cornerRadius = CornerRadius(2f * unit),
        )
    }
}
