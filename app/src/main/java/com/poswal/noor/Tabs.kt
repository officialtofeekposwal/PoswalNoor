package com.poswal.noor

import androidx.compose.foundation.isSystemInDarkTheme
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
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.saveable.rememberSaveableStateHolder
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import com.poswal.noor.core.data.SettingsStore
import com.poswal.noor.core.data.UserSettings
import com.poswal.noor.feature.home.AlertStatus
import com.poswal.noor.feature.home.WelcomeScreen
import com.poswal.noor.feature.more.MoreScreen
import com.poswal.noor.feature.quran.QuranTab
import java.time.Instant
import kotlinx.coroutines.launch

private enum class Tab(val label: Int) {
    HOME(R.string.tab_home),
    QURAN(com.poswal.noor.feature.quran.R.string.quran),
    MORE(com.poswal.noor.feature.more.R.string.more)
}

/** Each tab keeps its own place while the other is open. */
@Composable
internal fun Tabs(store: SettingsStore, settings: UserSettings, now: Instant, status: AlertStatus) {
    val scope = rememberCoroutineScope()
    if (!settings.onboarded) {
        WelcomeScreen(onStart = { scope.launch { store.update { it.copy(onboarded = true) } } }, modifier = Modifier.safeDrawingPadding())
        return
    }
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
                    Tab.HOME -> PoswalNoorApp(store, settings, now, status)
                    Tab.QURAN -> QuranTab(modifier = Modifier.safeDrawingPadding())
                    Tab.MORE -> MoreScreen(
                        darkTheme = settings.darkTheme ?: isSystemInDarkTheme(),
                        onTheme = { dark -> scope.launch { store.update { it.copy(darkTheme = dark) } } },
                        hasLocation = settings.place != null,
                        onRemoveLocation = { scope.launch { store.update { it.copy(place = null, alerts = emptySet()) } } },
                        modifier = Modifier.safeDrawingPadding()
                    )
                }
            }
        }
    }
}
