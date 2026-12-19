package com.example.data.model

data class Reciter(
    val id: String,
    val name: String,
    val arabicName: String,
    val style: String
)

data class AthkarCategory(
    val id: String,
    val title: String,
    val arabicTitle: String,
    val subtitle: String,
    val targetTotal: Int,
    val items: List<ThikrItem>
)

data class ThikrItem(
    val id: String,
    val categoryId: String,
    val arabic: String,
    val transliteration: String,
    val translation: String,
    val virtue: String,
    val targetCount: Int
)

enum class DashboardPeriod(val label: String) {
    DAILY("Daily"),
    WEEKLY("Weekly"),
    MONTHLY("Monthly")
}

data class ChartPoint(
    val label: String,
    val dateKey: String,
    val quranAyahs: Int,
    val athkarCount: Int
)

enum class AppDestination {
    HOME,
    QURAN,
    ATHKAR,
    AUDIO,
    SETTINGS
}

sealed interface SubScreen {
    data class QuranReader(val surahNumber: Int, val initialMushafPage: Int? = null) : SubScreen
    data class AthkarSession(val categoryId: String) : SubScreen
}

enum class QuranReadingMode {
    PAGE,
    VERSES
}

