package com.example.ui.components

import android.graphics.Bitmap
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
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
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.FormatListBulleted
import androidx.compose.material.icons.automirrored.rounded.NavigateBefore
import androidx.compose.material.icons.automirrored.rounded.NavigateNext
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.BookmarkBorder
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.CloudOff
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.RadioButtonUnchecked
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.audio.AudioPlaybackState
import com.example.data.local.AyahEntity
import com.example.data.local.SurahEntity
import com.example.data.mushaf.MushafPageCache
import com.example.data.seed.MushafPageMap
import com.example.ui.i18n.AppLanguage
import com.example.ui.i18n.LocalAppStrings
import com.example.ui.theme.AmiriFontFamily
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.launch

/**
 * Full-screen standard 604-page Madinah Mushaf viewer (King Fahd Complex layout).
 * Features native light & dark high-res calligraphy pages, RTL physical page turning,
 * tap-to-toggle immersive chrome, double-tap zoom, offline caching, and Page/Juz/Surah jump.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StandardMushafView(
    initialPage: Int,
    surahs: List<SurahEntity>,
    pageAyahs: List<AyahEntity>,
    isPageAyahsLoading: Boolean,
    mushafPageCache: MushafPageCache,
    isDarkTheme: Boolean,
    warmNightTint: Boolean,
    hapticsEnabled: Boolean,
    playbackState: AudioPlaybackState,
    onBack: () -> Unit,
    onPageChanged: (Int) -> Unit,
    onRequestPageAyahs: (Int) -> Unit,
    onMarkAyahRead: (AyahEntity) -> Unit,
    onToggleAyahBookmark: (AyahEntity) -> Unit,
    onMarkAllPageAyahsRead: (Int, List<AyahEntity>) -> Unit,
    onLogPageRead: (Int) -> Unit,
    onSwitchToVerses: (Int) -> Unit,
    onToggleSurahBookmark: (SurahEntity) -> Unit,
    onPlaySurah: (SurahEntity) -> Unit,
    onOpenOptions: () -> Unit,
    modifier: Modifier = Modifier
) {
    val s = LocalAppStrings.current
    val scope = rememberCoroutineScope()

    val startPageIndex = (initialPage.coerceIn(1, MushafPageMap.TOTAL_PAGES)) - 1
    val pagerState = rememberPagerState(
        initialPage = startPageIndex,
        pageCount = { MushafPageMap.TOTAL_PAGES }
    )

    var showChrome by remember { mutableStateOf(true) }
    var showJumpSheet by remember { mutableStateOf(false) }
    var showAyatSheet by remember { mutableStateOf(false) }
    var loggedPagesThisSession by remember { mutableStateOf(setOf<Int>()) }

    LaunchedEffect(initialPage) {
        val target = initialPage.coerceIn(1, MushafPageMap.TOTAL_PAGES) - 1
        if (pagerState.currentPage != target) {
            pagerState.scrollToPage(target)
        }
    }

    LaunchedEffect(pagerState, isDarkTheme) {
        snapshotFlow { pagerState.currentPage + 1 }
            .distinctUntilChanged()
            .collect { page ->
                onPageChanged(page)
                onRequestPageAyahs(page)
                mushafPageCache.prefetchAdjacent(page, isDarkTheme)
            }
    }

    val currentPage = pagerState.currentPage + 1
    val currentJuz = MushafPageMap.juzForPage(currentPage)
    val primarySurahNum = MushafPageMap.primarySurahForPage(currentPage)
    val primarySurah = surahs.find { it.number == primarySurahNum }
    val isPlayingCurrent = primarySurah != null &&
        playbackState.surahNumber == primarySurah.number &&
        playbackState.isPlaying
    val readOnPageCount = pageAyahs.count { it.isRead }
    val totalOnPageCount = pageAyahs.size
    val isPageLogged = loggedPagesThisSession.contains(currentPage) ||
        (totalOnPageCount > 0 && readOnPageCount == totalOnPageCount)

    // Matches the PNG canvas seamlessly for Light (parchment/sepia multiply) and Dark (#0D0F12 exact match)
    val pageCanvasColor = when {
        isDarkTheme && warmNightTint -> Color(0xFF13100A)
        isDarkTheme -> Color(0xFF0D0F12)
        warmNightTint -> Color(0xFFF3E6CA)
        else -> Color(0xFFFAF6EE)
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(pageCanvasColor)
    ) {
        // Real 604-page Madinah Mushaf — forced RTL so swiping turns pages like a physical Quran
        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
            HorizontalPager(
                state = pagerState,
                beyondViewportPageCount = 1,
                modifier = Modifier
                    .fillMaxSize()
                    .testTag("standard_mushaf_pager")
            ) { pageIndex ->
                val pageNumber = pageIndex + 1
                MushafImagePage(
                    pageNumber = pageNumber,
                    mushafPageCache = mushafPageCache,
                    isDarkTheme = isDarkTheme,
                    warmNightTint = warmNightTint,
                    pageCanvasColor = pageCanvasColor,
                    onTapPage = { showChrome = !showChrome }
                )
            }
        }

        // Whisper-subtle running page indicator visible when reading fullscreen (chrome hidden)
        AnimatedVisibility(
            visible = !showChrome,
            enter = fadeIn(),
            exit = fadeOut(),
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 10.dp)
        ) {
            Surface(
                shape = RoundedCornerShape(50),
                color = pageCanvasColor.copy(alpha = 0.78f)
            ) {
                Text(
                    text = formatMushafMicroLabel(s.language, primarySurah?.nameArabic, currentJuz, currentPage),
                    fontFamily = AmiriFontFamily,
                    fontSize = 13.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.85f),
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 4.dp)
                )
            }
        }

        // Top overlay toolbar (tap anywhere on the page to hide/show for unobstructed full-page reading)
        AnimatedVisibility(
            visible = showChrome,
            enter = slideInVertically(initialOffsetY = { -it }) + fadeIn(),
            exit = slideOutVertically(targetOffsetY = { -it }) + fadeOut(),
            modifier = Modifier.align(Alignment.TopCenter)
        ) {
            Surface(
                color = MaterialTheme.colorScheme.surfaceContainerLow.copy(alpha = 0.96f),
                tonalElevation = 2.dp,
                shadowElevation = 2.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 4.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier.testTag("mushaf_back_button")
                    ) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = null)
                    }

                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(10.dp))
                            .clickable { showJumpSheet = true }
                            .padding(horizontal = 6.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = primarySurah?.let {
                                if (s.language == AppLanguage.ARABIC) {
                                    "${s.surahPrefix} ${it.nameArabic}"
                                } else {
                                    "${it.nameEnglish} · ${it.nameArabic}"
                                }
                            } ?: "Page $currentPage",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        val juzText = if (s.language == AppLanguage.ARABIC) {
                            "الجزء ${toArabicIndicDigits(currentJuz)} • ص ${toArabicIndicDigits(currentPage)}"
                        } else {
                            "${s.juzLabel(currentJuz)} • ${s.mushafPageLabel(currentPage)}"
                        }
                        Text(
                            text = juzText,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.secondary
                        )
                    }

                    if (primarySurah != null) {
                        IconButton(
                            onClick = { onPlaySurah(primarySurah) },
                            modifier = Modifier.testTag("mushaf_play_audio")
                        ) {
                            Icon(
                                imageVector = if (isPlayingCurrent) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                                contentDescription = if (isPlayingCurrent) s.pauseButton else s.listenButton,
                                tint = MaterialTheme.colorScheme.primary
                            )
                        }

                        IconButton(
                            onClick = { onToggleSurahBookmark(primarySurah) },
                            modifier = Modifier.testTag("mushaf_bookmark_surah")
                        ) {
                            Icon(
                                imageVector = if (primarySurah.isBookmarked) Icons.Rounded.Bookmark else Icons.Rounded.BookmarkBorder,
                                contentDescription = s.filterSaved,
                                tint = if (primarySurah.isBookmarked) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    IconButton(
                        onClick = { onSwitchToVerses(primarySurahNum) },
                        modifier = Modifier.testTag("mushaf_switch_verses")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.FormatListBulleted,
                            contentDescription = s.switchToVersesLabel
                        )
                    }

                    IconButton(
                        onClick = onOpenOptions,
                        modifier = Modifier.testTag("mushaf_options_button")
                    ) {
                        Icon(Icons.Rounded.Tune, contentDescription = s.readingComfortTitle)
                    }
                }
            }
        }

        // Bottom overlay page navigator (page 1..604, jump trigger, log page read)
        AnimatedVisibility(
            visible = showChrome,
            enter = slideInVertically(initialOffsetY = { it }) + fadeIn(),
            exit = slideOutVertically(targetOffsetY = { it }) + fadeOut(),
            modifier = Modifier.align(Alignment.BottomCenter)
        ) {
            Surface(
                color = MaterialTheme.colorScheme.surfaceContainerLow.copy(alpha = 0.96f),
                tonalElevation = 2.dp,
                shadowElevation = 2.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 6.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    IconButton(
                        onClick = {
                            if (currentPage > 1) {
                                scope.launch { pagerState.animateScrollToPage(currentPage - 2) }
                            }
                        },
                        enabled = currentPage > 1,
                        modifier = Modifier.testTag("mushaf_prev_page")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.NavigateBefore,
                            contentDescription = s.mushafPageLabel((currentPage - 1).coerceAtLeast(1))
                        )
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = MaterialTheme.colorScheme.surfaceContainerHigh,
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .clip(RoundedCornerShape(50))
                                .clickable { showJumpSheet = true }
                                .testTag("mushaf_jump_button")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.MenuBook,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(16.dp)
                                )
                                val pageLabel = if (s.language == AppLanguage.ARABIC) {
                                    "ص ${toArabicIndicDigits(currentPage)} / ${toArabicIndicDigits(MushafPageMap.TOTAL_PAGES)}"
                                } else {
                                    s.pageOfTotal604(currentPage, MushafPageMap.TOTAL_PAGES)
                                }
                                Text(
                                    text = pageLabel,
                                    style = MaterialTheme.typography.labelLarge,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }

                        Surface(
                            shape = RoundedCornerShape(50),
                            color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.65f),
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .clip(RoundedCornerShape(50))
                                .clickable {
                                    onRequestPageAyahs(currentPage)
                                    showAyatSheet = true
                                }
                                .testTag("mushaf_page_ayat_button")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(
                                    imageVector = if (isPageLogged) Icons.Rounded.CheckCircle else Icons.Rounded.RadioButtonUnchecked,
                                    contentDescription = null,
                                    tint = if (isPageLogged) {
                                        MaterialTheme.colorScheme.primary
                                    } else {
                                        MaterialTheme.colorScheme.onSecondaryContainer
                                    },
                                    modifier = Modifier.size(16.dp)
                                )
                                val ayatChipLabel = if (totalOnPageCount > 0) {
                                    if (s.language == AppLanguage.ARABIC) {
                                        "${toArabicIndicDigits(readOnPageCount)}/${toArabicIndicDigits(totalOnPageCount)}"
                                    } else {
                                        "${s.pageAyatButton} $readOnPageCount/$totalOnPageCount"
                                    }
                                } else {
                                    s.pageAyatButton
                                }
                                Text(
                                    text = ayatChipLabel,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSecondaryContainer
                                )
                            }
                        }
                    }

                    IconButton(
                        onClick = {
                            if (currentPage < MushafPageMap.TOTAL_PAGES) {
                                scope.launch { pagerState.animateScrollToPage(currentPage) }
                            }
                        },
                        enabled = currentPage < MushafPageMap.TOTAL_PAGES,
                        modifier = Modifier.testTag("mushaf_next_page")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.NavigateNext,
                            contentDescription = s.mushafPageLabel((currentPage + 1).coerceAtMost(MushafPageMap.TOTAL_PAGES))
                        )
                    }
                }
            }
        }
    }

    if (showAyatSheet) {
        MushafPageAyatBottomSheet(
            pageNumber = currentPage,
            surahs = surahs,
            pageAyahs = pageAyahs,
            isLoading = isPageAyahsLoading,
            hapticsEnabled = hapticsEnabled,
            onDismiss = { showAyatSheet = false },
            onRetry = { onRequestPageAyahs(currentPage) },
            onTapAyah = { ayah -> onMarkAyahRead(ayah) },
            onToggleBookmark = { ayah -> onToggleAyahBookmark(ayah) },
            onMarkAllRead = {
                loggedPagesThisSession = loggedPagesThisSession + currentPage
                if (pageAyahs.isNotEmpty()) {
                    onMarkAllPageAyahsRead(currentPage, pageAyahs)
                } else {
                    onLogPageRead(currentPage)
                }
            }
        )
    }

    if (showJumpSheet) {
        MushafJumpBottomSheet(
            currentPage = currentPage,
            surahs = surahs,
            onDismiss = { showJumpSheet = false },
            onSelectPage = { targetPage ->
                showJumpSheet = false
                val idx = targetPage.coerceIn(1, MushafPageMap.TOTAL_PAGES) - 1
                scope.launch { pagerState.scrollToPage(idx) }
            }
        )
    }
}

@Composable
private fun MushafImagePage(
    pageNumber: Int,
    mushafPageCache: MushafPageCache,
    isDarkTheme: Boolean,
    warmNightTint: Boolean,
    pageCanvasColor: Color,
    onTapPage: () -> Unit
) {
    val s = LocalAppStrings.current
    var bitmap by remember(pageNumber, isDarkTheme) {
        mutableStateOf(mushafPageCache.getMemoryBitmap(pageNumber, isDarkTheme))
    }
    var isLoading by remember(pageNumber, isDarkTheme) { mutableStateOf(bitmap == null) }
    var hasError by remember(pageNumber, isDarkTheme) { mutableStateOf(false) }
    var retryToken by remember { mutableIntStateOf(0) }

    var scale by remember(pageNumber) { mutableFloatStateOf(1f) }
    var offsetX by remember(pageNumber) { mutableFloatStateOf(0f) }
    var offsetY by remember(pageNumber) { mutableFloatStateOf(0f) }

    LaunchedEffect(pageNumber, isDarkTheme, retryToken) {
        if (bitmap == null || retryToken > 0) {
            isLoading = true
            hasError = false
            val result = mushafPageCache.loadPageBitmap(pageNumber, isDarkTheme)
            result.onSuccess { loaded ->
                bitmap = loaded
                hasError = false
            }.onFailure {
                hasError = true
            }
            isLoading = false
        }
    }

    val imageFilter = remember(isDarkTheme, pageCanvasColor) {
        if (!isDarkTheme) {
            // Multiply pure white PNG background smoothly into warm parchment / sepia paper
            ColorFilter.tint(pageCanvasColor, BlendMode.Multiply)
        } else {
            null
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(pageCanvasColor)
            .pointerInput(pageNumber) {
                detectTapGestures(
                    onTap = { onTapPage() },
                    onDoubleTap = {
                        if (scale > 1.1f) {
                            scale = 1f
                            offsetX = 0f
                            offsetY = 0f
                        } else {
                            scale = 1.75f
                        }
                    }
                )
            }
            // Only intercept drags while zoomed in so HorizontalPager swiping stays 100% fluid at 1x
            .then(
                if (scale > 1.05f) {
                    Modifier.pointerInput(pageNumber, scale) {
                        detectDragGestures { change, dragAmount ->
                            change.consume()
                            val maxOffsetX = (size.width * (scale - 1f)) / 2f
                            val maxOffsetY = (size.height * (scale - 1f)) / 2f
                            offsetX = (offsetX + dragAmount.x).coerceIn(-maxOffsetX, maxOffsetX)
                            offsetY = (offsetY + dragAmount.y).coerceIn(-maxOffsetY, maxOffsetY)
                        }
                    }
                } else {
                    Modifier
                }
            ),
        contentAlignment = Alignment.Center
    ) {
        when {
            bitmap != null -> {
                Image(
                    bitmap = bitmap!!.asImageBitmap(),
                    contentDescription = s.pageOfTotal604(pageNumber, MushafPageMap.TOTAL_PAGES),
                    contentScale = ContentScale.Fit,
                    colorFilter = imageFilter,
                    modifier = Modifier
                        .fillMaxSize()
                        .graphicsLayer {
                            scaleX = scale
                            scaleY = scale
                            translationX = offsetX
                            translationY = offsetY
                        }
                )
                if (isDarkTheme && warmNightTint) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(Color(0x18D4AA59))
                    )
                }
            }
            isLoading -> {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.padding(24.dp)
                ) {
                    CircularProgressIndicator(
                        color = MaterialTheme.colorScheme.primary,
                        strokeWidth = 2.5.dp
                    )
                    Text(
                        text = if (s.language == AppLanguage.ARABIC) {
                            "${s.loadingMushafPage} (${toArabicIndicDigits(pageNumber)})"
                        } else {
                            "${s.loadingMushafPage} ($pageNumber)"
                        },
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center
                    )
                }
            }
            hasError -> {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.padding(28.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.CloudOff,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(44.dp)
                    )
                    Text(
                        text = s.offlineMushafError,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center
                    )
                    OutlinedButton(onClick = { retryToken++ }) {
                        Icon(
                            imageVector = Icons.Rounded.Refresh,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(s.retryDownload)
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun MushafJumpBottomSheet(
    currentPage: Int,
    surahs: List<SurahEntity>,
    onDismiss: () -> Unit,
    onSelectPage: (Int) -> Unit
) {
    val s = LocalAppStrings.current
    var selectedTab by remember { mutableIntStateOf(0) } // 0 = Page, 1 = Juz, 2 = Surah
    var sliderPage by remember { mutableFloatStateOf(currentPage.toFloat()) }
    var pageInput by remember { mutableStateOf(currentPage.toString()) }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = MaterialTheme.colorScheme.surfaceContainerLow
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Text(
                text = s.jumpToPageTitle,
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onSurface
            )

            SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                val labels = listOf(s.tabPages, s.tabJuz, s.tabSurahs)
                labels.forEachIndexed { idx, label ->
                    SegmentedButton(
                        selected = selectedTab == idx,
                        onClick = { selectedTab = idx },
                        shape = SegmentedButtonDefaults.itemShape(index = idx, count = labels.size)
                    ) {
                        Text(label, maxLines = 1)
                    }
                }
            }

            when (selectedTab) {
                0 -> {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        val previewPage = sliderPage.toInt().coerceIn(1, MushafPageMap.TOTAL_PAGES)
                        val previewJuz = MushafPageMap.juzForPage(previewPage)
                        val previewSurah = surahs.find { it.number == MushafPageMap.primarySurahForPage(previewPage) }

                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.35f),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 16.dp, vertical = 12.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = previewSurah?.let {
                                        if (s.language == AppLanguage.ARABIC) "${s.surahPrefix} ${it.nameArabic}" else it.nameEnglish
                                    } ?: "",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = "${s.juzLabel(previewJuz)} · ${s.mushafPageLabel(previewPage)}",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                        }

                        Slider(
                            value = sliderPage,
                            onValueChange = {
                                sliderPage = it
                                pageInput = it.toInt().coerceIn(1, MushafPageMap.TOTAL_PAGES).toString()
                            },
                            valueRange = 1f..MushafPageMap.TOTAL_PAGES.toFloat()
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            OutlinedTextField(
                                value = pageInput,
                                onValueChange = { raw ->
                                    val digits = raw.filter { it.isDigit() }.take(3)
                                    pageInput = digits
                                    digits.toIntOrNull()?.let { num ->
                                        sliderPage = num.coerceIn(1, MushafPageMap.TOTAL_PAGES).toFloat()
                                    }
                                },
                                label = { Text(s.pageNumberHint) },
                                singleLine = true,
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                modifier = Modifier.weight(1f)
                            )

                            FilledTonalButton(
                                onClick = {
                                    val target = pageInput.toIntOrNull()
                                        ?.coerceIn(1, MushafPageMap.TOTAL_PAGES)
                                        ?: sliderPage.toInt().coerceIn(1, MushafPageMap.TOTAL_PAGES)
                                    onSelectPage(target)
                                },
                                modifier = Modifier.height(52.dp)
                            ) {
                                Text(s.goToPageButton)
                            }
                        }

                        Button(
                            onClick = { onSelectPage(previewPage) },
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                        ) {
                            Text(
                                text = "${s.goToPageButton} • ${s.pageOfTotal604(previewPage, MushafPageMap.TOTAL_PAGES)}"
                            )
                        }
                    }
                }

                1 -> {
                    LazyVerticalGrid(
                        columns = GridCells.Fixed(3),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        contentPadding = PaddingValues(vertical = 4.dp),
                        modifier = Modifier.height(320.dp)
                    ) {
                        items((1..30).toList()) { juz ->
                            val startPage = MushafPageMap.startPageForJuz(juz)
                            val isCurrent = MushafPageMap.juzForPage(currentPage) == juz
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = if (isCurrent) {
                                    MaterialTheme.colorScheme.primaryContainer
                                } else {
                                    MaterialTheme.colorScheme.surfaceContainerHigh
                                },
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .clip(RoundedCornerShape(14.dp))
                                    .clickable { onSelectPage(startPage) }
                            ) {
                                Column(
                                    modifier = Modifier.padding(vertical = 12.dp, horizontal = 8.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Text(
                                        text = if (s.language == AppLanguage.ARABIC) {
                                            "الجزء ${toArabicIndicDigits(juz)}"
                                        } else {
                                            s.juzLabel(juz)
                                        },
                                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                                        color = if (isCurrent) {
                                            MaterialTheme.colorScheme.onPrimaryContainer
                                        } else {
                                            MaterialTheme.colorScheme.onSurface
                                        }
                                    )
                                    Text(
                                        text = if (s.language == AppLanguage.ARABIC) {
                                            "ص ${toArabicIndicDigits(startPage)}"
                                        } else {
                                            s.mushafPageLabel(startPage)
                                        },
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }
                }

                2 -> {
                    LazyColumn(
                        modifier = Modifier.height(320.dp),
                        contentPadding = PaddingValues(vertical = 4.dp)
                    ) {
                        items(surahs, key = { it.number }) { surah ->
                            val startPage = MushafPageMap.startPageForSurah(surah.number)
                            Surface(
                                color = Color.Transparent,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { onSelectPage(startPage) }
                            ) {
                                Column {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(horizontal = 8.dp, vertical = 10.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                                            modifier = Modifier.weight(1f)
                                        ) {
                                            OrnateNumberBadge(
                                                number = surah.number,
                                                size = 34.dp,
                                                accentColor = MaterialTheme.colorScheme.primary
                                            )
                                            Column {
                                                Text(
                                                    text = if (s.language == AppLanguage.ARABIC) surah.nameArabic else surah.nameEnglish,
                                                    fontFamily = if (s.language == AppLanguage.ARABIC) AmiriFontFamily else null,
                                                    style = MaterialTheme.typography.titleMedium,
                                                    color = MaterialTheme.colorScheme.onSurface
                                                )
                                                Text(
                                                    text = if (s.language == AppLanguage.ARABIC) {
                                                        "${s.revelationLabel(surah.revelationType)} · ${s.versesCount(surah.ayahCount)}"
                                                    } else {
                                                        surah.nameArabic
                                                    },
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                                )
                                            }
                                        }
                                        Text(
                                            text = if (s.language == AppLanguage.ARABIC) {
                                                "ص ${toArabicIndicDigits(startPage)}"
                                            } else {
                                                s.mushafPageLabel(startPage)
                                            },
                                            style = MaterialTheme.typography.labelLarge,
                                            color = MaterialTheme.colorScheme.secondary
                                        )
                                    }
                                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

private fun formatMushafMicroLabel(
    language: AppLanguage,
    surahArabicName: String?,
    juz: Int,
    page: Int
): String {
    return if (language == AppLanguage.ARABIC) {
        val surahPart = surahArabicName?.let { "سورة $it  •  " }.orEmpty()
        "${surahPart}الجزء ${toArabicIndicDigits(juz)}  •  ص ${toArabicIndicDigits(page)}"
    } else {
        val surahPart = surahArabicName?.let { "$it  •  " }.orEmpty()
        "${surahPart}Juz $juz  •  $page / ${MushafPageMap.TOTAL_PAGES}"
    }
}

private val arabicDiacriticsRegex = Regex("[\\u0610-\\u061A\\u064B-\\u065F\\u0670\\u06D6-\\u06ED\\u0640]")

/**
 * Strips the prepended Bismillah from ayah 1 of surahs 2..114 (except 9) returned by API editions
 * like quran-uthmani, so Bismillah is shown once cleanly in headers/sheets.
 */
