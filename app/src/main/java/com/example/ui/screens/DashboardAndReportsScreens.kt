package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.CompassCalibration
import androidx.compose.material.icons.filled.GridOn
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.WbSunny
import androidx.compose.material.icons.filled.Work
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.engine.DailyHoroscopeEngine
import com.example.engine.FullYogVaaibhavReport
import com.example.engine.VedicAstrologyEngine
import com.example.localization.LocalAppStrings
import com.example.model.CatalogDefaults
import com.example.model.CatalogProduct
import com.example.model.GuidanceConfig
import com.example.ui.components.ElementalBalanceSection
import com.example.ui.components.GoldSectionHeader
import com.example.ui.components.LoShuGridView
import com.example.ui.components.MethodologyDisclosureCard
import com.example.ui.components.NorthIndianKundliChart
import com.example.ui.components.RoyalBannerCard
import com.example.ui.components.SanctuaryCard
import com.example.ui.components.StatusPill
import com.example.ui.components.SuitabilityGaugeCard
import com.example.ui.components.YogTopBar
import com.example.ui.components.formatInr
import com.example.ui.theme.LuminousGold
import com.example.ui.theme.SacredSaffron
import com.example.ui.theme.TempleGold
import com.example.ui.theme.VastuEmerald

/** Screen 6: Personal Dashboard */
@Composable
fun PersonalDashboardScreen(
    report: FullYogVaaibhavReport?,
    guidanceConfig: GuidanceConfig,
    products: List<CatalogProduct>,
    cartCount: Int,
    onOpenBirthDetails: () -> Unit,
    onOpenVedicChart: () -> Unit,
    onOpenNumerology: () -> Unit,
    onOpenDnaVastu: () -> Unit,
    onOpenCareer: () -> Unit,
    onOpenProblemSolution: () -> Unit,
    onOpenDailyHoroscope: () -> Unit,
    onOpenProductDetail: (String) -> Unit,
    onOpenCart: () -> Unit,
    onDownloadPdf: () -> Unit
) {
    val strings = LocalAppStrings.current

    Column(modifier = Modifier.fillMaxSize()) {
        YogTopBar(
            title = strings.appName,
            subtitle = strings.tagline,
            showBrandLogo = true,
            cartCount = cartCount,
            onCartClick = onOpenCart
        )

        if (report == null) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(24.dp),
                contentAlignment = Alignment.Center
            ) {
                SanctuaryCard {
                    Text("Complete Your Birth Profile", style = MaterialTheme.typography.headlineSmall)
                    Spacer(Modifier.height(8.dp))
                    Text(
                        "Enter your exact date, time, and city of birth to unlock automatic Vedic Kundli, Lo Shu Numerology, DNA Vastu, and Career Guidance reports.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(Modifier.height(16.dp))
                    Button(
                        onClick = onOpenBirthDetails,
                        modifier = Modifier.fillMaxWidth().testTag("dashboard_setup_birth_button")
                    ) {
                        Text(strings.birthDetailsTitle)
                    }
                }
            }
            return
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            if (guidanceConfig.announcementBanner.isNotBlank()) {
                item {
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = MaterialTheme.colorScheme.secondaryContainer,
                        border = BorderStroke(1.dp, SacredSaffron.copy(alpha = 0.4f))
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Default.AutoAwesome, contentDescription = null, tint = SacredSaffron)
                            Spacer(Modifier.width(10.dp))
                            Text(
                                text = guidanceConfig.announcementBanner,
                                style = MaterialTheme.typography.bodySmall,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.onSecondaryContainer
                            )
                        }
                    }
                }
            }

            item {
                RoyalBannerCard {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Namaste, ${report.fullName}",
                                style = MaterialTheme.typography.headlineMedium,
                                color = Color.White,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "${report.birthDate} · ${report.birthTime} · ${report.birthCity}",
                                style = MaterialTheme.typography.labelSmall,
                                color = Color(0xFFD6CEE6)
                            )
                        }
                        StatusPill(
                            text = report.dnaVastu.archetypeTitle.substringBefore(" "),
                            containerColor = LuminousGold,
                            contentColor = Color(0xFF1A1300)
                        )
                    }
                    Spacer(Modifier.height(16.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        HeroMetricTile(strings.lagnaLabel, report.vedic.lagnaRashi.sanskritName, Modifier.weight(1f))
                        HeroMetricTile(strings.rashiLabel, report.vedic.moonRashi.sanskritName, Modifier.weight(1f))
                        HeroMetricTile(strings.nakshatraLabel, report.vedic.moonNakshatra, Modifier.weight(1f))
                    }
                    Spacer(Modifier.height(10.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        HeroMetricTile(strings.birthNumberLabel, report.numerology.birthNumber.toString(), Modifier.weight(1f))
                        HeroMetricTile(strings.destinyNumberLabel, report.numerology.destinyNumber.toString(), Modifier.weight(1f))
                        HeroMetricTile(strings.nameNumberLabel, report.numerology.nameNumber.toString(), Modifier.weight(1f))
                    }
                    Spacer(Modifier.height(16.dp))
                    Button(
                        onClick = onDownloadPdf,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = LuminousGold,
                            contentColor = Color(0xFF1F1604)
                        ),
                        modifier = Modifier.fillMaxWidth().testTag("dashboard_download_pdf_button")
                    ) {
                        Icon(Icons.Default.PictureAsPdf, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text(strings.downloadPdf, fontWeight = FontWeight.Bold)
                    }
                }
            }

            item {
                val todayReading = remember(report.vedic.moonRashi.index) {
                    DailyHoroscopeEngine.generateForRashi(report.vedic.moonRashi, dayOffset = 0)
                }
                SanctuaryCard(
                    onClick = onOpenDailyHoroscope,
                    borderColor = TempleGold.copy(alpha = 0.65f),
                    modifier = Modifier.testTag("dashboard_daily_horoscope_card")
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                            Icon(
                                imageVector = Icons.Default.WbSunny,
                                contentDescription = null,
                                tint = TempleGold,
                                modifier = Modifier.size(22.dp)
                            )
                            Spacer(Modifier.width(8.dp))
                            Column {
                                Text(
                                    text = "${strings.dailyHoroscope} · ${todayReading.rashi.sanskritName}",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "${todayReading.dateLabel} · ${todayReading.tithiName}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                        StatusPill(
                            text = "${todayReading.overallScorePercent}% Energy",
                            containerColor = MaterialTheme.colorScheme.tertiaryContainer,
                            contentColor = MaterialTheme.colorScheme.onTertiaryContainer
                        )
                    }
                    Spacer(Modifier.height(10.dp))
                    Text(
                        text = todayReading.headline,
                        style = MaterialTheme.typography.titleSmall,
                        color = TempleGold,
                        fontWeight = FontWeight.SemiBold
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = todayReading.overview,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(Modifier.height(10.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Lucky: ${todayReading.luckyColorName} · #${todayReading.luckyNumber}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = "All 12 Rashis",
                                style = MaterialTheme.typography.labelMedium,
                                color = TempleGold,
                                fontWeight = FontWeight.Bold
                            )
                            Spacer(Modifier.width(4.dp))
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                                contentDescription = "Open daily horoscope",
                                tint = TempleGold,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                }
            }

            item {
                GoldSectionHeader(
                    title = "Automatic Guidance Reports",
                    subtitle = "Computed with ${report.vedic.ayanamsaName} & ${report.numerology.systemUsed}"
                )
            }

            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                        ReportNavTile(
                            title = strings.vedicBirthChart,
                            subtitle = "Kundli · ${report.vedic.currentMahadasha.planet} Dasha",
                            icon = Icons.Default.AutoAwesome,
                            tag = "tile_vedic_chart",
                            onClick = onOpenVedicChart,
                            modifier = Modifier.weight(1f)
                        )
                        ReportNavTile(
                            title = strings.numerologyChart,
                            subtitle = "Lo Shu · Missing ${report.numerology.missingNumbers.take(3).joinToString(",")}",
                            icon = Icons.Default.GridOn,
                            tag = "tile_numerology_chart",
                            onClick = onOpenNumerology,
                            modifier = Modifier.weight(1f)
                        )
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                        ReportNavTile(
                            title = strings.dnaVastuAnalysis,
                            subtitle = "Zone: ${report.dnaVastu.favorableDirection}",
                            icon = Icons.Default.CompassCalibration,
                            tag = "tile_dna_vastu",
                            onClick = onOpenDnaVastu,
                            modifier = Modifier.weight(1f)
                        )
                        ReportNavTile(
                            title = strings.careerGuidance,
                            subtitle = "${report.career.primaryPathLabel.substringBefore(" ")} (${maxOf(report.career.jobSuitabilityPercent, report.career.businessSuitabilityPercent, report.career.selfEmploymentPercent)}%)",
                            icon = Icons.Default.Work,
                            tag = "tile_career_guidance",
                            onClick = onOpenCareer,
                            modifier = Modifier.weight(1f)
                        )
                    }
                    SanctuaryCard(
                        onClick = onOpenProblemSolution,
                        modifier = Modifier.testTag("tile_problem_solution")
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                                Icon(Icons.Default.Build, contentDescription = null, tint = SacredSaffron)
                                Spacer(Modifier.width(12.dp))
                                Column {
                                    Text(strings.problemSolution, style = MaterialTheme.typography.titleMedium)
                                    Text(
                                        "${report.dnaVastu.problemSolutions.size} personalized non-demolition corrections mapped to your chart",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                            Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = "Open")
                        }
                    }
                }
            }

            item {
                GoldSectionHeader(
                    title = strings.recommendedProducts,
                    subtitle = "Aligned to your Lo Shu & DNA Vastu frequencies"
                )
            }

            item {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    items(report.recommendedProducts) { rec ->
                        val product = products.firstOrNull { it.code.equals(rec.productCode, ignoreCase = true) }
                        if (product != null) {
                            SanctuaryCard(
                                modifier = Modifier
                                    .width(220.dp)
                                    .testTag("dashboard_rec_${product.code.lowercase()}"),
                                onClick = { onOpenProductDetail(product.code) }
                            ) {
                                Image(
                                    painter = painterResource(CatalogDefaults.productDrawableFor(product.code)),
                                    contentDescription = product.name,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(116.dp)
                                        .clip(RoundedCornerShape(12.dp)),
                                    contentScale = ContentScale.Crop
                                )
                                Spacer(Modifier.height(10.dp))
                                StatusPill(text = rec.priorityLabel)
                                Spacer(Modifier.height(6.dp))
                                Text(product.name, style = MaterialTheme.typography.titleMedium, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                Text(
                                    formatInr(product.priceInr),
                                    style = MaterialTheme.typography.titleSmall,
                                    color = TempleGold,
                                    fontWeight = FontWeight.Bold
                                )
                                Spacer(Modifier.height(4.dp))
                                Text(
                                    rec.personalizedReason,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }
            }

            item { MethodologyDisclosureCard() }
        }
    }
}

@Composable
private fun HeroMetricTile(label: String, value: String, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .background(Color.White.copy(alpha = 0.09f))
            .padding(horizontal = 10.dp, vertical = 8.dp)
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = Color(0xFFD5CBE6),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Spacer(Modifier.height(2.dp))
        Text(
            text = value,
            style = MaterialTheme.typography.titleSmall,
            color = LuminousGold,
            fontWeight = FontWeight.Bold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun ReportNavTile(
    title: String,
    subtitle: String,
    icon: ImageVector,
    tag: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    SanctuaryCard(modifier = modifier.testTag(tag), onClick = onClick) {
        Icon(icon, contentDescription = null, tint = TempleGold, modifier = Modifier.size(24.dp))
        Spacer(Modifier.height(10.dp))
        Text(title, style = MaterialTheme.typography.titleSmall, maxLines = 2, overflow = TextOverflow.Ellipsis)
        Spacer(Modifier.height(4.dp))
        Text(
            subtitle,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis
        )
    }
}

/** Screen 7: Vedic Birth Chart */
@Composable
fun VedicBirthChartScreen(
    report: FullYogVaaibhavReport,
    onBack: () -> Unit,
    onDownloadPdf: () -> Unit
) {
    val strings = LocalAppStrings.current
    val vedic = report.vedic

    Scaffold(
        topBar = {
            YogTopBar(
                title = strings.vedicBirthChart,
                subtitle = "${vedic.ayanamsaName} · JD ${"%.2f".format(vedic.julianDay)}",
                onBack = onBack
            )
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(padding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                RoyalBannerCard {
                    Text("Lagna Kundli & Panchang Core", style = MaterialTheme.typography.titleMedium, color = LuminousGold)
                    Spacer(Modifier.height(10.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                        HeroMetricTile("Ascendant", "${vedic.lagnaRashi.sanskritName} (${VedicAstrologyEngine.formatDegree(vedic.lagnaDegree)})", Modifier.weight(1f))
                        HeroMetricTile("Moon Rashi", vedic.moonRashi.sanskritName, Modifier.weight(1f))
                    }
                    Spacer(Modifier.height(8.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                        HeroMetricTile("Nakshatra", "${vedic.moonNakshatra} · Pada ${vedic.moonNakshatraPada}", Modifier.weight(1f))
                        HeroMetricTile("Active Dasha", "${vedic.currentMahadasha.planet} (${vedic.currentMahadasha.startYear}–${vedic.currentMahadasha.endYear})", Modifier.weight(1f))
                    }
                }
            }

            item {
                GoldSectionHeader("North Indian Lagna Kundli", "12-House Sidereal Placement")
                Spacer(Modifier.height(10.dp))
                NorthIndianKundliChart(report = vedic)
            }

            item {
                GoldSectionHeader("Planetary Positions (Navagraha)", "Sidereal degrees, Nakshatra, House & Dignity")
                Spacer(Modifier.height(10.dp))
                SanctuaryCard {
                    vedic.planets.forEachIndexed { idx, p ->
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1.2f)) {
                                Text(
                                    text = "${p.name} (${p.sanskritName})" + if (p.isRetrograde) " ℞" else "",
                                    style = MaterialTheme.typography.titleSmall
                                )
                                Text(
                                    text = "${p.nakshatra} · Pada ${p.pada}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Column(horizontalAlignment = Alignment.End, modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "${p.rashi.sanskritName} ${VedicAstrologyEngine.formatDegree(p.degreeInSign)}",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "House ${p.houseNumber} · ${p.dignity}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = TempleGold
                                )
                            }
                        }
                        if (idx < vedic.planets.lastIndex) HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                    }
                }
            }

            item {
                GoldSectionHeader("Vimshottari Mahadasha Timeline", "120-Year Planetary Cycle from Moon Nakshatra")
            }

            items(vedic.dashas) { dasha ->
                SanctuaryCard(
                    containerColor = if (dasha.isCurrent) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f)
                    else MaterialTheme.colorScheme.surface,
                    borderColor = if (dasha.isCurrent) TempleGold else MaterialTheme.colorScheme.outlineVariant
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("${dasha.planet} Mahadasha", style = MaterialTheme.typography.titleMedium)
                        StatusPill(
                            text = if (dasha.isCurrent) "ACTIVE · ${dasha.startYear}–${dasha.endYear}" else "${dasha.startYear}–${dasha.endYear}",
                            containerColor = if (dasha.isCurrent) TempleGold else MaterialTheme.colorScheme.surfaceVariant,
                            contentColor = if (dasha.isCurrent) Color.White else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Spacer(Modifier.height(4.dp))
                    Text(dasha.theme, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }

            item {
                GoldSectionHeader("12-House (Bhava) Analysis")
            }

            items(vedic.houses) { h ->
                SanctuaryCard {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("House ${h.houseNumber} · ${h.bhavaName}", style = MaterialTheme.typography.titleSmall)
                        StatusPill(text = h.rashi.sanskritName)
                    }
                    Spacer(Modifier.height(4.dp))
                    Text(h.lifeDomain, style = MaterialTheme.typography.labelMedium, color = TempleGold)
                    Spacer(Modifier.height(4.dp))
                    Text(h.interpretation, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }

            item {
                OutlinedButton(onClick = onDownloadPdf, modifier = Modifier.fillMaxWidth()) {
                    Icon(Icons.Default.PictureAsPdf, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text(strings.downloadPdf)
                }
            }
            item { MethodologyDisclosureCard() }
        }
    }
}

/** Screen 8: Numerology Chart */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun NumerologyChartScreen(
    report: FullYogVaaibhavReport,
    onBack: () -> Unit
) {
    val strings = LocalAppStrings.current
    val num = report.numerology

    Scaffold(
        topBar = {
            YogTopBar(
                title = strings.numerologyChart,
                subtitle = num.systemUsed,
                onBack = onBack
            )
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(padding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                    SuitabilityGaugeCard(strings.birthNumberLabel, num.birthNumber, highlight = true, modifier = Modifier.weight(1f))
                    SuitabilityGaugeCard(strings.destinyNumberLabel, num.destinyNumber, highlight = false, modifier = Modifier.weight(1f))
                    SuitabilityGaugeCard(strings.nameNumberLabel, num.nameNumber, highlight = false, modifier = Modifier.weight(1f))
                }
            }

            item {
                GoldSectionHeader("Lo Shu Sacred Grid", "4-9-2 Mental · 3-5-7 Emotional · 8-1-6 Practical")
                Spacer(Modifier.height(10.dp))
                LoShuGridView(counts = num.loShuCounts)
            }

            item {
                SanctuaryCard {
                    Text("Missing & Repeated Numbers", style = MaterialTheme.typography.titleMedium)
                    Spacer(Modifier.height(10.dp))
                    Text("Missing Numbers", style = MaterialTheme.typography.labelMedium, color = SacredSaffron)
                    Spacer(Modifier.height(6.dp))
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        if (num.missingNumbers.isEmpty()) {
                            StatusPill("Complete Grid — No Missing Digits", MaterialTheme.colorScheme.tertiaryContainer, MaterialTheme.colorScheme.onTertiaryContainer)
                        } else {
                            num.missingNumbers.forEach { d ->
                                StatusPill("Missing $d", MaterialTheme.colorScheme.secondaryContainer, MaterialTheme.colorScheme.onSecondaryContainer)
                            }
                        }
                    }
                    Spacer(Modifier.height(12.dp))
                    Text("Repeated Numbers", style = MaterialTheme.typography.labelMedium, color = VastuEmerald)
                    Spacer(Modifier.height(6.dp))
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        if (num.repeatedNumbers.isEmpty()) {
                            StatusPill("Single Balanced Occurrences")
                        } else {
                            num.repeatedNumbers.forEach { (d, cnt) ->
                                StatusPill("$d repeated ×$cnt")
                            }
                        }
                    }
                }
            }

            item {
                SanctuaryCard {
                    Text("Personal Number Analysis", style = MaterialTheme.typography.titleMedium)
                    Spacer(Modifier.height(8.dp))
                    Text(num.personalNumberSummary, style = MaterialTheme.typography.bodyMedium)
                    Spacer(Modifier.height(10.dp))
                    Text("Birth Number ${num.birthNumber}", style = MaterialTheme.typography.titleSmall, color = TempleGold)
                    Text(num.birthNumberAnalysis, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Spacer(Modifier.height(8.dp))
                    Text("Destiny / Life Path ${num.destinyNumber}", style = MaterialTheme.typography.titleSmall, color = TempleGold)
                    Text(num.destinyNumberAnalysis, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Spacer(Modifier.height(8.dp))
                    Text("Name Vibration ${num.nameNumber} (Compound ${num.nameCompoundTotal})", style = MaterialTheme.typography.titleSmall, color = TempleGold)
                    Text(num.nameHarmonyNote, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }

            item {
                GoldSectionHeader("Planes of Expression")
            }

            items(num.planes) { plane ->
                SanctuaryCard {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text(plane.name, style = MaterialTheme.typography.titleSmall, modifier = Modifier.weight(1f))
                        StatusPill("${plane.completionPercent}%")
                    }
                    Spacer(Modifier.height(4.dp))
                    Text("Digits: ${plane.digits.joinToString(" - ")}", style = MaterialTheme.typography.labelSmall, color = TempleGold)
                    Spacer(Modifier.height(4.dp))
                    Text(plane.insight, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }

            item { MethodologyDisclosureCard() }
        }
    }
}

/** Screen 9: DNA Vastu Analysis */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun DnaVastuScreen(
    report: FullYogVaaibhavReport,
    onBack: () -> Unit,
    onOpenProblemSolution: () -> Unit
) {
    val strings = LocalAppStrings.current
    val vastu = report.dnaVastu

    Scaffold(
        topBar = {
            YogTopBar(title = strings.dnaVastuAnalysis, subtitle = "Small Corrections Big Transformation", onBack = onBack)
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(padding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                RoyalBannerCard {
                    StatusPill("PERSONAL DNA VASTU ARCHETYPE", LuminousGold, Color(0xFF1A1300))
                    Spacer(Modifier.height(10.dp))
                    Text(vastu.archetypeTitle, style = MaterialTheme.typography.headlineMedium, color = Color.White)
                    Spacer(Modifier.height(8.dp))
                    Text(vastu.personalNumberPattern, style = MaterialTheme.typography.bodySmall, color = Color(0xFFDCD4EC))
                    Spacer(Modifier.height(12.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                        HeroMetricTile("Favorable Direction", vastu.favorableDirection, Modifier.weight(1f))
                        HeroMetricTile("Watch Zone", vastu.cautionDirection.take(26), Modifier.weight(1f))
                    }
                }
            }

            item {
                SanctuaryCard {
                    Text("Favorable Color Resonance", style = MaterialTheme.typography.titleMedium)
                    Spacer(Modifier.height(8.dp))
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        vastu.favorableColors.forEach { colorName -> StatusPill(colorName) }
                    }
                    Spacer(Modifier.height(12.dp))
                    Text("Personal Guidance", style = MaterialTheme.typography.titleMedium)
                    Spacer(Modifier.height(4.dp))
                    Text(vastu.personalGuidance, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }

            item {
                SanctuaryCard {
                    Text("Panch-Tattva (5-Element) Zone Balance", style = MaterialTheme.typography.titleMedium)
                    Spacer(Modifier.height(12.dp))
                    ElementalBalanceSection(elements = vastu.elements)
                }
            }

            item {
                SanctuaryCard {
                    Text(strings.strengthsLabel, style = MaterialTheme.typography.titleMedium, color = VastuEmerald)
                    Spacer(Modifier.height(8.dp))
                    vastu.strengths.forEach { s ->
                        Text("• $s", style = MaterialTheme.typography.bodyMedium, modifier = Modifier.padding(bottom = 6.dp))
                    }
                    Spacer(Modifier.height(8.dp))
                    Text(strings.challengesLabel, style = MaterialTheme.typography.titleMedium, color = SacredSaffron)
                    Spacer(Modifier.height(8.dp))
                    vastu.challenges.forEach { c ->
                        Text("• $c", style = MaterialTheme.typography.bodyMedium, modifier = Modifier.padding(bottom = 6.dp))
                    }
                }
            }

            item {
                SanctuaryCard {
                    Text(strings.correctiveActionsLabel, style = MaterialTheme.typography.titleMedium)
                    Spacer(Modifier.height(10.dp))
                    vastu.correctiveActions.forEachIndexed { i, step ->
                        Text("${i + 1}. $step", style = MaterialTheme.typography.bodyMedium, modifier = Modifier.padding(bottom = 8.dp))
                    }
                    Spacer(Modifier.height(8.dp))
                    Button(onClick = onOpenProblemSolution, modifier = Modifier.fillMaxWidth()) {
                        Text(strings.problemSolution)
                    }
                }
            }

            item { MethodologyDisclosureCard() }
        }
    }
}

/** Screen 10: Job vs Business Guidance */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun CareerGuidanceScreen(
    report: FullYogVaaibhavReport,
    onBack: () -> Unit,
    onExploreServices: () -> Unit
) {
    val strings = LocalAppStrings.current
    val career = report.career

    Scaffold(
        topBar = {
            YogTopBar(title = strings.careerGuidance, subtitle = career.primaryPathLabel, onBack = onBack)
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(padding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                    SuitabilityGaugeCard(
                        label = strings.jobSuitability,
                        percent = career.jobSuitabilityPercent,
                        highlight = career.primaryPath == "JOB",
                        modifier = Modifier.weight(1f)
                    )
                    SuitabilityGaugeCard(
                        label = strings.businessSuitability,
                        percent = career.businessSuitabilityPercent,
                        highlight = career.primaryPath == "BUSINESS",
                        modifier = Modifier.weight(1f)
                    )
                    SuitabilityGaugeCard(
                        label = strings.selfEmploymentSuitability,
                        percent = career.selfEmploymentPercent,
                        highlight = career.primaryPath == "SELF_EMPLOYMENT",
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            item {
                SanctuaryCard {
                    StatusPill("PRIMARY PATH: ${career.primaryPathLabel}")
                    Spacer(Modifier.height(10.dp))
                    Text("Practical Career Guidance", style = MaterialTheme.typography.titleMedium)
                    Spacer(Modifier.height(6.dp))
                    Text(career.practicalGuidance, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }

            item {
                SanctuaryCard {
                    Text("Suggested Business & Career Sectors", style = MaterialTheme.typography.titleMedium)
                    Spacer(Modifier.height(10.dp))
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        career.suggestedBusinessSectors.forEach { sector ->
                            StatusPill(sector, MaterialTheme.colorScheme.tertiaryContainer, MaterialTheme.colorScheme.onTertiaryContainer)
                        }
                    }
                    Spacer(Modifier.height(14.dp))
                    Text("Professional Strengths", style = MaterialTheme.typography.titleMedium)
                    Spacer(Modifier.height(6.dp))
                    career.professionalStrengths.forEach { item ->
                        Text("• $item", style = MaterialTheme.typography.bodyMedium, modifier = Modifier.padding(bottom = 6.dp))
                    }
                }
            }

            item {
                Button(onClick = onExploreServices, modifier = Modifier.fillMaxWidth().height(50.dp)) {
                    Text("Book Business Growth Vaastu / Scientific Logo Session")
                }
            }

            item { MethodologyDisclosureCard() }
        }
    }
}

/** Screen 11: Problem & Solution Report */
@Composable
fun ProblemSolutionReportScreen(
    report: FullYogVaaibhavReport,
    products: List<CatalogProduct>,
    onBack: () -> Unit,
    onOpenProductDetail: (String) -> Unit
) {
    val strings = LocalAppStrings.current

    Scaffold(
        topBar = {
            YogTopBar(title = strings.problemSolution, subtitle = "Non-Demolition Corrective Mapping", onBack = onBack)
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(padding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            items(report.dnaVastu.problemSolutions) { ps ->
                val prod = products.firstOrNull { it.code.equals(ps.recommendedProductCode, ignoreCase = true) }
                SanctuaryCard {
                    StatusPill(ps.area)
                    Spacer(Modifier.height(8.dp))
                    Text("Observed Pattern", style = MaterialTheme.typography.labelMedium, color = SacredSaffron)
                    Text(ps.observedPattern, style = MaterialTheme.typography.bodyMedium)
                    Spacer(Modifier.height(8.dp))
                    Text("Practical Correction", style = MaterialTheme.typography.labelMedium, color = VastuEmerald)
                    Text(ps.practicalCorrection, style = MaterialTheme.typography.bodyMedium)
                    if (prod != null) {
                        Spacer(Modifier.height(12.dp))
                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                        Spacer(Modifier.height(10.dp))
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { onOpenProductDetail(prod.code) },
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                                Image(
                                    painter = painterResource(CatalogDefaults.productDrawableFor(prod.code)),
                                    contentDescription = prod.name,
                                    modifier = Modifier
                                        .size(52.dp)
                                        .clip(RoundedCornerShape(10.dp)),
                                    contentScale = ContentScale.Crop
                                )
                                Spacer(Modifier.width(12.dp))
                                Column {
                                    Text(prod.name, style = MaterialTheme.typography.titleSmall)
                                    Text(formatInr(prod.priceInr), style = MaterialTheme.typography.labelMedium, color = TempleGold, fontWeight = FontWeight.Bold)
                                }
                            }
                            OutlinedButton(onClick = { onOpenProductDetail(prod.code) }) {
                                Text("View Remedy")
                            }
                        }
                    }
                }
            }

            item { MethodologyDisclosureCard() }
        }
    }
}
