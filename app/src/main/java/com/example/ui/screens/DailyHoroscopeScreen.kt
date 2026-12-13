package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CompassCalibration
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.HealthAndSafety
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.SelfImprovement
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.WbSunny
import androidx.compose.material.icons.filled.Work
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.engine.DailyHoroscopeEngine
import com.example.engine.DailyHoroscopePillar
import com.example.engine.RashiInfo
import com.example.engine.VedicAstrologyEngine
import com.example.localization.LocalAppStrings
import com.example.ui.components.GoldSectionHeader
import com.example.ui.components.MethodologyDisclosureCard
import com.example.ui.components.RoyalBannerCard
import com.example.ui.components.SanctuaryCard
import com.example.ui.components.StatusPill
import com.example.ui.components.YogTopBar
import com.example.ui.theme.LuminousGold
import com.example.ui.theme.SacredSaffron
import com.example.ui.theme.TempleGold
import com.example.ui.theme.VastuEmerald

/** Screen 21: Daily Horoscope (Dainik Rashifal & Live Vedic Panchang) */
@Composable
fun DailyHoroscopeScreen(
    userMoonRashi: RashiInfo?,
    onBack: () -> Unit,
    onExploreProducts: () -> Unit,
    onExploreServices: () -> Unit
) {
    val strings = LocalAppStrings.current
    val defaultIndex = userMoonRashi?.index ?: 0
    var selectedRashiIndex by remember(defaultIndex) { mutableIntStateOf(defaultIndex) }
    var selectedDayOffset by remember { mutableIntStateOf(0) } // -1 Yesterday, 0 Today, 1 Tomorrow

    val selectedRashi = VedicAstrologyEngine.rashis[selectedRashiIndex]
    val reading = remember(selectedRashiIndex, selectedDayOffset) {
        DailyHoroscopeEngine.generateForRashi(selectedRashi, selectedDayOffset)
    }

    Scaffold(
        topBar = {
            YogTopBar(
                title = strings.dailyHoroscope,
                subtitle = "${reading.dateLabel} · ${reading.tithiName}",
                onBack = onBack
            )
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Day Selector: Yesterday | Today | Tomorrow
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    val dayOptions = listOf(
                        -1 to "Yesterday",
                        0 to "Today",
                        1 to "Tomorrow"
                    )
                    dayOptions.forEach { (offset, label) ->
                        FilterChip(
                            selected = selectedDayOffset == offset,
                            onClick = { selectedDayOffset = offset },
                            label = {
                                Text(
                                    text = label,
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = if (selectedDayOffset == offset) FontWeight.Bold else FontWeight.Medium
                                )
                            },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("horoscope_day_${label.lowercase()}")
                        )
                    }
                }
            }

            // 12 Vedic Rashis Horizontal Strip
            item {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Select Moon Sign (Rashi)",
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        if (userMoonRashi != null && selectedRashiIndex != userMoonRashi.index) {
                            Text(
                                text = "Reset to ${userMoonRashi.sanskritName}",
                                style = MaterialTheme.typography.labelMedium,
                                color = TempleGold,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier
                                    .clickable { selectedRashiIndex = userMoonRashi.index }
                                    .padding(horizontal = 4.dp, vertical = 2.dp)
                                    .testTag("horoscope_reset_my_rashi")
                            )
                        }
                    }

                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(VedicAstrologyEngine.rashis, key = { it.index }) { rashi ->
                            val isSelected = rashi.index == selectedRashiIndex
                            val isUserRashi = userMoonRashi?.index == rashi.index
                            Surface(
                                modifier = Modifier
                                    .clickable { selectedRashiIndex = rashi.index }
                                    .testTag("horoscope_rashi_${rashi.sanskritName.lowercase()}"),
                                shape = RoundedCornerShape(14.dp),
                                color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surface,
                                border = BorderStroke(
                                    width = if (isSelected) 1.5.dp else 1.dp,
                                    color = if (isSelected) LuminousGold else MaterialTheme.colorScheme.outlineVariant
                                )
                            ) {
                                Column(
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        if (isUserRashi) {
                                            Icon(
                                                imageVector = Icons.Default.Star,
                                                contentDescription = "Your Moon Rashi",
                                                tint = if (isSelected) LuminousGold else TempleGold,
                                                modifier = Modifier.size(13.dp)
                                            )
                                            Spacer(Modifier.width(3.dp))
                                        }
                                        Text(
                                            text = rashi.sanskritName,
                                            style = MaterialTheme.typography.titleSmall,
                                            fontWeight = FontWeight.Bold,
                                            color = if (isSelected) Color.White else MaterialTheme.colorScheme.onSurface
                                        )
                                    }
                                    Text(
                                        text = rashi.englishName,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = if (isSelected) LuminousGold else MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Celestial Daily Hero Banner
            item {
                RoyalBannerCard {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.Top
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Default.WbSunny,
                                    contentDescription = null,
                                    tint = LuminousGold,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(Modifier.width(6.dp))
                                Text(
                                    text = "${reading.rashi.sanskritName} (${reading.rashi.englishName})",
                                    style = MaterialTheme.typography.headlineSmall,
                                    color = LuminousGold
                                )
                            }
                            Spacer(Modifier.height(4.dp))
                            Text(
                                text = "Lord: ${reading.rashi.lord} · ${reading.rashi.element} Element",
                                style = MaterialTheme.typography.labelSmall,
                                color = Color(0xFFD6CEE6)
                            )
                        }
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = LuminousGold
                        ) {
                            Column(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text(
                                    text = "${reading.overallScorePercent}%",
                                    style = MaterialTheme.typography.titleLarge,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFF1A1300)
                                )
                                Text(
                                    text = "Energy",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Color(0xFF2B2005)
                                )
                            }
                        }
                    }

                    Spacer(Modifier.height(12.dp))
                    StatusPill(
                        text = reading.transitPhaseLabel,
                        containerColor = Color.White.copy(alpha = 0.14f),
                        contentColor = LuminousGold
                    )
                    Spacer(Modifier.height(12.dp))
                    Text(
                        text = reading.headline,
                        style = MaterialTheme.typography.titleMedium,
                        color = Color.White,
                        fontWeight = FontWeight.SemiBold
                    )
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = reading.overview,
                        style = MaterialTheme.typography.bodyMedium,
                        color = Color(0xFFEBE4F5)
                    )
                    Spacer(Modifier.height(14.dp))
                    HorizontalDivider(color = Color.White.copy(alpha = 0.16f))
                    Spacer(Modifier.height(10.dp))
                    Text(
                        text = "Panchang: ${reading.pakshaName} ${reading.tithiName} · Gochar Moon in ${reading.transitMoonRashi.sanskritName} (${reading.transitNakshatra}) · ${reading.weekdayLord}",
                        style = MaterialTheme.typography.labelSmall,
                        color = Color(0xFFD6CEE6)
                    )
                }
            }

            // Lucky Essentials Grid
            item {
                GoldSectionHeader(
                    title = "Daily Auspicious Alignments",
                    subtitle = "Color, Number, Vastu Direction & Muhurta Window"
                )
            }

            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        LuckyMetricCard(
                            label = "Lucky Color",
                            value = reading.luckyColorName,
                            colorSwatch = Color(reading.luckyColorHex),
                            modifier = Modifier.weight(1f)
                        )
                        LuckyMetricCard(
                            label = "Lucky Number",
                            value = reading.luckyNumber.toString(),
                            icon = Icons.Default.AutoAwesome,
                            modifier = Modifier.weight(1f)
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        LuckyMetricCard(
                            label = "Favorable Zone",
                            value = reading.luckyDirection,
                            icon = Icons.Default.CompassCalibration,
                            modifier = Modifier.weight(1f)
                        )
                        LuckyMetricCard(
                            label = "Auspicious Time",
                            value = reading.auspiciousWindow,
                            icon = Icons.Default.Schedule,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }

            // 4 Daily Pillar Readings
            item {
                GoldSectionHeader(
                    title = "Life Domain Breakdown",
                    subtitle = "Practical Vedic Gochar guidance for ${reading.dateLabel}"
                )
            }

            item {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    HoroscopePillarCard(reading.careerPillar, Icons.Default.Work, TempleGold)
                    HoroscopePillarCard(reading.financePillar, Icons.Default.AccountBalanceWallet, VastuEmerald)
                    HoroscopePillarCard(reading.healthPillar, Icons.Default.HealthAndSafety, SacredSaffron)
                    HoroscopePillarCard(reading.harmonyPillar, Icons.Default.Favorite, MaterialTheme.colorScheme.primary)
                }
            }

            // YogVaaibhav Small Correction & Mantra Card
            item {
                SanctuaryCard(borderColor = TempleGold.copy(alpha = 0.6f)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.SelfImprovement,
                            contentDescription = null,
                            tint = TempleGold
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = "Today's Small Correction (YogVaaibhav Tip)",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Spacer(Modifier.height(8.dp))
                    Text(
                        text = reading.smallCorrectionTip,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Spacer(Modifier.height(10.dp))
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f)
                    ) {
                        Text(
                            text = "Daily Resonance Mantra: ${reading.recommendedMantra}",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                        )
                    }
                    Spacer(Modifier.height(14.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        OutlinedButton(
                            onClick = onExploreProducts,
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("horoscope_explore_products_button")
                        ) {
                            Text("Remedies", maxLines = 1, overflow = TextOverflow.Ellipsis)
                        }
                        Button(
                            onClick = onExploreServices,
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("horoscope_book_consult_button")
                        ) {
                            Text("Consultancy", maxLines = 1, overflow = TextOverflow.Ellipsis)
                        }
                    }
                }
            }

            item { MethodologyDisclosureCard() }
        }
    }
}

