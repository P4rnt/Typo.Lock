package com.typolock.data.notes

import android.content.Context
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Path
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
import kotlin.math.ceil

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
        val contentHeight = titleLayout.height + gap + bodyLayout.height
        val pageContentHeight = pageHeight - margin * 2
        val pages = maxOf(1, ceil(contentHeight / pageContentHeight).toInt())

        val document = PdfDocument()
        for (page in 0 until pages) {
            val pageInfo = PdfDocument.PageInfo.Builder(pageWidth, pageHeight, page + 1).create()
            val pdfPage = document.startPage(pageInfo)
            val canvas = pdfPage.canvas
            canvas.save()
            // Shift the whole document up per page; the page canvas clips
            // whatever falls outside, which paginates the layouts naturally.
            canvas.translate(0f, -(page * pageContentHeight))
            titleLayout.draw(canvas, Path(), Paint(), margin, margin)
            bodyLayout.draw(canvas, Path(), Paint(), margin, margin + titleLayout.height + gap)
            canvas.restore()
            document.finishPage(pdfPage)
        }
        file.outputStream().use { document.writeTo(it) }
        document.close()
        return file
    }

    private fun notesDir(context: Context): File =
        File(context.cacheDir, "notes").apply { mkdirs() }

    private fun formatDate(epochMs: Long): String =
        DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm")
            .format(Instant.ofEpochMilli(epochMs).atZone(ZoneId.systemDefault()))
}
