package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.calc.AstrologyExtendedCalculator
import com.example.data.calc.KundaliCalculator
import com.example.data.model.AppLanguage
import com.example.data.model.CityLocation
import com.example.data.model.FamilyProfile
import com.example.data.model.Rashi
import com.example.ui.components.SectionHeader
import com.example.ui.i18n.LocalAppStrings
import java.time.LocalDate
import java.time.LocalTime

@Composable
fun DashaSadeSatiScreen(
    defaultRashi: Rashi,
    defaultBirthDateIso: String = "1995-01-01",
    defaultCity: CityLocation,
    familyProfiles: List<FamilyProfile>
) {
    val s = LocalAppStrings.current
    val isHi = s.language == AppLanguage.HINDI || s.language == AppLanguage.SANSKRIT || s.language == AppLanguage.MARATHI

    var selectedName by remember { mutableStateOf(if (isHi) "स्वयं" else "Self") }
    var selectedBirthDate by remember { mutableStateOf(defaultBirthDateIso) }
    var selectedMoonRashi by remember { mutableStateOf(defaultRashi) }
    var expandedDashaLord by remember { mutableStateOf<String?>(null) }

    val chart = remember(selectedBirthDate, selectedName, defaultCity) {
        val bd = runCatching { LocalDate.parse(selectedBirthDate) }.getOrDefault(LocalDate.of(1995, 1, 1))
        KundaliCalculator.computeKundali(selectedName, bd, LocalTime.of(8, 0), defaultCity)
    }
    val sadeSati = remember(selectedMoonRashi) {
        AstrologyExtendedCalculator.computeSadeSati(selectedMoonRashi)
    }
    val activeDasha = chart.dashas.firstOrNull { it.isCurrent }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            SectionHeader(
                title = if (isHi) "विंशोत्तरी दशा एवं शनि साढ़ेसाती" else "Vimshottari Dasha & Sade Sati",
                subtitle = if (isHi) "120-वर्षीय महादशा, अंतरदशा व वर्तमान शनि गोचर चरण" else "Mahadasha / Antardasha timeline & active Saturn phase"
            )
        }

        if (familyProfiles.isNotEmpty()) {
            item {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(familyProfiles, key = { it.id }) { fp ->
                        FilterChip(
                            selected = selectedName == fp.name,
                            onClick = {
                                selectedName = fp.name
                                selectedBirthDate = fp.birthDateIso
                                selectedMoonRashi = Rashi.fromCode(fp.rashiCode)
                                expandedDashaLord = null
                            },
                            label = { Text(fp.name) }
                        )
                    }
                }
            }
        }

        item {
            Text(
                if (isHi) "चंद्र राशि चुनें (साढ़ेसाती जांच हेतु):" else "Moon Rashi (for Sade Sati check):",
                style = MaterialTheme.typography.labelLarge
            )
            Spacer(Modifier.height(6.dp))
            LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                items(Rashi.entries, key = { it.code }) { r ->
                    FilterChip(
                        selected = selectedMoonRashi == r,
                        onClick = { selectedMoonRashi = r },
                        label = { Text("${r.symbol} ${r.sanskritName}") }
                    )
                }
            }
        }

        item {
            val tone = when (sadeSati.severity) {
                "Peak" -> Color(0xFFC62828)
                "Rising", "Setting", "Dhaiya" -> Color(0xFFE65100)
                else -> Color(0xFF2E7D32)
            }
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = tone.copy(alpha = 0.09f),
                border = BorderStroke(1.5.dp, tone.copy(alpha = 0.45f)),
                modifier = Modifier.fillMaxWidth().testTag("sade_sati_card")
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        if (isHi) "शनि गोचर: ${sadeSati.saturnRashi.sanskritName} • चंद्र राशि: ${sadeSati.moonRashi.sanskritName}"
                        else "Saturn in ${sadeSati.saturnRashi.sanskritName} • Moon in ${sadeSati.moonRashi.sanskritName}",
                        style = MaterialTheme.typography.labelMedium,
                        color = tone,
                        fontWeight = FontWeight.SemiBold
                    )
                    Text(
                        if (isHi) sadeSati.phaseTitleHi else sadeSati.phaseTitleEn,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        if (isHi) sadeSati.guidanceHi else sadeSati.guidanceEn,
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            }
        }

        item {
            Text(
                if (isHi) "विंशोत्तरी महादशा क्रम (अंतरदशा देखने के लिए टैप करें)" else "Vimshottari Mahadashas (tap to expand Antardasha)",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold
            )
            Text(
                "${if (isHi) "जन्म नक्षत्र" else "Janma Nakshatra"}: ${chart.nakshatraName} • ${if (isHi) "वर्तमान महादशा" else "Current"}: ${activeDasha?.lord ?: chart.openingMahadasha}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        items(chart.dashas, key = { "${it.lord}_${it.startYear}" }) { period ->
            val expanded = expandedDashaLord == period.lord || (expandedDashaLord == null && period.isCurrent)
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = if (period.isCurrent) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f) else MaterialTheme.colorScheme.surface,
                border = BorderStroke(if (period.isCurrent) 1.5.dp else 1.dp, if (period.isCurrent) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .clickable { expandedDashaLord = if (expanded) "" else period.lord }
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            "${period.lord} ${if (period.isCurrent) "• Active" else ""}",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = if (period.isCurrent) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            "${period.startYear} – ${period.endYear} (${period.durationYears}y)",
                            style = MaterialTheme.typography.labelLarge
                        )
                    }
                    if (expanded) {
                        val subs = remember(period) { AstrologyExtendedCalculator.computeAntardashas(period) }
                        Spacer(Modifier.height(4.dp))
                        subs.forEach { sub ->
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(vertical = 2.dp),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    "${period.lord} – ${sub.antardashaLord}${if (sub.isCurrent) " ★" else ""}",
                                    style = MaterialTheme.typography.bodySmall,
                                    fontWeight = if (sub.isCurrent) FontWeight.Bold else FontWeight.Normal,
                                    color = if (sub.isCurrent) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Text(
                                    "${sub.startYearMonth} → ${sub.endYearMonth}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }
        }
        item { Spacer(Modifier.height(14.dp)) }
    }
}
