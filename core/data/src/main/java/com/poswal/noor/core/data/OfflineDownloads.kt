package com.poswal.noor.core.data

import android.content.Context
import androidx.work.BackoffPolicy
import androidx.work.Constraints
import androidx.work.CoroutineWorker
import androidx.work.Data
import androidx.work.ExistingWorkPolicy
import androidx.work.NetworkType
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkInfo
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import com.poswal.noor.core.model.Translation
import java.io.IOException
import java.util.concurrent.TimeUnit
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

/** Where the offline download of one translation stands. [saved] counts surahs of 114. */
sealed interface DownloadState {
    data object Idle : DownloadState

    /** Queued, or waiting for Wi-Fi. */
    data class Waiting(val saved: Int) : DownloadState

    data class Running(val saved: Int) : DownloadState

    data class Failed(val saved: Int) : DownloadState

    data object Finished : DownloadState
}

private const val KEY = "key"
private const val LANGUAGE = "language"
private const val TITLE = "title"
private const val VERSION = "version"
private const val RTL = "rtl"
private const val SAVED = "saved"
private const val MAX_RUNS = 4

/** Starts, stops and watches the background download of a whole translation. Wi-Fi only unless the person allows mobile data. */
object OfflineDownloads {
    private fun workName(translation: Translation) = "quran_download_${translation.key}_${translation.version}"

    /**
     * [replace] starts the job again with the new network rule even if one is already waiting or running.
     * Safe because the download skips surahs that are already saved.
     */
    fun start(context: Context, translation: Translation, wifiOnly: Boolean = true, replace: Boolean = false) {
        val network = if (wifiOnly) NetworkType.UNMETERED else NetworkType.CONNECTED
        val request = OneTimeWorkRequestBuilder<DownloadWorker>()
            .setInputData(
                Data.Builder()
                    .putString(KEY, translation.key)
                    .putString(LANGUAGE, translation.language)
                    .putString(TITLE, translation.title)
                    .putString(VERSION, translation.version)
                    .putBoolean(RTL, translation.rightToLeft)
                    .build()
            )
            .setConstraints(Constraints.Builder().setRequiredNetworkType(network).build())
            .setBackoffCriteria(BackoffPolicy.EXPONENTIAL, 30, TimeUnit.SECONDS)
            .build()
        val policy = if (replace) ExistingWorkPolicy.REPLACE else ExistingWorkPolicy.KEEP
        WorkManager.getInstance(context).enqueueUniqueWork(workName(translation), policy, request)
    }

    fun cancel(context: Context, translation: Translation) {
        WorkManager.getInstance(context).cancelUniqueWork(workName(translation))
    }

    /** Cancels the job and removes its finished record, so the Quran list shows what the files on the phone really are. */
    fun forget(context: Context, translation: Translation) {
        val work = WorkManager.getInstance(context)
        work.cancelUniqueWork(workName(translation))
        work.pruneWork()
    }

    /** Changes whenever the background job changes. The count of saved surahs comes from the job's own progress. */
    fun state(context: Context, translation: Translation): Flow<DownloadState> =
        WorkManager.getInstance(context).getWorkInfosForUniqueWorkFlow(workName(translation)).map { infos ->
            val info = infos.firstOrNull()
            val saved = info?.progress?.getInt(SAVED, 0) ?: 0
            when (info?.state) {
                WorkInfo.State.ENQUEUED, WorkInfo.State.BLOCKED -> DownloadState.Waiting(saved)
                WorkInfo.State.RUNNING -> DownloadState.Running(saved)
                WorkInfo.State.SUCCEEDED -> DownloadState.Finished
                WorkInfo.State.FAILED -> DownloadState.Failed(saved)
                WorkInfo.State.CANCELLED, null -> DownloadState.Idle
            }
        }

    internal fun translation(data: Data): Translation? {
        val key = data.getString(KEY) ?: return null
        val version = data.getString(VERSION) ?: return null
        return Translation(key, data.getString(LANGUAGE).orEmpty(), data.getString(TITLE).orEmpty(), version, data.getBoolean(RTL, false))
    }

    internal fun progress(saved: Int): Data = Data.Builder().putInt(SAVED, saved).build()
}

/** Runs [QuranDownloader] in the background. On a network error it asks WorkManager to try again later, a few times. */
class DownloadWorker(context: Context, params: WorkerParameters) : CoroutineWorker(context, params) {
    override suspend fun doWork(): Result {
        val translation = OfflineDownloads.translation(inputData) ?: return Result.failure()
        val repository = QuranRepository(QuranRepository.cacheDir(applicationContext.filesDir))
        return try {
            QuranDownloader(repository).download(translation) { setProgressAsync(OfflineDownloads.progress(it)) }
            Result.success()
        } catch (ignored: IOException) {
            if (runAttemptCount + 1 < MAX_RUNS) Result.retry() else Result.failure()
        }
    }
}
