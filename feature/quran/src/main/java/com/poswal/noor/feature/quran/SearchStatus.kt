package com.poswal.noor.feature.quran

import com.poswal.noor.core.data.IndexReport
import com.poswal.noor.core.data.SearchResult

/** Where preparing the search index stands. */
internal sealed interface IndexState {
    /** [done] surahs of 114 looked at so far. */
    data class Busy(val done: Int) : IndexState

    data class Ready(val report: IndexReport) : IndexState

    data object Failed : IndexState
}

/** The one line under the search box. Kept out of the composable so the choice can be read (and tested) on its own. */
internal sealed interface SearchStatus {
    data object NoTranslation : SearchStatus

    data class Preparing(val done: Int) : SearchStatus

    data object IndexFailed : SearchStatus

    data object NothingSaved : SearchStatus

    data object TypeMore : SearchStatus

    data object Searching : SearchStatus

    data object QueryFailed : SearchStatus

    data object NoResults : SearchStatus

    data class Results(val shown: Int, val hasMore: Boolean) : SearchStatus
}

internal fun searchStatus(hasTranslation: Boolean, index: IndexState, result: SearchResult?): SearchStatus = when {
    !hasTranslation -> SearchStatus.NoTranslation
    index is IndexState.Busy -> SearchStatus.Preparing(index.done)
    index is IndexState.Failed -> SearchStatus.IndexFailed
    index is IndexState.Ready && index.report.indexed == 0 ->
        if (index.report.saved == 0) SearchStatus.NothingSaved else SearchStatus.IndexFailed
    else -> when (result) {
        null -> SearchStatus.Searching
        SearchResult.TooShort -> SearchStatus.TypeMore
        SearchResult.Failed -> SearchStatus.QueryFailed
        is SearchResult.Found ->
            if (result.hits.isEmpty()) SearchStatus.NoResults else SearchStatus.Results(result.hits.size, result.hasMore)
    }
}