internal fun stripLeadingBismillah(surahNumber: Int, numberInSurah: Int, text: String): String {
    if (surahNumber == 1 || surahNumber == 9 || numberInSurah != 1) return text
    val trimmed = text.trim()
    val words = trimmed.split(Regex("\\s+"))
    if (words.size <= 4) return trimmed

    val normalizedFirstFour = words.take(4).joinToString(" ") { w ->
        w.replace(arabicDiacriticsRegex, "")
            .replace('ٱ', 'ا')
            .replace('أ', 'ا')
            .replace('إ', 'ا')
            .replace('آ', 'ا')
            .replace('ى', 'ي')
    }

    return if (normalizedFirstFour == "بسم الله الرحمن الرحيم") {
        val remainder = words.drop(4).joinToString(" ").trim()
        remainder.ifEmpty { trimmed }
    } else {
        trimmed
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun MushafPageAyatBottomSheet(
    pageNumber: Int,
    surahs: List<SurahEntity>,
    pageAyahs: List<AyahEntity>,
    isLoading: Boolean,
    hapticsEnabled: Boolean,
    onDismiss: () -> Unit,
    onRetry: () -> Unit,
    onTapAyah: (AyahEntity) -> Unit,
    onToggleBookmark: (AyahEntity) -> Unit,
    onMarkAllRead: () -> Unit
) {
    val s = LocalAppStrings.current
    val haptic = LocalHapticFeedback.current
    val surahMap = remember(surahs) { surahs.associateBy { it.number } }
    val readCount = pageAyahs.count { it.isRead }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = MaterialTheme.colorScheme.surfaceContainerLow
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = if (s.language == AppLanguage.ARABIC) {
                            "آيات صفحة ${toArabicIndicDigits(pageNumber)}"
                        } else {
                            s.pageAyatSheetTitle(pageNumber)
                        },
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = s.tapAyahToRecordHint,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                if (pageAyahs.isNotEmpty()) {
                    StatusPill(
                        text = if (s.language == AppLanguage.ARABIC) {
                            "${toArabicIndicDigits(readCount)}/${toArabicIndicDigits(pageAyahs.size)}"
                        } else {
                            "$readCount/${pageAyahs.size}"
                        },
                        containerColor = MaterialTheme.colorScheme.primaryContainer,
                        contentColor = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                }
            }

            Button(
                onClick = {
                    if (hapticsEnabled) {
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    }
                    onMarkAllRead()
                },
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("mushaf_mark_all_page_read")
            ) {
                Icon(
                    imageVector = Icons.Rounded.CheckCircle,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(s.markAllPageRead)
            }

            when {
                isLoading && pageAyahs.isEmpty() -> {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(220.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            CircularProgressIndicator(strokeWidth = 2.5.dp)
                            Text(
                                text = s.loadingPageAyat,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
                pageAyahs.isEmpty() -> {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(
                            text = s.offlineMushafError,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center
                        )
                        OutlinedButton(onClick = onRetry) {
                            Text(s.retryDownload)
                        }
                    }
                }
                else -> {
                    LazyColumn(
                        modifier = Modifier.height(340.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        contentPadding = PaddingValues(vertical = 4.dp)
                    ) {
                        items(
                            items = pageAyahs,
                            key = { "${it.surahNumber}_${it.numberInSurah}" }
                        ) { ayah ->
                            val idx = pageAyahs.indexOf(ayah)
                            val showSurahHeader = idx == 0 || pageAyahs[idx - 1].surahNumber != ayah.surahNumber
                            val surah = surahMap[ayah.surahNumber]

                            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                if (showSurahHeader && surah != null) {
                                    Text(
                                        text = if (s.language == AppLanguage.ARABIC) {
                                            "سورة ${surah.nameArabic}"
                                        } else {
                                            "${surah.nameEnglish} · ${surah.nameArabic}"
                                        },
                                        style = MaterialTheme.typography.labelLarge,
                                        color = MaterialTheme.colorScheme.secondary,
                                        modifier = Modifier.padding(top = if (idx == 0) 0.dp else 6.dp, start = 4.dp)
                                    )
                                }

                                Surface(
                                    shape = RoundedCornerShape(14.dp),
                                    color = if (ayah.isRead) {
                                        MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f)
                                    } else {
                                        MaterialTheme.colorScheme.surfaceContainerHigh
                                    },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(14.dp))
                                        .clickable {
                                            if (hapticsEnabled) {
                                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                            }
                                            onTapAyah(ayah)
                                        }
                                        .testTag("page_ayah_${ayah.surahNumber}_${ayah.numberInSurah}")
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(start = 12.dp, end = 4.dp, top = 10.dp, bottom = 10.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        Icon(
                                            imageVector = if (ayah.isRead) {
                                                Icons.Rounded.CheckCircle
                                            } else {
                                                Icons.Rounded.RadioButtonUnchecked
                                            },
                                            contentDescription = null,
                                            tint = if (ayah.isRead) {
                                                MaterialTheme.colorScheme.primary
                                            } else {
                                                MaterialTheme.colorScheme.onSurfaceVariant
                                            },
                                            modifier = Modifier.size(22.dp)
                                        )
                                        Text(
                                            text = "${stripLeadingBismillah(ayah.surahNumber, ayah.numberInSurah, ayah.textArabic)} ﴿${toArabicIndicDigits(ayah.numberInSurah)}﴾",
                                            fontFamily = AmiriFontFamily,
                                            fontSize = 18.sp,
                                            lineHeight = 32.sp,
                                            maxLines = 2,
                                            overflow = TextOverflow.Ellipsis,
                                            style = MaterialTheme.typography.bodyLarge.copy(
                                                textDirection = TextDirection.Rtl
                                            ),
                                            color = MaterialTheme.colorScheme.onSurface,
                                            modifier = Modifier.weight(1f)
                                        )
                                        IconButton(onClick = { onToggleBookmark(ayah) }) {
                                            Icon(
                                                imageVector = if (ayah.isBookmarked) {
                                                    Icons.Rounded.Bookmark
                                                } else {
                                                    Icons.Rounded.BookmarkBorder
                                                },
                                                contentDescription = s.filterSaved,
                                                tint = if (ayah.isBookmarked) {
                                                    MaterialTheme.colorScheme.secondary
                                                } else {
                                                    MaterialTheme.colorScheme.onSurfaceVariant
                                                },
                                                modifier = Modifier.size(20.dp)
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
