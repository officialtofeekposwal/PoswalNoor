package com.poswal.noor.core.database

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.Fts4
import androidx.room.FtsOptions
import androidx.room.Index
import androidx.room.PrimaryKey

/**
 * One ayah of one translation version, as search text only (Arabic without harakat). The text shown to the person
 * is read from the Quran cache files, never from here.
 */
@Entity(
    tableName = "search_ayah",
    indices = [Index(value = ["translation_key", "translation_version", "surah", "ayah"], unique = true)]
)
data class SearchAyahEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    @ColumnInfo(name = "translation_key") val translationKey: String,
    @ColumnInfo(name = "translation_version") val translationVersion: String,
    val surah: Int,
    val ayah: Int,
    @ColumnInfo(name = "arabic_norm") val arabicNorm: String,
    @ColumnInfo(name = "translation_norm") val translationNorm: String
)

/** The FTS4 index over [SearchAyahEntity]. Room keeps it in step with the table through triggers. */
@Entity(tableName = "search_ayah_fts")
@Fts4(contentEntity = SearchAyahEntity::class, tokenizer = FtsOptions.TOKENIZER_UNICODE61)
data class SearchAyahFts(
    @ColumnInfo(name = "arabic_norm") val arabicNorm: String,
    @ColumnInfo(name = "translation_norm") val translationNorm: String
)

/** Which surahs of which translation version are already in the index. */
@Entity(tableName = "search_indexed", primaryKeys = ["translation_key", "translation_version", "surah"])
data class SearchIndexedEntity(
    @ColumnInfo(name = "translation_key") val translationKey: String,
    @ColumnInfo(name = "translation_version") val translationVersion: String,
    val surah: Int,
    @ColumnInfo(name = "indexed_at") val indexedAt: Long
)

/** Where one hit is. */
data class SearchRow(val surah: Int, val ayah: Int)
