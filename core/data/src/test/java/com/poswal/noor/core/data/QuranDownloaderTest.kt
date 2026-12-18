package com.poswal.noor.core.data

import com.poswal.noor.core.model.QuranIndex
import com.poswal.noor.core.model.Translation
import java.io.IOException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder

/** Task 3: QuranDownloader unit tests using made-up placeholder text only. */
class QuranDownloaderTest {
    @get:Rule
    val folder = TemporaryFolder()

    private val translation = Translation("sample_dl", "en", "Sample", "1.0.0", false)

    private fun surahNumberFromUrl(url: String): Int = url.substringAfterLast('/').toInt()

    private fun placeholderSurahJson(surah: Int): String {
        val count = QuranIndex.ayahCount(surah)
        val rows = (1..count).joinToString(",") { aya ->
            """{"aya":"$aya","arabic_text":"a$surah:$aya","translation":"t$surah:$aya"}"""
        }
        return """{"result":[$rows]}"""
    }

    @Test
    fun downloadsAll114SurahsAndReportsProgressInOrder() = runBlocking {
        var calls = 0
        val repo = QuranRepository(folder.root, fetch = { url ->
            calls++
            placeholderSurahJson(surahNumberFromUrl(url))
        })
        val progress = mutableListOf<Int>()
        val downloader = QuranDownloader(repo, pause = {})

        val total = downloader.download(translation) { progress.add(it) }

        assertEquals(114, total)
        assertEquals(114, repo.cachedCount(translation))
        assertEquals(114, calls)
        assertEquals((0..114).toList(), progress)
    }

    @Test
    fun skipsAlreadyCachedSurahsAndEmitsInitialCountFirst() = runBlocking {
        var calls = 0
        val repo = QuranRepository(folder.root, fetch = { url ->
            calls++
            placeholderSurahJson(surahNumberFromUrl(url))
        })
        for (s in 1..10) repo.surah(translation, s)
        calls = 0

        val progress = mutableListOf<Int>()
        val total = QuranDownloader(repo, pause = {}).download(translation) { progress.add(it) }

        assertEquals(114, total)
        assertEquals(104, calls)
        assertEquals((10..114).toList(), progress)
    }

    @Test
    fun retriesTransientFailureAndSucceedsOnSecondAttempt() = runBlocking {
        var attemptsForSurah3 = 0
        val repo = QuranRepository(folder.root, fetch = { url ->
            val surah = surahNumberFromUrl(url)
            if (surah == 3 && attemptsForSurah3++ == 0) throw IOException("transient")
            placeholderSurahJson(surah)
        })
        val total = QuranDownloader(repo, attempts = 3, pause = {}).download(translation)
        assertEquals(114, total)
        assertEquals(2, attemptsForSurah3)
    }

    @Test
    fun throwsAfterThreeFailuresAndKeepsPreviouslySavedSurahs() {
        val repo = QuranRepository(folder.root, fetch = { url ->
            val surah = surahNumberFromUrl(url)
            if (surah == 5) throw IOException("permanent")
            placeholderSurahJson(surah)
        })
        val downloader = QuranDownloader(repo, attempts = 3, pause = {})

        assertThrows(IOException::class.java) {
            runBlocking { downloader.download(translation) }
        }
        assertEquals(4, repo.cachedCount(translation))
        assertTrue(repo.isCached(translation, 4))
    }

    @Test
    fun cancellationStopsEarlyAndKeepsSavedSurahs() = runBlocking {
        var calls = 0
        val repo = QuranRepository(folder.root, fetch = { url ->
            calls++
            placeholderSurahJson(surahNumberFromUrl(url))
        })
        val downloader = QuranDownloader(repo, pause = {})
        var caughtCancel = false
        val job = launch {
            try {
                downloader.download(translation) { saved ->
                    if (saved >= 5) throw CancellationException("cancelled")
                }
            } catch (_: CancellationException) {
                caughtCancel = true
            }
        }
        job.join()

        assertTrue(caughtCancel)
        assertEquals(5, calls)
        assertEquals(5, repo.cachedCount(translation))
    }
}
