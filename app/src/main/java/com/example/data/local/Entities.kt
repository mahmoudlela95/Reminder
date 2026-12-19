package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "surahs")
data class SurahEntity(
    @PrimaryKey val number: Int,
    val nameArabic: String,
    val nameEnglish: String,
    val meaningEnglish: String,
    val revelationType: String,
    val ayahCount: Int,
    val isBookmarked: Boolean = false,
    val lastReadAyah: Int = 0,
    val isCachedOffline: Boolean = false
)

@Entity(
    tableName = "ayahs",
    primaryKeys = ["surahNumber", "numberInSurah"]
)
data class AyahEntity(
    val surahNumber: Int,
    val numberInSurah: Int,
    val textArabic: String,
    val translationEnglish: String,
    val isBookmarked: Boolean = false,
    val isRead: Boolean = false
)

@Entity(tableName = "reading_logs")
data class ReadingLogEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val dateKey: String,
    val surahNumber: Int,
    val ayahsRead: Int,
    val pagesRead: Float,
    val minutesSpent: Int,
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "athkar_logs")
data class AthkarLogEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val dateKey: String,
    val categoryId: String,
    val thikrId: String,
    val countDelta: Int,
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "audio_downloads")
data class AudioDownloadEntity(
    @PrimaryKey val id: String,
    val reciterId: String,
    val surahNumber: Int,
    val surahName: String,
    val localFilePath: String?,
    val fileSizeBytes: Long = 0L,
    val status: String = DownloadStatus.NOT_DOWNLOADED,
    val progressPercent: Int = 0,
    val downloadedAt: Long = 0L
)

object DownloadStatus {
    const val NOT_DOWNLOADED = "NOT_DOWNLOADED"
    const val DOWNLOADING = "DOWNLOADING"
    const val DOWNLOADED = "DOWNLOADED"
    const val FAILED = "FAILED"
}

@Entity(tableName = "reminders")
data class ReminderEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val title: String,
    val message: String,
    val category: String,
    val hour: Int,
    val minute: Int,
    val daysCsv: String = "1,2,3,4,5,6,7",
    val isEnabled: Boolean = true,
    val vibrate: Boolean = true,
    val playSound: Boolean = true
)
