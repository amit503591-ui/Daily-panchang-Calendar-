package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.FilterChip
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.calc.AdvancedJyotishCalculator
import com.example.data.calc.DivisionalChartType
import com.example.data.calc.KundaliCalculator
import com.example.data.model.AppLanguage
import com.example.data.model.CityLocation
import com.example.data.model.DailyPanchang
import com.example.data.model.FamilyProfile
import com.example.data.model.Rashi
import com.example.ui.components.SectionHeader
import com.example.ui.i18n.LocalAppStrings
import java.time.LocalDate
import java.time.LocalTime
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun AdvancedJyotishScreen(
    todayPanchang: DailyPanchang,
    defaultCity: CityLocation,
    familyProfiles: List<FamilyProfile>
) {
    val s = LocalAppStrings.current
    val isHi = s.language == AppLanguage.HINDI || s.language == AppLanguage.SANSKRIT || s.language == AppLanguage.MARATHI

    var activeTab by remember { mutableIntStateOf(0) } // 0=Divisional, 1=Ashtakavarga, 2=Sky & Wheel
    var selectedChartType by remember { mutableStateOf(DivisionalChartType.D9) }
    var birthDateIso by remember { mutableStateOf("1995-05-10") }
    var birthTimeIso by remember { mutableStateOf("08:15") }
    var selectedName by remember { mutableStateOf(if (isHi) "स्वयं" else "Sample Chart") }

    val baseChart = remember(birthDateIso, birthTimeIso, selectedName, defaultCity) {
        val bd = runCatching { LocalDate.parse(birthDateIso) }.getOrDefault(LocalDate.of(1995, 5, 10))
        val bt = runCatching { LocalTime.parse(birthTimeIso) }.getOrDefault(LocalTime.of(8, 15))
        KundaliCalculator.computeKundali(selectedName, bd, bt, defaultCity)
    }
    val divChart = remember(baseChart, selectedChartType) {
        AdvancedJyotishCalculator.computeDivisionalChart(baseChart, selectedChartType)
    }
    val sav = remember(baseChart) {
        AdvancedJyotishCalculator.computeSarvashtakavarga(baseChart)
    }
    val todaySkyChart = remember(todayPanchang.date, defaultCity) {
        KundaliCalculator.computeKundali("Sky", todayPanchang.date, LocalTime.now(), defaultCity)
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            SectionHeader(
                title = if (isHi) "उन्नत ज्योतिष एवं खगोल चक्र" else "Advanced Jyotish & Sky Wheel",
                subtitle = if (isHi) "वर्ग कुंडली (D1–D12), सर्वाष्टकवर्ग (337 बिंदु) एवं सौर चक्र" else "Shodashvarga D1–D12, 337-bindu SAV & real-time sky arc"
            )
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                listOf(
                    if (isHi) "वर्ग कुंडली" else "Divisional",
                    if (isHi) "अष्टकवर्ग" else "Ashtakavarga",
                    if (isHi) "खगोल चक्र" else "Sky & Wheel"
                ).forEachIndexed { idx, label ->
                    FilterChip(
                        selected = activeTab == idx,
                        onClick = { activeTab = idx },
                        label = { Text(label) },
                        modifier = Modifier.testTag("adv_jyotish_tab_$idx")
                    )
                }
            }
        }

        if (familyProfiles.isNotEmpty() && activeTab != 2) {
            item {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(familyProfiles, key = { it.id }) { fp ->
                        FilterChip(
                            selected = selectedName == fp.name,
                            onClick = {
                                selectedName = fp.name
                                birthDateIso = fp.birthDateIso
                                birthTimeIso = fp.birthTimeIso
                            },
                            label = { Text(fp.name) }
                        )
                    }
                }
            }
        }

        when (activeTab) {
            0 -> {
                item {
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(DivisionalChartType.entries, key = { it.code }) { t ->
                            FilterChip(
                                selected = selectedChartType == t,
                                onClick = { selectedChartType = t },
                                label = { Text(if (isHi) t.labelHi else t.labelEn) }
                            )
                        }
                    }
                    Spacer(Modifier.height(6.dp))
                    Text(selectedChartType.focusEn, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }

                item {
                    NorthIndianDiamondView(
                        lagnaLabel = divChart.lagnaRashi.sanskritName,
                        housePlanets = divChart.housePlanets
                    )
                }

                items(divChart.placements, key = { it.planet }) { p ->
                    val digColor = when (p.dignity) {
                        "Exalted" -> Color(0xFF2E7D32)
                        "Own Sign" -> Color(0xFF1565C0)
                        "Debilitated" -> Color(0xFFC62828)
                        else -> MaterialTheme.colorScheme.onSurfaceVariant
                    }
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(
                                    "${p.planet} (${p.shortCode})${if (p.isRetrogradeHint) " [R]" else ""}",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold
                                )
                                Text("House ${p.house} • ${p.rashi.sanskritName}", style = MaterialTheme.typography.bodySmall)
                            }
                            Text(p.dignity, style = MaterialTheme.typography.labelLarge, color = digColor, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }

            1 -> {
                item {
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.4f),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text("Sarvashtakavarga Total: ${sav.totalBindus} Bindus", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                            Text("Strongest: House ${sav.strongestHouse} (${sav.houseBindus[sav.strongestHouse - 1]}) • Sensitive: House ${sav.weakestHouse} (${sav.houseBindus[sav.weakestHouse - 1]})", style = MaterialTheme.typography.bodySmall)
                        }
                    }
                }

                items((1..12).toList(), key = { it }) { house ->
                    val bindus = sav.houseBindus[house - 1]
                    val tone = when {
                        bindus >= 30 -> Color(0xFF2E7D32)
                        bindus >= 25 -> Color(0xFFE65100)
                        else -> Color(0xFFC62828)
                    }
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text("House $house", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                Text("$bindus bindus", style = MaterialTheme.typography.labelLarge, color = tone, fontWeight = FontWeight.Bold)
                            }
                            LinearProgressIndicator(
                                progress = { (bindus / 42f).coerceIn(0f, 1f) },
                                color = tone,
                                modifier = Modifier.fillMaxWidth().height(8.dp).clip(RoundedCornerShape(50))
                            )
                        }
                    }
                }
            }

            else -> {
                item {
                    val primaryColor = MaterialTheme.colorScheme.primary
                    val goldColor = Color(0xFFFFA000)
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = Color(0xFF131B33),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text("Solar Altitude Arc • ${defaultCity.name}", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = Color(0xFFFFE082))
                            Canvas(modifier = Modifier.fillMaxWidth().height(130.dp)) {
                                val pad = 20.dp.toPx()
                                val w = size.width - pad * 2
                                val h = size.height - 26.dp.toPx()
                                val baseY = h + 8.dp.toPx()
                                // Horizon line
                                drawLine(Color(0xFF5C6BC0), Offset(pad, baseY), Offset(size.width - pad, baseY), strokeWidth = 2f)
                                // Arc path
                                val path = Path().apply {
                                    moveTo(pad, baseY)
                                    var x = 0f
                                    while (x <= 1f) {
                                        val px = pad + w * x
                                        val py = baseY - sin(x * PI).toFloat() * (h - 10.dp.toPx())
                                        lineTo(px, py)
                                        x += 0.04f
                                    }
                                }
                                drawPath(path, Color(0xFFFFD54F).copy(alpha = 0.7f), style = Stroke(width = 4f))
                                // Current Sun Marker
                                val prog = todayPanchang.daylightProgress.coerceIn(0f, 1f)
                                val sx = pad + w * prog
                                val sy = baseY - sin(prog * PI).toFloat() * (h - 10.dp.toPx())
                                drawCircle(goldColor.copy(alpha = 0.35f), radius = 18.dp.toPx(), center = Offset(sx, sy))
                                drawCircle(goldColor, radius = 8.dp.toPx(), center = Offset(sx, sy))
                            }
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text("Sunrise ${todayPanchang.sunriseTime}", style = MaterialTheme.typography.labelSmall, color = Color(0xFFCFD8FF))
                                Text("Progress ${(todayPanchang.daylightProgress * 100).toInt()}%", style = MaterialTheme.typography.labelSmall, color = Color(0xFFFFD54F))
                                Text("Sunset ${todayPanchang.sunsetTime}", style = MaterialTheme.typography.labelSmall, color = Color(0xFFCFD8FF))
                            }
                        }
                    }
                }

                item {
                    val primaryColor = MaterialTheme.colorScheme.primary
                    val goldColor = Color(0xFFFFA000)
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text("Sidereal Zodiacal Planet Wheel (Today)", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                            Box(modifier = Modifier.fillMaxWidth(0.75f).aspectRatio(1f), contentAlignment = Alignment.Center) {
                                Canvas(modifier = Modifier.fillMaxSize()) {
                                    val rOuter = size.minDimension / 2f - 8.dp.toPx()
                                    val rInner = rOuter * 0.62f
                                    val cx = size.width / 2f
                                    val cy = size.height / 2f
                                    drawCircle(primaryColor.copy(alpha = 0.25f), rOuter, Offset(cx, cy), style = Stroke(3f))
                                    drawCircle(primaryColor.copy(alpha = 0.18f), rInner, Offset(cx, cy), style = Stroke(2f))
                                    for (i in 0 until 12) {
                                        val ang = (i * 30.0 - 90.0) * PI / 180.0
                                        drawLine(
                                            primaryColor.copy(alpha = 0.2f),
                                            Offset(cx + (rInner * cos(ang)).toFloat(), cy + (rInner * sin(ang)).toFloat()),
                                            Offset(cx + (rOuter * cos(ang)).toFloat(), cy + (rOuter * sin(ang)).toFloat()),
                                            strokeWidth = 1.5f
                                        )
                                    }
                                    todaySkyChart.planets.forEachIndexed { idx, pl ->
                                        val lon = pl.rashi.ordinal * 30.0 + pl.degreeInSign
                                        val ang = (lon - 90.0) * PI / 180.0
                                        val pr = rInner + (rOuter - rInner) * (0.25f + 0.55f * ((idx % 3) / 2f))
                                        val px = cx + (pr * cos(ang)).toFloat()
                                        val py = cy + (pr * sin(ang)).toFloat()
                                        drawCircle(if (pl.planet == "Sun") goldColor else primaryColor, 6.dp.toPx(), Offset(px, py))
                                    }
                                }
                                Text("ॐ\n${Rashi.entries[todayPanchang.moonSignIndex].symbol}", style = MaterialTheme.typography.titleMedium, color = primaryColor, fontWeight = FontWeight.Bold)
                            }
                            Text(
                                todaySkyChart.planets.take(7).joinToString(" • ") { "${it.sanskrit}: ${it.rashi.sanskritName.take(4)}" },
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }
        item { Spacer(Modifier.height(14.dp)) }
    }
}

