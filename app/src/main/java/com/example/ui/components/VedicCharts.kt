package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.engine.ElementBalance
import com.example.engine.VedicAstrologyReport
import com.example.ui.theme.LuminousGold
import com.example.ui.theme.RoyalIndigo
import com.example.ui.theme.SacredSaffron
import com.example.ui.theme.TempleGold
import com.example.ui.theme.VastuEmerald

/**
 * Authentic North Indian Diamond Kundli (Lagna Chart) rendered responsively with Compose Canvas + overlay labels.
 */
@Composable
fun NorthIndianKundliChart(
    report: VedicAstrologyReport,
    modifier: Modifier = Modifier
) {
    val borderColor = TempleGold
    val chartBg = MaterialTheme.colorScheme.surface
    val labelColor = MaterialTheme.colorScheme.primary
    val planetColor = MaterialTheme.colorScheme.onSurface

    val lagnaIdx = report.lagnaRashi.index // 0..11

    fun signNumberForHouse(house: Int): Int = ((lagnaIdx + house - 1) % 12) + 1
    fun planetsText(house: Int): String = report.houseToPlanets[house]?.joinToString(" ").orEmpty()

    Box(
        modifier = modifier
            .fillMaxWidth()
            .aspectRatio(1f)
            .clip(RoundedCornerShape(16.dp))
            .background(chartBg)
            .border(1.5.dp, borderColor, RoundedCornerShape(16.dp))
            .padding(6.dp)
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            val stroke = Stroke(width = 2.6f)

            // Outer frame
            drawRect(color = borderColor, style = stroke)
            // Diagonals
            drawLine(color = borderColor, start = Offset(0f, 0f), end = Offset(w, h), strokeWidth = 2.2f)
            drawLine(color = borderColor, start = Offset(w, 0f), end = Offset(0f, h), strokeWidth = 2.2f)
            // Inner diamond connecting midpoints
            drawLine(color = borderColor, start = Offset(w / 2f, 0f), end = Offset(w, h / 2f), strokeWidth = 2.2f)
            drawLine(color = borderColor, start = Offset(w, h / 2f), end = Offset(w / 2f, h), strokeWidth = 2.2f)
            drawLine(color = borderColor, start = Offset(w / 2f, h), end = Offset(0f, h / 2f), strokeWidth = 2.2f)
            drawLine(color = borderColor, start = Offset(0f, h / 2f), end = Offset(w / 2f, 0f), strokeWidth = 2.2f)
        }

        // Exact fractional centers for all 12 houses in North Indian Kundli
        val houseCenters = mapOf(
            1 to Pair(0.50f, 0.24f),
            2 to Pair(0.25f, 0.10f),
            3 to Pair(0.11f, 0.25f),
            4 to Pair(0.24f, 0.50f),
            5 to Pair(0.11f, 0.75f),
            6 to Pair(0.25f, 0.90f),
            7 to Pair(0.50f, 0.76f),
            8 to Pair(0.75f, 0.90f),
            9 to Pair(0.89f, 0.75f),
            10 to Pair(0.76f, 0.50f),
            11 to Pair(0.89f, 0.25f),
            12 to Pair(0.75f, 0.10f)
        )

        houseCenters.forEach { (houseNum, pos) ->
            val signNum = signNumberForHouse(houseNum)
            val pText = planetsText(houseNum)
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(4.dp)
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier
                        .align(
                            androidx.compose.ui.BiasAlignment(
                                horizontalBias = (pos.first * 2f) - 1f,
                                verticalBias = (pos.second * 2f) - 1f
                            )
                        )
                ) {
                    Text(
                        text = if (houseNum == 1) "Asc $signNum" else "$signNum",
                        style = MaterialTheme.typography.labelSmall,
                        color = if (houseNum == 1) SacredSaffron else labelColor,
                        fontWeight = FontWeight.Bold,
                        fontSize = 10.sp
                    )
                    if (pText.isNotEmpty()) {
                        Text(
                            text = pText,
                            style = MaterialTheme.typography.labelSmall,
                            color = planetColor,
                            fontWeight = FontWeight.SemiBold,
                            textAlign = TextAlign.Center,
                            fontSize = 10.sp,
                            lineHeight = 12.sp
                        )
                    }
                }
            }
        }
    }
}

