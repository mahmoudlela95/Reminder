package com.example.ui.screens

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Bedtime
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.SelfImprovement
import androidx.compose.material.icons.rounded.WbSunny
import androidx.compose.material3.Card
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.model.AthkarCategory
import com.example.data.seed.AthkarSeedData
import com.example.ui.components.RadialProgressRing
import com.example.ui.i18n.AppLanguage
import com.example.ui.i18n.LocalAppStrings
import com.example.ui.theme.AmiriFontFamily

@Composable
fun AthkarScreen(
    todayThikrCounts: Map<String, Int>,
    hapticsEnabled: Boolean,
    onOpenCategory: (String) -> Unit,
    onQuickTasbihTap: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val s = LocalAppStrings.current
    val haptics = LocalHapticFeedback.current
    var tasbihCount by remember { mutableIntStateOf(0) }
    var tasbihTarget by remember { mutableIntStateOf(33) }
    var tasbihPhraseIndex by remember { mutableIntStateOf(0) }
    var pulseTrigger by remember { mutableStateOf(false) }

    val phrases = remember {
        listOf(
            Triple("سُبْحَانَ اللَّهِ", "SubhanAllah", "Glory be to Allah"),
            Triple("الْحَمْدُ لِلَّهِ", "Alhamdulillah", "All praise is due to Allah"),
            Triple("اللَّهُ أَكْبَرُ", "Allahu Akbar", "Allah is the Greatest"),
            Triple("أَسْتَغْفِرُ اللَّهَ", "Astaghfirullah", "I seek Allah's forgiveness")
        )
    }

    val scale by animateFloatAsState(
        targetValue = if (pulseTrigger) 0.94f else 1f,
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        finishedListener = { pulseTrigger = false },
        label = "tasbih_scale"
    )

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Text(
                text = s.athkarScreenTitle,
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.onBackground
            )
            Text(
                text = s.athkarScreenSubtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        // Interactive Tasbih Counter Card
        item {
            val currentPhrase = phrases[tasbihPhraseIndex]
            Surface(
                shape = RoundedCornerShape(26.dp),
                color = MaterialTheme.colorScheme.surfaceContainer,
                tonalElevation = 3.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = s.digitalTasbih,
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        IconButton(
                            onClick = { tasbihCount = 0 },
                            modifier = Modifier.testTag("tasbih_reset_button")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Refresh,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    Row(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        listOf(33, 99, 100).forEach { target ->
                            FilterChip(
                                selected = tasbihTarget == target,
                                onClick = { tasbihTarget = target },
                                label = { Text("$target") },
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    Box(
                        modifier = Modifier
                            .scale(scale)
                            .clip(CircleShape)
                            .clickable(
                                interactionSource = remember { MutableInteractionSource() },
                                indication = null
                            ) {
                                pulseTrigger = true
                                tasbihCount += 1
                                if (hapticsEnabled) {
                                    haptics.performHapticFeedback(
                                        if (tasbihCount % tasbihTarget == 0) HapticFeedbackType.LongPress
                                        else HapticFeedbackType.TextHandleMove
                                    )
                                }
                                onQuickTasbihTap("tasbih_$tasbihPhraseIndex")
                            }
                            .testTag("tasbih_tap_circle"),
                        contentAlignment = Alignment.Center
                    ) {
                        RadialProgressRing(
                            progress = (tasbihCount % tasbihTarget).let { rem ->
                                if (tasbihCount > 0 && rem == 0) 1f else rem.toFloat() / tasbihTarget
                            },
                            color = MaterialTheme.colorScheme.secondary,
                            trackColor = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.6f),
                            size = 152.dp,
                            strokeWidth = 10.dp
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(
                                    text = currentPhrase.first,
                                    fontFamily = AmiriFontFamily,
                                    style = MaterialTheme.typography.titleLarge,
                                    color = MaterialTheme.colorScheme.primary
                                )
                                Text(
                                    text = "$tasbihCount",
                                    style = MaterialTheme.typography.displayLarge.copy(fontWeight = FontWeight.Bold),
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = s.tapToCount,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))
                    if (s.language == AppLanguage.ENGLISH) {
                        Text(
                            text = "${currentPhrase.second} — ${currentPhrase.third}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        phrases.forEachIndexed { idx, p ->
                            FilterChip(
                                selected = tasbihPhraseIndex == idx,
                                onClick = { tasbihPhraseIndex = idx },
                                label = {
                                    Text(
                                        text = if (s.language == AppLanguage.ARABIC) p.first else p.second,
                                        maxLines = 1,
                                        style = MaterialTheme.typography.labelSmall
                                    )
                                }
                            )
                        }
                    }
                }
            }
        }

        item {
            Text(
                text = s.collectionsTitle,
                style = MaterialTheme.typography.headlineSmall,
                color = MaterialTheme.colorScheme.onBackground
            )
        }

        items(AthkarSeedData.categories, key = { it.id }) { category ->
            val loggedToday = category.items.sumOf { todayThikrCounts[it.id] ?: 0 }
            AthkarCategoryCard(
                category = category,
                completedToday = loggedToday,
                onClick = { onOpenCategory(category.id) }
            )
        }

        item { Spacer(modifier = Modifier.height(12.dp)) }
    }
}

@Composable
private fun AthkarCategoryCard(
    category: AthkarCategory,
    completedToday: Int,
    onClick: () -> Unit
) {
    val s = LocalAppStrings.current
    val bgImage = when (category.id) {
        "morning" -> R.drawable.img_athkar_morning
        "evening" -> R.drawable.img_athkar_evening
        else -> null
    }
    val icon = when (category.id) {
        "morning" -> Icons.Rounded.WbSunny
        "evening" -> Icons.Rounded.DarkMode
        "after_prayer" -> Icons.Rounded.SelfImprovement
        "sleep" -> Icons.Rounded.Bedtime
        else -> Icons.Rounded.AutoAwesome
    }
    val progress = if (category.targetTotal > 0) {
        (completedToday.toFloat() / category.targetTotal).coerceIn(0f, 1f)
    } else 0f
    val localizedTitle = s.categoryTitle(category.id, category.title)
    val localizedSubtitle = s.categorySubtitle(category.id, category.subtitle)

    if (bgImage != null) {
        Card(
            shape = RoundedCornerShape(22.dp),
            modifier = Modifier
                .fillMaxWidth()
                .height(122.dp)
                .clickable(onClick = onClick)
                .testTag("athkar_category_${category.id}")
        ) {
            Box(modifier = Modifier.fillMaxSize()) {
                Image(
                    painter = painterResource(id = bgImage),
                    contentDescription = localizedTitle,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.horizontalGradient(
                                if (s.language.isRtl) {
                                    listOf(Color(0x380E2E24), Color(0x990E2E24), Color(0xDE0E2E24))
                                } else {
                                    listOf(Color(0xDE0E2E24), Color(0x990E2E24), Color(0x380E2E24))
                                }
                            )
                        )
                )
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(18.dp),
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = category.arabicTitle,
                                fontFamily = AmiriFontFamily,
                                style = MaterialTheme.typography.headlineSmall,
                                color = Color(0xFFFDF0D0)
                            )
                            Text(
                                text = "$localizedTitle · ${s.adhkarItemsCount(category.items.size)}",
                                style = MaterialTheme.typography.bodySmall,
                                color = Color(0xE6FAF6EE)
                            )
                        }
                        Icon(
                            imageVector = icon,
                            contentDescription = null,
                            tint = Color(0xFFFDF0D0),
                            modifier = Modifier.size(28.dp)
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        LinearProgressIndicator(
                            progress = { progress },
                            modifier = Modifier
                                .weight(1f)
                                .height(6.dp)
                                .clip(RoundedCornerShape(50)),
                            color = Color(0xFFE5BD6E),
                            trackColor = Color(0x40FFFFFF)
                        )
                        Text(
                            text = "$completedToday / ${category.targetTotal}",
                            style = MaterialTheme.typography.labelSmall,
                            color = Color(0xFFFDF0D0)
                        )
                    }
                }
            }
        }
    } else {
        Surface(
            shape = RoundedCornerShape(22.dp),
            color = MaterialTheme.colorScheme.surfaceContainer,
            tonalElevation = 2.dp,
            modifier = Modifier
                .fillMaxWidth()
                .clickable(onClick = onClick)
                .testTag("athkar_category_${category.id}")
        ) {
            Row(
                modifier = Modifier.padding(18.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.primaryContainer),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                }
                Spacer(modifier = Modifier.width(14.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = localizedTitle,
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        if (s.language == AppLanguage.ENGLISH) {
                            Text(
                                text = category.arabicTitle,
                                fontFamily = AmiriFontFamily,
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                    Text(
                        text = localizedSubtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        LinearProgressIndicator(
                            progress = { progress },
                            modifier = Modifier
                                .weight(1f)
                                .height(6.dp)
                                .clip(RoundedCornerShape(50)),
                            color = MaterialTheme.colorScheme.primary,
                            trackColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f)
                        )
                        Text(
                            text = "$completedToday / ${category.targetTotal}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }
}
