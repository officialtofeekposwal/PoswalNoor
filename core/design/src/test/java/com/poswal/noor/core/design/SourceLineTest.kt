package com.poswal.noor.core.design

import org.junit.Assert.assertEquals
import org.junit.Test

class SourceLineTest {
    @Test
    fun includesTitleAndVersion() {
        assertEquals("QuranEnc.com · Sample title · v1.0.0", sourceDetails("QuranEnc.com", "Sample title", "1.0.0"))
    }

    @Test
    fun skipsMissingParts() {
        assertEquals("HadeethEnc.com", sourceDetails("HadeethEnc.com", null, ""))
    }
}
