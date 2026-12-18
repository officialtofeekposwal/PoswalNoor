package com.poswal.noor.core.data

import com.poswal.noor.core.model.QuranIndex
import com.poswal.noor.core.model.Translation
import java.io.IOException
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.delay
import kotlinx.coroutines.ensureActive

/**
 * Saves every surah of one translation version on the phone, one surah at a time, through [QuranRepository].
 * Surahs that are already saved are skipped, so a stopped download resumes where it ended.
 * The repository saves a surah only after it parses and is complete, so a stop never leaves half a surah.
 */
class QuranDownloader(
    private val repository: QuranRepository,
    private val attempts: Int = DEFAULT_ATTEMPTS,
    private val pause: suspend (Long) -> Unit = { delay(it) }
) {
    /**
     * Returns how many surahs are saved when it ends (114 when done).
     * [onProgress] gets the number of saved surahs, first the count found on the phone, then after each surah.
     * Throws [IOException] when a surah still fails after [attempts] tries; the surahs saved so far stay.
     */
    suspend fun download(translation: Translation, onProgress: (Int) -> Unit = {}): Int {
        var saved = repository.cachedCount(translation)
        onProgress(saved)
        for (surah in 1..QuranIndex.SURAH_COUNT) {
            currentCoroutineContext().ensureActive()
            if (repository.isCached(translation, surah)) continue
            fetch(translation, surah)
            saved++
            onProgress(saved)
            pause(POLITE_PAUSE_MS)
        }
        return saved
    }

    private suspend fun fetch(translation: Translation, surah: Int) {
        var lastError: IOException? = null
        for (attempt in 1..attempts) {
            try {
                repository.surah(translation, surah)
                return
            } catch (error: IOException) {
                lastError = error
                if (attempt < attempts) pause(RETRY_PAUSE_MS * attempt)
            }
        }
        throw lastError ?: IOException("Surah $surah was not saved")
    }

    companion object {
        const val DEFAULT_ATTEMPTS = 3
        private const val RETRY_PAUSE_MS = 2_000L

        /** A short rest after each surah, so 114 requests do not hit the source at full speed. */
        private const val POLITE_PAUSE_MS = 250L
    }
}
