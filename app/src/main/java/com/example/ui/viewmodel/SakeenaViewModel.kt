package com.example.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.audio.AudioPlaybackState
import com.example.data.local.AudioDownloadEntity
import com.example.data.local.AyahEntity
import com.example.data.local.DownloadStatus
import com.example.data.local.ReminderEntity
import com.example.data.local.SurahEntity
import com.example.data.model.AppDestination
import com.example.data.model.ChartPoint
import com.example.data.model.DashboardPeriod
import com.example.data.model.QuranReadingMode
import com.example.data.model.SubScreen
import com.example.data.mushaf.MushafPageCache
import com.example.data.preferences.UserPreferences
import com.example.data.repository.SakeenaRepository
import com.example.data.seed.AthkarSeedData
import com.example.data.seed.MushafPageMap
import com.example.ui.i18n.AppLanguage
import com.example.ui.i18n.stringsFor
import com.example.ui.theme.ThemeMode
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class DashboardUiState(
    val period: DashboardPeriod = DashboardPeriod.DAILY,
    val totalAyahs: Int = 0,
    val goalAyahs: Int = 20,
    val totalPages: Float = 0f,
    val totalMinutes: Int = 0,
    val totalAthkar: Int = 0,
    val goalAthkar: Int = 100,
    val todayAyahs: Int = 0,
    val todayAthkar: Int = 0,
    val streakDays: Int = 0,
    val chartPoints: List<ChartPoint> = emptyList(),
    val downloadedSurahsCount: Int = 0,
    val morningAthkarDoneToday: Int = 0,
    val eveningAthkarDoneToday: Int = 0,
    val resumeSurah: SurahEntity? = null,
    val lastReadAyah: Int = 1
)

data class ReaderUiState(
    val surah: SurahEntity? = null,
    val ayahs: List<AyahEntity> = emptyList(),
    val isLoading: Boolean = false,
    val errorMessage: String? = null
)

