package com.poswal.noor.core.model

import org.junit.Assert.assertEquals
import org.junit.Test

class ShareTextTest {
    @Test
    fun sourceFormatsPublisherTitleAndVersion() {
        val translation = Translation("sample_key", "en", "Sample Title", "1.2.3", false)
        assertEquals("QuranEnc.com", ShareText.QURAN_PUBLISHER)
        assertEquals("QuranEnc.com · Sample Title · v1.2.3", ShareText.source(translation))
    }
}
