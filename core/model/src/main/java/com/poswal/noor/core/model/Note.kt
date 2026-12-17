package com.poswal.noor.core.model

/** A note the user wrote on one ayah. */
data class Note(val ref: AyahRef, val text: String, val updatedAt: Long)

object NoteRules {
    const val MAX_LENGTH = 2000

    /** Surrounding spaces are removed. A blank note is no note: null. */
    fun clean(text: String): String? {
        val trimmed = text.trim()
        require(trimmed.length <= MAX_LENGTH) { "A note is at most $MAX_LENGTH characters" }
        return trimmed.ifEmpty { null }
    }
}
