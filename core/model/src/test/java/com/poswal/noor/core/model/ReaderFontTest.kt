package com.poswal.noor.core.model

import org.junit.Assert.assertEquals
import org.junit.Test

class ReaderFontTest {
    @Test
    fun defaultsAre28And16() {
        val font = ReaderFont()
        assertEquals(28, font.arabic)
        assertEquals(16, font.translation)
    }

    @Test
    fun clampsArabicAndTranslationToAllowedRanges() {
        val low = ReaderFont().withArabic(10).withTranslation(8)
        assertEquals(20, low.arabic)
        assertEquals(14, low.translation)

        val high = ReaderFont().withArabic(60).withTranslation(40)
        assertEquals(44, high.arabic)
        assertEquals(24, high.translation)
    }

    @Test
    fun ofHandlesNullAndOutOfRangeValues() {
        val clamped = ReaderFont.of(null, 999)
        assertEquals(28, clamped.arabic)
        assertEquals(24, clamped.translation)

        val bothNull = ReaderFont.of(null, null)
        assertEquals(28, bothNull.arabic)
        assertEquals(16, bothNull.translation)

        val belowMin = ReaderFont.of(1, 1)
        assertEquals(20, belowMin.arabic)
        assertEquals(14, belowMin.translation)
    }
}
