package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

data class DailyReadingAggregate(
    val dateKey: String,
    val totalAyahs: Int,
    val totalPages: Float,
    val totalMinutes: Int
)

data class DailyAthkarAggregate(
    val dateKey: String,
    val totalCount: Int
)

@Dao
interface SakeenaDao {
    // Surahs
    @Query("SELECT * FROM surahs ORDER BY number ASC")
    fun observeAllSurahs(): Flow<List<SurahEntity>>

    @Query("SELECT COUNT(*) FROM surahs")
    suspend fun getSurahCount(): Int

    @Query("SELECT * FROM surahs WHERE number = :surahNumber LIMIT 1")
    fun observeSurah(surahNumber: Int): Flow<SurahEntity?>

    @Query("SELECT * FROM surahs WHERE number = :surahNumber LIMIT 1")
    suspend fun getSurahOnce(surahNumber: Int): SurahEntity?

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertSurahs(surahs: List<SurahEntity>)

    @Query("UPDATE surahs SET isBookmarked = :bookmarked WHERE number = :surahNumber")
    suspend fun setSurahBookmarked(surahNumber: Int, bookmarked: Boolean)

    @Query("UPDATE surahs SET lastReadAyah = :ayahNumber WHERE number = :surahNumber")
    suspend fun updateSurahLastReadAyah(surahNumber: Int, ayahNumber: Int)

    @Query("UPDATE surahs SET isCachedOffline = :cached WHERE number = :surahNumber")
    suspend fun setSurahCachedOffline(surahNumber: Int, cached: Boolean)

    // Ayahs
    @Query("SELECT * FROM ayahs WHERE surahNumber = :surahNumber ORDER BY numberInSurah ASC")
    fun observeAyahsForSurah(surahNumber: Int): Flow<List<AyahEntity>>

    @Query("SELECT * FROM ayahs WHERE surahNumber IN (:surahNumbers) ORDER BY surahNumber ASC, numberInSurah ASC")
    fun observeAyahsForSurahs(surahNumbers: List<Int>): Flow<List<AyahEntity>>

    @Query("SELECT COUNT(*) FROM ayahs WHERE surahNumber = :surahNumber")
    suspend fun getAyahCountForSurah(surahNumber: Int): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAyahs(ayahs: List<AyahEntity>)

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertAyahsIfMissing(ayahs: List<AyahEntity>)

    @Query("UPDATE ayahs SET isBookmarked = :bookmarked WHERE surahNumber = :surahNumber AND numberInSurah = :ayahNumber")
    suspend fun setAyahBookmarked(surahNumber: Int, ayahNumber: Int, bookmarked: Boolean)

    @Query("UPDATE ayahs SET isRead = :read WHERE surahNumber = :surahNumber AND numberInSurah = :ayahNumber")
    suspend fun setAyahRead(surahNumber: Int, ayahNumber: Int, read: Boolean)

    @Query("UPDATE ayahs SET isRead = 1 WHERE surahNumber = :surahNumber")
    suspend fun markAllAyahsRead(surahNumber: Int)

    @Query("SELECT * FROM ayahs WHERE isBookmarked = 1 ORDER BY surahNumber ASC, numberInSurah ASC")
    fun observeBookmarkedAyahs(): Flow<List<AyahEntity>>

    // Reading Logs
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertReadingLog(log: ReadingLogEntity)

    @Query(
        """
        SELECT dateKey,
               COALESCE(SUM(ayahsRead), 0) AS totalAyahs,
               COALESCE(SUM(pagesRead), 0.0) AS totalPages,
               COALESCE(SUM(minutesSpent), 0) AS totalMinutes
        FROM reading_logs
        WHERE dateKey >= :fromDateKey
        GROUP BY dateKey
        ORDER BY dateKey ASC
        """
    )
    fun observeReadingAggregatesSince(fromDateKey: String): Flow<List<DailyReadingAggregate>>

    @Query("SELECT DISTINCT dateKey FROM reading_logs ORDER BY dateKey DESC")
    fun observeReadingActiveDates(): Flow<List<String>>

    // Athkar Logs
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAthkarLog(log: AthkarLogEntity)

    @Query(
        """
        SELECT dateKey,
               COALESCE(SUM(countDelta), 0) AS totalCount
        FROM athkar_logs
        WHERE dateKey >= :fromDateKey
        GROUP BY dateKey
        ORDER BY dateKey ASC
        """
    )
    fun observeAthkarAggregatesSince(fromDateKey: String): Flow<List<DailyAthkarAggregate>>

    @Query("SELECT DISTINCT dateKey FROM athkar_logs ORDER BY dateKey DESC")
    fun observeAthkarActiveDates(): Flow<List<String>>

    @Query("SELECT COALESCE(SUM(countDelta), 0) FROM athkar_logs WHERE dateKey = :dateKey AND categoryId = :categoryId")
    fun observeCategoryCountForDate(dateKey: String, categoryId: String): Flow<Int>

    @Query("SELECT COALESCE(SUM(countDelta), 0) FROM athkar_logs WHERE dateKey = :dateKey AND thikrId = :thikrId")
    fun observeThikrCountForDate(dateKey: String, thikrId: String): Flow<Int>

    @Query("SELECT thikrId, COALESCE(SUM(countDelta), 0) AS totalCount FROM athkar_logs WHERE dateKey = :dateKey GROUP BY thikrId")
    fun observeAllThikrCountsForDate(dateKey: String): Flow<List<ThikrDailyCount>>

    // Audio Downloads
    @Query("SELECT * FROM audio_downloads ORDER BY surahNumber ASC")
    fun observeAllAudioDownloads(): Flow<List<AudioDownloadEntity>>

    @Query("SELECT * FROM audio_downloads WHERE id = :id LIMIT 1")
    suspend fun getAudioDownloadOnce(id: String): AudioDownloadEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAudioDownload(download: AudioDownloadEntity)

    @Query("DELETE FROM audio_downloads WHERE id = :id")
    suspend fun deleteAudioDownload(id: String)

    // Reminders
    @Query("SELECT * FROM reminders ORDER BY hour ASC, minute ASC, id ASC")
    fun observeAllReminders(): Flow<List<ReminderEntity>>

    @Query("SELECT * FROM reminders WHERE isEnabled = 1")
    suspend fun getEnabledRemindersOnce(): List<ReminderEntity>

    @Query("SELECT COUNT(*) FROM reminders")
    suspend fun getReminderCount(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertReminder(reminder: ReminderEntity): Long

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertReminders(reminders: List<ReminderEntity>)

    @Update
    suspend fun updateReminder(reminder: ReminderEntity)

    @Query("DELETE FROM reminders WHERE id = :id")
    suspend fun deleteReminderById(id: Int)
}

data class ThikrDailyCount(
    val thikrId: String,
    val totalCount: Int
)
