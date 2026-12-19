package com.poswal.noor

import android.content.Context
import androidx.room.Room
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.poswal.noor.core.data.QuranRepository
import com.poswal.noor.core.data.SearchRepository
import com.poswal.noor.core.data.SearchResult
import com.poswal.noor.core.database.ContentDatabase
import com.poswal.noor.core.database.SearchAyahEntity
import com.poswal.noor.core.model.QuranIndex
import com.poswal.noor.core.model.SearchQuery
import com.poswal.noor.core.model.SearchText
import com.poswal.noor.core.model.Translation
import java.io.File
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith

/**
 * Task 2: ContentDatabase (in-memory, FTS4 triggers, Indic vowel signs) and SearchRepository
 * (temp cache dir) instrumented tests using made-up placeholder text only.
 */
@RunWith(AndroidJUnit4::class)
class SearchDatabaseTest {
    private val context: Context = InstrumentationRegistry.getInstrumentation().targetContext

    private fun writePlaceholderSurah(root: File, translation: Translation, surah: Int, textForAyah: (Int) -> Pair<String, String>) {
        val dir = File(root, "${translation.key}/${translation.version}")
        dir.mkdirs()
        val count = QuranIndex.ayahCount(surah)
        val rows = (1..count).joinToString(",") { aya ->
            val (ar, tr) = textForAyah(aya)
            """{"aya":"$aya","arabic_text":"$ar","translation":"$tr"}"""
        }
        File(dir, "$surah.json").writeText("""{"result":[$rows]}""")
    }

    @Test
    fun inMemoryContentDatabaseHandlesHarakatPrefixAndFtsTriggersAndOddQueries() = runBlocking {
        val db = Room.inMemoryDatabaseBuilder(context, ContentDatabase::class.java).allowMainThreadQueries().build()
        try {
            val dao = db.search()
            val key = "placeholder_fts"
            val v1 = "1.0"
            val v2 = "2.0"

            val s1Rows = (1..QuranIndex.ayahCount(1)).map { aya ->
                val ar = if (aya == 1) "ٱلرَّحْمَـٰنِ" else "عَامٌ $aya"
                val tr = if (aya == 1) "alpha mercy light" else "sample oldword $aya"
                SearchAyahEntity(0, key, v1, 1, aya, SearchText.forIndex(ar), SearchText.forIndex(tr))
            }
            dao.replaceSurah(key, v1, 1, s1Rows, 100L)

            val arabicQuery = SearchQuery.match("الرحمن")!!
            assertEquals(listOf(1), dao.search(key, v1, arabicQuery, 10).map { it.ayah })

            val prefixQuery = SearchQuery.match("merc")!!
            assertEquals(listOf(1), dao.search(key, v1, prefixQuery, 10).map { it.ayah })

            val andQuery = SearchQuery.match("alpha light")!!
            assertEquals(listOf(1), dao.search(key, v1, andQuery, 10).map { it.ayah })
            assertTrue(dao.search(key, v1, SearchQuery.match("alpha missing")!!, 10).isEmpty())

            // Re-index surah 1 without "oldword": FTS triggers must remove old tokens.
            val s1Updated = (1..QuranIndex.ayahCount(1)).map { aya ->
                SearchAyahEntity(0, key, v1, 1, aya, "نور", "sample newword $aya")
            }
            dao.replaceSurah(key, v1, 1, s1Updated, 200L)
            assertTrue(dao.search(key, v1, SearchQuery.match("oldword")!!, 10).isEmpty())
            assertEquals(QuranIndex.ayahCount(1), dao.search(key, v1, SearchQuery.match("newword")!!, 20).size)

            // Version drop removes v1 rows when v2 becomes active.
            dao.dropOtherVersions(key, v2)
            assertTrue(dao.indexedSurahs(key, v1).isEmpty())
            assertTrue(dao.search(key, v1, SearchQuery.match("newword")!!, 10).isEmpty())

            // Odd inputs must never crash.
            listOf("\"", "*", "-", "AND", "NEAR", "a \" * - AND NEAR").forEach { raw ->
                val q = SearchQuery.match(raw)
                if (q != null) dao.search(key, v2, q, 10)
            }
        } finally {
            db.close()
        }
    }

