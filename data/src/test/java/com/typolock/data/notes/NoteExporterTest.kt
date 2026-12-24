package com.typolock.data.notes

import com.typolock.domain.model.Note
import org.junit.Assert.assertTrue
import org.junit.Test

class NoteExporterTest {

    private fun note(
        title: String = "DSA Day 1",
        body: String = "Trees revise karna hai #study",
    ) = Note(id = 3, title = title, body = body, createdAt = 0, updatedAt = 0)

    @Test
    fun markdownContainsTitleBodyAndFooter() {
        val markdown = NoteExporter.toMarkdown(note())

        assertTrue(markdown.startsWith("# DSA Day 1"))
        assertTrue(markdown.contains("Trees revise karna hai #study"))
        assertTrue(markdown.contains("Created:"))
        assertTrue(markdown.contains("Updated:"))
        assertTrue(markdown.contains("Tags: #study"))
    }

    @Test
    fun markdownFallsBackToUntitled() {
        val markdown = NoteExporter.toMarkdown(note(title = ""))

        assertTrue(markdown.startsWith("# Untitled"))
    }

    @Test
    fun markdownOmitsTagsLineWhenNoHashtags() {
        val markdown = NoteExporter.toMarkdown(note(body = "plain text only"))

        assertTrue(!markdown.contains("Tags:"))
    }
}
