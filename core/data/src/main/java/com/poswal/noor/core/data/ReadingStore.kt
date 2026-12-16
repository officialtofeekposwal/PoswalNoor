package com.poswal.noor.core.data

import android.content.Context
import androidx.datastore.core.handlers.ReplaceFileCorruptionHandler
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.poswal.noor.core.model.AyahRef
import com.poswal.noor.core.model.QuranIndex
import com.poswal.noor.core.model.ReaderFont
import com.poswal.noor.core.model.Translation
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.readingFile by preferencesDataStore(
    name = "reading",
    corruptionHandler = ReplaceFileCorruptionHandler { emptyPreferences() }
)

data class Reading(
    val translation: Translation? = null,
    val lastRead: AyahRef? = null,
    val bookmarks: List<AyahRef> = emptyList(),
    val font: ReaderFont = ReaderFont()
)

fun ayahRefOrNull(text: String?): AyahRef? {
    val surah = text?.substringBefore(":")?.toIntOrNull() ?: return null
    val ayah = text.substringAfter(":", "").toIntOrNull() ?: return null
    return AyahRef(surah, ayah).takeIf { QuranIndex.isValid(it) }
}

/** Chosen translation, last read position, bookmarks and reader text sizes. */
class ReadingStore(context: Context) {
    private val store = context.applicationContext.readingFile

    val reading: Flow<Reading> = store.data.map(::read)

    suspend fun choose(translation: Translation) {
        store.edit {
            it[KEY] = translation.key
            it[LANGUAGE] = translation.language
            it[TITLE] = translation.title
            it[VERSION] = translation.version
            it[RTL] = translation.rightToLeft
        }
    }

    suspend fun setLastRead(ref: AyahRef) {
        store.edit { it[LAST_READ] = "${ref.surah}:${ref.ayah}" }
    }

    suspend fun setFont(font: ReaderFont) {
        store.edit {
            it[ARABIC_SP] = font.arabic
            it[TRANSLATION_SP] = font.translation
        }
    }

    suspend fun toggleBookmark(ref: AyahRef) {
        store.edit {
            val value = "${ref.surah}:${ref.ayah}"
            val current = it[BOOKMARKS].orEmpty()
            it[BOOKMARKS] = if (value in current) current - value else current + value
        }
    }

    private fun read(prefs: Preferences): Reading {
        val key = prefs[KEY]
        return Reading(
            translation = if (key == null) {
                null
            } else {
                Translation(key, prefs[LANGUAGE].orEmpty(), prefs[TITLE].orEmpty(), prefs[VERSION].orEmpty(), prefs[RTL] ?: false)
            },
            lastRead = ayahRefOrNull(prefs[LAST_READ]),
            bookmarks = prefs[BOOKMARKS].orEmpty().mapNotNull(::ayahRefOrNull).sortedWith(compareBy({ it.surah }, { it.ayah })),
            font = ReaderFont.of(prefs[ARABIC_SP], prefs[TRANSLATION_SP])
        )
    }

    private companion object {
        val KEY = stringPreferencesKey("translation_key")
        val LANGUAGE = stringPreferencesKey("translation_language")
        val TITLE = stringPreferencesKey("translation_title")
        val VERSION = stringPreferencesKey("translation_version")
        val RTL = booleanPreferencesKey("translation_rtl")
        val LAST_READ = stringPreferencesKey("last_read")
        val BOOKMARKS = stringSetPreferencesKey("bookmarks")
        val ARABIC_SP = intPreferencesKey("arabic_sp")
        val TRANSLATION_SP = intPreferencesKey("translation_sp")
    }
}
