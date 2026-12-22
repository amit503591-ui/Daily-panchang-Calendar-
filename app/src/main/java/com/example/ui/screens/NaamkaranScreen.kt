package com.example.ui.screens

import android.app.DatePickerDialog
import android.app.TimePickerDialog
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.ChildCare
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.calc.KundaliCalculator
import com.example.data.calc.NaamkaranHelper
import com.example.data.model.AppLanguage
import com.example.data.model.CityLocation
import com.example.ui.components.AdsterraBanner
import com.example.ui.components.CityPickerDialog
import com.example.ui.components.SectionHeader
import com.example.ui.i18n.LocalAppStrings
import java.time.LocalDate
import java.time.LocalTime
import java.time.format.DateTimeFormatter
import java.util.Locale

@Composable
fun NaamkaranScreen(defaultCity: CityLocation) {
    val context = LocalContext.current
    val s = LocalAppStrings.current
    val isHi = s.language == AppLanguage.HINDI || s.language == AppLanguage.SANSKRIT || s.language == AppLanguage.MARATHI

    var birthDate by remember { mutableStateOf(LocalDate.now()) }
    var birthTime by remember { mutableStateOf(LocalTime.of(9, 15)) }
    var city by remember { mutableStateOf(defaultCity) }
    var showCityPicker by remember { mutableStateOf(false) }

    val chart = remember(birthDate, birthTime, city) {
        KundaliCalculator.computeKundali("Baby", birthDate, birthTime, city)
    }
    val suggestion = remember(chart.nakshatraIndex, chart.nakshatraPada) {
        NaamkaranHelper.suggestFor(chart.nakshatraIndex, chart.nakshatraPada)
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            SectionHeader(
                title = if (isHi) "नामकरण अक्षर व नाम खोजक" else "Baby Naming (Naamkaran) Finder",
                subtitle = if (isHi) "जन्म तिथि, समय व शहर से शुभ नक्षत्र अक्षर जानें" else "Compute Janma Nakshatra, Pada & auspicious starting syllable"
            )
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(
                            onClick = {
                                DatePickerDialog(
                                    context,
                                    { _, y, m, d -> birthDate = LocalDate.of(y, m + 1, d) },
                                    birthDate.year, birthDate.monthValue - 1, birthDate.dayOfMonth
                                ).show()
                            },
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.Rounded.CalendarMonth, contentDescription = null)
                            Spacer(Modifier.padding(2.dp))
                            Text(birthDate.format(DateTimeFormatter.ofPattern("d MMM yyyy", Locale.US)))
                        }
                        OutlinedButton(
                            onClick = {
                                TimePickerDialog(
                                    context,
                                    { _, h, min -> birthTime = LocalTime.of(h, min) },
                                    birthTime.hour, birthTime.minute, false
                                ).show()
                            },
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.Rounded.Schedule, contentDescription = null)
                            Spacer(Modifier.padding(2.dp))
                            Text(birthTime.format(DateTimeFormatter.ofPattern("hh:mm a", Locale.US)))
                        }
                    }
                    OutlinedButton(onClick = { showCityPicker = true }, modifier = Modifier.fillMaxWidth()) {
                        Icon(Icons.Rounded.LocationOn, contentDescription = null)
                        Spacer(Modifier.padding(4.dp))
                        Text("${city.name}, ${city.region}")
                    }
                    Button(
                        onClick = {},
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("naamkaran_compute_info")
                    ) {
                        Icon(Icons.Rounded.ChildCare, contentDescription = null)
                        Spacer(Modifier.padding(4.dp))
                        Text(if (isHi) "अक्षर नीचे तुरंत अपडेट होते हैं" else "Updated Live Below")
                    }
                }
            }
        }

        item {
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.3f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = if (isHi) "शुभ प्रारंभिक अक्षर (अक्षर)" else "Auspicious Starting Syllable (Akshara)",
                        style = MaterialTheme.typography.labelLarge
                    )
                    Text(
                        text = "${suggestion.syllableHi}  •  ${suggestion.syllable}",
                        style = MaterialTheme.typography.displaySmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = "${if (isHi) suggestion.nakshatraNameHi else suggestion.nakshatraName} • Pada ${suggestion.pada} • Moon Rashi: ${chart.moonRashi.sanskritName}",
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }

        item {
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(if (isHi) "पुत्र नाम सुझाव" else "Traditional Boy Names", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                    Text(suggestion.boyNames.joinToString("  •  "), style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.primary)
                    Spacer(Modifier.height(4.dp))
                    Text(if (isHi) "पुत्री नाम सुझाव" else "Traditional Girl Names", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                    Text(suggestion.girlNames.joinToString("  •  "), style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.secondary)
                }
            }
        }

        item { AdsterraBanner(placementTag = "naamkaran_bottom") }
        item { Spacer(Modifier.height(14.dp)) }
    }

    if (showCityPicker) {
        CityPickerDialog(
            currentCity = city,
            onSelect = { city = it },
            onDismiss = { showCityPicker = false }
        )
    }
}