    @Test
    fun inMemoryHindiIndicMarksPreventSplitFalseHitsAndSupportPrefix() = runBlocking {
        val db = Room.inMemoryDatabaseBuilder(context, ContentDatabase::class.java).allowMainThreadQueries().build()
        try {
            val dao = db.search()
            val key = "placeholder_hi"
            val ver = "1.0"
            val texts = listOf(
                "कृपा और शांति",
                "सब की प्रशंसा यहाँ है",
                "दया का सागर",
                "अल्लाह सबसे बड़ा",
                "क्षमा मांगना उत्तम"
            )
            val rows = texts.mapIndexed { idx, text ->
                SearchAyahEntity(0, key, ver, 1, idx + 1, "نور", SearchText.forIndex(text))
            }
            dao.replaceSurah(key, ver, 1, rows, 100L)

            assertEquals(listOf(1), dao.search(key, ver, SearchQuery.match("कृपा")!!, 10).map { it.ayah })
            assertEquals(listOf(1), dao.search(key, ver, SearchQuery.match("कृ")!!, 10).map { it.ayah })
            assertEquals(listOf(3), dao.search(key, ver, SearchQuery.match("दया")!!, 10).map { it.ayah })
            assertEquals(listOf(4), dao.search(key, ver, SearchQuery.match("अल्लाह")!!, 10).map { it.ayah })
            assertEquals(listOf(5), dao.search(key, ver, SearchQuery.match("क्षमा")!!, 10).map { it.ayah })
        } finally {
            db.close()
        }
    }

    @Test
    fun searchRepositorySyncsOnlySavedSurahsRespectsLimitHasMoreDeletedFileAndVersionChange() = runBlocking {
        val tempDir = File(context.cacheDir, "search_repo_test_${System.currentTimeMillis()}")
        val key = "sample_search_repo"
        val v1 = Translation(key, "en", "Sample Search V1", "1.0", false)
        val v2 = Translation(key, "en", "Sample Search V2", "2.0", false)
        try {
            writePlaceholderSurah(tempDir, v1, 1) { aya ->
                if (aya == 1) "ٱلرَّحْمَـٰنِ" to "mercy one guide" else "سَلامٌ" to "mercy item $aya"
            }
            writePlaceholderSurah(tempDir, v1, 112) { aya ->
                "قُلْ" to "mercy unity $aya"
            }
            val quran = QuranRepository(tempDir)
            val search = SearchRepository.create(context, quran)

            val first = search.sync(v1)
            assertEquals(2, first.saved)
            assertEquals(2, first.indexed)

            // Re-sync is a safe no-op with identical counts.
            val second = search.sync(v1)
            assertEquals(2, second.saved)
            assertEquals(2, second.indexed)

            // Arabic without harakat matches harakat text.
            val arRes = search.search(v1, "الرحمن") as SearchResult.Found
            assertEquals(listOf(1 to 1), arRes.hits.map { it.ref.surah to it.ref.ayah })

            // English prefix and 2-word AND.
            val prefixRes = search.search(v1, "merc") as SearchResult.Found
            assertEquals(11, prefixRes.hits.size)
            assertFalse(prefixRes.hasMore)

            val andRes = search.search(v1, "mercy guide") as SearchResult.Found
            assertEquals(listOf(1 to 1), andRes.hits.map { it.ref.surah to it.ref.ayah })

            // Limit + hasMore.
            val limited = search.search(v1, "mercy", limit = 3) as SearchResult.Found
            assertEquals(3, limited.hits.size)
            assertTrue(limited.hasMore)

            // Odd inputs must never crash.
            listOf("\"", "*", "-", "AND", "NEAR").forEach { raw -> search.search(v1, raw) }

            // Delete surah 112 cache file: its hits are left out.
            File(tempDir, "${v1.key}/${v1.version}/112.json").delete()
            val afterDelete = search.search(v1, "unity") as SearchResult.Found
            assertTrue(afterDelete.hits.isEmpty())

            // New version drops old version rows.
            writePlaceholderSurah(tempDir, v2, 112) { aya -> "نور" to "versiontwo $aya" }
            val v2Report = search.sync(v2)
            assertEquals(1, v2Report.saved)
            assertEquals(1, v2Report.indexed)
            val v1AfterV2 = search.search(v1, "mercy") as SearchResult.Found
            assertTrue(v1AfterV2.hits.isEmpty())
            val v2Hits = search.search(v2, "versiontwo") as SearchResult.Found
            assertEquals(4, v2Hits.hits.size)
        } finally {
            tempDir.deleteRecursively()
            context.deleteDatabase(ContentDatabase.FILE_NAME)
        }
    }
}
