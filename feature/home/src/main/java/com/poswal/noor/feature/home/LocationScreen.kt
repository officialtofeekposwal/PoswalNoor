package com.poswal.noor.feature.home

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.poswal.noor.core.model.Cities
import com.poswal.noor.core.model.City

/** City name in the current app language. */
@Composable
fun cityName(city: City): String = if (LocalConfiguration.current.locales[0].language == "hi") city.nameHi else city.name

@Composable
fun LocationScreen(
    locationFailed: Boolean,
    onUseMyLocation: () -> Unit,
    onPick: (City) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    var query by rememberSaveable { mutableStateOf("") }
    val cities = Cities.search(query)
    Column(modifier = modifier.fillMaxSize().padding(horizontal = 16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        TextButton(onClick = onBack) { Text(stringResource(R.string.back)) }
        Text(
            text = stringResource(R.string.choose_location),
            modifier = Modifier.semantics { heading() },
            style = MaterialTheme.typography.headlineSmall
        )
        Button(onClick = onUseMyLocation, modifier = Modifier.fillMaxWidth()) { Text(stringResource(R.string.use_my_location)) }
        if (locationFailed) {
            Text(text = stringResource(R.string.location_failed), color = MaterialTheme.colorScheme.error)
        }
        OutlinedTextField(
            value = query,
            onValueChange = { query = it },
            modifier = Modifier.fillMaxWidth(),
            label = { Text(stringResource(R.string.search_city)) },
            singleLine = true
        )
        if (cities.isEmpty()) {
            Text(text = stringResource(R.string.no_city_found))
        }
        LazyColumn(modifier = Modifier.weight(1f)) {
            items(cities, key = { it.id }) { city ->
                Text(
                    text = cityName(city),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onPick(city) }
                        .heightIn(min = 48.dp)
                        .wrapContentHeight()
                        .padding(vertical = 8.dp),
                    style = MaterialTheme.typography.bodyLarge
                )
            }
        }
    }
}
