package com.poswal.noor

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import com.poswal.noor.core.design.PoswalNoorTheme
import com.poswal.noor.core.prayer.AsrSchool
import com.poswal.noor.core.prayer.Method
import com.poswal.noor.core.prayer.PrayerSettings
import com.poswal.noor.feature.home.HomeScreen
import com.poswal.noor.feature.home.PrayerTimesScreen
import com.poswal.noor.feature.home.homeUiState
import java.time.Instant
import java.time.ZoneId

/** Sample location for the Phase 0 prototype. */
private const val SAMPLE_CITY = "New Delhi"
private val sampleZone: ZoneId = ZoneId.of("Asia/Kolkata")
private val sampleSettings = PrayerSettings(28.6139, 77.2090, Method.KARACHI, AsrSchool.HANAFI)

class MainActivity : ComponentActivity() {
    private var now by mutableStateOf(Instant.now())

    private val clockReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context, intent: Intent) {
            now = Instant.now()
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            PoswalNoorTheme {
                Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
                    Prototype(now)
                }
            }
        }
    }

    override fun onStart() {
        super.onStart()
        val filter = IntentFilter().apply {
            addAction(Intent.ACTION_TIME_TICK)
            addAction(Intent.ACTION_TIME_CHANGED)
            addAction(Intent.ACTION_TIMEZONE_CHANGED)
        }
        registerReceiver(clockReceiver, filter)
        now = Instant.now()
    }

    override fun onStop() {
        unregisterReceiver(clockReceiver)
        super.onStop()
    }
}

@Composable
private fun Prototype(now: Instant) {
    var showTimes by rememberSaveable { mutableStateOf(false) }
    val state = homeUiState(now, SAMPLE_CITY, sampleZone, sampleSettings)
    val modifier = Modifier.safeDrawingPadding()
    if (showTimes) {
        BackHandler { showTimes = false }
        PrayerTimesScreen(state, onBack = { showTimes = false }, modifier = modifier)
    } else {
        HomeScreen(state, onOpenTimes = { showTimes = true }, modifier = modifier)
    }
}
