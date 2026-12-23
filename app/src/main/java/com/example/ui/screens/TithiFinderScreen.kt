package com.example.ui.screens

import android.app.DatePickerDialog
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.EventRepeat
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.calc.PanchangCalculator
import com.example.data.calc.VedicExtrasCalculator
import com.example.data.model.AppLanguage
import com.example.data.model.CityLocation
import com.example.data.model.DailyPanchang
import com.example.ui.components.SectionHeader
import com.example.ui.i18n.LocalAppStrings
import java.time.LocalDate
import java.time.format.DateTimeFormatter

private val TITHI_LABELS = listOf(
    "1 Pratipada", "2 Dwitiya", "3 Tritiya", "4 Chaturthi", "5 Panchami",
    "6 Shashthi", "7 Saptami", "8 Ashtami", "9 Navami", "10 Dashami",
    "11 Ekadashi", "12 Dwadashi", "13 Trayodashi", "14 Chaturdashi", "15 Purnima/Amavasya"
)

private val MONTH_FILTERS = listOf(
    "Any", "Chaitra", "Vaishakha", "Jyeshtha", "Ashadha", "Shravana",
    "Bhadrapada", "Ashwin", "Kartika", "Margashirsha", "Pausha", "Magha", "Phalguna"
)

@Composable
fun TithiFinderScreen(city: CityLocation) {
    val context = LocalContext.current
    val s = LocalAppStrings.current
    val isHi = s.language == AppLanguage.HINDI || s.language == AppLanguage.SANSKRIT || s.language == AppLanguage.MARATHI
    val fmt = remember { DateTimeFormatter.ofPattern("EEE, dd MMM yyyy") }

    var pickedDate by remember { mutableStateOf(LocalDate.now()) }
    val datePanchang = remember(pickedDate, city) { PanchangCalculator.calculate(pickedDate, city) }

    var targetPaksha by remember { mutableStateOf("Shukla") }
    var targetTithiNum by remember { mutableIntStateOf(11) }
    var targetMonth by remember { mutableStateOf("Any") }
    var searchResults by remember { mutableStateOf<List<DailyPanchang>>(emptyList()) }
    var searched by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            SectionHeader(
                title = if (isHi) "अंग्रेजी तारीख → तिथि खोजें" else "Date → Vedic Tithi",
                subtitle = if (isHi) "जन्म तिथि या वर्षगाँठ की सटीक तिथि व नक्षत्र जानें" else "Convert any Gregorian date to Tithi, Nakshatra & lunar month"
            )
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(pickedDate.format(fmt), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                            Text(city.name, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        OutlinedButton(
                            onClick = {
                                DatePickerDialog(
                                    context,
                                    { _, y, m, d -> pickedDate = LocalDate.of(y, m + 1, d) },
                                    pickedDate.year,
                                    pickedDate.monthValue - 1,
                                    pickedDate.dayOfMonth
                                ).show()
                            },
                            modifier = Modifier.testTag("tithi_finder_pick_date_btn")
                        ) {
                            Icon(Icons.Rounded.CalendarMonth, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(if (isHi) "तारीख चुनें" else "Pick Date")
                        }
                    }
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(
                                "${datePanchang.paksha} ${datePanchang.tithiName}",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Text(
                                "${datePanchang.lunarMonthName} • Vikram Samvat ${datePanchang.vikramSamvat}",
                                style = MaterialTheme.typography.bodyMedium
                            )
                            Text(
                                "Nakshatra: ${datePanchang.nakshatraName} (Pada ${datePanchang.nakshatraPada}) • Moon: ${datePanchang.moonSign.englishName}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                    OutlinedButton(
                        onClick = {
                            targetPaksha = if (datePanchang.paksha.contains("Krishna", ignoreCase = true)) "Krishna" else "Shukla"
                            targetTithiNum = datePanchang.tithiNumber
                            targetMonth = MONTH_FILTERS.firstOrNull { m ->
                                m != "Any" && datePanchang.lunarMonthName.contains(m, ignoreCase = true)
                            } ?: "Any"
                            searchResults = VedicExtrasCalculator.findNextDateForTithi(
                                targetPaksha, targetTithiNum, targetMonth, LocalDate.now(), city
                            )
                            searched = true
                        },
                        modifier = Modifier.fillMaxWidth().testTag("tithi_use_for_annual_btn")
                    ) {
                        Icon(Icons.Rounded.EventRepeat, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(if (isHi) "इस तिथि की अगली वर्षगाँठ खोजें" else "Find Next Annual Occurrence of This Tithi")
                    }
                }
            }
        }

        item {
            SectionHeader(
                title = if (isHi) "तिथि → अगली अंग्रेजी तारीख" else "Tithi → Next Gregorian Date",
                subtitle = if (isHi) "तिथि जन्मदिन, वर्षगाँठ व श्राद्ध तिथि के लिए" else "For Tithi birthdays, anniversaries & Shraddha dates"
            )
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(if (isHi) "पक्ष" else "Paksha", style = MaterialTheme.typography.labelLarge)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf("Shukla", "Krishna").forEach { pk ->
                            FilterChip(
                                selected = targetPaksha.equals(pk, ignoreCase = true),
                                onClick = { targetPaksha = pk },
                                label = { Text(if (isHi) (if (pk == "Shukla") "शुक्ल पक्ष" else "कृष्ण पक्ष") else "$pk Paksha") },
                                modifier = Modifier.testTag("tithi_paksha_${pk.lowercase()}")
                            )
                        }
                    }

                    Text(if (isHi) "तिथि चुनें" else "Tithi", style = MaterialTheme.typography.labelLarge)
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        items((1..15).toList(), key = { it }) { num ->
                            FilterChip(
                                selected = targetTithiNum == num,
                                onClick = { targetTithiNum = num },
                                label = { Text(TITHI_LABELS[num - 1]) },
                                modifier = Modifier.testTag("tithi_num_$num")
                            )
                        }
                    }

                    Text(if (isHi) "मास (वैकल्पिक)" else "Lunar Month (optional)", style = MaterialTheme.typography.labelLarge)
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(MONTH_FILTERS, key = { it }) { m ->
                            FilterChip(
                                selected = targetMonth == m,
                                onClick = { targetMonth = m },
                                label = { Text(m) }
                            )
                        }
                    }

                    Button(
                        onClick = {
                            searchResults = VedicExtrasCalculator.findNextDateForTithi(
                                targetPaksha, targetTithiNum, targetMonth, LocalDate.now(), city
                            )
                            searched = true
                        },
                        modifier = Modifier.fillMaxWidth().testTag("tithi_find_dates_btn")
                    ) {
                        Icon(Icons.Rounded.Search, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(if (isHi) "आगामी तारीखें खोजें" else "Find Upcoming Dates")
                    }
                }
            }
        }

        if (searched) {
            if (searchResults.isEmpty()) {
                item {
                    Text(
                        if (isHi) "अगले 14 महीनों में कोई मेल नहीं मिला — मास 'Any' चुनकर पुनः प्रयास करें।"
                        else "No match in the next 14 months. Try setting Lunar Month to 'Any'.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            } else {
                items(searchResults, key = { it.date.toString() }) { p ->
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.35f),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.4f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                            Text(p.date.format(fmt), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                            Text("${p.lunarMonthName} • ${p.paksha} ${p.tithiName}", style = MaterialTheme.typography.bodyMedium)
                            Text(
                                "Nakshatra: ${p.nakshatraName} • Sunrise ${p.sunriseTime}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }
        item { Spacer(Modifier.height(16.dp)) }
    }
}
