package com.poswal.noor.core.network

import java.io.IOException
import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Test

/** Placeholder text only. */
class QuranEncParserTest {
    @Test
    fun readsTranslationsAndIgnoresUnknownFields() {
        val json = """{"translations":[{"key":"k_one","language_iso_code":"ur","title":"Sample","version":"1.0.0",
            "direction":"rtl","extra":{"a":1}}]}"""
        val item = QuranEncParser.translations(json).single()
        assertEquals("k_one", item.key)
        assertEquals("1.0.0", item.version)
        assertEquals(true, item.rightToLeft)
    }

    @Test
    fun readsASurahWithoutChangingText() {
        val json = """{"result":[{"id":"1","sura":"1","aya":"1","arabic_text":" a ","translation":"t\n2","footnotes":null}]}"""
        val ayah = QuranEncParser.surah(json).single()
        assertEquals(1, ayah.ayah)
        assertEquals(" a ", ayah.arabic)
        assertEquals("t\n2", ayah.translation)
        assertEquals("", ayah.footnotes)
    }

    @Test
    fun readsSurahNames() {
        assertEquals(mapOf(1 to "One", 2 to "Two"), QuranEncParser.surahNames("""{"1":"One","2":"Two","x":"no"}"""))
    }

    @Test
    fun badResponsesAreIoErrors() {
        listOf("<html>", "{}", """{"result":[{"aya":"x"}]}""", "[]").forEach {
            assertThrows(it, IOException::class.java) { QuranEncParser.surah(it) }
        }
    }

    @Test
    fun addressesRejectUnsafeNames() {
        assertThrows(IllegalArgumentException::class.java) { QuranEncApi.surahUrl("../x", 1) }
    }
}
