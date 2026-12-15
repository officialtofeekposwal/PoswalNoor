package com.poswal.noor.core.model

import java.security.MessageDigest

/** One ayah exactly as the source returned it. Never trim or rewrite these strings. */
data class AyahText(val ayah: Int, val arabic: String, val translation: String, val footnotes: String = "")

object SurahIntegrity {
    /** True only for a whole surah in order. Partial downloads must not reach the cache. */
    fun isComplete(surah: Int, ayahs: List<AyahText>): Boolean = ayahs.size == QuranIndex.ayahCount(surah) &&
        ayahs.withIndex().all { (index, it) -> it.ayah == index + 1 && it.arabic.isNotBlank() }

    /** Each field is length-prefixed, so text cannot move between fields without changing the hash. */
    fun sha256(ayahs: List<AyahText>): String {
        val digest = MessageDigest.getInstance("SHA-256")
        ayahs.forEach { item ->
            listOf(item.ayah.toString(), item.arabic, item.translation, item.footnotes).forEach { field ->
                val bytes = field.toByteArray(Charsets.UTF_8)
                digest.update("${bytes.size}:".toByteArray(Charsets.US_ASCII))
                digest.update(bytes)
            }
        }
        return digest.digest().joinToString("") { "%02x".format(it.toInt() and 0xFF) }
    }
}
