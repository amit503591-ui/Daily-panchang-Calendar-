package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.calc.MoonPhaseCalculator
import com.example.data.model.AppLanguage
import com.example.data.model.CityLocation
import com.example.ui.components.SectionHeader
import com.example.ui.i18n.LocalAppStrings
import java.time.LocalDate
import java.time.format.DateTimeFormatter

@Composable
fun MoonPhaseScreen(
    selectedDate: LocalDate,
    city: CityLocation
) {
    val s = LocalAppStrings.current
    val isHi = s.language == AppLanguage.HINDI || s.language == AppLanguage.SANSKRIT || s.language == AppLanguage.MARATHI

    val todayInfo = remember(selectedDate, city) { MoonPhaseCalculator.calculate(selectedDate, city) }
    val upcoming = remember(selectedDate, city) { MoonPhaseCalculator.upcomingEvents(selectedDate, city) }
    val cycle = remember(selectedDate, city) { MoonPhaseCalculator.nextDaysCycle(selectedDate, 15, city) }
    val dateFmt = remember { DateTimeFormatter.ofPattern("dd MMM EEE") }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            SectionHeader(
                title = if (isHi) "चंद्र दर्शन एवं चंद्र कला" else "Chandra Darshan & Moon Phase",
                subtitle = "${city.name} • ${selectedDate.format(dateFmt)}"
            )
        }

        item {
            Surface(
                shape = RoundedCornerShape(22.dp),
                color = Color(0xFF151C36),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Box(modifier = Modifier.size(136.dp), contentAlignment = Alignment.Center) {
                        Canvas(modifier = Modifier.fillMaxSize()) {
                            val r = size.minDimension / 2f - 6.dp.toPx()
                            val cx = size.width / 2f
                            val cy = size.height / 2f
                            // Dark lunar disc
                            drawCircle(Color(0xFF28325B), radius = r, center = Offset(cx, cy))
                            // Illuminated crescent/gibbous arc approximation
                            val startAngle = if (todayInfo.isWaxing) -90f else 90f
                            val sweep = 180f * (todayInfo.illuminationPercent / 50f).coerceIn(0f, 2f)
                            drawArc(
                                color = Color(0xFFFFF4C2),
                                startAngle = startAngle,
                                sweepAngle = sweep.coerceAtMost(360f),
                                useCenter = true,
                                topLeft = Offset(cx - r, cy - r),
                                size = Size(r * 2, r * 2)
                            )
                            drawCircle(
                                color = Color(0xFFFFE082).copy(alpha = 0.25f),
                                radius = r + 5.dp.toPx(),
                                center = Offset(cx, cy),
                                style = androidx.compose.ui.graphics.drawscope.Stroke(width = 2.dp.toPx())
                            )
                        }
                    }
                    Text(
                        if (isHi) todayInfo.phaseNameHi else todayInfo.phaseNameEn,
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFFFFF4C2)
                    )
                    Text(
                        "${todayInfo.illuminationPercent}% ${if (isHi) "प्रदीप्त" else "Illuminated"} • ${todayInfo.paksha} ${todayInfo.tithiName}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = Color(0xFFCFD8FF)
                    )
                    Text(
                        "${if (isHi) "चंद्रोदय" else "Moonrise"}: ${todayInfo.moonriseTime}",
                        style = MaterialTheme.typography.labelLarge,
                        color = Color(0xFFFFD54F)
                    )
                }
            }
        }

        item {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                EventStatCard(
                    title = if (isHi) "अगली पूर्णिमा" else "Next Purnima",
                    date = upcoming.nextPurnima?.format(dateFmt) ?: "—",
                    modifier = Modifier.weight(1f)
                )
                EventStatCard(
                    title = if (isHi) "अगली अमावस्या" else "Next Amavasya",
                    date = upcoming.nextAmavasya?.format(dateFmt) ?: "—",
                    modifier = Modifier.weight(1f)
                )
            }
            Spacer(Modifier.height(8.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                EventStatCard(
                    title = if (isHi) "संकष्टी चतुर्थी" else "Next Sankashti",
                    date = upcoming.nextSankashti?.format(dateFmt) ?: "—",
                    modifier = Modifier.weight(1f)
                )
                EventStatCard(
                    title = if (isHi) "चंद्र दर्शन" else "Chandra Darshan",
                    date = upcoming.nextChandraDarshan?.format(dateFmt) ?: "—",
                    modifier = Modifier.weight(1f)
                )
            }
        }

        item {
            Text(
                if (isHi) "अगले 15 दिनों की चंद्र कला" else "Next 15 Days Lunar Cycle",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold
            )
        }

        items(cycle, key = { it.date.toString() }) { info ->
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(
                    1.dp,
                    if (info.isPurnima || info.isAmavasya || info.isSankashti) MaterialTheme.colorScheme.primary
                    else MaterialTheme.colorScheme.outlineVariant
                ),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            "${info.date.format(dateFmt)} • ${info.tithiName}",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.SemiBold
                        )
                        Text(
                            if (isHi) info.phaseNameHi else info.phaseNameEn,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Column(horizontalAlignment = Alignment.End) {
                        Text("${info.illuminationPercent}%", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                        Text(info.moonriseTime, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
        }
        item { Spacer(Modifier.height(14.dp)) }
    }
}

@Composable
private fun EventStatCard(title: String, date: String, modifier: Modifier = Modifier) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = modifier
    ) {
        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(title, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text(date, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
        }
    }
}
