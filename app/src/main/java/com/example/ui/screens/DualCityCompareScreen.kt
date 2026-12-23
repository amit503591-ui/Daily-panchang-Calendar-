package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.calc.AstrologyExtendedCalculator
import com.example.data.calc.PanchangCalculator
import com.example.data.model.AppLanguage
import com.example.data.model.CalendarSystem
import com.example.data.model.CityLocation
import com.example.data.model.DailyPanchang
import com.example.ui.components.SectionHeader
import com.example.ui.i18n.LocalAppStrings
import java.time.LocalDate
import java.time.format.DateTimeFormatter

@Composable
fun DualCityCompareScreen(
    primaryCity: CityLocation,
    selectedDate: LocalDate,
    calendarSystem: CalendarSystem,
    secondaryCityName: String,
    onSelectSecondaryCity: (String) -> Unit
) {
    val s = LocalAppStrings.current
    val isHi = s.language == AppLanguage.HINDI || s.language == AppLanguage.SANSKRIT || s.language == AppLanguage.MARATHI
    var compareSystem by remember(calendarSystem) { mutableStateOf(calendarSystem) }

    val secondaryCity = remember(secondaryCityName) { CityLocation.findByName(secondaryCityName) }
    val pPrimary = remember(selectedDate, primaryCity, calendarSystem) {
        PanchangCalculator.calculate(selectedDate, primaryCity, calendarSystem)
    }
    val pSecondary = remember(selectedDate, secondaryCity, compareSystem) {
        PanchangCalculator.calculate(selectedDate, secondaryCity, compareSystem)
    }
    val dateFmt = remember { DateTimeFormatter.ofPattern("dd MMM yyyy") }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            SectionHeader(
                title = if (isHi) "दो शहरों का पंचांग व क्षेत्रीय पर्व" else "Dual-City (NRI) & Regional Festivals",
                subtitle = "${selectedDate.format(dateFmt)} • ${if (isHi) "प्रवासी परिवारों हेतु तुलनात्मक दृश्य" else "Side-by-side comparison across time zones"}"
            )
        }

        item {
            Text(if (isHi) "द्वितीय शहर चुनें (स्वदेश / परिवार का शहर):" else "Select Second City (e.g., Hometown India):", style = MaterialTheme.typography.labelLarge)
            Spacer(Modifier.height(6.dp))
            LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                items(CityLocation.ALL, key = { it.name }) { city ->
                    FilterChip(
                        selected = city.name == secondaryCity.name,
                        onClick = { onSelectSecondaryCity(city.name) },
                        label = { Text(city.name) }
                    )
                }
            }
            Spacer(Modifier.height(6.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                CalendarSystem.entries.forEach { sys ->
                    FilterChip(
                        selected = compareSystem == sys,
                        onClick = { compareSystem = sys },
                        label = { Text("${if (isHi) "द्वितीय: " else "2nd: "}${sys.label}") }
                    )
                }
            }
        }

        item {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                CityPanchangCard(label = if (isHi) "आपका शहर" else "Primary", p = pPrimary, modifier = Modifier.weight(1f))
                CityPanchangCard(label = if (isHi) "दूसरा शहर" else "Compare", p = pSecondary, modifier = Modifier.weight(1f))
            }
        }

        item {
            SectionHeader(
                title = if (isHi) "प्रमुख क्षेत्रीय पर्व (2026–2027)" else "Regional Festivals (2026–2027)",
                subtitle = if (isHi) "पोंगल, ओणम, उगादि, बैसाखी, दुर्गा पूजा एवं छठ" else "Pongal, Onam, Ugadi, Baisakhi, Durga Puja & Chhath"
            )
        }

        items(AstrologyExtendedCalculator.REGIONAL_FESTIVALS_2026_2027, key = { "${it.nameEn}_${it.date}" }) { f ->
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(if (isHi) f.nameHi else f.nameEn, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                        Text("${f.region} • ${f.monthHint}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    Text(f.date.format(dateFmt), style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
                }
            }
        }
        item { Spacer(Modifier.height(14.dp)) }
    }
}

@Composable
private fun CityPanchangCard(label: String, p: DailyPanchang, modifier: Modifier = Modifier) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = modifier
    ) {
        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(5.dp)) {
            Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
            Text(p.city.name, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            Text("${p.calendarSystem.label} • ${p.lunarMonthName}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text("${p.tithiName} (${if (p.paksha.contains("Shukla", true)) "Sh" else "Kr"})", style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.SemiBold)
            Text("Nakshatra: ${p.nakshatraName}", style = MaterialTheme.typography.bodySmall)
            Text("Sunrise: ${p.sunriseTime}", style = MaterialTheme.typography.labelSmall)
            Text("Sunset: ${p.sunsetTime}", style = MaterialTheme.typography.labelSmall)
            Text("Rahu: ${p.rahuKaal.timingWindow}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.error)
            if (p.festivals.isNotEmpty()) {
                Text(p.festivals.joinToString(", ") { it.name }, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.SemiBold)
            }
        }
    }
}
