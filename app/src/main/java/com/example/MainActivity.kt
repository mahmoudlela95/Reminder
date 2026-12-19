package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.MenuBook
import androidx.compose.material.icons.automirrored.rounded.MenuBook
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.Headphones
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Headphones
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.model.AppDestination
import com.example.data.model.SubScreen
import com.example.ui.components.MiniAudioPlayerBar
import com.example.ui.i18n.AppStrings
import com.example.ui.i18n.LocalAppStrings
import com.example.ui.i18n.stringsFor
import com.example.ui.screens.AthkarScreen
import com.example.ui.screens.AthkarSessionScreen
import com.example.ui.screens.AudioLibraryScreen
import com.example.ui.screens.DashboardScreen
import com.example.ui.screens.QuranReaderScreen
import com.example.ui.screens.QuranScreen
import com.example.ui.screens.SettingsScreen
import com.example.data.seed.MushafPageMap
import com.example.ui.theme.SakeenaTheme
import com.example.ui.theme.ThemeMode
import com.example.ui.viewmodel.SakeenaViewModel

private data class NavTab(
    val destination: AppDestination,
    val label: (AppStrings) -> String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
)

private val navTabs = listOf(
    NavTab(AppDestination.HOME, { it.navHome }, Icons.Rounded.Home, Icons.Outlined.Home),
    NavTab(AppDestination.QURAN, { it.navQuran }, Icons.AutoMirrored.Rounded.MenuBook, Icons.AutoMirrored.Outlined.MenuBook),
    NavTab(AppDestination.ATHKAR, { it.navAthkar }, Icons.Rounded.AutoAwesome, Icons.Outlined.AutoAwesome),
    NavTab(AppDestination.AUDIO, { it.navAudio }, Icons.Rounded.Headphones, Icons.Outlined.Headphones),
    NavTab(AppDestination.SETTINGS, { it.navSettings }, Icons.Rounded.Settings, Icons.Outlined.Settings)
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val app = application as SakeenaApp
        setContent {
            val viewModel: SakeenaViewModel = viewModel(
                factory = SakeenaViewModel.Factory(app.repository)
            )
            SakeenaRootApp(viewModel = viewModel)
        }
    }
}

