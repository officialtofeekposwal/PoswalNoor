package com.poswal.noor

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.saveable.rememberSaveableStateHolder
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import com.poswal.noor.core.data.SettingsStore
import com.poswal.noor.feature.home.AlertStatus
import com.poswal.noor.feature.quran.QuranTab
import java.time.Instant

private enum class Tab(val label: Int) {
    HOME(R.string.tab_home),
    QURAN(com.poswal.noor.feature.quran.R.string.quran)
}

/** Each tab keeps its own place while the other is open. */
@Composable
internal fun Tabs(store: SettingsStore, now: Instant, status: AlertStatus) {
    var tab by rememberSaveable { mutableStateOf(Tab.HOME) }
    val holder = rememberSaveableStateHolder()
    Scaffold(
        bottomBar = {
            NavigationBar {
                Tab.entries.forEach {
                    NavigationBarItem(selected = tab == it, onClick = { tab = it }, icon = {}, label = { Text(stringResource(it.label)) })
                }
            }
        }
    ) { padding ->
        Column(modifier = Modifier.fillMaxSize().padding(padding).consumeWindowInsets(padding)) {
            holder.SaveableStateProvider(tab) {
                when (tab) {
                    Tab.HOME -> PoswalNoorApp(store, now, status)
                    Tab.QURAN -> QuranTab(modifier = Modifier.safeDrawingPadding())
                }
            }
        }
    }
}
