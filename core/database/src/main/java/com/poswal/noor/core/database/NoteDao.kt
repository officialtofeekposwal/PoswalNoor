package com.poswal.noor.core.database

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface NoteDao {
    /** [refPrefix] is "2:" for all notes of surah 2. The colon keeps "2:" from matching "20:". */
    @Query("SELECT * FROM note WHERE kind = :kind AND ref LIKE :refPrefix || '%'")
    fun observe(kind: String, refPrefix: String): Flow<List<NoteEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun put(note: NoteEntity)

    @Query("DELETE FROM note WHERE kind = :kind AND ref = :ref")
    suspend fun delete(kind: String, ref: String)
}
