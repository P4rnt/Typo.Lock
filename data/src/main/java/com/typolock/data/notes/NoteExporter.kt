package com.typolock.data.notes

import android.content.Context
import android.graphics.Color
import android.graphics.Canvas
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import android.text.StaticLayout
import android.text.TextPaint
import com.typolock.domain.model.Note
import com.typolock.domain.notes.NoteText
import java.io.File
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter

/**
 * Markdown / PDF rendering + cache-file writing for a single note
 * (Phase 9 export). Files land in cacheDir/notes and are shared via
 * FileProvider. [toMarkdown] is pure and unit-tested.
 */
object NoteExporter {

    /** Title, body and hashtags as a Markdown document. */
    fun toMarkdown(note: Note): String {
        val title = note.title.ifBlank { "Untitled" }
        val tags = NoteText.extractTags("${note.title}\n${note.body}")
        return buildString {
            append("# ").append(title).append("\n\n")
            append(note.body.trim()).append("\n\n")
            append("---\n")
            append("Created: ").append(formatDate(note.createdAt))
                .append(" · Updated: ").append(formatDate(note.updatedAt)).append("\n")
            if (tags.isNotEmpty()) {
                append("Tags: ").append(tags.joinToString(" ") { "#$it" }).append("\n")
            }
        }
    }

    /** Writes the note as a .md file in cacheDir/notes; returns the file. */
    fun writeMarkdownFile(context: Context, note: Note): File {
        val file = File(notesDir(context), "note-${note.id}.md")
        file.writeText(toMarkdown(note))
        return file
    }

    /**
     * Renders the note as a paginated PDF (US Letter, monospace typewriter
     * look) in cacheDir/notes; returns the file.
     */
    fun writePdfFile(context: Context, note: Note): File {
        val file = File(notesDir(context), "note-${note.id}.pdf")

        val pageWidth = 612
        val pageHeight = 792
        val margin = 48f
        val contentWidth = (pageWidth - margin * 2).toInt()

        val titlePaint = TextPaint().apply {
            typeface = Typeface.create(Typeface.MONOSPACE, Typeface.BOLD)
            textSize = 20f
            color = Color.BLACK
        }
        val bodyPaint = TextPaint().apply {
            typeface = Typeface.MONOSPACE
            textSize = 13f
            color = Color.BLACK
        }

        val titleText = note.title.ifBlank { "Untitled" }
        val titleLayout = StaticLayout.Builder
            .obtain(titleText, 0, titleText.length, titlePaint, contentWidth)
            .setLineSpacing(2f, 1.15f)
            .build()
        val bodyLayout = StaticLayout.Builder
            .obtain(note.body, 0, note.body.length, bodyPaint, contentWidth)
            .setLineSpacing(4f, 1.25f)
            .build()

        val gap = 18f

        // Manual pagination: draw line by line, rolling to a new page
        // when the next line would cross the bottom margin.
        val document = PdfDocument()
        var pageNumber = 1
        var pdfPage = document.startPage(pageInfo(pageWidth, pageHeight, pageNumber))
        var canvas = pdfPage.canvas
        var y = margin

        fun newPage() {
            document.finishPage(pdfPage)
            pageNumber++
            pdfPage = document.startPage(pageInfo(pageWidth, pageHeight, pageNumber))
            canvas = pdfPage.canvas
            y = margin
        }

        fun drawFlow(layout: StaticLayout, paint: TextPaint) {
            for (line in 0 until layout.lineCount) {
                val lineHeight = (layout.getLineBottom(line) - layout.getLineTop(line)).toFloat()
                if (y + lineHeight > pageHeight - margin) newPage()
                drawLayoutLine(canvas, layout, line, margin, y, paint)
                y += lineHeight
            }
        }

        drawFlow(titleLayout, titlePaint)
        y += gap
        drawFlow(bodyLayout, bodyPaint)

        document.finishPage(pdfPage)
        file.outputStream().use { document.writeTo(it) }
        document.close()
        return file
    }

    private fun pageInfo(width: Int, height: Int, number: Int): PdfDocument.PageInfo =
        PdfDocument.PageInfo.Builder(width, height, number).create()

    private fun drawLayoutLine(
        canvas: Canvas,
        layout: StaticLayout,
        line: Int,
        x: Float,
        top: Float,
        paint: TextPaint,
    ) {
        val text = layout.text.substring(layout.getLineStart(line), layout.getLineEnd(line))
        canvas.drawText(text, x, top + layout.getLineBaseline(line), paint)
    }

    private fun notesDir(context: Context): File =
        File(context.cacheDir, "notes").apply { mkdirs() }

    private fun formatDate(epochMs: Long): String =
        DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm")
            .format(Instant.ofEpochMilli(epochMs).atZone(ZoneId.systemDefault()))
}
