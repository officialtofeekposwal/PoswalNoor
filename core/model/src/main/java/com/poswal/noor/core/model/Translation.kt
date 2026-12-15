package com.poswal.noor.core.model

/** A QuranEnc translation. [title] and [version] are shown in the source line. */
data class Translation(val key: String, val language: String, val title: String, val version: String, val rightToLeft: Boolean)
