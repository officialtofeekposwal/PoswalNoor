package com.poswal.noor.core.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertSame
import org.junit.Test

/** Tasks 1 & 2: Pure Kotlin unit tests for SearchText.normalize, SearchText.forIndex, and SearchQuery.match. */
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
    fun forIndexEncodesIndicCombiningMarksAndLeavesOtherTextUnchanged() {
        assertEquals("कq043पq03e", SearchText.forIndex("कृपा"))
        assertEquals("q043", SearchText.forIndex("\u0943"))
        assertEquals("Mercy 123!", SearchText.forIndex("Mercy 123!"))
        assertEquals("الرحمن", SearchText.forIndex("ٱلرَّحْمَـٰنِ"))
        val plain = "plain ascii 42"
        assertSame(plain, SearchText.forIndex(plain))
    }

    @Test
    fun queryMatchBuildsFts4QuotedPrefixPhrasesAndLimitsWords() {
        assertEquals("\"mercy*\"", SearchQuery.match("mercy"))
        assertEquals("\"mercy*\" \"guide*\"", SearchQuery.match("  mercy   guide  "))
        assertEquals("\"mercy*\"", SearchQuery.match("\"mercy\""))
        assertEquals("\"mercy*\"", SearchQuery.match("mercy*"))
        assertEquals(
            "\"w1*\" \"w2*\" \"w3*\" \"w4*\" \"w5*\" \"w6*\" \"w7*\" \"w8*\"",
            SearchQuery.match("w1 w2 w3 w4 w5 w6 w7 w8 w9")
        )
        assertEquals("\"الرحمن*\"", SearchQuery.match("ٱلرَّحْمَـٰنِ"))
        assertEquals("\"कq043पq03e*\"", SearchQuery.match("कृपा"))
    }

    @Test
    fun queryMatchReturnsNullForEmptyTooShortOrPunctuationOnly() {
        assertNull(SearchQuery.match(""))
        assertNull(SearchQuery.match("   "))
        assertNull(SearchQuery.match("a"))
        assertNull(SearchQuery.match("!!!"))
        assertNull(SearchQuery.match("\"\"\""))
        assertNull(SearchQuery.match("***"))
    }
}