@Composable
private fun LuckyMetricCard(
    label: String,
    value: String,
    modifier: Modifier = Modifier,
    colorSwatch: Color? = null,
    icon: ImageVector? = null
) {
    SanctuaryCard(modifier = modifier) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(Modifier.height(6.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            if (colorSwatch != null) {
                Box(
                    modifier = Modifier
                        .size(16.dp)
                        .clip(CircleShape)
                        .background(colorSwatch)
                )
                Spacer(Modifier.width(8.dp))
            } else if (icon != null) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = TempleGold,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(Modifier.width(6.dp))
            }
            Text(
                text = value,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun HoroscopePillarCard(
    pillar: DailyHoroscopePillar,
    icon: ImageVector,
    accent: Color
) {
    SanctuaryCard {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = accent,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(Modifier.width(8.dp))
                Text(
                    text = pillar.title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold
                )
            }
            StatusPill(
                text = "${pillar.scorePercent}%",
                containerColor = accent.copy(alpha = 0.14f),
                contentColor = accent
            )
        }
        Spacer(Modifier.height(8.dp))
        LinearProgressIndicator(
            progress = { pillar.scorePercent / 100f },
            color = accent,
            trackColor = accent.copy(alpha = 0.16f),
            modifier = Modifier
                .fillMaxWidth()
                .height(6.dp)
                .clip(RoundedCornerShape(999.dp))
        )
        Spacer(Modifier.height(10.dp))
        Text(
            text = pillar.guidance,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}
