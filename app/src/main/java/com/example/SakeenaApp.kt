package com.example

import android.app.Application
import com.example.audio.AudioPlayerManager
import com.example.data.local.SakeenaDatabase
import com.example.data.preferences.UserPreferencesRepository
import com.example.data.remote.QuranApiService
import com.example.data.repository.SakeenaRepository
import com.example.notifications.ReminderScheduler

class SakeenaApp : Application() {
    lateinit var repository: SakeenaRepository
        private set

    override fun onCreate() {
        super.onCreate()
        ReminderScheduler.ensureNotificationChannels(this)
        val database = SakeenaDatabase.getInstance(this)
        val prefs = UserPreferencesRepository(this)
        val api = QuranApiService.create()
        val audio = AudioPlayerManager(this)
        repository = SakeenaRepository(
            context = this,
            dao = database.sakeenaDao(),
            preferencesRepository = prefs,
            quranApi = api,
            audioManager = audio
        )
    }
}
