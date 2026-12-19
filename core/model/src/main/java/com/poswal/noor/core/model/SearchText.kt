package com.poswal.noor.core.model

/**
 * Text of the search columns, and the same function for what the person types. Only used to find ayahs;
 * the text shown on screen always stays as the source sent it.
 */
object SearchText {
    private const val INDIC_START = '\u0900'
    private const val INDIC_END = '\u0DFF'

    // Alef maqsura and Persian/Urdu yeh become Arabic yeh; Persian/Urdu kaf becomes Arabic kaf.
    fun normalize(text: String): String = ArabicSearchText.normalize(text)
        .replace('\u0649', '\u064A')
        .replace('\u06CC', '\u064A')
        .replace('\u06A9', '\u0643')

    /**
     * What goes into the search columns and what the person's query is turned into: [normalize], and then every vowel sign
     * and other combining mark of the Indic scripts (Devanagari to Malayalam) is written as `q` plus 3 hex digits.
     * Reason: the tokenizer (unicode61) treats combining marks as separators, so a Hindi word such as कृपा would be cut into
     * pieces and match unrelated text (Antigravity, 2026-12-19). Plain ASCII letters and digits are always token characters,
     * so the word stays whole. Index and query use this same function. Never used for display.
     */
    fun forIndex(text: String): String {
        val base = normalize(text)
        if (base.none { isIndicMark(it) }) return base
        return buildString(base.length + 16) {
            for (c in base) {
                if (isIndicMark(c)) append('q').append((c - INDIC_START).toString(16).padStart(3, '0')) else append(c)
            }
        }
    }

    private fun isIndicMark(c: Char): Boolean {
        if (c !in INDIC_START..INDIC_END) return false
        return when (c.category) {
            CharCategory.NON_SPACING_MARK, CharCategory.COMBINING_SPACING_MARK, CharCategory.ENCLOSING_MARK -> true
            else -> false
        }
    }
}

/** Turns what the person typed into an FTS4 MATCH expression, so odd characters can never break the query. */
object SearchQuery {
    const val MAX_WORDS = 8
    const val MIN_LENGTH = 2

    private val spaces = Regex("\\s+")

    /**
     * Each word becomes a quoted prefix phrase in FTS4 syntax, e.g. `"mercy*" "الرحم*"`: the star goes INSIDE the quotes
     * (`"mercy"*` is FTS5 syntax and finds nothing in FTS4). All words must match (AND).
     * The word is turned into index form first ([SearchText.forIndex]); the database then splits the phrase with the same
     * tokenizer that built the index. Quotes and stars the person typed are dropped. Null when there is nothing to search for.
     */
    fun match(input: String): String? {
        val words = SearchText.forIndex(input)
            .split(spaces)
            .map { it.replace("\"", "").replace("*", "") }
            .filter { word -> word.any { it.isLetterOrDigit() } }
            .take(MAX_WORDS)
        if (words.sumOf { it.length } < MIN_LENGTH) return null
        return words.joinToString(" ") { "\"$it*\"" }
    }
}
