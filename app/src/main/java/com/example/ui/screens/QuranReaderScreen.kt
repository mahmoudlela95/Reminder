package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.FormatListBulleted
import androidx.compose.material.icons.rounded.AutoStories
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.BookmarkBorder
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.OfflinePin
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.RadioButtonUnchecked
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.audio.AudioPlaybackState
import com.example.data.local.AudioDownloadEntity
import com.example.data.local.AyahEntity
import com.example.data.local.DownloadStatus
import com.example.data.local.SurahEntity
import com.example.data.model.QuranReadingMode
import com.example.data.mushaf.MushafPageCache
import com.example.data.preferences.UserPreferences
import com.example.data.seed.MushafPageMap
import com.example.ui.components.StandardMushafView
import com.example.ui.components.StatusPill
import com.example.ui.components.stripLeadingBismillah
import com.example.ui.components.toArabicIndicDigits
import com.example.ui.i18n.AppLanguage
import com.example.ui.i18n.LocalAppStrings
import com.example.ui.theme.AmiriFontFamily
import com.example.ui.viewmodel.ReaderUiState

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun QuranReaderScreen(
    state: ReaderUiState,
    surahs: List<SurahEntity>,
    mushafPageAyahs: List<AyahEntity>,
    isMushafPageAyahsLoading: Boolean,
    initialMushafPage: Int,
    mushafPageCache: MushafPageCache,
    isDarkTheme: Boolean,
    preferences: UserPreferences,
    audioDownload: AudioDownloadEntity?,
    playbackState: AudioPlaybackState,
    onBack: () -> Unit,
    onRetryLoad: (Int) -> Unit,
    onToggleSurahBookmark: (SurahEntity) -> Unit,
    onToggleAyahBookmark: (AyahEntity) -> Unit,
    onMarkAyahRead: (AyahEntity) -> Unit,
    onMarkSurahRead: (SurahEntity) -> Unit,
    onMushafPageChanged: (Int) -> Unit,
    onRequestMushafPageAyahs: (Int) -> Unit,
    onMarkAllPageAyahsRead: (Int, List<AyahEntity>) -> Unit,
    onLogMushafPageRead: (Int) -> Unit,
    onSwitchToVersesFromPage: (Int) -> Unit,
    onPlaySurah: (SurahEntity) -> Unit,
    onDownloadAudio: (SurahEntity) -> Unit,
    onReadingModeChange: (QuranReadingMode) -> Unit,
    onArabicFontSizeChange: (Float) -> Unit,
    onToggleTranslation: (Boolean) -> Unit,
    onToggleWarmNightTint: (Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler(onBack = onBack)
    val s = LocalAppStrings.current
    var showReaderOptions by remember { mutableStateOf(false) }
    var activeMushafPage by remember(initialMushafPage) {
        mutableIntStateOf(initialMushafPage.coerceIn(1, MushafPageMap.TOTAL_PAGES))
    }

    val surah = state.surah
    val isPlayingThis = surah != null && playbackState.surahNumber == surah.number && playbackState.isPlaying
    val isAudioDownloaded = audioDownload?.status == DownloadStatus.DOWNLOADED
    val isAudioDownloading = audioDownload?.status == DownloadStatus.DOWNLOADING

    if (preferences.quranReadingMode == QuranReadingMode.PAGE) {
        StandardMushafView(
            initialPage = activeMushafPage,
            surahs = surahs,
            pageAyahs = mushafPageAyahs,
            isPageAyahsLoading = isMushafPageAyahsLoading,
            mushafPageCache = mushafPageCache,
            isDarkTheme = isDarkTheme,
            warmNightTint = preferences.warmNightTint,
            hapticsEnabled = preferences.hapticFeedbackEnabled,
            playbackState = playbackState,
            onBack = onBack,
            onPageChanged = { page ->
                activeMushafPage = page
                onMushafPageChanged(page)
            },
            onRequestPageAyahs = onRequestMushafPageAyahs,
            onMarkAyahRead = onMarkAyahRead,
            onToggleAyahBookmark = onToggleAyahBookmark,
            onMarkAllPageAyahsRead = onMarkAllPageAyahsRead,
            onLogPageRead = onLogMushafPageRead,
            onSwitchToVerses = { surahNum ->
                onSwitchToVersesFromPage(surahNum)
                onReadingModeChange(QuranReadingMode.VERSES)
            },
            onToggleSurahBookmark = onToggleSurahBookmark,
            onPlaySurah = onPlaySurah,
            onOpenOptions = { showReaderOptions = true },
            modifier = modifier
        )
    } else {
        Column(
            modifier = modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
        ) {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = surah?.let {
                                if (s.language == AppLanguage.ARABIC) "${s.surahPrefix} ${it.nameArabic}" else it.nameEnglish
                            } ?: s.loadingSurah,
                            style = MaterialTheme.typography.titleLarge
                        )
                        if (surah != null) {
                            val page = MushafPageMap.startPageForSurah(surah.number)
                            Text(
                                text = if (s.language == AppLanguage.ARABIC) {
                                    "${s.revelationLabel(surah.revelationType)} · ${s.versesCount(surah.ayahCount)} · ص ${toArabicIndicDigits(page)}"
                                } else {
                                    "${surah.meaningEnglish} · ${s.versesCount(surah.ayahCount)} · p.$page"
                                },
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                },
                navigationIcon = {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier.testTag("reader_back_button")
                    ) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = null)
                    }
                },
                actions = {
                    if (surah != null) {
                        IconButton(
                            onClick = { onToggleSurahBookmark(surah) },
                            modifier = Modifier.testTag("reader_bookmark_button")
                        ) {
                            Icon(
                                imageVector = if (surah.isBookmarked) Icons.Rounded.Bookmark else Icons.Rounded.BookmarkBorder,
                                contentDescription = s.filterSaved,
                                tint = if (surah.isBookmarked) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                    IconButton(
                        onClick = { showReaderOptions = true },
                        modifier = Modifier.testTag("reader_options_button")
                    ) {
                        Icon(Icons.Rounded.Tune, contentDescription = s.readingComfortTitle)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background
                )
            )

            if (surah != null) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 2.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    SingleChoiceSegmentedButtonRow(
                        modifier = Modifier.weight(1f)
                    ) {
                        SegmentedButton(
                            selected = false,
                            onClick = {
                                activeMushafPage = MushafPageMap.startPageForSurah(surah.number)
                                onReadingModeChange(QuranReadingMode.PAGE)
                            },
                            shape = SegmentedButtonDefaults.itemShape(index = 0, count = 2),
                            icon = {
                                Icon(
                                    imageVector = Icons.Rounded.AutoStories,
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp)
                                )
                            },
                            modifier = Modifier.testTag("reader_mode_mushaf")
                        ) {
                            Text(s.readingModeMushaf, maxLines = 1)
                        }
                        SegmentedButton(
                            selected = true,
                            onClick = { onReadingModeChange(QuranReadingMode.VERSES) },
                            shape = SegmentedButtonDefaults.itemShape(index = 1, count = 2),
                            icon = {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Rounded.FormatListBulleted,
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp)
                                )
                            },
                            modifier = Modifier.testTag("reader_mode_verses")
                        ) {
                            Text(s.readingModeVerses, maxLines = 1)
                        }
                    }

                    IconButton(
                        onClick = { onPlaySurah(surah) },
                        modifier = Modifier.testTag("reader_play_audio")
                    ) {
                        Icon(
                            imageVector = if (isPlayingThis) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                            contentDescription = if (isPlayingThis) s.pauseButton else s.listenButton,
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }

                    IconButton(
                        onClick = { if (!isAudioDownloaded && !isAudioDownloading) onDownloadAudio(surah) },
                        enabled = !isAudioDownloading,
                        modifier = Modifier.testTag("reader_download_audio")
                    ) {
                        when {
                            isAudioDownloading -> {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(20.dp),
                                    strokeWidth = 2.dp
                                )
                            }
                            isAudioDownloaded -> {
                                Icon(
                                    imageVector = Icons.Rounded.OfflinePin,
                                    contentDescription = s.offlineBadge,
                                    tint = MaterialTheme.colorScheme.primary
                                )
                            }
                            else -> {
                                Icon(
                                    imageVector = Icons.Rounded.Download,
                                    contentDescription = s.saveAudioButton,
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }

            when {
                state.isLoading && state.ayahs.isEmpty() -> {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            CircularProgressIndicator()
                            Spacer(modifier = Modifier.height(12.dp))
                            Text(
                                text = s.fetchingSurahHint,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
                state.ayahs.isEmpty() && state.errorMessage != null -> {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(24.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = state.errorMessage,
                                style = MaterialTheme.typography.bodyLarge,
                                textAlign = TextAlign.Center,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Spacer(modifier = Modifier.height(16.dp))
                            if (surah != null) {
                                Button(onClick = { onRetryLoad(surah.number) }) {
                                    Text(s.retryDownload)
                                }
                            }
                        }
                    }
                }
                else -> {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        if (surah != null) {
                            item {
                                Surface(
                                    shape = RoundedCornerShape(24.dp),
                                    color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Column(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(vertical = 22.dp, horizontal = 16.dp),
                                        horizontalAlignment = Alignment.CenterHorizontally
                                    ) {
                                        Text(
                                            text = surah.nameArabic,
                                            fontFamily = AmiriFontFamily,
                                            fontSize = 36.sp,
                                            color = MaterialTheme.colorScheme.primary
                                        )
                                        Text(
                                            text = "${s.revelationLabel(surah.revelationType)} · ${s.versesCount(surah.ayahCount)}",
                                            style = MaterialTheme.typography.labelMedium,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                        if (surah.number != 1 && surah.number != 9) {
                                            Spacer(modifier = Modifier.height(14.dp))
                                            HorizontalDivider(
                                                modifier = Modifier.fillMaxWidth(0.55f),
                                                color = MaterialTheme.colorScheme.primary.copy(alpha = 0.3f)
                                            )
                                            Spacer(modifier = Modifier.height(12.dp))
                                            Text(
                                                text = "بِسْمِ اللَّهِ الرَّحْمَٰنِ الرَّحِيمِ",
                                                fontFamily = AmiriFontFamily,
                                                fontSize = 24.sp,
                                                color = MaterialTheme.colorScheme.onSurface,
                                                textAlign = TextAlign.Center
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        items(state.ayahs, key = { it.numberInSurah }) { ayah ->
                            AyahCard(
                                surahNumber = surah?.number ?: ayah.surahNumber,
                                ayah = ayah,
                                fontSizeSp = preferences.arabicFontSizeSp,
                                showTranslation = preferences.showTranslation,
                                hapticsEnabled = preferences.hapticFeedbackEnabled,
                                ayahLabel = s.ayahBadge(ayah.numberInSurah),
                                onToggleBookmark = { onToggleAyahBookmark(ayah) },
                                onMarkRead = { onMarkAyahRead(ayah) }
                            )
                        }

                        if (surah != null) {
                            item {
                                Spacer(modifier = Modifier.height(6.dp))
                                Button(
                                    onClick = { onMarkSurahRead(surah) },
                                    shape = RoundedCornerShape(16.dp),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(52.dp)
                                        .testTag("mark_surah_read_button")
                                ) {
                                    Icon(Icons.Rounded.CheckCircle, contentDescription = null)
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = s.completeSurahButton(surah.ayahCount),
                                        style = MaterialTheme.typography.labelLarge
                                    )
                                }
                                Spacer(modifier = Modifier.height(24.dp))
                            }
                        }
                    }
                }
            }
        }
    }

    if (showReaderOptions) {
        ModalBottomSheet(
            onDismissRequest = { showReaderOptions = false },
            containerColor = MaterialTheme.colorScheme.surfaceContainerLow
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp)
                    .padding(bottom = 28.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Text(
                    text = s.readingComfortTitle,
                    style = MaterialTheme.typography.headlineSmall,
                    color = MaterialTheme.colorScheme.onSurface
                )

                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(s.readingModeTitle, style = MaterialTheme.typography.titleSmall)
                    SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                        SegmentedButton(
                            selected = preferences.quranReadingMode == QuranReadingMode.PAGE,
                            onClick = {
                                if (surah != null && preferences.quranReadingMode == QuranReadingMode.VERSES) {
                                    activeMushafPage = MushafPageMap.startPageForSurah(surah.number)
                                }
                                onReadingModeChange(QuranReadingMode.PAGE)
                            },
                            shape = SegmentedButtonDefaults.itemShape(index = 0, count = 2)
                        ) {
                            Text(s.readingModeMushaf)
                        }
                        SegmentedButton(
                            selected = preferences.quranReadingMode == QuranReadingMode.VERSES,
                            onClick = {
                                if (preferences.quranReadingMode == QuranReadingMode.PAGE) {
                                    onSwitchToVersesFromPage(MushafPageMap.primarySurahForPage(activeMushafPage))
                                }
                                onReadingModeChange(QuranReadingMode.VERSES)
                            },
                            shape = SegmentedButtonDefaults.itemShape(index = 1, count = 2)
                        ) {
                            Text(s.readingModeVerses)
                        }
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(s.warmNightTintTitle, style = MaterialTheme.typography.titleSmall)
                        Text(
                            text = s.warmNightTintSubtitle,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Switch(
                        checked = preferences.warmNightTint,
                        onCheckedChange = onToggleWarmNightTint
                    )
                }

                if (preferences.quranReadingMode == QuranReadingMode.VERSES) {
                    Column {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(s.arabicScriptSize, style = MaterialTheme.typography.titleSmall)
                            Text(
                                text = "${preferences.arabicFontSizeSp.toInt()} sp",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                        Slider(
                            value = preferences.arabicFontSizeSp,
                            onValueChange = onArabicFontSizeChange,
                            valueRange = 20f..40f
                        )
                        Text(
                            text = "الْحَمْدُ لِلَّهِ رَبِّ الْعَالَمِينَ",
                            fontFamily = AmiriFontFamily,
                            fontSize = preferences.arabicFontSizeSp.sp,
                            lineHeight = (preferences.arabicFontSizeSp * 1.7f).sp,
                            textAlign = TextAlign.Center,
                            color = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(s.showTranslationTitle, style = MaterialTheme.typography.titleSmall)
                            Text(
                                text = s.showTranslationSubtitle,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Switch(
                            checked = preferences.showTranslation,
                            onCheckedChange = onToggleTranslation
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun AyahCard(
    surahNumber: Int,
    ayah: AyahEntity,
    fontSizeSp: Float,
    showTranslation: Boolean,
    hapticsEnabled: Boolean,
    ayahLabel: String,
    onToggleBookmark: () -> Unit,
    onMarkRead: () -> Unit
) {
    val haptic = LocalHapticFeedback.current
    Surface(
        shape = RoundedCornerShape(20.dp),
        color = if (ayah.isRead) {
            MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.28f)
        } else {
            MaterialTheme.colorScheme.surfaceContainer
        },
        tonalElevation = 1.dp,
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .clickable {
                if (hapticsEnabled) {
                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                }
                onMarkRead()
            }
            .testTag("ayah_card_${surahNumber}_${ayah.numberInSurah}")
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                StatusPill(
                    text = ayahLabel,
                    containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                    contentColor = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Row {
                    IconButton(onClick = onMarkRead) {
                        Icon(
                            imageVector = if (ayah.isRead) Icons.Rounded.CheckCircle else Icons.Rounded.RadioButtonUnchecked,
                            contentDescription = null,
                            tint = if (ayah.isRead) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(21.dp)
                        )
                    }
                    IconButton(onClick = onToggleBookmark) {
                        Icon(
                            imageVector = if (ayah.isBookmarked) Icons.Rounded.Bookmark else Icons.Rounded.BookmarkBorder,
                            contentDescription = null,
                            tint = if (ayah.isBookmarked) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(21.dp)
                        )
                    }
                }
            }
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = "${stripLeadingBismillah(surahNumber, ayah.numberInSurah, ayah.textArabic)}  ﴿${toArabicIndicDigits(ayah.numberInSurah)}﴾",
                fontFamily = AmiriFontFamily,
                fontSize = fontSizeSp.sp,
                lineHeight = (fontSizeSp * 1.85f).sp,
                style = MaterialTheme.typography.headlineSmall.copy(
                    textDirection = TextDirection.Rtl,
                    fontWeight = FontWeight.Normal
                ),
                textAlign = TextAlign.End,
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.fillMaxWidth()
            )
            if (showTranslation && ayah.translationEnglish.isNotBlank()) {
                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    text = ayah.translationEnglish,
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}
