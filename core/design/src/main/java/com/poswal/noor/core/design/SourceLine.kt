package com.poswal.noor.core.design

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource

/**
 * Visible attribution required on every Quran, hadith and library card.
 * Set [onTealCard] when placed on the teal summary card so contrast stays readable.
 */
@Composable
fun SourceLine(
    publisher: String,
    modifier: Modifier = Modifier,
    title: String? = null,
    version: String? = null,
    onTealCard: Boolean = false,
) {
    val extras = LocalPoswalExtras.current
    Text(
        text = stringResource(R.string.source_prefix, sourceDetails(publisher, title, version)),
        modifier = modifier,
        style = MaterialTheme.typography.bodySmall,
        color = if (onTealCard) extras.onSurfaceTealSecondary else extras.sourceLine,
    )
}

internal fun sourceDetails(publisher: String, title: String?, version: String?): String = listOfNotNull(
    publisher,
    title?.takeIf { it.isNotBlank() },
    version?.takeIf { it.isNotBlank() }?.let { "v$it" },
).joinToString(" · ")
