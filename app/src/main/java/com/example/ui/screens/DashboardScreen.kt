package com.example.ui.screens

import androidx.compose.foundation.Image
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.MenuBook
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.Headphones
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.WbSunny
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.model.DashboardPeriod
import com.example.ui.components.RadialProgressRing
import com.example.ui.components.RhythmBarChart
import com.example.ui.components.StatusPill
import com.example.ui.i18n.AppLanguage
import com.example.ui.i18n.LocalAppStrings
import com.example.ui.theme.AmiriFontFamily
import com.example.ui.theme.ThemeMode
import com.example.ui.theme.WarmGoldAccent
import com.example.ui.viewmodel.DashboardUiState
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

@Composable
fun DashboardScreen(
    state: DashboardUiState,
    themeMode: ThemeMode,
    onPeriodSelected: (DashboardPeriod) -> Unit,
    onCycleTheme: () -> Unit,
    onToggleLanguage: () -> Unit,
    onResumeQuran: (Int) -> Unit,
    onOpenAthkarCategory: (String) -> Unit,
    onOpenAudioLibrary: () -> Unit,
    modifier: Modifier = Modifier
) {
    val s = LocalAppStrings.current
    val greeting = remember(s.language) {
        val hour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)
        when {
            hour in 4..11 -> s.greetingMorning
            hour in 12..16 -> s.greetingAfternoon
            else -> s.greetingEvening
        }
    }
    val dateLabel = remember(s.language) {
        val locale = if (s.language == AppLanguage.ARABIC) Locale("ar") else Locale.ENGLISH
        SimpleDateFormat("EEEE, MMMM d", locale).format(Calendar.getInstance().time)
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Header Row with Language & Theme Quick Toggles
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = if (s.language == AppLanguage.ARABIC) dateLabel else dateLabel.uppercase(Locale.ENGLISH),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.secondary
                    )
                    Text(
                        text = greeting,
                        style = MaterialTheme.typography.headlineMedium,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Surface(
                        shape = CircleShape,
                        color = MaterialTheme.colorScheme.surfaceContainerHigh,
                        tonalElevation = 2.dp
                    ) {
                        IconButton(
                            onClick = onToggleLanguage,
                            modifier = Modifier.testTag("dashboard_language_toggle")
                        ) {
                            Text(
                                text = if (s.language == AppLanguage.ENGLISH) "ع" else "EN",
                                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                    Surface(
                        shape = CircleShape,
                        color = MaterialTheme.colorScheme.surfaceContainerHigh,
                        tonalElevation = 2.dp
                    ) {
                        IconButton(
                            onClick = onCycleTheme,
                            modifier = Modifier.testTag("dashboard_theme_toggle")
                        ) {
                            Icon(
                                imageVector = when (themeMode) {
                                    ThemeMode.DARK -> Icons.Rounded.LightMode
                                    ThemeMode.LIGHT -> Icons.Rounded.DarkMode
                                    ThemeMode.SYSTEM -> Icons.Rounded.AutoAwesome
                                },
                                contentDescription = s.themeLabel(themeMode),
                                tint = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                }
            }
        }

        // Hero Sanctuary Banner with Resume Quran
        item {
            Card(
                shape = RoundedCornerShape(26.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 3.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(186.dp)
                    .clickable {
                        state.resumeSurah?.let { onResumeQuran(it.number) } ?: onResumeQuran(1)
                    }
                    .testTag("hero_resume_card")
            ) {
                Box(modifier = Modifier.fillMaxSize()) {
                    Image(
                        painter = painterResource(id = R.drawable.img_sanctuary_banner),
                        contentDescription = null,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.horizontalGradient(
                                    colors = if (s.language.isRtl) {
                                        listOf(
                                            Color(0x300C3226),
                                            Color(0xB80E3A2C),
                                            Color(0xE80C3226)
                                        )
                                    } else {
                                        listOf(
                                            Color(0xE80C3226),
                                            Color(0xB80E3A2C),
                                            Color(0x300C3226)
                                        )
                                    }
                                )
                            )
                    )
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(20.dp),
                        verticalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            StatusPill(
                                text = s.lastReadVerse(state.lastReadAyah),
                                containerColor = Color(0x40FFFFFF),
                                contentColor = Color(0xFFFAF6EE)
                            )
                            if (state.streakDays > 0) {
                                StatusPill(
                                    text = s.streakBadge(state.streakDays),
                                    containerColor = WarmGoldAccent.copy(alpha = 0.28f),
                                    contentColor = Color(0xFFFCE9B8)
                                )
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.Bottom
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = state.resumeSurah?.nameArabic ?: "الفاتحة",
                                    fontFamily = AmiriFontFamily,
                                    style = MaterialTheme.typography.headlineLarge,
                                    color = Color(0xFFF8E5B8)
                                )
                                Text(
                                    text = state.resumeSurah?.let {
                                        if (s.language == AppLanguage.ARABIC) {
                                            "${s.surahPrefix} ${it.nameArabic} · ${s.versesCount(it.ayahCount)}"
                                        } else {
                                            "${s.surahPrefix} ${it.nameEnglish} · ${it.meaningEnglish}"
                                        }
                                    } ?: "${s.surahPrefix} Al-Fatihah",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = Color(0xE6FAF6EE),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            Spacer(modifier = Modifier.width(8.dp))
                            Button(
                                onClick = {
                                    state.resumeSurah?.let { onResumeQuran(it.number) } ?: onResumeQuran(1)
                                },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = WarmGoldAccent,
                                    contentColor = Color(0xFF231802)
                                ),
                                shape = RoundedCornerShape(50),
                                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
                                modifier = Modifier.testTag("hero_continue_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.PlayArrow,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = s.readButton,
                                    style = MaterialTheme.typography.labelLarge
                                )
                            }
                        }
                    }
                }
            }
        }

        // Daily / Weekly / Monthly Dashboard Switcher
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = s.yourDevotion,
                        style = MaterialTheme.typography.headlineSmall,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Text(
                        text = s.offlineAudioCount(state.downloadedSurahsCount),
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .clickable { onOpenAudioLibrary() }
                            .padding(horizontal = 6.dp, vertical = 4.dp)
                    )
                }

                SingleChoiceSegmentedButtonRow(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("period_segmented_row")
                ) {
                    DashboardPeriod.entries.forEachIndexed { index, period ->
                        SegmentedButton(
                            selected = state.period == period,
                            onClick = { onPeriodSelected(period) },
                            shape = SegmentedButtonDefaults.itemShape(
                                index = index,
                                count = DashboardPeriod.entries.size
                            ),
                            colors = SegmentedButtonDefaults.colors(
                                activeContainerColor = MaterialTheme.colorScheme.primaryContainer,
                                activeContentColor = MaterialTheme.colorScheme.onPrimaryContainer
                            ),
                            modifier = Modifier.testTag("period_tab_${period.name.lowercase()}")
                        ) {
                            Text(
                                text = s.periodLabel(period),
                                style = MaterialTheme.typography.labelLarge,
                                maxLines = 1
                            )
                        }
                    }
                }
            }
        }

        // Radial Progress Goal Rings (Quran & Athkar)
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                GoalRingCard(
                    title = s.quranReadTitle,
                    valueText = "${state.totalAyahs}",
                    subtitle = s.ofAyahs(state.goalAyahs),
                    progress = if (state.goalAyahs > 0) state.totalAyahs.toFloat() / state.goalAyahs else 0f,
                    accentColor = MaterialTheme.colorScheme.primary,
                    trackColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f),
                    icon = Icons.AutoMirrored.Rounded.MenuBook,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("quran_progress_card")
                )
                GoalRingCard(
                    title = s.athkarCountTitle,
                    valueText = "${state.totalAthkar}",
                    subtitle = s.ofCounts(state.goalAthkar),
                    progress = if (state.goalAthkar > 0) state.totalAthkar.toFloat() / state.goalAthkar else 0f,
                    accentColor = MaterialTheme.colorScheme.secondary,
                    trackColor = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.65f),
                    icon = Icons.Rounded.AutoAwesome,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("athkar_progress_card")
                )
            }
        }

        // Compact Summary KPI Row
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                MiniStatCard(
                    label = s.statPages,
                    value = "%.1f".format(Locale.US, state.totalPages),
                    icon = Icons.AutoMirrored.Rounded.MenuBook,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.weight(1f)
                )
                MiniStatCard(
                    label = s.statMinutes,
                    value = "${state.totalMinutes}",
                    icon = Icons.Rounded.Headphones,
                    tint = MaterialTheme.colorScheme.tertiary,
                    modifier = Modifier.weight(1f)
                )
                MiniStatCard(
                    label = s.statStreak,
                    value = if (s.language == AppLanguage.ARABIC) "${state.streakDays}ي" else "${state.streakDays}d",
                    icon = Icons.Rounded.LocalFireDepartment,
                    tint = MaterialTheme.colorScheme.secondary,
                    modifier = Modifier.weight(1f)
                )
            }
        }

        // Chart Card
        item {
            val hasAnyActivity = state.chartPoints.any { it.quranAyahs > 0 || it.athkarCount > 0 }
            Surface(
                shape = RoundedCornerShape(22.dp),
                color = MaterialTheme.colorScheme.surfaceContainer,
                tonalElevation = 2.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(18.dp)) {
                    Text(
                        text = when (state.period) {
                            DashboardPeriod.DAILY -> s.chartTitleDaily
                            DashboardPeriod.WEEKLY -> s.chartTitleWeekly
                            DashboardPeriod.MONTHLY -> s.chartTitleMonthly
                        },
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = if (hasAnyActivity) s.chartSubtitleActive else s.chartSubtitleEmpty,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(14.dp))
                    RhythmBarChart(
                        points = state.chartPoints,
                        quranColor = MaterialTheme.colorScheme.primary,
                        athkarColor = MaterialTheme.colorScheme.secondary,
                        gridColor = MaterialTheme.colorScheme.outlineVariant
                    )
                }
            }
        }

        // Quick Morning / Evening Athkar Illustrated Cards
        item {
            Text(
                text = s.dailyRemembrance,
                style = MaterialTheme.typography.headlineSmall,
                color = MaterialTheme.colorScheme.onBackground
            )
            Spacer(modifier = Modifier.height(10.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                AthkarQuickArtCard(
                    title = s.morningShort,
                    arabicTitle = "أذكار الصباح",
                    countText = s.loggedCount(state.morningAthkarDoneToday),
                    imageRes = R.drawable.img_athkar_morning,
                    icon = Icons.Rounded.WbSunny,
                    overlayColor = Color(0x99352408),
                    onClick = { onOpenAthkarCategory("morning") },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("quick_morning_athkar")
                )
                AthkarQuickArtCard(
                    title = s.eveningShort,
                    arabicTitle = "أذكار المساء",
                    countText = s.loggedCount(state.eveningAthkarDoneToday),
                    imageRes = R.drawable.img_athkar_evening,
                    icon = Icons.Rounded.DarkMode,
                    overlayColor = Color(0x880B241D),
                    onClick = { onOpenAthkarCategory("evening") },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("quick_evening_athkar")
                )
            }
        }

        item { Spacer(modifier = Modifier.height(12.dp)) }
    }
}

