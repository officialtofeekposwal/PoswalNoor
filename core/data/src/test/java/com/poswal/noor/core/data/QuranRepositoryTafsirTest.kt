package com.poswal.noor.core.data

import com.poswal.noor.core.model.Translation
import java.io.IOException
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertThrows
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder

/** Placeholder text only. */
class QuranRepositoryTafsirTest {
    @get:Rule
    val folder = TemporaryFolder()

    @Test
    fun englishHasNoTafsirKeyAndSkipsNetwork() = runBlocking {
        var calls = 0
        val repo = QuranRepository(folder.root, fetch = {
            calls++
            "{}"
        })
        assertNull(repo.tafsir("en"))
        assertEquals(0, calls)
    }

    @Test
    fun returnsTafsirWhenLanguageListContainsExpectedKey() = runBlocking {
        val repo = QuranRepository(folder.root, fetch = {
            """
            {
              "translations": [
                {"key":"hindi_sample","language_iso_code":"hi","title":"Sample Translation","version":"1.0.0"},
                {"key":"hindi_mokhtasar","language_iso_code":"hi","title":"Sample Tafsir","version":"1.2.3"}
              ]
            }
            """.trimIndent()
        })
        val result = repo.tafsir("hi")
        assertEquals(Translation("hindi_mokhtasar", "hi", "Sample Tafsir", "1.2.3", false), result)
    }

    @Test
    fun returnsNullWhenExpectedKeyIsMissingFromList() = runBlocking {
        val repo = QuranRepository(folder.root, fetch = {
            """
            {
              "translations": [
                {"key":"urdu_other","language_iso_code":"ur","title":"Sample Urdu","version":"1.0.0","direction":"rtl"}
              ]
            }
            """.trimIndent()
        })
        assertNull(repo.tafsir("ur"))
    }

    @Test
    fun unexpectedTafsirResponseShapeThrowsIoException() {
        val repo = QuranRepository(folder.root, fetch = {
            """{"result":[{"aya":"1","translation":"placeholder without arabic_text"}]}"""
        })
        val tafsir = Translation("hindi_mokhtasar", "hi", "Sample Tafsir", "1.0.0", false)
        assertThrows(IOException::class.java) {
            runBlocking { repo.surah(tafsir, 1) }
        }
    }
}