@OptIn(kotlinx.coroutines.ExperimentalCoroutinesApi::class)
class SakeenaViewModel(
    private val repository: SakeenaRepository
) : ViewModel() {

    private val _currentDestination = MutableStateFlow(AppDestination.HOME)
    val currentDestination: StateFlow<AppDestination> = _currentDestination.asStateFlow()

    private val _activeSubScreen = MutableStateFlow<SubScreen?>(null)
    val activeSubScreen: StateFlow<SubScreen?> = _activeSubScreen.asStateFlow()

    private val _dashboardPeriod = MutableStateFlow(DashboardPeriod.DAILY)
    val dashboardPeriod: StateFlow<DashboardPeriod> = _dashboardPeriod.asStateFlow()

    private val _readerLoading = MutableStateFlow(false)
    private val _readerError = MutableStateFlow<String?>(null)

    private val _toastEvents = MutableSharedFlow<String>(extraBufferCapacity = 4)
    val toastEvents: SharedFlow<String> = _toastEvents.asSharedFlow()

    private val _storageBytes = MutableStateFlow(0L)
    val storageBytes: StateFlow<Long> = _storageBytes.asStateFlow()

    val preferences: StateFlow<UserPreferences> = repository.userPreferences.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = UserPreferences()
    )

    val surahs: StateFlow<List<SurahEntity>> = repository.allSurahs.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    val bookmarkedAyahs: StateFlow<List<AyahEntity>> = repository.bookmarkedAyahs.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    val audioDownloads: StateFlow<List<AudioDownloadEntity>> = repository.allAudioDownloads.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    val reminders: StateFlow<List<ReminderEntity>> = repository.allReminders.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    val playbackState: StateFlow<AudioPlaybackState> = repository.audioManager.playbackState
    val mushafPageCache: MushafPageCache = repository.mushafPageCache

    val todayThikrCounts: StateFlow<Map<String, Int>> = repository.observeThikrCountsForToday()
        .combine(MutableStateFlow(Unit)) { list, _ ->
            list.associate { it.thikrId to it.totalCount }
        }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyMap()
        )

    private val monthStartKey = SakeenaRepository.dateKeyDaysAgo(29)

    val dashboardState: StateFlow<DashboardUiState> = combine(
        _dashboardPeriod,
        repository.observeReadingSince(monthStartKey),
        repository.observeAthkarSince(monthStartKey),
        combine(repository.readingActiveDates, repository.athkarActiveDates) { r, a -> (r + a).toSet() },
        combine(preferences, surahs, audioDownloads, todayThikrCounts) { p, s, d, t ->
            Quad(p, s, d, t)
        }
    ) { period, readingAggs, athkarAggs, activeDates, quad ->
        val (prefs, surahList, downloads, thikrMap) = quad
        val today = SakeenaRepository.todayKey()

        val readingByDate = readingAggs.associateBy { it.dateKey }
        val athkarByDate = athkarAggs.associateBy { it.dateKey }

        val daysWindow = when (period) {
            DashboardPeriod.DAILY -> 1
            DashboardPeriod.WEEKLY -> 7
            DashboardPeriod.MONTHLY -> 30
        }
        val windowStart = SakeenaRepository.dateKeyDaysAgo(daysWindow - 1)

        val filteredReading = readingAggs.filter { it.dateKey >= windowStart }
        val filteredAthkar = athkarAggs.filter { it.dateKey >= windowStart }

        val s = stringsFor(prefs.appLanguage)
        val chartPoints = when (period) {
            DashboardPeriod.DAILY -> {
                // Show 7-day context ending on Today so Daily view still presents visual rhythm
                (6 downTo 0).map { ago ->
                    val key = SakeenaRepository.dateKeyDaysAgo(ago)
                    ChartPoint(
                        label = if (ago == 0) s.todayLabel else SakeenaRepository.shortDayLabel(ago, prefs.appLanguage),
                        dateKey = key,
                        quranAyahs = readingByDate[key]?.totalAyahs ?: 0,
                        athkarCount = athkarByDate[key]?.totalCount ?: 0
                    )
                }
            }
            DashboardPeriod.WEEKLY -> {
                (6 downTo 0).map { ago ->
                    val key = SakeenaRepository.dateKeyDaysAgo(ago)
                    ChartPoint(
                        label = SakeenaRepository.shortDayLabel(ago, prefs.appLanguage),
                        dateKey = key,
                        quranAyahs = readingByDate[key]?.totalAyahs ?: 0,
                        athkarCount = athkarByDate[key]?.totalCount ?: 0
                    )
                }
            }
            DashboardPeriod.MONTHLY -> {
                // Group 30 days into 6 clean 5-day buckets for legible mobile charting
                (5 downTo 0).map { bucket ->
                    val startAgo = bucket * 5 + 4
                    val endAgo = bucket * 5
                    var qSum = 0
                    var aSum = 0
                    for (ago in startAgo downTo endAgo) {
                        val k = SakeenaRepository.dateKeyDaysAgo(ago)
                        qSum += readingByDate[k]?.totalAyahs ?: 0
                        aSum += athkarByDate[k]?.totalCount ?: 0
                    }
                    val label = if (bucket == 0) s.nowLabel else SakeenaRepository.dayOfMonthLabel(endAgo)
                    ChartPoint(
                        label = label,
                        dateKey = SakeenaRepository.dateKeyDaysAgo(endAgo),
                        quranAyahs = qSum,
                        athkarCount = aSum
                    )
                }
            }
        }

        val morningIds = AthkarSeedData.categories.find { it.id == "morning" }?.items?.map { it.id }?.toSet().orEmpty()
        val eveningIds = AthkarSeedData.categories.find { it.id == "evening" }?.items?.map { it.id }?.toSet().orEmpty()

        val morningCount = thikrMap.filterKeys { it in morningIds }.values.sum()
        val eveningCount = thikrMap.filterKeys { it in eveningIds }.values.sum()

        DashboardUiState(
            period = period,
            totalAyahs = filteredReading.sumOf { it.totalAyahs },
            goalAyahs = prefs.dailyAyahGoal * daysWindow,
            totalPages = filteredReading.sumOf { it.totalPages.toDouble() }.toFloat(),
            totalMinutes = filteredReading.sumOf { it.totalMinutes },
            totalAthkar = filteredAthkar.sumOf { it.totalCount },
            goalAthkar = prefs.dailyAthkarGoal * daysWindow,
            todayAyahs = readingByDate[today]?.totalAyahs ?: 0,
            todayAthkar = athkarByDate[today]?.totalCount ?: 0,
            streakDays = computeStreak(activeDates),
            chartPoints = chartPoints,
            downloadedSurahsCount = downloads.count { it.status == DownloadStatus.DOWNLOADED },
            morningAthkarDoneToday = morningCount,
            eveningAthkarDoneToday = eveningCount,
            resumeSurah = surahList.find { it.number == prefs.lastReadSurahNumber } ?: surahList.firstOrNull(),
            lastReadAyah = prefs.lastReadAyahNumber
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = DashboardUiState()
    )

    private val selectedReaderSurahNumber = MutableStateFlow<Int?>(null)

    val readerState: StateFlow<ReaderUiState> = selectedReaderSurahNumber
        .flatMapLatest { surahNum ->
            if (surahNum == null) {
                flowOf(ReaderUiState())
            } else {
                combine(
                    repository.observeSurah(surahNum),
                    repository.observeAyahs(surahNum),
                    _readerLoading,
                    _readerError
                ) { surah, ayahs, loading, err ->
                    ReaderUiState(surah = surah, ayahs = ayahs, isLoading = loading, errorMessage = err)
                }
            }
        }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = ReaderUiState()
        )

    private val activeMushafPageKeys = MutableStateFlow<List<Pair<Int, Int>>>(emptyList())
    private val _mushafPageAyahsLoading = MutableStateFlow(false)
    val mushafPageAyahsLoading: StateFlow<Boolean> = _mushafPageAyahsLoading.asStateFlow()

    val mushafPageAyahs: StateFlow<List<AyahEntity>> = activeMushafPageKeys
        .flatMapLatest { keys ->
            if (keys.isEmpty()) {
                flowOf(emptyList())
            } else {
                val surahNums = keys.map { it.first }.distinct()
                val keySet = keys.toSet()
                val orderMap = keys.withIndex().associate { (idx, pair) -> pair to idx }
                repository.observeAyahsForSurahs(surahNums).combine(MutableStateFlow(Unit)) { list, _ ->
                    list.filter { (it.surahNumber to it.numberInSurah) in keySet }
                        .sortedBy { orderMap[it.surahNumber to it.numberInSurah] ?: Int.MAX_VALUE }
                }
            }
        }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    init {
        viewModelScope.launch {
            repository.ensureSeeded()
            refreshStorageBytes()
        }
    }

    fun selectDestination(destination: AppDestination) {
        _activeSubScreen.value = null
        _currentDestination.value = destination
    }

    fun openSurahReader(surahNumber: Int) {
        selectedReaderSurahNumber.value = surahNumber
        val page = MushafPageMap.startPageForSurah(surahNumber)
        _activeSubScreen.value = SubScreen.QuranReader(surahNumber = surahNumber, initialMushafPage = page)
        loadSurahIfNeeded(surahNumber)
    }

    fun openMushafAtPage(page: Int) {
        val safePage = page.coerceIn(1, MushafPageMap.TOTAL_PAGES)
        val surahNumber = MushafPageMap.primarySurahForPage(safePage)
        selectedReaderSurahNumber.value = surahNumber
        _activeSubScreen.value = SubScreen.QuranReader(surahNumber = surahNumber, initialMushafPage = safePage)
        viewModelScope.launch {
            repository.setQuranReadingMode(QuranReadingMode.PAGE)
            repository.setLastMushafPage(safePage)
        }
        loadSurahIfNeeded(surahNumber)
    }

    fun setLastMushafPage(page: Int) {
        val safePage = page.coerceIn(1, MushafPageMap.TOTAL_PAGES)
        val surahNum = MushafPageMap.primarySurahForPage(safePage)
        if (selectedReaderSurahNumber.value != surahNum) {
            selectedReaderSurahNumber.value = surahNum
            loadSurahIfNeeded(surahNum)
        }
        viewModelScope.launch { repository.setLastMushafPage(safePage) }
    }

    fun loadAyahsForMushafPage(page: Int) {
        val safePage = page.coerceIn(1, MushafPageMap.TOTAL_PAGES)
        viewModelScope.launch {
            _mushafPageAyahsLoading.value = true
            val result = repository.fetchMushafPageAyahKeys(safePage)
            result.onSuccess { keys ->
                activeMushafPageKeys.value = keys
            }
            _mushafPageAyahsLoading.value = false
        }
    }

    fun markMushafPageAyahsAllRead(page: Int, ayahs: List<AyahEntity>) {
        viewModelScope.launch {
            val unread = ayahs.filter { !it.isRead }
            if (unread.isNotEmpty()) {
                val grouped = unread.groupBy { it.surahNumber }
                grouped.forEach { (surahNum, list) ->
                    repository.logPageAyahsRead(surahNum, list)
                }
                val s = stringsFor(preferences.value.appLanguage)
                _toastEvents.tryEmit(s.toastPageLogged(unread.size))
            } else {
                repository.logStandardMushafPageRead(page)
                val s = stringsFor(preferences.value.appLanguage)
                _toastEvents.tryEmit(s.toastMushafPageLogged(page))
            }
        }
    }

    fun logStandardMushafPageRead(page: Int) {
        viewModelScope.launch {
            repository.logStandardMushafPageRead(page)
            val s = stringsFor(preferences.value.appLanguage)
            _toastEvents.tryEmit(s.toastMushafPageLogged(page))
        }
    }

    fun openAthkarSession(categoryId: String) {
        _activeSubScreen.value = SubScreen.AthkarSession(categoryId)
    }

    fun closeSubScreen() {
        _activeSubScreen.value = null
    }

    fun setDashboardPeriod(period: DashboardPeriod) {
        _dashboardPeriod.value = period
    }

    fun loadSurahIfNeeded(surahNumber: Int) {
        viewModelScope.launch {
            _readerLoading.value = true
            _readerError.value = null
            val res = repository.fetchAndCacheSurahIfNeeded(surahNumber)
            _readerLoading.value = false
            res.onFailure {
                _readerError.value = stringsFor(preferences.value.appLanguage).loadSurahError
            }
        }
    }

    fun toggleSurahBookmark(surah: SurahEntity) {
        viewModelScope.launch {
            repository.toggleSurahBookmark(surah.number, surah.isBookmarked)
        }
    }

    fun toggleAyahBookmark(ayah: AyahEntity) {
        viewModelScope.launch {
            repository.toggleAyahBookmark(ayah.surahNumber, ayah.numberInSurah, ayah.isBookmarked)
        }
    }

    fun markAyahRead(ayah: AyahEntity) {
        viewModelScope.launch {
            repository.logAyahRead(ayah.surahNumber, ayah.numberInSurah, ayah.isRead)
        }
    }

    fun markEntireSurahRead(surah: SurahEntity) {
        viewModelScope.launch {
            repository.logEntireSurahRead(surah.number, surah.ayahCount)
            val s = stringsFor(preferences.value.appLanguage)
            val surahLabel = if (preferences.value.appLanguage == AppLanguage.ARABIC) surah.nameArabic else surah.nameEnglish
            _toastEvents.tryEmit(s.toastSurahLogged(surah.ayahCount, surahLabel))
        }
    }

    fun markMushafPageRead(surahNumber: Int, pageAyahs: List<AyahEntity>) {
        viewModelScope.launch {
            val logged = repository.logPageAyahsRead(surahNumber, pageAyahs)
            if (logged > 0) {
                val s = stringsFor(preferences.value.appLanguage)
                _toastEvents.tryEmit(s.toastPageLogged(logged))
            }
        }
    }

    fun logAthkarTap(categoryId: String, thikrId: String, delta: Int = 1) {
        viewModelScope.launch {
            repository.logAthkarTap(categoryId, thikrId, delta)
        }
    }

    fun playOrToggleSurahAudio(surah: SurahEntity, overrideReciterId: String? = null) {
        val reciterId = overrideReciterId ?: preferences.value.selectedReciterId
        val reciter = AthkarSeedData.reciters.find { it.id == reciterId }
        val reciterName = if (preferences.value.appLanguage == AppLanguage.ARABIC) {
            reciter?.arabicName ?: "مشاري العفاسي"
        } else {
            reciter?.name ?: "Mishary Alafasy"
        }
        repository.audioManager.playOrToggle(
            surahNumber = surah.number,
            surahName = surah.nameEnglish,
            surahArabicName = surah.nameArabic,
            reciterId = reciterId,
            reciterName = reciterName
        )
    }

    fun skipRelativeSurah(offset: Int) {
        val current = playbackState.value.surahNumber
        if (current <= 0) return
        val targetNum = (current + offset).coerceIn(1, 114)
        val surah = surahs.value.find { it.number == targetNum } ?: return
        playOrToggleSurahAudio(surah, playbackState.value.reciterId)
    }

    fun toggleAudioPlayPause() = repository.audioManager.togglePlayPause()
    fun seekAudioTo(ms: Int) = repository.audioManager.seekTo(ms)
    fun setAudioSpeed(speed: Float) = repository.audioManager.setSpeed(speed)
    fun stopAudio() = repository.audioManager.stopAndClear()
    fun clearAudioError() = repository.audioManager.clearError()

    fun downloadRecitation(surah: SurahEntity, reciterId: String = preferences.value.selectedReciterId) {
        viewModelScope.launch {
            val s = stringsFor(preferences.value.appLanguage)
            val label = if (preferences.value.appLanguage == AppLanguage.ARABIC) surah.nameArabic else surah.nameEnglish
            _toastEvents.tryEmit(s.toastDownloadingAudio(label))
            val result = repository.downloadAudioRecitation(reciterId, surah)
            refreshStorageBytes()
            result.onSuccess {
                _toastEvents.tryEmit(s.toastSavedOffline(label))
            }.onFailure {
                _toastEvents.tryEmit(s.toastDownloadFailed)
            }
        }
    }

    fun deleteDownload(download: AudioDownloadEntity) {
        viewModelScope.launch {
            repository.deleteAudioDownload(download)
            refreshStorageBytes()
            val s = stringsFor(preferences.value.appLanguage)
            _toastEvents.tryEmit(s.toastRemovedAudio(download.surahName))
        }
    }

    private fun refreshStorageBytes() {
        _storageBytes.value = repository.getOfflineStorageBytes()
    }

    fun cycleThemeMode() {
        val next = when (preferences.value.themeMode) {
            ThemeMode.SYSTEM -> ThemeMode.DARK
            ThemeMode.DARK -> ThemeMode.LIGHT
            ThemeMode.LIGHT -> ThemeMode.SYSTEM
        }
        setThemeMode(next)
    }

    fun setThemeMode(mode: ThemeMode) {
        viewModelScope.launch { repository.setThemeMode(mode) }
    }

    fun setAppLanguage(language: AppLanguage) {
        viewModelScope.launch { repository.setAppLanguage(language) }
    }

    fun toggleAppLanguage() {
        val next = if (preferences.value.appLanguage == AppLanguage.ENGLISH) {
            AppLanguage.ARABIC
        } else {
            AppLanguage.ENGLISH
        }
        setAppLanguage(next)
    }

    fun setWarmNightTint(enabled: Boolean) {
        viewModelScope.launch { repository.setWarmNightTint(enabled) }
    }

    fun setArabicFontSize(size: Float) {
        viewModelScope.launch { repository.setArabicFontSize(size) }
    }

    fun setShowTranslation(show: Boolean) {
        viewModelScope.launch { repository.setShowTranslation(show) }
    }

    fun setShowTransliteration(show: Boolean) {
        viewModelScope.launch { repository.setShowTransliteration(show) }
    }

    fun setDailyAyahGoal(goal: Int) {
        viewModelScope.launch { repository.setDailyAyahGoal(goal) }
    }

    fun setDailyAthkarGoal(goal: Int) {
        viewModelScope.launch { repository.setDailyAthkarGoal(goal) }
    }

    fun setSelectedReciter(reciterId: String) {
        viewModelScope.launch { repository.setSelectedReciter(reciterId) }
    }

    fun setHapticEnabled(enabled: Boolean) {
        viewModelScope.launch { repository.setHapticEnabled(enabled) }
    }

    fun setQuranReadingMode(mode: QuranReadingMode) {
        viewModelScope.launch { repository.setQuranReadingMode(mode) }
    }

    fun saveReminder(reminder: ReminderEntity) {
        viewModelScope.launch {
            repository.saveReminder(reminder)
            _toastEvents.tryEmit(stringsFor(preferences.value.appLanguage).toastReminderSaved)
        }
    }

    fun toggleReminder(reminder: ReminderEntity, enabled: Boolean) {
        viewModelScope.launch { repository.toggleReminderEnabled(reminder, enabled) }
    }

    fun deleteReminder(reminder: ReminderEntity) {
        viewModelScope.launch {
            repository.deleteReminder(reminder)
            _toastEvents.tryEmit(stringsFor(preferences.value.appLanguage).toastReminderDeleted)
        }
    }

    fun sendTestNotification(reminder: ReminderEntity) {
        val posted = repository.sendTestNotification(reminder)
        val s = stringsFor(preferences.value.appLanguage)
        _toastEvents.tryEmit(
            if (posted) s.toastTestNotifSent
            else s.toastEnableNotifPerm
        )
    }

    private fun computeStreak(activeDates: Set<String>): Int {
        if (activeDates.isEmpty()) return 0
        var streak = 0
        var startAgo = if (activeDates.contains(SakeenaRepository.todayKey())) 0 else 1
        while (true) {
            val key = SakeenaRepository.dateKeyDaysAgo(startAgo + streak)
            if (activeDates.contains(key)) {
                streak++
            } else {
                break
            }
        }
        return streak
    }

    private data class Quad<A, B, C, D>(val first: A, val second: B, val third: C, val fourth: D)

    class Factory(private val repository: SakeenaRepository) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return SakeenaViewModel(repository) as T
        }
    }
}
