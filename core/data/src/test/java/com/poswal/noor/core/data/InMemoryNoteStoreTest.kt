package com.poswal.noor.core.data

import com.poswal.noor.core.model.AyahRef
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertThrows
import org.junit.Test

class InMemoryNoteStoreTest {
    @Test
    fun saveObserveUpdateBlankDeleteAndInvalidRef() = runBlocking {
        var clockMs = 1_000L
        val store = InMemoryNoteStore(now = { clockMs })

        store.save(AyahRef(2, 1), "  surah 2 note  ")
        store.save(AyahRef(20, 1), "surah 20 note")

        val surah2 = store.observeSurah(2).first()
        assertEquals(1, surah2.size)
        assertEquals("surah 2 note", surah2[1]?.text)
        assertEquals(1_000L, surah2[1]?.updatedAt)

        val surah20 = store.observeSurah(20).first()
        assertEquals(1, surah20.size)
        assertEquals("surah 20 note", surah20[1]?.text)

        clockMs = 2_000L
        store.save(AyahRef(2, 1), "updated note")
        val updated = store.observeSurah(2).first()
        assertEquals(1, updated.size)
        assertEquals("updated note", updated[1]?.text)
        assertEquals(2_000L, updated[1]?.updatedAt)

        store.save(AyahRef(2, 1), "   ")
        assertNull(store.observeSurah(2).first()[1])

        store.delete(AyahRef(20, 1))
        assertEquals(0, store.observeSurah(20).first().size)

        assertThrows(IllegalArgumentException::class.java) {
            runBlocking { store.save(AyahRef(115, 1), "bad surah") }
        }
        assertThrows(IllegalArgumentException::class.java) {
            runBlocking { store.save(AyahRef(2, 287), "bad ayah") }
        }
        Unit
    }
}
