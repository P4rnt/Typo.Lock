package com.typolock.domain.notes

/**
 * Pure text helpers for notes (Phase 9): hashtag parsing, word counts
 * and FTS4 MATCH query building. Kept Android-free so every rule is
 * unit-testable on the JVM.
 */
object NoteText {

    private val hashtagRegex = Regex("""#([A-Za-z0-9_][A-Za-z0-9_-]*)""")
    private val whitespace = Regex("\\s+")

    /** Lowercased hashtags in [text], de-duplicated, first-seen order. */
    fun extractTags(text: String): List<String> =
        hashtagRegex.findAll(text)
            .map { it.groupValues[1].lowercase() }
            .distinct()
            .toList()

    /** Word count: whitespace-separated non-blank tokens. */
    fun countWords(text: String): Int =
        text.split(whitespace).count { it.isNotBlank() }

    /**
     * Builds an FTS4 MATCH expression from raw user input: every token
     * becomes a quoted prefix term ("token"*) and terms are AND-ed
     * (space-separated in FTS syntax). Double quotes inside a token are
     * escaped by doubling, per FTS quoting rules. Returns null when the
     * input has no usable tokens.
     */
    fun buildFtsMatchQuery(input: String): String? {
        val terms = input.split(whitespace)
            .map { it.trim() }
            .filter { it.isNotEmpty() }
            .map { "\"" + it.replace("\"", "\"\"") + "\"*" }
        return if (terms.isEmpty()) null else terms.joinToString(" ")
    }
}