@Composable
private fun GoalRingCard(
    title: String,
    valueText: String,
    subtitle: String,
    progress: Float,
    accentColor: Color,
    trackColor: Color,
    icon: ImageVector,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(22.dp),
        color = MaterialTheme.colorScheme.surfaceContainer,
        tonalElevation = 2.dp,
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = accentColor,
                    modifier = Modifier.size(16.dp)
                )
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Spacer(modifier = Modifier.height(12.dp))
            RadialProgressRing(
                progress = progress,
                color = accentColor,
                trackColor = trackColor,
                size = 92.dp,
                strokeWidth = 9.dp
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = valueText,
                        style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "${(progress.coerceIn(0f, 1f) * 100).toInt()}%",
                        style = MaterialTheme.typography.labelSmall,
                        color = accentColor
                    )
                }
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1
            )
        }
    }
}

@Composable
private fun MiniStatCard(
    label: String,
    value: String,
    icon: ImageVector,
    tint: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surfaceContainer,
        tonalElevation = 1.dp,
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(vertical = 12.dp, horizontal = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = tint,
                modifier = Modifier.size(18.dp)
            )
            Text(
                text = value,
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1
            )
        }
    }
}

@Composable
private fun AthkarQuickArtCard(
    title: String,
    arabicTitle: String,
    countText: String,
    imageRes: Int,
    icon: ImageVector,
    overlayColor: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        shape = RoundedCornerShape(22.dp),
        modifier = modifier
            .height(142.dp)
            .clickable(onClick = onClick)
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            Image(
                painter = painterResource(id = imageRes),
                contentDescription = title,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                overlayColor.copy(alpha = 0.25f),
                                overlayColor.copy(alpha = 0.90f)
                            )
                        )
                    )
            )
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(14.dp),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Box(
                    modifier = Modifier
                        .size(30.dp)
                        .clip(CircleShape)
                        .background(Color(0x38FFFFFF)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = Color(0xFFFFFDF8),
                        modifier = Modifier.size(17.dp)
                    )
                }
                Column {
                    Text(
                        text = arabicTitle,
                        fontFamily = AmiriFontFamily,
                        style = MaterialTheme.typography.titleLarge,
                        color = Color(0xFFFDF3DC)
                    )
                    Text(
                        text = "$title · $countText",
                        style = MaterialTheme.typography.labelSmall,
                        color = Color(0xE6FAF6EE)
                    )
                }
            }
        }
    }
}
