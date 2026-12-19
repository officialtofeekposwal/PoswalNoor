package com.poswal.noor.core.data

import android.content.Context
import android.database.sqlite.SQLiteException
import com.poswal.noor.core.database.ContentDatabase
import com.poswal.noor.core.database.SearchAyahEntity
import com.poswal.noor.core.database.SearchDao
import com.poswal.noor.core.model.AyahRef
import com.poswal.noor.core.model.AyahText
import com.poswal.noor.core.model.QuranIndex
import com.poswal.noor.core.model.SearchQuery
import com.poswal.noor.core.model.SearchText
import com.poswal.noor.core.model.Translation
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/** One found ayah, with its text exactly as the source sent it. */
data class SearchHit(val ref: AyahRef, val arabic: String, val translation: String)

sealed interface SearchResult {
    /** Nothing to search for yet (empty or too short). */
    data object TooShort : SearchResult

    /** [hasMore] is true when there were more hits than [hits]. */
    data class Found(val hits: List<SearchHit>, val hasMore: Boolean) : SearchResult

    /** The index could not be read. */
    data object Failed : SearchResult
}

/** [saved] surahs of this translation are on the phone; [indexed] of them can be searched. */
data class IndexReport(val saved: Int, val indexed: Int)

/**
 * Search over the Quran text that is saved on the phone (downloaded, or opened once in the reader).
 * Nothing is fetched here. Search text lives in `content.db`; the text shown comes from the cache files.
 */
class SearchRepository internal constructor(
    private val dao: SearchDao,
    private val quran: QuranRepository,
    private val now: () -> Long = System::currentTimeMillis
) {
    /**
     * Puts every saved surah that is not yet indexed into the index. Safe to call again at any time.
     * Runs off the main thread. [onProgress] gets the number of surahs looked at so far (of 114), from that background thread.
     * Throws [SQLiteException] if the index cannot be written.
     */
    suspend fun sync(translation: Translation, onProgress: (Int) -> Unit = {}): IndexReport = withContext(Dispatchers.Default) {
        dao.dropOtherVersions(translation.key, translation.version)
        val done = dao.indexedSurahs(translation.key, translation.version).toMutableSet()
        for (surah in 1..QuranIndex.SURAH_COUNT) {
            if (surah !in done) {
                val ayahs = quran.cachedSurah(translation, surah)
                if (ayahs != null) {
                    dao.replaceSurah(translation.key, translation.version, surah, rows(translation, surah, ayahs), now())
                    done += surah
                }
            }
            onProgress(surah)
        }
        IndexReport(saved = quran.cachedCount(translation), indexed = done.size)
    }

    /** Removes the search rows of this translation (used when its download is deleted). Throws [SQLiteException] on failure. */
    suspend fun forget(translation: Translation) = dao.deleteTranslation(translation.key, translation.version)

    suspend fun search(translation: Translation, input: String, limit: Int = RESULT_LIMIT): SearchResult {
        val match = SearchQuery.match(input) ?: return SearchResult.TooShort
        return try {
            val rows = dao.search(translation.key, translation.version, match, limit + 1)
            val bySurah = HashMap<Int, List<AyahText>?>()
            val hits = rows.take(limit).mapNotNull { row ->
                val ayahs = bySurah.getOrPut(row.surah) { quran.cachedSurah(translation, row.surah) }
                // A hit whose saved file has gone (or cannot be read) is left out.
                ayahs?.firstOrNull { it.ayah == row.ayah }?.let { SearchHit(AyahRef(row.surah, row.ayah), it.arabic, it.translation) }
            }
            SearchResult.Found(hits, hasMore = rows.size > limit)
        } catch (ignored: SQLiteException) {
            SearchResult.Failed
        }
    }

    private fun rows(translation: Translation, surah: Int, ayahs: List<AyahText>): List<SearchAyahEntity> = ayahs.map {
        SearchAyahEntity(
            translationKey = translation.key,
            translationVersion = translation.version,
            surah = surah,
            ayah = it.ayah,
            arabicNorm = SearchText.forIndex(it.arabic),
            translationNorm = SearchText.forIndex(it.translation)
        )
    }

    companion object {
        const val RESULT_LIMIT = 50

        /** [quran] is the same repository the Quran tab uses, so both read one cache folder. */
        fun create(context: Context, quran: QuranRepository): SearchRepository =
            SearchRepository(ContentDatabase.get(context).search(), quran)
    }
}
