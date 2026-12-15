package com.poswal.noor.core.model

/** Builds the text of the search column only. Displayed Arabic always stays as the source sent it. */
object ArabicSearchText {
    // Harakat, Quranic annotation marks, superscript alef and tatweel.
    private val marks = Regex("[\\u0610-\\u061A\\u0640\\u064B-\\u065F\\u0670\\u06D6-\\u06ED\\u08D3-\\u08FF]")

    // Alef with madda or hamza, and alef wasla.
    private val alefs = Regex("[\\u0622\\u0623\\u0625\\u0671]")

    fun normalize(text: String): String = text.replace(marks, "").replace(alefs, "ا")
}
