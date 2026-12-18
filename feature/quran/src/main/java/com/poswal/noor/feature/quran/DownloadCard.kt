package com.poswal.noor.feature.quran

import com.poswal.noor.core.data.DownloadState
import com.poswal.noor.core.model.QuranIndex

/** What the offline download part of the Quran list shows. No Android code here, so it can be tested alone. */
internal sealed interface DownloadCard {
    /** Nothing is running. [saved] surahs are already on the phone (0 to 113). */
    data class Offer(val saved: Int) : DownloadCard

    data class Progress(val saved: Int, val waitingForWifi: Boolean) : DownloadCard

    data class Stopped(val saved: Int) : DownloadCard

    data object Saved : DownloadCard
}

/**
 * [state] comes from the background job, [onPhone] is the number of surah files really on the phone.
 * The files win: after a restart the job may be gone while all 114 surahs are still saved.
 */
internal fun downloadCard(state: DownloadState, onPhone: Int): DownloadCard = when {
    onPhone >= QuranIndex.SURAH_COUNT || state == DownloadState.Finished -> DownloadCard.Saved
    state is DownloadState.Running -> DownloadCard.Progress(maxOf(state.saved, onPhone), waitingForWifi = false)
    state is DownloadState.Waiting -> DownloadCard.Progress(maxOf(state.saved, onPhone), waitingForWifi = true)
    state is DownloadState.Failed -> DownloadCard.Stopped(maxOf(state.saved, onPhone))
    else -> DownloadCard.Offer(onPhone)
}
