package com.poswal.noor.core.data

import com.poswal.noor.core.model.Translation
import java.io.File
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder

/** Task 2: QuranRepository.cachedBytes and deleteCached unit tests with made-up placeholder files. */
class QuranCacheManageTest {
    @get:Rule
    val folder = TemporaryFolder()

    @Test
    fun cachedBytesAndDeleteCachedOnlyAffectTargetTranslationVersion() = runBlocking {
        val root = folder.root
        val repo = QuranRepository(root)
        val t1 = Translation("sample_one", "en", "Sample One", "1.0", false)
        val t2 = Translation("sample_two", "ur", "Sample Two", "2.0", true)

        assertEquals(0L, repo.cachedBytes(t1))

        val listFile = File(root, "translations_en.json").apply { writeText("""{"translations":[]}""") }
        val namesFile = File(root, "names_en.json").apply { writeText("""{"1":"Al-Fatihah"}""") }

        val dir1 = File(root, "${t1.key}/${t1.version}").apply { mkdirs() }
        val dir2 = File(root, "${t2.key}/${t2.version}").apply { mkdirs() }
        val f1a = File(dir1, "1.json").apply { writeText("1234567890") }
        val f1b = File(dir1, "2.json").apply { writeText("abcde") }
        val f2a = File(dir2, "1.json").apply { writeText("keep-me") }

        assertEquals(f1a.length() + f1b.length(), repo.cachedBytes(t1))
        assertEquals(2, repo.cachedCount(t1))
        assertEquals(f2a.length(), repo.cachedBytes(t2))

        assertTrue(repo.deleteCached(t1))
        assertEquals(0, repo.cachedCount(t1))
        assertEquals(0L, repo.cachedBytes(t1))
        assertFalse(dir1.exists())

        assertTrue(f2a.exists())
        assertEquals(f2a.length(), repo.cachedBytes(t2))
        assertTrue(listFile.exists())
        assertTrue(namesFile.exists())
    }
}
