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
        val starts = (1..QuranIndex.JUZ_COUNT).map { QuranIndex.juzStart(it) }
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
    fun rejectsWhatDoesNotExist() {
        assertFalse(QuranIndex.isValid(AyahRef(1, 8)))
        assertFalse(QuranIndex.isValid(AyahRef(115, 1)))
        assertThrows(IllegalArgumentException::class.java) { QuranIndex.ayahCount(0) }
        assertThrows(IllegalArgumentException::class.java) { QuranIndex.juzOf(AyahRef(2, 287)) }
    }
}
