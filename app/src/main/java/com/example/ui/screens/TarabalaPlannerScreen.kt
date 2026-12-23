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
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.calc.VedicExtrasCalculator
import com.example.data.model.AppLanguage
import com.example.data.model.CityLocation
import com.example.data.model.FamilyProfile
import com.example.data.model.Rashi
import com.example.ui.components.SectionHeader
import com.example.ui.i18n.LocalAppStrings
import java.time.LocalDate
import java.time.format.DateTimeFormatter

@Composable
fun TarabalaPlannerScreen(
    defaultRashi: Rashi,
    defaultBirthNakshatraIndex: Int,
    familyProfiles: List<FamilyProfile>,
    city: CityLocation
) {
    val s = LocalAppStrings.current
    val isHi = s.language == AppLanguage.HINDI || s.language == AppLanguage.SANSKRIT || s.language == AppLanguage.MARATHI
    val fmt = remember { DateTimeFormatter.ofPattern("EEE, dd MMM") }

    var selectedProfileId by remember { mutableStateOf("") }
    var activeRashi by remember(defaultRashi) { mutableStateOf(defaultRashi) }
    var activeNak by remember(defaultBirthNakshatraIndex) { mutableIntStateOf(defaultBirthNakshatraIndex) }

    val weekDays = remember(activeRashi, activeNak, city) {
        VedicExtrasCalculator.calculate7DayPersonalBala(
            birthRashi = activeRashi,
            birthNakshatraIndex = activeNak,
            startDate = LocalDate.now(),
            city = city
        )
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            SectionHeader(
                title = if (isHi) "7-दिवसीय ताराबल एवं चंद्रबल" else "7-Day Tarabala & Chandrabala",
                subtitle = "${activeRashi.englishName} • ${VedicExtrasCalculator.NAKSHATRA_NAMES.getOrElse(activeNak) { "Ashwini" }}"
            )
            if (familyProfiles.isNotEmpty()) {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    item {
                        FilterChip(
                            selected = selectedProfileId.isEmpty(),
                            onClick = {
                                selectedProfileId = ""
                                activeRashi = defaultRashi
                                activeNak = defaultBirthNakshatraIndex
                            },
                            label = { Text(if (isHi) "स्वयं (डिफ़ॉल्ट)" else "Self (Default)") },
                            modifier = Modifier.testTag("tarabala_profile_self")
                        )
                    }
                    items(familyProfiles, key = { it.id }) { fp ->
                        FilterChip(
                            selected = selectedProfileId == fp.id,
                            onClick = {
                                selectedProfileId = fp.id
                                activeRashi = Rashi.fromCode(fp.rashiCode)
                                activeNak = fp.nakshatraIndex
                            },
                            label = { Text(fp.name) },
                            modifier = Modifier.testTag("tarabala_profile_${fp.id}")
                        )
                    }
                }
            }
        }

        items(weekDays, key = { it.date.toString() }) { day ->
            val score = day.bala.combinedScore
            val statusColor = when {
                day.bala.tarabalaFavorable && day.bala.chandrabalaFavorable -> Color(0xFF2E7D32)
                day.bala.tarabalaFavorable || day.bala.chandrabalaFavorable -> Color(0xFFB26A00)
                else -> MaterialTheme.colorScheme.error
            }
            val statusLabel = when {
                day.bala.tarabalaFavorable && day.bala.chandrabalaFavorable -> if (isHi) "अति शुभ" else "Highly Favorable"
                day.bala.tarabalaFavorable || day.bala.chandrabalaFavorable -> if (isHi) "मध्यम / संतुलित" else "Mixed / Balanced"
                else -> if (isHi) "सावधानी रखें" else "Caution Day"
            }

            Surface(
                shape = RoundedCornerShape(18.dp),
                color = statusColor.copy(alpha = 0.08f),
                border = BorderStroke(1.dp, statusColor.copy(alpha = 0.4f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(day.date.format(fmt), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                            Text(
                                "${day.tithiName} • ${day.nakshatraName} • Moon in ${day.moonSignName}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = statusColor.copy(alpha = 0.18f)
                        ) {
                            Text(
                                "$score/100",
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold,
                                color = statusColor
                            )
                        }
                    }
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text(
                            "Tara: ${if (isHi) day.bala.tarabalaNameHi else day.bala.tarabalaName} (${day.bala.tarabalaNumber})",
                            style = MaterialTheme.typography.bodySmall,
                            fontWeight = FontWeight.Medium
                        )
                        Text(
                            "Chandra: ${day.bala.chandrabalaHouse}th house • $statusLabel",
                            style = MaterialTheme.typography.bodySmall,
                            color = statusColor,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }
        }
        item { Spacer(Modifier.height(16.dp)) }
    }
}
