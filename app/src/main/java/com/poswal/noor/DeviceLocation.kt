package com.poswal.noor

import android.annotation.SuppressLint
import android.content.Context
import android.location.Location
import android.location.LocationListener
import android.location.LocationManager
import android.os.Build
import android.os.Bundle
import android.os.CancellationSignal
import android.os.Looper
import kotlin.coroutines.resume
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withTimeoutOrNull

private const val TIMEOUT_MS = 20_000L

/** City-level location with the platform API; no Play Services. The caller must hold the coarse permission. */
@SuppressLint("MissingPermission")
suspend fun coarseLocation(context: Context): Location? {
    val manager = context.getSystemService(LocationManager::class.java)
    return try {
        val last = manager.getProviders(true)
            .filter { it != LocationManager.GPS_PROVIDER }
            .mapNotNull { manager.getLastKnownLocation(it) }
            .maxByOrNull { it.time }
        last ?: withTimeoutOrNull(TIMEOUT_MS) { requestOne(context, manager) }
    } catch (ignored: SecurityException) {
        null
    }
}

@SuppressLint("MissingPermission")
private suspend fun requestOne(context: Context, manager: LocationManager): Location? {
    val provider = LocationManager.NETWORK_PROVIDER
    if (!manager.isProviderEnabled(provider)) return null
    return suspendCancellableCoroutine { continuation ->
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            val signal = CancellationSignal()
            continuation.invokeOnCancellation { signal.cancel() }
            manager.getCurrentLocation(provider, signal, context.mainExecutor) { continuation.resume(it) }
        } else {
            val listener = object : LocationListener {
                override fun onLocationChanged(location: Location) {
                    if (continuation.isActive) continuation.resume(location)
                }

                // Needed below API 30, where these have no default implementation.
                override fun onProviderDisabled(provider: String) = Unit

                override fun onProviderEnabled(provider: String) = Unit

                @Deprecated("Deprecated in Java")
                override fun onStatusChanged(provider: String?, status: Int, extras: Bundle?) = Unit
            }
            continuation.invokeOnCancellation { manager.removeUpdates(listener) }
            @Suppress("DEPRECATION")
            manager.requestSingleUpdate(provider, listener, Looper.getMainLooper())
        }
    }
}
