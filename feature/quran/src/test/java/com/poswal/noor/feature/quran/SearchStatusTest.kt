package com.poswal.noor.feature.quran

import com.poswal.noor.core.data.IndexReport
import com.poswal.noor.core.data.SearchHit
import com.poswal.noor.core.data.SearchResult
import com.poswal.noor.core.model.AyahRef
import org.junit.Assert.assertEquals
import org.junit.Test

/** Task 2: Pure Kotlin unit tests covering every branch of searchStatus(...). */
class SearchStatusTest {
    private val readyOne = IndexState.Ready(IndexReport(saved = 1, indexed = 1))
    private val readyNoneSaved = IndexState.Ready(IndexReport(saved = 0, indexed = 0))
    private val readySavedNoneIndexed = IndexState.Ready(IndexReport(saved = 2, indexed = 0))

    @Test
    fun coversAllIndexAndResultBranches() {
        assertEquals(
            SearchStatus.NoTranslation,
            searchStatus(hasTranslation = false, index = IndexState.Busy(0), result = null)
        )
        assertEquals(
            SearchStatus.Preparing(5),
            searchStatus(hasTranslation = true, index = IndexState.Busy(5), result = null)
        )
        assertEquals(
            SearchStatus.IndexFailed,
            searchStatus(hasTranslation = true, index = IndexState.Failed, result = null)
        )
        assertEquals(
            SearchStatus.NothingSaved,
            searchStatus(hasTranslation = true, index = readyNoneSaved, result = null)
        )
        assertEquals(
            SearchStatus.IndexFailed,
            searchStatus(hasTranslation = true, index = readySavedNoneIndexed, result = null)
        )
        assertEquals(
            SearchStatus.Searching,
            searchStatus(hasTranslation = true, index = readyOne, result = null)
        )
        assertEquals(
            SearchStatus.TypeMore,
            searchStatus(hasTranslation = true, index = readyOne, result = SearchResult.TooShort)
        )
        assertEquals(
            SearchStatus.QueryFailed,
            searchStatus(hasTranslation = true, index = readyOne, result = SearchResult.Failed)
        )
        assertEquals(
            SearchStatus.NoResults,
            searchStatus(hasTranslation = true, index = readyOne, result = SearchResult.Found(emptyList(), hasMore = false))
        )
        val hit = SearchHit(AyahRef(1, 1), "ا", "sample")
        assertEquals(
            SearchStatus.Results(shown = 1, hasMore = true),
            searchStatus(hasTranslation = true, index = readyOne, result = SearchResult.Found(listOf(hit), hasMore = true))
        )
        assertEquals(
            SearchStatus.Results(shown = 1, hasMore = false),
            searchStatus(hasTranslation = true, index = readyOne, result = SearchResult.Found(listOf(hit), hasMore = false))
        )
    }
}
