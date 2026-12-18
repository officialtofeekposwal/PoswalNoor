package com.poswal.noor.feature.quran

import com.poswal.noor.core.data.DownloadState
import org.junit.Assert.assertEquals
import org.junit.Test

/** Task 4: unit tests for DownloadCard mapping. */
class DownloadCardTest {
    @Test
    fun mapsAllStatesAndFileCountOverrides() {
        assertEquals(DownloadCard.Saved, downloadCard(DownloadState.Idle, onPhone = 114))
        assertEquals(DownloadCard.Saved, downloadCard(DownloadState.Failed(10), onPhone = 114))
        assertEquals(DownloadCard.Saved, downloadCard(DownloadState.Finished, onPhone = 0))

        assertEquals(DownloadCard.Progress(saved = 12, waitingForWifi = false), downloadCard(DownloadState.Running(12), onPhone = 5))
        assertEquals(DownloadCard.Progress(saved = 20, waitingForWifi = false), downloadCard(DownloadState.Running(8), onPhone = 20))
        assertEquals(DownloadCard.Progress(saved = 15, waitingForWifi = true), downloadCard(DownloadState.Waiting(15), onPhone = 3))

        assertEquals(DownloadCard.Stopped(saved = 30), downloadCard(DownloadState.Failed(10), onPhone = 30))
        assertEquals(DownloadCard.Offer(saved = 0), downloadCard(DownloadState.Idle, onPhone = 0))
        assertEquals(DownloadCard.Offer(saved = 42), downloadCard(DownloadState.Idle, onPhone = 42))
    }
}