@Composable
private fun NorthIndianDiamondView(
    lagnaLabel: String,
    housePlanets: Map<Int, List<String>>
) {
    val lineColor = MaterialTheme.colorScheme.primary
    val bgColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.22f)
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text("Lagna: $lagnaLabel", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold, color = lineColor)
            Box(modifier = Modifier.fillMaxWidth().aspectRatio(1.15f)) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val w = size.width
                    val h = size.height
                    drawRect(bgColor)
                    drawRect(lineColor, style = Stroke(4f))
                    // Diagonals
                    drawLine(lineColor, Offset(0f, 0f), Offset(w, h), strokeWidth = 3f)
                    drawLine(lineColor, Offset(w, 0f), Offset(0f, h), strokeWidth = 3f)
                    // Inner diamond
                    val diamond = Path().apply {
                        moveTo(w / 2f, 0f)
                        lineTo(w, h / 2f)
                        lineTo(w / 2f, h)
                        lineTo(0f, h / 2f)
                        close()
                    }
                    drawPath(diamond, lineColor, style = Stroke(3f))
                }
                // Compact house text summary directly beneath
            }
            Text(
                (1..12).joinToString("  •  ") { h ->
                    val list = housePlanets[h].orEmpty()
                    if (list.isEmpty()) "H$h:—" else "H$h:${list.joinToString(",")}"
                },
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
