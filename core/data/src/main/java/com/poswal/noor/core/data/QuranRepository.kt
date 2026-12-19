package com.poswal.noor.core.data

import com.poswal.noor.core.model.AyahRef
import com.poswal.noor.core.model.AyahText
import com.poswal.noor.core.model.QuranIndex
import com.poswal.noor.core.model.SurahIntegrity
import com.poswal.noor.core.model.TafsirSources
import com.poswal.noor.core.model.Translation
import com.poswal.noor.core.network.QuranEncApi
import com.poswal.noor.core.network.QuranEncParser
import java.io.File
import java.io.IOException
import java.util.concurrent.TimeUnit
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

private val REFRESH_AFTER_MS = TimeUnit.DAYS.toMillis(7)

/**
 * Cache first. Responses are stored exactly as received, one file per translation version and surah,
 * so versions never mix. A response is saved only after it parses and is complete.
 */
class QuranRepository(
    private val directory: File,
    private val fetch: (String) -> String = QuranEncApi::fetch,
    private val now: () -> Long = System::currentTimeMillis
) {
    suspend fun translations(language: String): List<Translation> = withContext(Dispatchers.IO) {
        cached("translations_$language.json", QuranEncApi.translationsUrl(language), REFRESH_AFTER_MS) { json ->
            QuranEncParser.translations(json).ifEmpty { throw IOException("No translations") }
        }
    }

    /** The tafsir for a language, only if the source list itself contains its key. Null means: hide the menu item. */
    suspend fun tafsir(language: String): Translation? {
        val key = TafsirSources.keyFor(language) ?: return null
        return translations(language).firstOrNull { it.key == key }
    }

    /** One ayah, read from its surah (cache first). Null if the surah does not contain it. */
    suspend fun ayah(translation: Translation, ref: AyahRef): AyahText? = surah(translation, ref.surah).firstOrNull { it.ayah == ref.ayah }

    suspend fun surah(translation: Translation, surah: Int): List<AyahText> = withContext(Dispatchers.IO) {
        cached(surahFileName(translation, surah), QuranEncApi.surahUrl(translation.key, surah), maxAge = null) { json ->
            QuranEncParser.surah(json).also {
                if (!SurahIntegrity.isComplete(surah, it)) throw IOException("Incomplete surah $surah")
            }
        }
    }

    /** A surah from the saved file only. Never uses the network. Null when it is not saved or the file cannot be read. */
    suspend fun cachedSurah(translation: Translation, surah: Int): List<AyahText>? = withContext(Dispatchers.IO) {
        val file = File(directory, surahFileName(translation, surah))
        if (!file.isFile) return@withContext null
        runCatching { QuranEncParser.surah(file.readText()) }.getOrNull()?.takeIf { SurahIntegrity.isComplete(surah, it) }
    }

    /** True when this surah of this translation version is already saved on the phone. Saved files are always complete. */
    fun isCached(translation: Translation, surah: Int): Boolean = File(directory, surahFileName(translation, surah)).isFile

    /** How many of the 114 surahs of this translation version are saved on the phone. */
    fun cachedCount(translation: Translation): Int = (1..QuranIndex.SURAH_COUNT).count { isCached(translation, it) }

    /** Bytes used on the phone by the saved surah files of this translation version (0 if none). */
    fun cachedBytes(translation: Translation): Long = versionDir(translation).walkTopDown().filter { it.isFile }.sumOf { it.length() }

    /**
     * Removes the saved surah files of this translation version. Other translations, the translation list and the
     * surah names stay. Returns false if a file could not be removed.
     */
    suspend fun deleteCached(translation: Translation): Boolean =
        withContext(Dispatchers.IO) { versionDir(translation).deleteRecursively() }

    private fun versionDir(translation: Translation): File = File(directory, "${safe(translation.key)}/${safe(translation.version)}")

    private fun surahFileName(translation: Translation, surah: Int): String =
        "${safe(translation.key)}/${safe(translation.version)}/$surah.json"

    suspend fun surahNames(language: String): Map<Int, String> = withContext(Dispatchers.IO) {
        cached("names_$language.json", QuranEncApi.surahNamesUrl(language), maxAge = null) { json ->
            QuranEncParser.surahNames(json).ifEmpty { throw IOException("No names") }
        }
    }

    private fun safe(part: String): String = part.replace(Regex("[^A-Za-z0-9_.-]"), "_").trimStart('.')

    /** A stale file is still used when the network or the new response fails. */
    private fun <T> cached(name: String, url: String, maxAge: Long?, parse: (String) -> T): T {
        val file = File(directory, name)
        val old = if (file.isFile) runCatching { parse(file.readText()) }.getOrNull() else null
        if (old != null && (maxAge == null || now() - file.lastModified() < maxAge)) return old
        return try {
            val body = fetch(url)
            val value = parse(body)
            save(file, body)
            value
        } catch (error: IOException) {
            old ?: throw error
        }
    }

    private fun save(file: File, body: String) {
        val parent = file.parentFile ?: return
        parent.mkdirs()
        val temp = File(parent, "${file.name}.part")
        temp.writeText(body)
        if (!temp.renameTo(file)) temp.delete()
    }

    companion object {
        /** One folder for the Quran cache, shared by the Quran tab and the Home daily ayah. */
        fun cacheDir(filesDir: File): File = File(filesDir, "quran")
    }
}
