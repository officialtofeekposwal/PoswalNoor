package com.poswal.noor.core.model

/**
 * QuranEnc keys of the tafsir for each app language.
 *
 * UNVERIFIED: the keys are the examples written in docs/PLAN.md. The live list endpoint could not be read from the
 * build workspace, and the API page does not say whether tafsir keys appear in the translations list. The app shows
 * a tafsir only when the list for the language really contains the key, so a wrong key hides the menu item
 * instead of showing a wrong text. English has no entry on purpose: no key is known.
 */
object TafsirSources {
    private val keys = mapOf(
        "hi" to "hindi_mokhtasar",
        "ur" to "urdu_saadi"
    )

    fun keyFor(language: String): String? = keys[language]
}
