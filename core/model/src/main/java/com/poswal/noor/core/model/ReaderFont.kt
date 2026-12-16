package com.poswal.noor.core.model

/** Reader text sizes in sp. Ranges and defaults come from docs/PLAN.md (Quran reader, settings sheet). */
data class ReaderFont(val arabic: Int = DEFAULT_ARABIC, val translation: Int = DEFAULT_TRANSLATION) {
    fun withArabic(size: Int): ReaderFont = copy(arabic = size.coerceIn(ARABIC_RANGE))

    fun withTranslation(size: Int): ReaderFont = copy(translation = size.coerceIn(TRANSLATION_RANGE))

    companion object {
        const val DEFAULT_ARABIC = 28
        const val DEFAULT_TRANSLATION = 16
        val ARABIC_RANGE = 20..44
        val TRANSLATION_RANGE = 14..24

        /** Stored values are untrusted: anything outside the range falls back to a valid size. */
        fun of(arabic: Int?, translation: Int?): ReaderFont = ReaderFont(
            arabic = (arabic ?: DEFAULT_ARABIC).coerceIn(ARABIC_RANGE),
            translation = (translation ?: DEFAULT_TRANSLATION).coerceIn(TRANSLATION_RANGE)
        )
    }
}
