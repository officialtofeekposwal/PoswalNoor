package com.poswal.noor.core.network

import java.io.ByteArrayOutputStream
import java.io.IOException
import java.net.HttpURLConnection
import java.net.URL

private const val BASE = "https://quranenc.com/api/v1"
private const val TIMEOUT_MS = 15_000
private const val MAX_BYTES = 8 * 1024 * 1024

/** Addresses from https://quranenc.com/en/home/api. */
object QuranEncApi {
    private val safeName = Regex("[a-z0-9_-]+")

    fun translationsUrl(language: String): String {
        require(safeName.matches(language))
        return "$BASE/translations/list/$language"
    }

    fun surahUrl(translationKey: String, surah: Int): String {
        require(safeName.matches(translationKey))
        return "$BASE/translation/sura/$translationKey/$surah"
    }

    fun surahNamesUrl(language: String): String {
        require(safeName.matches(language))
        return "$BASE/translations/sowar_names?iso_code=$language"
    }

    /** Blocking; call on an IO thread. Throws [IOException] for any failure. */
    fun fetch(url: String): String {
        require(url.startsWith("https://"))
        val connection = URL(url).openConnection() as HttpURLConnection
        try {
            connection.connectTimeout = TIMEOUT_MS
            connection.readTimeout = TIMEOUT_MS
            if (connection.responseCode != HttpURLConnection.HTTP_OK) throw IOException("HTTP ${connection.responseCode}")
            val out = ByteArrayOutputStream()
            connection.inputStream.use { input ->
                val buffer = ByteArray(DEFAULT_BUFFER_SIZE)
                while (true) {
                    val count = input.read(buffer)
                    if (count < 0) break
                    out.write(buffer, 0, count)
                    if (out.size() > MAX_BYTES) throw IOException("Response too large")
                }
            }
            return out.toString("UTF-8")
        } finally {
            connection.disconnect()
        }
    }
}
