package com.poswal.noor.core.data

import android.content.Context
import com.poswal.noor.core.database.NoteDao
import com.poswal.noor.core.database.NoteEntity
import com.poswal.noor.core.database.UserDatabase
import com.poswal.noor.core.model.AyahRef
import com.poswal.noor.core.model.Note
import com.poswal.noor.core.model.NoteRules
import com.poswal.noor.core.model.QuranIndex
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map

private const val QURAN = "quran"

private fun AyahRef.key(): String = "$surah:$ayah"

private fun NoteEntity.toNote(): Note? {
    val parts = ref.split(':')
    val surah = parts.getOrNull(0)?.toIntOrNull() ?: return null
    val ayah = parts.getOrNull(1)?.toIntOrNull() ?: return null
    return Note(AyahRef(surah, ayah), text, updatedAt)
}

/** The notes of the Quran reader. A note is saved as the user wrote it; a blank note deletes the old one. */
interface NoteStore {
    /** The notes of one surah, by ayah number. */
    fun observeSurah(surah: Int): Flow<Map<Int, Note>>

    suspend fun save(ref: AyahRef, text: String)

    suspend fun delete(ref: AyahRef)
}

/** The real store, in `user.db`. */
class RoomNoteStore internal constructor(
    private val dao: NoteDao,
    private val now: () -> Long = System::currentTimeMillis
) : NoteStore {
    override fun observeSurah(surah: Int): Flow<Map<Int, Note>> =
        dao.observe(QURAN, "$surah:").map { rows -> rows.mapNotNull { it.toNote() }.associateBy { it.ref.ayah } }

    override suspend fun save(ref: AyahRef, text: String) {
        require(QuranIndex.isValid(ref)) { "No ayah $ref" }
        val clean = NoteRules.clean(text)
        if (clean == null) dao.delete(QURAN, ref.key()) else dao.put(NoteEntity(QURAN, ref.key(), clean, now()))
    }

    override suspend fun delete(ref: AyahRef) = dao.delete(QURAN, ref.key())

    companion object {
        fun create(context: Context): NoteStore = RoomNoteStore(UserDatabase.get(context).notes())
    }
}

/** Notes kept in memory only. For development and tests; it is never used by the app. */
class InMemoryNoteStore(private val now: () -> Long = System::currentTimeMillis) : NoteStore {
    private val notes = MutableStateFlow<Map<AyahRef, Note>>(emptyMap())

    override fun observeSurah(surah: Int): Flow<Map<Int, Note>> =
        notes.map { all -> all.values.filter { it.ref.surah == surah }.associateBy { it.ref.ayah } }

    override suspend fun save(ref: AyahRef, text: String) {
        require(QuranIndex.isValid(ref)) { "No ayah $ref" }
        val clean = NoteRules.clean(text)
        notes.value = if (clean == null) notes.value - ref else notes.value + (ref to Note(ref, clean, now()))
    }

    override suspend fun delete(ref: AyahRef) {
        notes.value = notes.value - ref
    }
}
