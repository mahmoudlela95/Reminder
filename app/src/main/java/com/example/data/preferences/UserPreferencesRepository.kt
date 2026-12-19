package com.example.data.preferences

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.data.model.QuranReadingMode
import com.example.ui.i18n.AppLanguage
import com.example.ui.theme.ThemeMode
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore by preferencesDataStore(name = "sakeena_preferences")

data class UserPreferences(
    val themeMode: ThemeMode = ThemeMode.SYSTEM,
    val appLanguage: AppLanguage = AppLanguage.ENGLISH,
    val warmNightTint: Boolean = false,
    val arabicFontSizeSp: Float = 26f,
    val showTranslation: Boolean = true,
    val showTransliteration: Boolean = true,
    val dailyAyahGoal: Int = 20,
    val dailyAthkarGoal: Int = 100,
    val selectedReciterId: String = "ar.alafasy",
    val lastReadSurahNumber: Int = 1,
    val lastReadAyahNumber: Int = 1,
    val hapticFeedbackEnabled: Boolean = true,
    val quranReadingMode: QuranReadingMode = QuranReadingMode.PAGE,
    val lastMushafPage: Int = 1
)

class UserPreferencesRepository(private val context: Context) {

    private object Keys {
        val THEME_MODE = stringPreferencesKey("theme_mode")
        val APP_LANGUAGE = stringPreferencesKey("app_language")
        val WARM_NIGHT_TINT = booleanPreferencesKey("warm_night_tint")
        val ARABIC_FONT_SIZE = floatPreferencesKey("arabic_font_size")
        val SHOW_TRANSLATION = booleanPreferencesKey("show_translation")
        val SHOW_TRANSLITERATION = booleanPreferencesKey("show_transliteration")
        val DAILY_AYAH_GOAL = intPreferencesKey("daily_ayah_goal")
        val DAILY_ATHKAR_GOAL = intPreferencesKey("daily_athkar_goal")
        val SELECTED_RECITER = stringPreferencesKey("selected_reciter")
        val LAST_READ_SURAH = intPreferencesKey("last_read_surah")
        val LAST_READ_AYAH = intPreferencesKey("last_read_ayah")
        val HAPTIC_ENABLED = booleanPreferencesKey("haptic_enabled")
        val QURAN_READING_MODE = stringPreferencesKey("quran_reading_mode")
        val LAST_MUSHAF_PAGE = intPreferencesKey("last_mushaf_page")
    }

    val preferencesFlow: Flow<UserPreferences> = context.dataStore.data.map { prefs ->
        val themeStr = prefs[Keys.THEME_MODE] ?: ThemeMode.SYSTEM.name
        val themeMode = runCatching { ThemeMode.valueOf(themeStr) }.getOrDefault(ThemeMode.SYSTEM)
        val appLanguage = AppLanguage.fromCode(prefs[Keys.APP_LANGUAGE])
        val readingModeStr = prefs[Keys.QURAN_READING_MODE] ?: QuranReadingMode.PAGE.name
        val quranReadingMode = runCatching { QuranReadingMode.valueOf(readingModeStr) }.getOrDefault(QuranReadingMode.PAGE)
        UserPreferences(
            themeMode = themeMode,
            appLanguage = appLanguage,
            warmNightTint = prefs[Keys.WARM_NIGHT_TINT] ?: false,
            arabicFontSizeSp = prefs[Keys.ARABIC_FONT_SIZE] ?: 26f,
            showTranslation = prefs[Keys.SHOW_TRANSLATION] ?: true,
            showTransliteration = prefs[Keys.SHOW_TRANSLITERATION] ?: true,
            dailyAyahGoal = prefs[Keys.DAILY_AYAH_GOAL] ?: 20,
            dailyAthkarGoal = prefs[Keys.DAILY_ATHKAR_GOAL] ?: 100,
            selectedReciterId = prefs[Keys.SELECTED_RECITER] ?: "ar.alafasy",
            lastReadSurahNumber = prefs[Keys.LAST_READ_SURAH] ?: 1,
            lastReadAyahNumber = prefs[Keys.LAST_READ_AYAH] ?: 1,
            hapticFeedbackEnabled = prefs[Keys.HAPTIC_ENABLED] ?: true,
            quranReadingMode = quranReadingMode,
            lastMushafPage = (prefs[Keys.LAST_MUSHAF_PAGE] ?: 1).coerceIn(1, 604)
        )
    }

    suspend fun setThemeMode(mode: ThemeMode) {
        context.dataStore.edit { it[Keys.THEME_MODE] = mode.name }
    }

    suspend fun setAppLanguage(language: AppLanguage) {
        context.dataStore.edit { it[Keys.APP_LANGUAGE] = language.code }
    }

    suspend fun setWarmNightTint(enabled: Boolean) {
        context.dataStore.edit { it[Keys.WARM_NIGHT_TINT] = enabled }
    }

    suspend fun setArabicFontSizeSp(size: Float) {
        context.dataStore.edit { it[Keys.ARABIC_FONT_SIZE] = size.coerceIn(20f, 40f) }
    }

    suspend fun setShowTranslation(show: Boolean) {
        context.dataStore.edit { it[Keys.SHOW_TRANSLATION] = show }
    }

    suspend fun setShowTransliteration(show: Boolean) {
        context.dataStore.edit { it[Keys.SHOW_TRANSLITERATION] = show }
    }

    suspend fun setDailyAyahGoal(goal: Int) {
        context.dataStore.edit { it[Keys.DAILY_AYAH_GOAL] = goal.coerceIn(5, 200) }
    }

    suspend fun setDailyAthkarGoal(goal: Int) {
        context.dataStore.edit { it[Keys.DAILY_ATHKAR_GOAL] = goal.coerceIn(10, 500) }
    }

    suspend fun setSelectedReciter(reciterId: String) {
        context.dataStore.edit { it[Keys.SELECTED_RECITER] = reciterId }
    }

    suspend fun setLastRead(surahNumber: Int, ayahNumber: Int) {
        context.dataStore.edit {
            it[Keys.LAST_READ_SURAH] = surahNumber
            it[Keys.LAST_READ_AYAH] = ayahNumber
        }
    }

    suspend fun setHapticEnabled(enabled: Boolean) {
        context.dataStore.edit { it[Keys.HAPTIC_ENABLED] = enabled }
    }

    suspend fun setQuranReadingMode(mode: QuranReadingMode) {
        context.dataStore.edit { it[Keys.QURAN_READING_MODE] = mode.name }
    }

    suspend fun setLastMushafPage(page: Int) {
        context.dataStore.edit { it[Keys.LAST_MUSHAF_PAGE] = page.coerceIn(1, 604) }
    }
}
