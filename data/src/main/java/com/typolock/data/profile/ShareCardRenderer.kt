package com.typolock.data.profile

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.Typeface
import java.io.File
import java.io.FileOutputStream
import java.util.Locale

/**
 * 9:16 Instagram-Story share card (Phase 10, S15). Drawn directly on a
 * 1080×1920 bitmap: dark ink background, level, stacked tower blocks,
 * stats and the TYPO·LOCK watermark bottom-right.
 */
object ShareCardRenderer {

    private const val WIDTH = 1080
    private const val HEIGHT = 1920

    fun writeShareCard(
        context: Context,
        name: String,
        levelLabel: String,
        floors: Int,
        hoursSavedLabel: String,
        bestStreakDays: Int,
        wordsTyped: Int,
    ): File {
        val bitmap = Bitmap.createBitmap(WIDTH, HEIGHT, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)

        val ink = 0xFF0E0E10.toInt()
        val raised = 0xFF2C2C30.toInt()
        val paper = 0xFFF5F5F7.toInt()
        val muted = 0xFF9A9AA0.toInt()
        val orange = 0xFFFF5E1A.toInt()

        canvas.drawColor(ink)
        val margin = 72f

        val brandPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = orange
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
            textSize = 54f
        }
        canvas.drawText("TYPO·LOCK", margin, 150f, brandPaint)

        val namePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = muted
            typeface = Typeface.MONOSPACE
            textSize = 44f
        }
        canvas.drawText(name.uppercase(Locale.US), margin, 252f, namePaint)

        val levelPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = paper
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
            textSize = 132f
        }
        canvas.drawText(levelLabel, margin, 412f, levelPaint)

        // Tower blocks centered, growing upward from the baseline;
        // the newest (top) block is orange.
        val blockWidth = 560f
        val blockHeight = 30f
        val blockGap = 12f
        val left = (WIDTH - blockWidth) / 2f
        val baseY = 1170f
        val visible = minOf(floors, 18)
        val blockPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = raised }
        val topPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = orange }
        for (index in 0 until visible) {
            val top = baseY - (index + 1) * blockHeight - index * blockGap
            canvas.drawRoundRect(
                left,
                top,
                left + blockWidth,
                top + blockHeight,
                10f,
                10f,
                if (index == visible - 1) topPaint else blockPaint,
            )
        }
        if (visible == 0) {
            val emptyPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = muted
                typeface = Typeface.MONOSPACE
                textSize = 40f
            }
            canvas.drawText("PEHLI FLOOR KA INTEZAAR HAI", margin, baseY, emptyPaint)
        }

        val labelPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = muted
            typeface = Typeface.MONOSPACE
            textSize = 40f
        }
        val valuePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = paper
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
            textSize = 62f
        }
        val rows = listOf(
            "FLOORS" to floors.toString(),
            "HOURS SAVED" to hoursSavedLabel,
            "BEST STREAK" to "${bestStreakDays}d",
            "WORDS TYPED" to String.format(Locale.US, "%,d", wordsTyped),
        )
        var y = 1330f
        rows.forEach { (label, value) ->
            canvas.drawText(label, margin, y, labelPaint)
            canvas.drawText(value, 560f, y + 6f, valuePaint)
            y += 96f
        }

        val watermarkPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = muted
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
            textSize = 40f
        }
        val watermark = "TYPO·LOCK"
        val watermarkWidth = watermarkPaint.measureText(watermark)
        canvas.drawText(
            watermark,
            WIDTH - margin - watermarkWidth,
            HEIGHT - 56f,
            watermarkPaint,
        )

        val dir = File(context.cacheDir, "shares").apply { mkdirs() }
        val file = File(dir, "tower-share-${System.currentTimeMillis()}.png")
        FileOutputStream(file).use { bitmap.compress(Bitmap.CompressFormat.PNG, 100, it) }
        bitmap.recycle()
        return file
    }
}
