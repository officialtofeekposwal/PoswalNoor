package com.poswal.noor.core.database

import androidx.room.ColumnInfo
import androidx.room.Entity

/** One note of the user. `kind` + `ref` (for the Quran: "quran" and "2:255") find it, so there is at most one per ayah. */
@Entity(tableName = "note", primaryKeys = ["kind", "ref"])
data class NoteEntity(
    val kind: String,
    val ref: String,
    val text: String,
    @ColumnInfo(name = "updated_at") val updatedAt: Long
)
