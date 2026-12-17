package com.poswal.noor.core.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Test

class QuranIndexTest {
    @Test
    fun totalsMatch() {
        assertEquals(6236, QuranIndex.totalAyahs)
        assertEquals(7, QuranIndex.ayahCount(1))
        assertEquals(286, QuranIndex.ayahCount(2))
        assertEquals(6, QuranIndex.ayahCount(114))
    }

    @Test
    fun juzStartsAreValidAndIncreasing() {
        val expected = listOf(
            1 to 1, 2 to 142, 2 to 253, 3 to 93, 4 to 24, 4 to 148, 5 to 82, 6 to 111, 7 to 88, 8 to 41,
            9 to 93, 11 to 6, 12 to 53, 15 to 1, 17 to 1, 18 to 75, 21 to 1, 23 to 1, 25 to 21, 27 to 56,
            29 to 46, 33 to 31, 36 to 28, 39 to 32, 41 to 47, 46 to 1, 51 to 31, 58 to 1, 67 to 1, 78 to 1
        ).map { (surah, ayah) -> AyahRef(surah, ayah) }
        val starts = (1..QuranIndex.JUZ_COUNT).map { QuranIndex.juzStart(it) }
        assertEquals(expected, starts)
        assertTrue(starts.all { QuranIndex.isValid(it) })
        starts.zipWithNext().forEach { (a, b) ->
            assertTrue("$a is not before $b", a.surah < b.surah || (a.surah == b.surah && a.ayah < b.ayah))
        }
    }

    @Test
    fun juzOfRespectsBoundaries() {
        assertEquals(1, QuranIndex.juzOf(AyahRef(1, 1)))
        assertEquals(1, QuranIndex.juzOf(AyahRef(2, 141)))
        assertEquals(2, QuranIndex.juzOf(AyahRef(2, 142)))
        assertEquals(30, QuranIndex.juzOf(AyahRef(114, 6)))
    }

    @Test
    fun ayahAtCoversAllPositionsAndRejectsBounds() {
        assertEquals(AyahRef(1, 1), QuranIndex.ayahAt(0))
        assertEquals(AyahRef(1, 7), QuranIndex.ayahAt(6))
        assertEquals(AyahRef(2, 1), QuranIndex.ayahAt(7))
        assertEquals(AyahRef(114, 6), QuranIndex.ayahAt(QuranIndex.totalAyahs - 1))
        assertThrows(IllegalArgumentException::class.java) { QuranIndex.ayahAt(-1) }
        assertThrows(IllegalArgumentException::class.java) { QuranIndex.ayahAt(QuranIndex.totalAyahs) }
        for (p in 0 until QuranIndex.totalAyahs) {
            assertTrue("Invalid ref at $p", QuranIndex.isValid(QuranIndex.ayahAt(p)))
        }
    }

    @Test
    fun rejectsWhatDoesNotExist() {
        assertFalse(QuranIndex.isValid(AyahRef(1, 8)))
        assertFalse(QuranIndex.isValid(AyahRef(115, 1)))
        assertThrows(IllegalArgumentException::class.java) { QuranIndex.ayahCount(0) }
        assertThrows(IllegalArgumentException::class.java) { QuranIndex.juzOf(AyahRef(2, 287)) }
    }
}
