package com.poswal.noor.core.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Test

/** Placeholder text only. */
class AyahTextTest {
    private val surah = (1..7).map { AyahText(it, "arabic $it", "translation $it") }

    @Test
    fun completeSurahPasses() = assertTrue(SurahIntegrity.isComplete(1, surah))

    @Test
    fun missingReorderedOrBlankFails() {
        assertFalse(SurahIntegrity.isComplete(1, surah.dropLast(1)))
        assertFalse(SurahIntegrity.isComplete(1, surah.reversed()))
        assertFalse(SurahIntegrity.isComplete(1, surah.map { if (it.ayah == 3) it.copy(arabic = " ") else it }))
    }

    @Test
    fun hashSeesEveryChange() {
        val original = SurahIntegrity.sha256(surah)
        assertEquals(64, original.length)
        assertEquals(original, SurahIntegrity.sha256(surah.toList()))
        assertNotEquals(original, SurahIntegrity.sha256(surah.map { it.copy(translation = it.translation + " ") }))
        assertNotEquals(
            SurahIntegrity.sha256(listOf(AyahText(1, "ab", "c"))),
            SurahIntegrity.sha256(listOf(AyahText(1, "a", "bc")))
        )
    }

    @Test
    fun shareKeepsTextUnchanged() {
        val text = AyahText(2, "  arabic  ", "translation\nsecond line")
        val expected = "  arabic  \n\ntranslation\nsecond line\n\n1:2\n\nSource: sample"
        assertEquals(expected, ShareText.ayah(AyahRef(1, 2), text, "Source: sample"))
    }

    @Test
    fun shareNeedsSourceAndMatchingAyah() {
        assertThrows(IllegalArgumentException::class.java) { ShareText.ayah(AyahRef(1, 2), surah[1], "") }
        assertThrows(IllegalArgumentException::class.java) { ShareText.ayah(AyahRef(1, 3), surah[1], "Source: sample") }
    }

    @Test
    fun searchTextDropsMarksAndUnifiesAlef() {
        // A made-up word: alef-hamza, fatha, beh, shadda, tatweel.
        assertEquals("اب", ArabicSearchText.normalize("أَبّـ"))
        assertEquals("abc", ArabicSearchText.normalize("abc"))
    }
}
