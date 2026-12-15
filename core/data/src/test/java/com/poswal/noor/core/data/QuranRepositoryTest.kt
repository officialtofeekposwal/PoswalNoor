package com.poswal.noor.core.data

import com.poswal.noor.core.model.Translation
import java.io.IOException
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder

/** Placeholder text only. */
class QuranRepositoryTest {
    @get:Rule
    val folder = TemporaryFolder()

    private val translation = Translation("sample_key", "en", "Sample", "1.0.0", false)
    private var calls = 0
    private var online = true
    private var ayahs = 7

    private fun repository() = QuranRepository(folder.root, fetch = {
        calls++
        if (!online) throw IOException("offline")
        val rows = (1..ayahs).joinToString(",") { """{"aya":"$it","arabic_text":"a$it","translation":"t$it"}""" }
        """{"result":[$rows]}"""
    })

    @Test
    fun secondReadComesFromTheCache() = runBlocking {
        assertEquals(7, repository().surah(translation, 1).size)
        online = false
        assertEquals("a7", repository().surah(translation, 1).last().arabic)
        assertEquals(1, calls)
    }

    @Test
    fun aNewVersionIsFetchedAgain() = runBlocking {
        repository().surah(translation, 1)
        repository().surah(translation.copy(version = "2.0.0"), 1)
        assertEquals(2, calls)
    }

    @Test
    fun anIncompleteSurahIsNeverCached() {
        ayahs = 6
        assertThrows(IOException::class.java) { runBlocking { repository().surah(translation, 1) } }
        ayahs = 7
        runBlocking { assertEquals(7, repository().surah(translation, 1).size) }
        assertEquals(2, calls)
    }
}
