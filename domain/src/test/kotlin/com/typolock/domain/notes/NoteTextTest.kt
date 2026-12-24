package com.typolock.domain.notes

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class NoteTextTest {

    @Test
    fun extractTagsLowercasesAndDeduplicates() {
        assertEquals(
            listOf("focus", "dsa", "revision-1"),
            NoteText.extractTags("Padho #Focus #DSA #focus #Revision-1 kal"),
        )
    }

    @Test
    fun extractTagsEmptyWhenNone() {
        assertEquals(emptyList<String>(), NoteText.extractTags("koi tag nahi"))
        assertEquals(emptyList<String>(), NoteText.extractTags("#"))
    }

    @Test
    fun countWordsHandlesBlankAndNewlines() {
        assertEquals(0, NoteText.countWords(""))
        assertEquals(0, NoteText.countWords("   \n\t "))
        assertEquals(3, NoteText.countWords(" ek  do\nteen "))
        assertEquals(2, NoteText.countWords("hello_world test-case"))
    }

    @Test
    fun ftsQueryBuildsPrefixedAndTerms() {
        assertEquals("\"deep\"* \"work\"*", NoteText.buildFtsMatchQuery("deep work"))
        assertEquals("\"focus\"*", NoteText.buildFtsMatchQuery("  focus  "))
    }

    @Test
    fun ftsQueryEscapesEmbeddedQuotes() {
        // Token a"b becomes the quoted FTS term "a""b" (quote doubled).
        assertEquals("\"a\"\"b\"*", NoteText.buildFtsMatchQuery("a\"b"))
    }

    @Test
    fun ftsQueryNullForBlankInput() {
        assertNull(NoteText.buildFtsMatchQuery(""))
        assertNull(NoteText.buildFtsMatchQuery("   "))
    }
}
