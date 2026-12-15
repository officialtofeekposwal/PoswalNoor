package com.poswal.noor.core.model

/** Copy and share text: always the whole ayah, with its reference and source. */
object ShareText {
    fun ayah(ref: AyahRef, text: AyahText, sourceLine: String): String {
        require(ref.ayah == text.ayah) { "Reference and text are different ayahs" }
        require(sourceLine.isNotBlank()) { "Quran text is never shared without its source" }
        return listOf(text.arabic, text.translation, text.footnotes, "${ref.surah}:${ref.ayah}", sourceLine)
            .filter { it.isNotBlank() }
            .joinToString("\n\n")
    }
}
