package com.poswal.noor.core.database

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction

@Dao
abstract class SearchDao {
    @Query("SELECT surah FROM search_indexed WHERE translation_key = :key AND translation_version = :version")
    abstract suspend fun indexedSurahs(key: String, version: String): List<Int>

    /**
     * Hits in Quran order. [match] comes from `SearchQuery.match`. Ask for one more than you show to know if there are more.
     * The text of a hit is not here; it is read from the cache files.
     */
    @Query(
        "SELECT a.surah AS surah, a.ayah AS ayah FROM search_ayah a " +
            "JOIN search_ayah_fts f ON a.id = f.rowid " +
            "WHERE search_ayah_fts MATCH :match AND a.translation_key = :key AND a.translation_version = :version " +
            "ORDER BY a.surah, a.ayah LIMIT :limit"
    )
    abstract suspend fun search(key: String, version: String, match: String, limit: Int): List<SearchRow>

    @Query("DELETE FROM search_ayah WHERE translation_key = :key AND translation_version = :version AND surah = :surah")
    abstract suspend fun deleteSurah(key: String, version: String, surah: Int)

    @Query("DELETE FROM search_ayah WHERE translation_key = :key AND translation_version != :version")
    abstract suspend fun deleteOtherVersionRows(key: String, version: String)

    @Query("DELETE FROM search_indexed WHERE translation_key = :key AND translation_version != :version")
    abstract suspend fun deleteOtherVersionMarks(key: String, version: String)

    /** Plain insert on purpose: REPLACE would not fire the triggers that keep the FTS table in step. */
    @Insert
    abstract suspend fun insertAyahs(rows: List<SearchAyahEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    abstract suspend fun markIndexed(row: SearchIndexedEntity)

    /** All or nothing: the old rows of the surah go, the new ones come, the surah is marked. */
    @Transaction
    open suspend fun replaceSurah(key: String, version: String, surah: Int, rows: List<SearchAyahEntity>, indexedAt: Long) {
        deleteSurah(key, version, surah)
        insertAyahs(rows)
        markIndexed(SearchIndexedEntity(key, version, surah, indexedAt))
    }

    @Query("DELETE FROM search_ayah WHERE translation_key = :key AND translation_version = :version")
    abstract suspend fun deleteTranslationRows(key: String, version: String)

    @Query("DELETE FROM search_indexed WHERE translation_key = :key AND translation_version = :version")
    abstract suspend fun deleteTranslationMarks(key: String, version: String)

    /** The person deleted this download: its search rows go too. */
    @Transaction
    open suspend fun deleteTranslation(key: String, version: String) {
        deleteTranslationRows(key, version)
        deleteTranslationMarks(key, version)
    }

    /** An older version of a translation is no longer searched, so its rows are removed. */
    @Transaction
    open suspend fun dropOtherVersions(key: String, version: String) {
        deleteOtherVersionRows(key, version)
        deleteOtherVersionMarks(key, version)
    }
}
