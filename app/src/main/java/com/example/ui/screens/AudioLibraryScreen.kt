package com.example.ui.screens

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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.OfflinePin
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Storage
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.audio.AudioPlaybackState
import com.example.data.local.AudioDownloadEntity
import com.example.data.local.DownloadStatus
import com.example.data.local.SurahEntity
import com.example.data.seed.AthkarSeedData
import com.example.ui.components.OrnateNumberBadge
import com.example.ui.components.StatusPill
import com.example.ui.components.formatStorageSize
import com.example.ui.i18n.AppLanguage
import com.example.ui.i18n.LocalAppStrings
import com.example.ui.theme.AmiriFontFamily

@Composable
fun AudioLibraryScreen(
    surahs: List<SurahEntity>,
    downloads: List<AudioDownloadEntity>,
    selectedReciterId: String,
    storageBytes: Long,
    playbackState: AudioPlaybackState,
    onSelectReciter: (String) -> Unit,
    onPlaySurah: (SurahEntity) -> Unit,
    onDownloadSurah: (SurahEntity) -> Unit,
    onDeleteDownload: (AudioDownloadEntity) -> Unit,
    modifier: Modifier = Modifier
) {
    val s = LocalAppStrings.current
    var offlineOnly by remember { mutableStateOf(false) }

    val downloadsBySurah = remember(downloads, selectedReciterId) {
        downloads.filter { it.reciterId == selectedReciterId }.associateBy { it.surahNumber }
    }
    val totalDownloadedCount = remember(downloads) {
        downloads.count { it.status == DownloadStatus.DOWNLOADED }
    }
    val selectedReciter = remember(selectedReciterId) {
        AthkarSeedData.reciters.find { it.id == selectedReciterId } ?: AthkarSeedData.reciters.first()
    }

    val visibleSurahs = remember(surahs, downloadsBySurah, offlineOnly) {
        if (!offlineOnly) surahs
        else surahs.filter { downloadsBySurah[it.number]?.status == DownloadStatus.DOWNLOADED }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Column {
                Text(
                    text = s.audioScreenTitle,
                    style = MaterialTheme.typography.headlineMedium,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Text(
                    text = s.audioScreenSubtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Surface(
                shape = RoundedCornerShape(20.dp),
                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.16f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Storage,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text(
                                text = s.savedOfflineTitle(totalDownloadedCount),
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                            Text(
                                text = s.usingStorageSubtitle(formatStorageSize(storageBytes)),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.8f)
                            )
                        }
                    }
                    FilterChip(
                        selected = offlineOnly,
                        onClick = { offlineOnly = !offlineOnly },
                        label = { Text(if (offlineOnly) s.filterOfflineOnly else s.filterShowSaved) },
                        modifier = Modifier.testTag("audio_offline_filter_chip")
                    )
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = "${s.reciterPrefix} · ${s.reciterStyle(selectedReciter.id, selectedReciter.style)}",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(AthkarSeedData.reciters, key = { it.id }) { reciter ->
                        FilterChip(
                            selected = selectedReciterId == reciter.id,
                            onClick = { onSelectReciter(reciter.id) },
                            label = {
                                Text(if (s.language == AppLanguage.ARABIC) reciter.arabicName else reciter.name)
                            },
                            modifier = Modifier.testTag("reciter_chip_${reciter.id}")
                        )
                    }
                }
            }
        }

        if (visibleSurahs.isEmpty()) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(32.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.OfflinePin,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(44.dp)
                )
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = s.emptyAudioTitle,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = s.emptyAudioHint,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(bottom = 24.dp)
            ) {
                items(visibleSurahs, key = { it.number }) { surah ->
                    val dl = downloadsBySurah[surah.number]
                    val isDownloaded = dl?.status == DownloadStatus.DOWNLOADED
                    val isDownloading = dl?.status == DownloadStatus.DOWNLOADING
                    val isPlaying = playbackState.surahNumber == surah.number &&
                        playbackState.reciterId == selectedReciterId &&
                        playbackState.isPlaying

                    Surface(
                        color = MaterialTheme.colorScheme.background,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onPlaySurah(surah) }
                    ) {
                        Column {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(start = 16.dp, end = 6.dp, top = 10.dp, bottom = 10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                OrnateNumberBadge(
                                    number = surah.number,
                                    accentColor = if (isDownloaded) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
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
                                        if (isDownloaded) {
                                            StatusPill(
                                                text = formatStorageSize(dl?.fileSizeBytes ?: 0L),
                                                containerColor = MaterialTheme.colorScheme.primaryContainer,
                                                contentColor = MaterialTheme.colorScheme.onPrimaryContainer
                                            )
                                        }
                                    }
                                    Text(
                                        text = if (s.language == AppLanguage.ARABIC) {
                                            "${surah.nameEnglish} · ${s.versesCount(surah.ayahCount)}"
                                        } else {
                                            "${surah.nameArabic} · ${s.versesCount(surah.ayahCount)}"
                                        },
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }

                                IconButton(
                                    onClick = { onPlaySurah(surah) },
                                    modifier = Modifier.testTag("audio_play_${surah.number}")
                                ) {
                                    Icon(
                                        imageVector = if (isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                                        contentDescription = s.listenButton,
                                        tint = MaterialTheme.colorScheme.primary
                                    )
                                }

                                when {
                                    isDownloading -> {
                                        Box(
                                            modifier = Modifier.size(48.dp),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            CircularProgressIndicator(
                                                progress = { (dl?.progressPercent ?: 0) / 100f },
                                                modifier = Modifier.size(24.dp),
                                                strokeWidth = 2.5.dp
                                            )
                                        }
                                    }
                                    isDownloaded && dl != null -> {
                                        IconButton(
                                            onClick = { onDeleteDownload(dl) },
                                            modifier = Modifier.testTag("audio_delete_${surah.number}")
                                        ) {
                                            Icon(
                                                imageVector = Icons.Rounded.DeleteOutline,
                                                contentDescription = null,
                                                tint = MaterialTheme.colorScheme.error
                                            )
                                        }
                                    }
                                    else -> {
                                        IconButton(
                                            onClick = { onDownloadSurah(surah) },
                                            modifier = Modifier.testTag("audio_download_${surah.number}")
                                        ) {
                                            Icon(
                                                imageVector = Icons.Rounded.Download,
                                                contentDescription = s.saveAudioButton,
                                                tint = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                    }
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
