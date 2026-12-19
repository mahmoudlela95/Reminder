package com.example.data.seed

/**
 * Exact starting page numbers (1..604) for the standard 15-line Madinah Mushaf
 * (King Fahd Glorious Quran Printing Complex, Hafs 'an 'Asim).
 */
object MushafPageMap {
    const val TOTAL_PAGES = 604

    // Index 0 corresponds to Surah 1 (Al-Fatihah), index 113 to Surah 114 (An-Nas)
    private val surahStartPages = intArrayOf(
        1, 2, 50, 77, 106, 128, 151, 177, 187, 208,       // 1..10
        221, 235, 249, 255, 262, 267, 282, 293, 305, 312, // 11..20
        322, 332, 342, 350, 359, 367, 377, 385, 396, 404, // 21..30
        411, 415, 418, 428, 434, 440, 446, 453, 458, 467, // 31..40
        477, 483, 489, 496, 499, 502, 507, 511, 515, 518, // 41..50
        520, 523, 526, 528, 531, 534, 537, 542, 545, 549, // 51..60
        551, 553, 554, 556, 558, 560, 562, 564, 566, 568, // 61..70
        570, 572, 574, 575, 577, 578, 580, 582, 583, 585, // 71..80
        586, 587, 587, 589, 590, 591, 591, 592, 593, 594, // 81..90
        595, 595, 596, 596, 597, 597, 598, 598, 599, 599, // 91..100
        600, 600, 601, 601, 601, 602, 602, 602, 603, 603, // 101..110
        603, 604, 604, 604                                // 111..114
    )

    // Index 0 corresponds to Juz 1, index 29 to Juz 30
    private val juzStartPages = intArrayOf(
        1, 22, 42, 62, 82, 102, 121, 142, 162, 182,       // 1..10
        201, 222, 242, 262, 282, 302, 322, 342, 362, 382, // 11..20
        402, 422, 442, 462, 482, 502, 522, 542, 562, 582  // 21..30
    )

    fun startPageForSurah(surahNumber: Int): Int {
        val idx = (surahNumber - 1).coerceIn(0, surahStartPages.lastIndex)
        return surahStartPages[idx]
    }

    fun startPageForJuz(juz: Int): Int {
        val idx = (juz - 1).coerceIn(0, juzStartPages.lastIndex)
        return juzStartPages[idx]
    }

    fun juzForPage(page: Int): Int {
        val clamped = page.coerceIn(1, TOTAL_PAGES)
        var currentJuz = 1
        for (i in juzStartPages.indices) {
            if (clamped >= juzStartPages[i]) {
                currentJuz = i + 1
            } else {
                break
            }
        }
        return currentJuz
    }

    /**
     * Returns the primary surah number displayed on the given Mushaf page.
     * When multiple short surahs share a page (e.g. p. 604), returns the first surah starting on that page.
     */
    fun primarySurahForPage(page: Int): Int {
        val clamped = page.coerceIn(1, TOTAL_PAGES)
        val firstStartingHere = surahStartPages.indexOfFirst { it == clamped }
        if (firstStartingHere >= 0) return firstStartingHere + 1

        var lastSurah = 1
        for (i in surahStartPages.indices) {
            if (surahStartPages[i] <= clamped) {
                lastSurah = i + 1
            } else {
                break
            }
        }
        return lastSurah
    }

    fun surahsOnPage(page: Int): List<Int> {
        val clamped = page.coerceIn(1, TOTAL_PAGES)
        val starting = surahStartPages.indices.mapNotNull { idx ->
            if (surahStartPages[idx] == clamped) idx + 1 else null
        }
        return if (starting.isNotEmpty()) {
            starting
        } else {
            listOf(primarySurahForPage(clamped))
        }
    }
}
