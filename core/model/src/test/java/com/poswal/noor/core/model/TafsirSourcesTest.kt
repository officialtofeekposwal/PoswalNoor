package com.poswal.noor.core.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class TafsirSourcesTest {
    @Test
    fun returnsKeysOnlyForHindiAndUrdu() {
        assertEquals("hindi_mokhtasar", TafsirSources.keyFor("hi"))
        assertEquals("urdu_saadi", TafsirSources.keyFor("ur"))
        assertNull(TafsirSources.keyFor("en"))
        assertNull(TafsirSources.keyFor("ar"))
        assertNull(TafsirSources.keyFor(""))
    }
}