/**
 * Sacred 3x3 Lo Shu Grid (4-9-2 / 3-5-7 / 8-1-6) with visual frequency indicators.
 */
@Composable
fun LoShuGridView(
    counts: Map<Int, Int>,
    modifier: Modifier = Modifier
) {
    val rows = listOf(
        listOf(4, 9, 2),
        listOf(3, 5, 7),
        listOf(8, 1, 6)
    )
    val planetHint = mapOf(
        1 to "Sun · Water",
        2 to "Moon · Earth",
        3 to "Jupiter · Wood",
        4 to "Rahu · Wood",
        5 to "Mercury · Center",
        6 to "Venus · Metal",
        7 to "Ketu · Metal",
        8 to "Saturn · Earth",
        9 to "Mars · Fire"
    )

    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .background(MaterialTheme.colorScheme.surface)
            .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(18.dp))
            .padding(10.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        rows.forEach { rowDigits ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                rowDigits.forEach { digit ->
                    val count = counts[digit] ?: 0
                    val isPresent = count > 0
                    val cellBg = when {
                        count >= 2 -> MaterialTheme.colorScheme.primaryContainer
                        count == 1 -> MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.65f)
                        else -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f)
                    }
                    val cellBorder = when {
                        count >= 2 -> TempleGold
                        count == 1 -> VastuEmerald.copy(alpha = 0.6f)
                        else -> MaterialTheme.colorScheme.outlineVariant
                    }

                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .height(84.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(cellBg)
                            .border(1.dp, cellBorder, RoundedCornerShape(12.dp))
                            .padding(6.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Text(
                            text = if (isPresent) digit.toString().repeat(count.coerceAtMost(4)) else "—",
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.Bold,
                            color = if (isPresent) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.45f)
                        )
                        Spacer(Modifier.height(2.dp))
                        Text(
                            text = if (isPresent) planetHint[digit].orEmpty() else "Missing $digit",
                            style = MaterialTheme.typography.labelSmall,
                            fontSize = 9.sp,
                            color = if (isPresent) MaterialTheme.colorScheme.onSurfaceVariant else SacredSaffron,
                            textAlign = TextAlign.Center,
                            maxLines = 1
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun ElementalBalanceSection(
    elements: List<ElementBalance>,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        elements.forEach { el ->
            val barColor: Color = when {
                el.scorePercent >= 78 -> VastuEmerald
                el.scorePercent >= 58 -> TempleGold
                else -> SacredSaffron
            }
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "${el.elementName} (${el.sanskritName})",
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "${el.scorePercent}% · ${el.status}",
                        style = MaterialTheme.typography.labelSmall,
                        color = barColor,
                        fontWeight = FontWeight.Bold
                    )
                }
                Text(
                    text = "Zone: ${el.direction}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                LinearProgressIndicator(
                    progress = { (el.scorePercent / 100f).coerceIn(0f, 1f) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(8.dp)
                        .clip(RoundedCornerShape(8.dp)),
                    color = barColor,
                    trackColor = MaterialTheme.colorScheme.surfaceVariant,
                    strokeCap = StrokeCap.Round
                )
            }
        }
    }
}

@Composable
fun SuitabilityGaugeCard(
    label: String,
    percent: Int,
    highlight: Boolean,
    modifier: Modifier = Modifier
) {
    val accent = if (highlight) LuminousGold else RoyalIndigo
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .background(
                if (highlight) MaterialTheme.colorScheme.primary
                else MaterialTheme.colorScheme.surface
            )
            .border(
                1.dp,
                if (highlight) TempleGold else MaterialTheme.colorScheme.outline,
                RoundedCornerShape(16.dp)
            )
            .padding(14.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "$percent%",
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold,
            color = if (highlight) LuminousGold else accent
        )
        Spacer(Modifier.height(4.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            textAlign = TextAlign.Center,
            color = if (highlight) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface
        )
    }
}
