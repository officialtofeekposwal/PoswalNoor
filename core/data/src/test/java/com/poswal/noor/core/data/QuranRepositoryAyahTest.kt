package com.poswal.noor.core.data

import com.poswal.noor.core.model.AyahRef
import com.poswal.noor.core.model.Translation
import java.io.IOException
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder

/** Placeholder text only. */
class QuranRepositoryAyahTest {
    @get:Rule
    val folder = TemporaryFolder()

    private val translation = Translation("sample_key", "en", "Sample", "1.0.0", false)

    @Test
    fun ayahReturnsExactMatchUsesCacheAndReturnsNullWhenMissing() = runBlocking {
        var calls = 0
        var online = true
        val repo = QuranRepository(folder.root, fetch = {
            calls++
            if (!online) throw IOException("offline")
            val rows = (1..7).joinToString(",") { """{"aya":"$it","arabic_text":"arabic $it","translation":"trans $it"}""" }
            """{"result":[$rows]}"""
        })

        val first = repo.ayah(translation, AyahRef(1, 5))
        assertEquals("arabic 5", first?.arabic)
        assertEquals("trans 5", first?.translation)

        online = false
        val cached = repo.ayah(translation, AyahRef(1, 5))
        assertEquals(first, cached)
        assertEquals(1, calls)

        assertNull(repo.ayah(translation, AyahRef(1, 99)))
    }
}
