package com.poswal.noor.core.model

data class AyahRef(val surah: Int, val ayah: Int)

/** Fixed structure of the Quran (Hafs numbering). No Quran text here. */
object QuranIndex {
    const val SURAH_COUNT = 114
    const val JUZ_COUNT = 30

    private val ayahCounts = intArrayOf(
        7, 286, 200, 176, 120, 165, 206, 75, 129, 109,
        123, 111, 43, 52, 99, 128, 111, 110, 98, 135,
        112, 78, 118, 64, 77, 227, 93, 88, 69, 60,
        34, 30, 73, 54, 45, 83, 182, 88, 75, 85,
        54, 53, 89, 59, 37, 35, 38, 29, 18, 45,
        60, 49, 62, 55, 78, 96, 29, 22, 24, 13,
        14, 11, 11, 18, 12, 12, 30, 52, 52, 44,
        28, 28, 20, 56, 40, 31, 50, 40, 46, 42,
        29, 19, 36, 25, 22, 17, 19, 26, 30, 20,
        15, 21, 11, 8, 8, 19, 5, 8, 8, 11,
        11, 8, 3, 9, 5, 4, 7, 3, 6, 3,
        5, 4, 5, 6
    )

    // Cross-checked 2026-12-16 against Wikipedia "Juz'" and alquran.cloud/juzs: juz 1-13 and 15-30 agree.
    // Juz 14 is DISPUTED: alquran.cloud and myislam.org say 15:1, Wikipedia says 15:2. 15:1 is kept (docs/DECISIONS.md).
    private val juzStarts = listOf(
        1 to 1, 2 to 142, 2 to 253, 3 to 93, 4 to 24, 4 to 148, 5 to 82, 6 to 111, 7 to 88, 8 to 41,
        9 to 93, 11 to 6, 12 to 53, 15 to 1, 17 to 1, 18 to 75, 21 to 1, 23 to 1, 25 to 21, 27 to 56,
        29 to 46, 33 to 31, 36 to 28, 39 to 32, 41 to 47, 46 to 1, 51 to 31, 58 to 1, 67 to 1, 78 to 1
    ).map { (surah, ayah) -> AyahRef(surah, ayah) }

    val totalAyahs: Int = ayahCounts.sum()

    fun ayahCount(surah: Int): Int {
        require(surah in 1..SURAH_COUNT) { "No surah $surah" }
        return ayahCounts[surah - 1]
    }

    fun isValid(ref: AyahRef): Boolean = ref.surah in 1..SURAH_COUNT && ref.ayah in 1..ayahCounts[ref.surah - 1]

    fun juzStart(juz: Int): AyahRef {
        require(juz in 1..JUZ_COUNT) { "No juz $juz" }
        return juzStarts[juz - 1]
    }

    fun juzOf(ref: AyahRef): Int {
        require(isValid(ref)) { "No ayah $ref" }
        return juzStarts.indexOfLast { it.surah < ref.surah || (it.surah == ref.surah && it.ayah <= ref.ayah) } + 1
    }
}
