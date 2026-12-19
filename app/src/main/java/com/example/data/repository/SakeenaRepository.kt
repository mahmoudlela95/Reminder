package com.example.data.repository

import android.content.Context
import com.example.audio.AudioPlayerManager
import com.example.data.local.AthkarLogEntity
import com.example.data.local.AudioDownloadEntity
import com.example.data.local.AyahEntity
import com.example.data.local.DailyAthkarAggregate
import com.example.data.local.DailyReadingAggregate
import com.example.data.local.DownloadStatus
import com.example.data.local.ReadingLogEntity
import com.example.data.local.ReminderEntity
import com.example.data.local.SakeenaDao
import com.example.data.local.SurahEntity
import com.example.data.local.ThikrDailyCount
import com.example.data.preferences.UserPreferences
import com.example.data.preferences.UserPreferencesRepository
import com.example.data.remote.QuranApiService
import com.example.data.seed.AthkarSeedData
import com.example.data.seed.SurahSeedData
import com.example.data.model.QuranReadingMode
import com.example.data.mushaf.MushafPageCache
import com.example.data.seed.MushafPageMap
import com.example.notifications.ReminderScheduler
import com.example.ui.i18n.AppLanguage
import com.example.ui.theme.ThemeMode
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.withContext
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

class SakeenaRepository(
    private val context: Context,
    private val dao: SakeenaDao,
    val preferencesRepository: UserPreferencesRepository,
    private val quranApi: QuranApiService,
    val audioManager: AudioPlayerManager
) {
    val mushafPageCache = MushafPageCache(context)
    val userPreferences: Flow<UserPreferences> = preferencesRepository.preferencesFlow
    val allSurahs: Flow<List<SurahEntity>> = dao.observeAllSurahs()
    val bookmarkedAyahs: Flow<List<AyahEntity>> = dao.observeBookmarkedAyahs()
    val allAudioDownloads: Flow<List<AudioDownloadEntity>> = dao.observeAllAudioDownloads()
    val allReminders: Flow<List<ReminderEntity>> = dao.observeAllReminders()
    val readingActiveDates: Flow<List<String>> = dao.observeReadingActiveDates()
    val athkarActiveDates: Flow<List<String>> = dao.observeAthkarActiveDates()

    suspend fun ensureSeeded() = withContext(Dispatchers.IO) {
        if (dao.getSurahCount() == 0) {
            dao.insertSurahs(SurahSeedData.allSurahs)
            dao.insertAyahs(SurahSeedData.prebundledAyahs)
        }
        if (dao.getReminderCount() == 0) {
            dao.insertReminders(AthkarSeedData.defaultReminders)
            dao.getEnabledRemindersOnce().forEach { reminder ->
                ReminderScheduler.scheduleReminder(context, reminder)
            }
        }
    }

    fun observeSurah(surahNumber: Int): Flow<SurahEntity?> = dao.observeSurah(surahNumber)
    fun observeAyahs(surahNumber: Int): Flow<List<AyahEntity>> = dao.observeAyahsForSurah(surahNumber)
    fun observeAyahsForSurahs(surahNumbers: List<Int>): Flow<List<AyahEntity>> =
        dao.observeAyahsForSurahs(surahNumbers)
    fun observeReadingSince(fromDateKey: String): Flow<List<DailyReadingAggregate>> =
        dao.observeReadingAggregatesSince(fromDateKey)
    fun observeAthkarSince(fromDateKey: String): Flow<List<DailyAthkarAggregate>> =
        dao.observeAthkarAggregatesSince(fromDateKey)
    fun observeThikrCountsForToday(): Flow<List<ThikrDailyCount>> =
        dao.observeAllThikrCountsForDate(todayKey())

    suspend fun fetchAndCacheSurahIfNeeded(surahNumber: Int): Result<Unit> = withContext(Dispatchers.IO) {
        if (dao.getAyahCountForSurah(surahNumber) > 0) {
            return@withContext Result.success(Unit)
        }
        try {
            val response = quranApi.getSurahWithTranslation(surahNumber)
            val arabicEdition = response.data.getOrNull(0)
            val englishEdition = response.data.getOrNull(1)
            if (arabicEdition != null && englishEdition != null) {
                val merged = arabicEdition.ayahs.mapIndexed { index, ar ->
                    val enText = englishEdition.ayahs.getOrNull(index)?.text ?: ""
                    AyahEntity(
                        surahNumber = surahNumber,
                        numberInSurah = ar.numberInSurah,
                        textArabic = ar.text.trim(),
                        translationEnglish = enText.trim()
                    )
                }
                dao.insertAyahs(merged)
                dao.setSurahCachedOffline(surahNumber, true)
                Result.success(Unit)
            } else {
                Result.failure(Exception("Unexpected surah response."))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /**
     * Returns the exact ordered list of (surahNumber, numberInSurah) keys on a standard 604-page
     * Madinah Mushaf page, caching the mapping offline and inserting missing ayah texts non-destructively.
     */
    suspend fun fetchMushafPageAyahKeys(page: Int): Result<List<Pair<Int, Int>>> = withContext(Dispatchers.IO) {
        val safePage = page.coerceIn(1, MushafPageMap.TOTAL_PAGES)
        val metaDir = java.io.File(context.filesDir, "mushaf_pages/meta").apply { mkdirs() }
        val metaFile = java.io.File(metaDir, "p$safePage.txt")
        if (metaFile.exists() && metaFile.length() > 0L) {
            val cachedKeys = metaFile.readLines()
                .mapNotNull { line ->
                    val parts = line.split(":")
                    val s = parts.getOrNull(0)?.toIntOrNull()
                    val a = parts.getOrNull(1)?.toIntOrNull()
                    if (s != null && a != null) s to a else null
                }
            if (cachedKeys.isNotEmpty()) {
                return@withContext Result.success(cachedKeys)
            }
        }

        try {
            val response = quranApi.getMushafPage(safePage)
            val ayahs = response.data.ayahs
            if (ayahs.isNotEmpty()) {
                val entities = ayahs.map { dto ->
                    AyahEntity(
                        surahNumber = dto.surah.number,
                        numberInSurah = dto.numberInSurah,
                        textArabic = dto.text.trim(),
                        translationEnglish = ""
                    )
                }
                dao.insertAyahsIfMissing(entities)
                val keys = ayahs.map { it.surah.number to it.numberInSurah }
                metaFile.writeText(keys.joinToString("\n") { "${it.first}:${it.second}" })
                Result.success(keys)
            } else {
                Result.failure(Exception("Empty Mushaf page response."))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun toggleSurahBookmark(surahNumber: Int, current: Boolean) {
        dao.setSurahBookmarked(surahNumber, !current)
    }

    suspend fun toggleAyahBookmark(surahNumber: Int, ayahNumber: Int, current: Boolean) {
        dao.setAyahBookmarked(surahNumber, ayahNumber, !current)
    }

    suspend fun logAyahRead(surahNumber: Int, ayahNumber: Int, alreadyRead: Boolean) {
        dao.setAyahRead(surahNumber, ayahNumber, true)
        dao.updateSurahLastReadAyah(surahNumber, ayahNumber)
        preferencesRepository.setLastRead(surahNumber, ayahNumber)
        if (!alreadyRead) {
            dao.insertReadingLog(
                ReadingLogEntity(
                    dateKey = todayKey(),
                    surahNumber = surahNumber,
                    ayahsRead = 1,
                    pagesRead = 1f / 15f,
                    minutesSpent = 1
                )
            )
        }
    }

    suspend fun logEntireSurahRead(surahNumber: Int, ayahCount: Int) {
        dao.markAllAyahsRead(surahNumber)
        dao.updateSurahLastReadAyah(surahNumber, ayahCount)
        preferencesRepository.setLastRead(surahNumber, 1)
        val estimatedPages = (ayahCount / 15f).coerceAtLeast(0.3f)
        val estimatedMinutes = (ayahCount / 6).coerceAtLeast(2)
        dao.insertReadingLog(
            ReadingLogEntity(
                dateKey = todayKey(),
                surahNumber = surahNumber,
                ayahsRead = ayahCount,
                pagesRead = estimatedPages,
                minutesSpent = estimatedMinutes
            )
        )
    }

    suspend fun logPageAyahsRead(surahNumber: Int, ayahs: List<AyahEntity>): Int {
        if (ayahs.isEmpty()) return 0
        val unread = ayahs.filter { !it.isRead }
        val lastAyahNum = ayahs.maxOf { it.numberInSurah }
        ayahs.forEach { ayah ->
            if (!ayah.isRead) {
                dao.setAyahRead(surahNumber, ayah.numberInSurah, true)
            }
        }
        dao.updateSurahLastReadAyah(surahNumber, lastAyahNum)
        preferencesRepository.setLastRead(surahNumber, ayahs.first().numberInSurah)
        if (unread.isNotEmpty()) {
            dao.insertReadingLog(
                ReadingLogEntity(
                    dateKey = todayKey(),
                    surahNumber = surahNumber,
                    ayahsRead = unread.size,
                    pagesRead = 1f,
                    minutesSpent = (unread.size / 6).coerceAtLeast(1)
                )
            )
        }
        return unread.size
    }

    suspend fun logStandardMushafPageRead(page: Int) {
        val safePage = page.coerceIn(1, MushafPageMap.TOTAL_PAGES)
        val surahNum = MushafPageMap.primarySurahForPage(safePage)
        preferencesRepository.setLastMushafPage(safePage)
        preferencesRepository.setLastRead(surahNum, 1)
        dao.insertReadingLog(
            ReadingLogEntity(
                dateKey = todayKey(),
                surahNumber = surahNum,
                ayahsRead = 15,
                pagesRead = 1f,
                minutesSpent = 2
            )
        )
    }

    suspend fun logAthkarTap(categoryId: String, thikrId: String, delta: Int = 1) {
        dao.insertAthkarLog(
            AthkarLogEntity(
                dateKey = todayKey(),
                categoryId = categoryId,
                thikrId = thikrId,
                countDelta = delta
            )
        )
    }

    suspend fun downloadAudioRecitation(reciterId: String, surah: SurahEntity): Result<Unit> {
        val downloadId = "${reciterId}_${surah.number}"
        dao.upsertAudioDownload(
            AudioDownloadEntity(
                id = downloadId,
                reciterId = reciterId,
                surahNumber = surah.number,
                surahName = surah.nameEnglish,
                localFilePath = null,
                status = DownloadStatus.DOWNLOADING,
                progressPercent = 0
            )
        )
        val result = audioManager.downloadRecitation(reciterId, surah.number) { progress ->
            // Non-blocking progress update executed inside IO
            kotlinx.coroutines.runBlocking {
                dao.upsertAudioDownload(
                    AudioDownloadEntity(
                        id = downloadId,
                        reciterId = reciterId,
                        surahNumber = surah.number,
                        surahName = surah.nameEnglish,
                        localFilePath = null,
                        status = DownloadStatus.DOWNLOADING,
                        progressPercent = progress
                    )
                )
            }
        }
        return result.fold(
            onSuccess = { file ->
                dao.upsertAudioDownload(
                    AudioDownloadEntity(
                        id = downloadId,
                        reciterId = reciterId,
                        surahNumber = surah.number,
                        surahName = surah.nameEnglish,
                        localFilePath = file.absolutePath,
                        fileSizeBytes = file.length(),
                        status = DownloadStatus.DOWNLOADED,
                        progressPercent = 100,
                        downloadedAt = System.currentTimeMillis()
                    )
                )
                Result.success(Unit)
            },
            onFailure = { error ->
                dao.upsertAudioDownload(
                    AudioDownloadEntity(
                        id = downloadId,
                        reciterId = reciterId,
                        surahNumber = surah.number,
                        surahName = surah.nameEnglish,
                        localFilePath = null,
                        status = DownloadStatus.FAILED,
                        progressPercent = 0
                    )
                )
                Result.failure(error)
            }
        )
    }

    suspend fun deleteAudioDownload(download: AudioDownloadEntity) {
        audioManager.deleteLocalRecitation(download.reciterId, download.surahNumber)
        dao.deleteAudioDownload(download.id)
    }

    fun getOfflineStorageBytes(): Long = audioManager.totalOfflineStorageBytes()

    suspend fun saveReminder(reminder: ReminderEntity) {
        if (reminder.id == 0) {
            val newId = dao.insertReminder(reminder).toInt()
            ReminderScheduler.scheduleReminder(context, reminder.copy(id = newId))
        } else {
            dao.updateReminder(reminder)
            ReminderScheduler.scheduleReminder(context, reminder)
        }
    }

    suspend fun toggleReminderEnabled(reminder: ReminderEntity, enabled: Boolean) {
        val updated = reminder.copy(isEnabled = enabled)
        dao.updateReminder(updated)
        ReminderScheduler.scheduleReminder(context, updated)
    }

    suspend fun deleteReminder(reminder: ReminderEntity) {
        ReminderScheduler.cancelReminder(context, reminder.id)
        dao.deleteReminderById(reminder.id)
    }

    fun sendTestNotification(reminder: ReminderEntity): Boolean =
        ReminderScheduler.postNotification(
            context = context,
            notificationId = 8000 + reminder.id,
            title = reminder.title,
            message = reminder.message,
            category = reminder.category,
            vibrate = reminder.vibrate,
            playSound = reminder.playSound
        )

    suspend fun setThemeMode(mode: ThemeMode) = preferencesRepository.setThemeMode(mode)
    suspend fun setAppLanguage(language: AppLanguage) = preferencesRepository.setAppLanguage(language)
    suspend fun setWarmNightTint(enabled: Boolean) = preferencesRepository.setWarmNightTint(enabled)
    suspend fun setArabicFontSize(size: Float) = preferencesRepository.setArabicFontSizeSp(size)
    suspend fun setShowTranslation(show: Boolean) = preferencesRepository.setShowTranslation(show)
    suspend fun setShowTransliteration(show: Boolean) = preferencesRepository.setShowTransliteration(show)
    suspend fun setDailyAyahGoal(goal: Int) = preferencesRepository.setDailyAyahGoal(goal)
    suspend fun setDailyAthkarGoal(goal: Int) = preferencesRepository.setDailyAthkarGoal(goal)
    suspend fun setSelectedReciter(id: String) = preferencesRepository.setSelectedReciter(id)
    suspend fun setHapticEnabled(enabled: Boolean) = preferencesRepository.setHapticEnabled(enabled)
    suspend fun setQuranReadingMode(mode: QuranReadingMode) = preferencesRepository.setQuranReadingMode(mode)
    suspend fun setLastMushafPage(page: Int) = preferencesRepository.setLastMushafPage(page)

    companion object {
        fun dateFormat(): SimpleDateFormat = SimpleDateFormat("yyyy-MM-dd", Locale.US)

        fun todayKey(): String = dateFormat().format(Calendar.getInstance().time)

        fun dateKeyDaysAgo(daysAgo: Int): String {
            val cal = Calendar.getInstance()
            cal.add(Calendar.DAY_OF_YEAR, -daysAgo)
            return dateFormat().format(cal.time)
        }

        fun shortDayLabel(daysAgo: Int, language: AppLanguage = AppLanguage.ENGLISH): String {
            val cal = Calendar.getInstance()
            cal.add(Calendar.DAY_OF_YEAR, -daysAgo)
            val locale = if (language == AppLanguage.ARABIC) Locale("ar") else Locale.US
            return SimpleDateFormat("EEE", locale).format(cal.time)
        }

        fun dayOfMonthLabel(daysAgo: Int): String {
            val cal = Calendar.getInstance()
            cal.add(Calendar.DAY_OF_YEAR, -daysAgo)
            return cal.get(Calendar.DAY_OF_MONTH).toString()
        }
    }
}
