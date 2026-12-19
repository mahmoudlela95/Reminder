package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [
        SurahEntity::class,
        AyahEntity::class,
        ReadingLogEntity::class,
        AthkarLogEntity::class,
        AudioDownloadEntity::class,
        ReminderEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class SakeenaDatabase : RoomDatabase() {
    abstract fun sakeenaDao(): SakeenaDao

    companion object {
        @Volatile
        private var INSTANCE: SakeenaDatabase? = null

        fun getInstance(context: Context): SakeenaDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    SakeenaDatabase::class.java,
                    "sakeena_database.db"
                ).fallbackToDestructiveMigration(dropAllTables = true)
                    .build()
                    .also { INSTANCE = it }
            }
        }
    }
}
