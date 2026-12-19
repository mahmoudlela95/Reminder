package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoStories
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.BookmarkBorder
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.OfflinePin
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.audio.AudioPlaybackState
import com.example.data.local.AudioDownloadEntity
import com.example.data.local.DownloadStatus
import com.example.data.local.SurahEntity
import com.example.data.seed.MushafPageMap
import com.example.ui.components.OrnateNumberBadge
import com.example.ui.components.StatusPill
import com.example.ui.components.toArabicIndicDigits
import com.example.ui.i18n.AppLanguage
import com.example.ui.i18n.LocalAppStrings
import com.example.ui.theme.AmiriFontFamily

private enum class QuranFilter {
    ALL,
    MECCAN,
    MEDINAN,
    OFFLINE,
    BOOKMARKED
}

@Composable
fun QuranScreen(
    surahs: List<SurahEntity>,
    downloads: List<AudioDownloadEntity>,
    selectedReciterId: String,
    lastMushafPage: Int,
    playbackState: AudioPlaybackState,
    onOpenMushafPage: (Int) -> Unit,
    onOpenSurah: (Int) -> Unit,
    onToggleSurahBookmark: (SurahEntity) -> Unit,
    onPlaySurah: (SurahEntity) -> Unit,
    modifier: Modifier = Modifier
) {
    val s = LocalAppStrings.current
    var query by remember { mutableStateOf("") }
    var activeFilter by remember { mutableStateOf(QuranFilter.ALL) }

    val offlineAudioSurahs = remember(downloads, selectedReciterId) {
        downloads.filter {
            it.reciterId == selectedReciterId && it.status == DownloadStatus.DOWNLOADED
        }.map { it.surahNumber }.toSet()
    }

    val filtered = remember(surahs, query, activeFilter) {
        surahs.filter { surah ->
            val matchesQuery = query.isBlank() ||
                surah.nameEnglish.contains(query, ignoreCase = true) ||
                surah.meaningEnglish.contains(query, ignoreCase = true) ||
                surah.nameArabic.contains(query) ||
                surah.number.toString() == query.trim()

            val matchesFilter = when (activeFilter) {
                QuranFilter.ALL -> true
                QuranFilter.MECCAN -> surah.revelationType.equals("Meccan", ignoreCase = true)
                QuranFilter.MEDINAN -> surah.revelationType.equals("Medinan", ignoreCase = true)
                QuranFilter.OFFLINE -> surah.isCachedOffline
                QuranFilter.BOOKMARKED -> surah.isBookmarked
            }
            matchesQuery && matchesFilter
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp)
        ) {
            Text(
                text = s.quranScreenTitle,
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.onBackground
            )
            Text(
                text = s.quranScreenSubtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.height(12.dp))
            val safeLastPage = lastMushafPage.coerceIn(1, MushafPageMap.TOTAL_PAGES)
            val lastJuz = MushafPageMap.juzForPage(safeLastPage)
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f),
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onOpenMushafPage(safeLastPage) }
                    .testTag("open_standard_mushaf_card")
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.AutoStories,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(28.dp)
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = s.continueMushafTitle,
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                        Text(
                            text = if (s.language == AppLanguage.ARABIC) {
                                "متابعة من صفحة ${toArabicIndicDigits(safeLastPage)} • الجزء ${toArabicIndicDigits(lastJuz)}"
                            } else {
                                s.continueMushafSubtitle(safeLastPage, lastJuz)
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    FilledTonalButton(
                        onClick = { onOpenMushafPage(safeLastPage) },
                        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp)
                    ) {
                        Text(s.openMushafButton)
                    }
                }
            }
            Spacer(modifier = Modifier.height(12.dp))
            OutlinedTextField(
                value = query,
                onValueChange = { query = it },
                placeholder = { Text(s.searchSurahPlaceholder) },
                leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
                trailingIcon = {
                    if (query.isNotEmpty()) {
                        IconButton(onClick = { query = "" }) {
                            Icon(Icons.Rounded.Close, contentDescription = null)
                        }
                    }
                },
                singleLine = true,
                shape = RoundedCornerShape(16.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    unfocusedContainerColor = MaterialTheme.colorScheme.surfaceContainer,
                    focusedContainerColor = MaterialTheme.colorScheme.surfaceContainer
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("quran_search_input")
            )
            Spacer(modifier = Modifier.height(10.dp))
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(QuranFilter.entries) { filter ->
                    val label = when (filter) {
                        QuranFilter.ALL -> s.filterAll
                        QuranFilter.MECCAN -> s.filterMeccan
                        QuranFilter.MEDINAN -> s.filterMedinan
                        QuranFilter.OFFLINE -> s.filterOfflineText
                        QuranFilter.BOOKMARKED -> s.filterSaved
                    }
                    FilterChip(
                        selected = activeFilter == filter,
                        onClick = { activeFilter = filter },
                        label = { Text(label) },
                        modifier = Modifier.testTag("quran_filter_${filter.name.lowercase()}")
                    )
                }
            }
        }

        if (filtered.isEmpty()) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(32.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.BookmarkBorder,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(44.dp)
                )
                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    text = if (activeFilter == QuranFilter.BOOKMARKED) s.emptyBookmarksTitle else s.emptySearchTitle,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = s.emptyQuranHint,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(bottom = 24.dp)
            ) {
                items(filtered, key = { it.number }) { surah ->
                    val isCurrentlyPlaying =
                        playbackState.surahNumber == surah.number && playbackState.isPlaying
                    val hasAudioOffline = offlineAudioSurahs.contains(surah.number)

                    Surface(
                        color = MaterialTheme.colorScheme.background,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onOpenSurah(surah.number) }
                            .testTag("surah_row_${surah.number}")
                    ) {
                        Column {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(start = 16.dp, end = 6.dp, top = 12.dp, bottom = 12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                OrnateNumberBadge(
                                    number = surah.number,
                                    accentColor = MaterialTheme.colorScheme.primary
                                )
                                Spacer(modifier = Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Text(
                                            text = if (s.language == AppLanguage.ARABIC) surah.nameArabic else surah.nameEnglish,
                                            fontFamily = if (s.language == AppLanguage.ARABIC) AmiriFontFamily else null,
                                            style = if (s.language == AppLanguage.ARABIC) {
                                                MaterialTheme.typography.titleLarge
                                            } else {
                                                MaterialTheme.typography.titleMedium
                                            },
                                            color = MaterialTheme.colorScheme.onSurface,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        if (surah.isCachedOffline || hasAudioOffline) {
                                            Icon(
                                                imageVector = Icons.Rounded.OfflinePin,
                                                contentDescription = s.offlineBadge,
                                                tint = MaterialTheme.colorScheme.primary,
                                                modifier = Modifier.size(15.dp)
                                            )
                                        }
                                    }
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        val startPage = MushafPageMap.startPageForSurah(surah.number)
                                        Text(
                                            text = if (s.language == AppLanguage.ARABIC) {
                                                "${s.revelationLabel(surah.revelationType)} · ${s.versesCount(surah.ayahCount)} · ص ${toArabicIndicDigits(startPage)}"
                                            } else {
                                                "${s.revelationLabel(surah.revelationType)} · ${s.versesCount(surah.ayahCount)} · p.$startPage"
                                            },
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                        if (surah.lastReadAyah > 0) {
                                            StatusPill(
                                                text = if (s.language == AppLanguage.ARABIC) "آ.${surah.lastReadAyah}" else "v.${surah.lastReadAyah}",
                                                containerColor = MaterialTheme.colorScheme.secondaryContainer,
                                                contentColor = MaterialTheme.colorScheme.onSecondaryContainer
                                            )
                                        }
                                    }
                                }
                                Text(
                                    text = if (s.language == AppLanguage.ARABIC) surah.nameEnglish else surah.nameArabic,
                                    fontFamily = if (s.language == AppLanguage.ARABIC) null else AmiriFontFamily,
                                    style = if (s.language == AppLanguage.ARABIC) {
                                        MaterialTheme.typography.bodySmall
                                    } else {
                                        MaterialTheme.typography.titleLarge
                                    },
                                    color = if (s.language == AppLanguage.ARABIC) {
                                        MaterialTheme.colorScheme.onSurfaceVariant
                                    } else {
                                        MaterialTheme.colorScheme.primary
                                    }
                                )
                                IconButton(
                                    onClick = { onPlaySurah(surah) },
                                    modifier = Modifier.testTag("surah_play_${surah.number}")
                                ) {
                                    Icon(
                                        imageVector = if (isCurrentlyPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                                        contentDescription = s.listenButton,
                                        tint = MaterialTheme.colorScheme.primary
                                    )
                                }
                                IconButton(
                                    onClick = { onToggleSurahBookmark(surah) },
                                    modifier = Modifier.testTag("surah_bookmark_${surah.number}")
                                ) {
                                    Icon(
                                        imageVector = if (surah.isBookmarked) Icons.Rounded.Bookmark else Icons.Rounded.BookmarkBorder,
                                        contentDescription = s.filterSaved,
                                        tint = if (surah.isBookmarked) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                            HorizontalDivider(
                                modifier = Modifier.padding(horizontal = 16.dp),
                                color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f)
                            )
                        }
                    }
                }
            }
        }
    }
}
