package com.poswal.noor.core.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

/** Task 2: Pure Kotlin unit tests for SearchText.normalize and SearchQuery.match. */
class SearchTextTest {
    @Test
    fun normalizeStripsHarakatAndUnifiesArabicAndUrduLetters() {
        assertEquals("الرحمن", SearchText.normalize("ٱلرَّحْمَـٰنِ"))
        assertEquals("ا", SearchText.normalize("ٱ"))
        assertEquals("ا", SearchText.normalize("أ"))
        assertEquals("ا", SearchText.normalize("إ"))
        assertEquals("ا", SearchText.normalize("آ"))
        assertEquals("ي", SearchText.normalize("ى"))
        assertEquals("ي", SearchText.normalize("ی"))
        assertEquals("ك", SearchText.normalize("ک"))
        assertEquals("Mercy Guide", SearchText.normalize("Mercy Guide"))
        assertEquals("दया और कृपा", SearchText.normalize("दया और कृपा"))
    }

    @Test
    fun queryMatchBuildsQuotedPrefixPhrasesAndLimitsWords() {
        assertEquals("\"mercy\"*", SearchQuery.match("mercy"))
        assertEquals("\"mercy\"* \"guide\"*", SearchQuery.match("  mercy   guide  "))
        assertEquals("\"mercy\"*", SearchQuery.match("\"mercy\""))
        assertEquals(
            "\"w1\"* \"w2\"* \"w3\"* \"w4\"* \"w5\"* \"w6\"* \"w7\"* \"w8\"*",
            SearchQuery.match("w1 w2 w3 w4 w5 w6 w7 w8 w9")
        )
        assertEquals("\"الرحمن\"*", SearchQuery.match("ٱلرَّحْمَـٰنِ"))
    }

    @Test
    fun queryMatchReturnsNullForEmptyTooShortOrPunctuationOnly() {
        assertNull(SearchQuery.match(""))
        assertNull(SearchQuery.match("   "))
        assertNull(SearchQuery.match("a"))
        assertNull(SearchQuery.match("!!!"))
        assertNull(SearchQuery.match("\"\"\""))
    }
}
