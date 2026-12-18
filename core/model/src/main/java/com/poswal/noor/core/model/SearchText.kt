package com.poswal.noor.core.model

/**
 * Text of the search columns, and the same function for what the person types. Only used to find ayahs;
 * the text shown on screen always stays as the source sent it.
 */
object SearchText {
    // Alef maqsura and Persian/Urdu yeh become Arabic yeh; Persian/Urdu kaf becomes Arabic kaf.
    fun normalize(text: String): String = ArabicSearchText.normalize(text)
        .replace('\u0649', '\u064A')
        .replace('\u06CC', '\u064A')
        .replace('\u06A9', '\u0643')
}

/** Turns what the person typed into an FTS4 MATCH expression, so odd characters can never break the query. */
object SearchQuery {
    const val MAX_WORDS = 8
    const val MIN_LENGTH = 2

    private val spaces = Regex("\\s+")

    /**
     * Each word becomes a quoted prefix phrase, e.g. `"mercy"* "الرحم"*`; all words must match (AND).
     * The database splits the phrase with the same tokenizer that built the index, so no tokenizer rule is repeated here.
     * Null when there is nothing to search for.
     */
    fun match(input: String): String? {
        val words = SearchText.normalize(input)
            .split(spaces)
            .map { it.replace("\"", "") }
            .filter { word -> word.any { it.isLetterOrDigit() } }
            .take(MAX_WORDS)
        if (words.sumOf { it.length } < MIN_LENGTH) return null
        return words.joinToString(" ") { "\"$it\"*" }
    }
}