@Composable
private fun SakeenaRootApp(viewModel: SakeenaViewModel) {
    val prefs by viewModel.preferences.collectAsStateWithLifecycle()
    val destination by viewModel.currentDestination.collectAsStateWithLifecycle()
    val subScreen by viewModel.activeSubScreen.collectAsStateWithLifecycle()
    val dashboardState by viewModel.dashboardState.collectAsStateWithLifecycle()
    val surahs by viewModel.surahs.collectAsStateWithLifecycle()
    val readerState by viewModel.readerState.collectAsStateWithLifecycle()
    val downloads by viewModel.audioDownloads.collectAsStateWithLifecycle()
    val reminders by viewModel.reminders.collectAsStateWithLifecycle()
    val playbackState by viewModel.playbackState.collectAsStateWithLifecycle()
    val todayThikrCounts by viewModel.todayThikrCounts.collectAsStateWithLifecycle()
    val storageBytes by viewModel.storageBytes.collectAsStateWithLifecycle()
    val mushafPageAyahs by viewModel.mushafPageAyahs.collectAsStateWithLifecycle()
    val mushafPageAyahsLoading by viewModel.mushafPageAyahsLoading.collectAsStateWithLifecycle()

    val snackbarHostState = remember { SnackbarHostState() }
    val appStrings = remember(prefs.appLanguage) { stringsFor(prefs.appLanguage) }
    val layoutDirection = if (prefs.appLanguage.isRtl) LayoutDirection.Rtl else LayoutDirection.Ltr

    LaunchedEffect(Unit) {
        viewModel.toastEvents.collect { msg ->
            snackbarHostState.showSnackbar(msg)
        }
    }

    CompositionLocalProvider(
        LocalAppStrings provides appStrings,
        LocalLayoutDirection provides layoutDirection
    ) {
        SakeenaTheme(
            themeMode = prefs.themeMode,
            warmNightTint = prefs.warmNightTint,
            language = prefs.appLanguage
        ) {
            val isDarkTheme = when (prefs.themeMode) {
                ThemeMode.SYSTEM -> isSystemInDarkTheme()
                ThemeMode.LIGHT -> false
                ThemeMode.DARK -> true
            }
            BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
                val isWideScreen = maxWidth >= 600.dp

                Scaffold(
                    contentWindowInsets = WindowInsets.safeDrawing,
                    snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
                    containerColor = MaterialTheme.colorScheme.background,
                    bottomBar = {
                        Column(
                            modifier = if (subScreen != null || isWideScreen) {
                                Modifier.navigationBarsPadding()
                            } else {
                                Modifier
                            }
                        ) {
                            MiniAudioPlayerBar(
                                playbackState = playbackState,
                                onTogglePlayPause = viewModel::toggleAudioPlayPause,
                                onSeekTo = viewModel::seekAudioTo,
                                onSpeedChange = viewModel::setAudioSpeed,
                                onSkipPrev = { viewModel.skipRelativeSurah(-1) },
                                onSkipNext = { viewModel.skipRelativeSurah(1) },
                                onClose = viewModel::stopAudio
                            )
                            if (!isWideScreen && subScreen == null) {
                                NavigationBar(
                                    containerColor = MaterialTheme.colorScheme.surfaceContainer,
                                    tonalElevation = 3.dp
                                ) {
                                    navTabs.forEach { tab ->
                                        val selected = destination == tab.destination
                                        val title = tab.label(appStrings)
                                        NavigationBarItem(
                                            selected = selected,
                                            onClick = { viewModel.selectDestination(tab.destination) },
                                            icon = {
                                                Icon(
                                                    imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                                    contentDescription = title
                                                )
                                            },
                                            label = { Text(title, maxLines = 1) },
                                            modifier = Modifier.testTag("nav_${tab.destination.name.lowercase()}")
                                        )
                                    }
                                }
                            }
                        }
                    }
                ) { innerPadding ->
                    Row(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(innerPadding)
                    ) {
                        if (isWideScreen && subScreen == null) {
                            NavigationRail(
                                containerColor = MaterialTheme.colorScheme.surfaceContainer,
                                modifier = Modifier.fillMaxHeight()
                            ) {
                                navTabs.forEach { tab ->
                                    val selected = destination == tab.destination
                                    val title = tab.label(appStrings)
                                    NavigationRailItem(
                                        selected = selected,
                                        onClick = { viewModel.selectDestination(tab.destination) },
                                        icon = {
                                            Icon(
                                                imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                                contentDescription = title
                                            )
                                        },
                                        label = { Text(title) }
                                    )
                                }
                            }
                        }

                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight(),
                            contentAlignment = Alignment.TopCenter
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .widthIn(max = 720.dp)
                            ) {
                                when (val currentSub = subScreen) {
                                    is SubScreen.QuranReader -> {
                                        val dl = downloads.find {
                                            it.reciterId == prefs.selectedReciterId &&
                                                it.surahNumber == currentSub.surahNumber
                                        }
                                        val startPage = currentSub.initialMushafPage
                                            ?: MushafPageMap.startPageForSurah(currentSub.surahNumber)
                                        QuranReaderScreen(
                                            state = readerState,
                                            surahs = surahs,
                                            mushafPageAyahs = mushafPageAyahs,
                                            isMushafPageAyahsLoading = mushafPageAyahsLoading,
                                            initialMushafPage = startPage,
                                            mushafPageCache = viewModel.mushafPageCache,
                                            isDarkTheme = isDarkTheme,
                                            preferences = prefs,
                                            audioDownload = dl,
                                            playbackState = playbackState,
                                            onBack = viewModel::closeSubScreen,
                                            onRetryLoad = viewModel::loadSurahIfNeeded,
                                            onToggleSurahBookmark = viewModel::toggleSurahBookmark,
                                            onToggleAyahBookmark = viewModel::toggleAyahBookmark,
                                            onMarkAyahRead = viewModel::markAyahRead,
                                            onMarkSurahRead = viewModel::markEntireSurahRead,
                                            onMushafPageChanged = viewModel::setLastMushafPage,
                                            onRequestMushafPageAyahs = viewModel::loadAyahsForMushafPage,
                                            onMarkAllPageAyahsRead = viewModel::markMushafPageAyahsAllRead,
                                            onLogMushafPageRead = viewModel::logStandardMushafPageRead,
                                            onSwitchToVersesFromPage = viewModel::openSurahReader,
                                            onPlaySurah = { viewModel.playOrToggleSurahAudio(it) },
                                            onDownloadAudio = { viewModel.downloadRecitation(it) },
                                            onReadingModeChange = viewModel::setQuranReadingMode,
                                            onArabicFontSizeChange = viewModel::setArabicFontSize,
                                            onToggleTranslation = viewModel::setShowTranslation,
                                            onToggleWarmNightTint = viewModel::setWarmNightTint
                                        )
                                    }
                                    is SubScreen.AthkarSession -> {
                                        AthkarSessionScreen(
                                            categoryId = currentSub.categoryId,
                                            todayThikrCounts = todayThikrCounts,
                                            preferences = prefs,
                                            onLogTap = { catId, thikrId ->
                                                viewModel.logAthkarTap(catId, thikrId, 1)
                                            },
                                            onBack = viewModel::closeSubScreen
                                        )
                                    }
                                    null -> {
                                        when (destination) {
                                            AppDestination.HOME -> DashboardScreen(
                                                state = dashboardState,
                                                themeMode = prefs.themeMode,
                                                onPeriodSelected = viewModel::setDashboardPeriod,
                                                onCycleTheme = viewModel::cycleThemeMode,
                                                onToggleLanguage = viewModel::toggleAppLanguage,
                                                onResumeQuran = viewModel::openSurahReader,
                                                onOpenAthkarCategory = viewModel::openAthkarSession,
                                                onOpenAudioLibrary = { viewModel.selectDestination(AppDestination.AUDIO) }
                                            )
                                            AppDestination.QURAN -> QuranScreen(
                                                surahs = surahs,
                                                downloads = downloads,
                                                selectedReciterId = prefs.selectedReciterId,
                                                lastMushafPage = prefs.lastMushafPage,
                                                playbackState = playbackState,
                                                onOpenMushafPage = viewModel::openMushafAtPage,
                                                onOpenSurah = viewModel::openSurahReader,
                                                onToggleSurahBookmark = viewModel::toggleSurahBookmark,
                                                onPlaySurah = { viewModel.playOrToggleSurahAudio(it) }
                                            )
                                            AppDestination.ATHKAR -> AthkarScreen(
                                                todayThikrCounts = todayThikrCounts,
                                                hapticsEnabled = prefs.hapticFeedbackEnabled,
                                                onOpenCategory = viewModel::openAthkarSession,
                                                onQuickTasbihTap = { thikrId ->
                                                    viewModel.logAthkarTap("tasbih", thikrId, 1)
                                                }
                                            )
                                            AppDestination.AUDIO -> AudioLibraryScreen(
                                                surahs = surahs,
                                                downloads = downloads,
                                                selectedReciterId = prefs.selectedReciterId,
                                                storageBytes = storageBytes,
                                                playbackState = playbackState,
                                                onSelectReciter = viewModel::setSelectedReciter,
                                                onPlaySurah = { viewModel.playOrToggleSurahAudio(it) },
                                                onDownloadSurah = { viewModel.downloadRecitation(it) },
                                                onDeleteDownload = viewModel::deleteDownload
                                            )
                                            AppDestination.SETTINGS -> SettingsScreen(
                                                preferences = prefs,
                                                reminders = reminders,
                                                onLanguageChange = viewModel::setAppLanguage,
                                                onThemeModeChange = viewModel::setThemeMode,
                                                onWarmNightTintChange = viewModel::setWarmNightTint,
                                                onArabicFontSizeChange = viewModel::setArabicFontSize,
                                                onShowTranslationChange = viewModel::setShowTranslation,
                                                onShowTransliterationChange = viewModel::setShowTransliteration,
                                                onHapticsChange = viewModel::setHapticEnabled,
                                                onDailyAyahGoalChange = viewModel::setDailyAyahGoal,
                                                onDailyAthkarGoalChange = viewModel::setDailyAthkarGoal,
                                                onToggleReminder = viewModel::toggleReminder,
                                                onSaveReminder = viewModel::saveReminder,
                                                onDeleteReminder = viewModel::deleteReminder,
                                                onTestNotification = viewModel::sendTestNotification
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
