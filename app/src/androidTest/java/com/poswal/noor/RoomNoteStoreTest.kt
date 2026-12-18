package com.poswal.noor

import android.content.Context
import androidx.room.Room
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.poswal.noor.core.data.RoomNoteStore
import com.poswal.noor.core.database.NoteEntity
import com.poswal.noor.core.database.UserDatabase
import com.poswal.noor.core.model.AyahRef
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertThrows
import org.junit.Test
import org.junit.runner.RunWith

/** Task 5: NoteDao (in-memory + two file instances) and RoomNoteStore.create(context) androidTests. */
@RunWith(AndroidJUnit4::class)
class RoomNoteStoreTest {
    private val context: Context = InstrumentationRegistry.getInstrumentation().targetContext

    @Test
    fun inMemoryNoteDaoHandlesPrefixIsolationUpdateAndDelete() = runBlocking {
        val db = Room.inMemoryDatabaseBuilder(context, UserDatabase::class.java).allowMainThreadQueries().build()
        try {
            val dao = db.notes()
            dao.put(NoteEntity("quran", "2:1", "surah 2 note", 10_000L))
            dao.put(NoteEntity("quran", "2:255", "ayat 255 note", 10_000L))
            dao.put(NoteEntity("quran", "20:1", "surah 20 note", 10_000L))

            val surah2 = dao.observe("quran", "2:").first()
            assertEquals(setOf("2:1", "2:255"), surah2.map { it.ref }.toSet())

            val surah20 = dao.observe("quran", "20:").first()
            assertEquals(setOf("20:1"), surah20.map { it.ref }.toSet())

            dao.put(NoteEntity("quran", "2:1", "edited note", 20_000L))
            assertEquals("edited note", dao.observe("quran", "2:").first().first { it.ref == "2:1" }.text)

            dao.delete("quran", "2:1")
            dao.delete("quran", "2:255")
            assertEquals(0, dao.observe("quran", "2:").first().size)
        } finally {
            db.close()
        }
    }

    @Test
    fun twoInstancesOnSameDatabaseFileSharePersistedNotes() = runBlocking {
        val dbName = "test_user_notes.db"
        context.deleteDatabase(dbName)
        val db1 = Room.databaseBuilder(context, UserDatabase::class.java, dbName).allowMainThreadQueries().build()
        try {
            db1.notes().put(NoteEntity("quran", "1:1", "persisted across instances", 123L))
        } finally {
            db1.close()
        }

        val db2 = Room.databaseBuilder(context, UserDatabase::class.java, dbName).allowMainThreadQueries().build()
        try {
            val rows = db2.notes().observe("quran", "1:").first()
            assertEquals("persisted across instances", rows.single().text)
        } finally {
            db2.close()
            context.deleteDatabase(dbName)
        }
    }

    @Test
    fun roomNoteStoreCreateHandlesSaveBlankDeleteAndInvalidRef() = runBlocking {
        val store = RoomNoteStore.create(context)
        val ref2 = AyahRef(2, 1)
        val ref20 = AyahRef(20, 1)
        try {
            store.save(ref2, "  room store note  ")
            store.save(ref20, "surah 20 room note")

            assertEquals("room store note", store.observeSurah(2).first()[1]?.text)
            assertEquals("surah 20 room note", store.observeSurah(20).first()[1]?.text)

            store.save(ref2, "   ")
            assertNull(store.observeSurah(2).first()[1])

            assertThrows(IllegalArgumentException::class.java) {
                runBlocking { store.save(AyahRef(115, 1), "bad") }
            }
            assertThrows(IllegalArgumentException::class.java) {
                runBlocking { store.save(AyahRef(2, 287), "bad") }
            }
            Unit
        } finally {
            store.delete(ref2)
            store.delete(ref20)
        }
    }
}
