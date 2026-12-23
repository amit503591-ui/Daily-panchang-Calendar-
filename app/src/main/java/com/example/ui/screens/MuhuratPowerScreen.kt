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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.BookmarkAdd
import androidx.compose.material.icons.rounded.Event
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.calc.AdvancedJyotishCalculator
import com.example.data.calc.MuhuratPowerMatch
import com.example.data.calc.PowerEventType
import com.example.data.model.AppLanguage
import com.example.data.model.CityLocation
import com.example.data.model.Rashi
import com.example.ui.components.SectionHeader
import com.example.ui.i18n.LocalAppStrings
import com.example.ui.share.NativeCalendarHelper
import java.time.format.DateTimeFormatter

@Composable
fun MuhuratPowerScreen(
    birthRashi: Rashi,
    birthNakshatraIndex: Int,
    city: CityLocation,
    onBookmark: (eventName: String, match: MuhuratPowerMatch) -> Unit
) {
    val context = LocalContext.current
    val s = LocalAppStrings.current
    val isHi = s.language == AppLanguage.HINDI || s.language == AppLanguage.SANSKRIT || s.language == AppLanguage.MARATHI

    var selectedEvent by remember { mutableStateOf(PowerEventType.GRIHA_PRAVESH) }
    val results = remember(selectedEvent, birthRashi, birthNakshatraIndex, city) {
        AdvancedJyotishCalculator.findTopMuhurats(
            eventType = selectedEvent,
            birthRashi = birthRashi,
            birthNakshatraIndex = birthNakshatraIndex,
            city = city,
            daysToScan = 90
        )
    }
    val dateFmt = remember { DateTimeFormatter.ofPattern("dd MMM yyyy (EEE)") }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            SectionHeader(
                title = if (isHi) "90-दिवसीय शुभ मुहूर्त स्कोरर" else "Multi-Factor Muhurat Power Finder",
                subtitle = if (isHi) "तिथि, नक्षत्र, ताराबल, पंचक, भद्रा व अस्त की संयुक्त गणना" else "Scans 90 days scoring Tithi, Nakshatra, Tara/Chandrabala & Doshas"
            )
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(PowerEventType.entries, key = { it.name }) { ev ->
                    FilterChip(
                        selected = selectedEvent == ev,
                        onClick = { selectedEvent = ev },
                        label = { Text(if (isHi) ev.labelHi else ev.labelEn) },
                        modifier = Modifier.testTag("power_event_${ev.name.lowercase()}")
                    )
                }
            }
        }

        items(results, key = { it.date.toString() }) { m ->
            val tone = when (m.grade) {
                "Golden" -> Color(0xFF2E7D32)
                "Strong" -> Color(0xFFE65100)
                else -> MaterialTheme.colorScheme.onSurfaceVariant
            }
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(if (m.grade == "Golden") 1.5.dp else 1.dp, if (m.grade == "Golden") tone.copy(alpha = 0.55f) else MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(m.date.format(dateFmt), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = tone.copy(alpha = 0.14f)
                        ) {
                            Text(
                                "${m.score}/100 • ${m.grade}",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = tone,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                            )
                        }
                    }
                    Text("${m.tithiLabel} • ${m.nakshatraLabel} • Abhijit ${m.abhijitWindow}", style = MaterialTheme.typography.bodySmall)
                    if (m.highlights.isNotEmpty()) {
                        Text("✓ ${m.highlights.joinToString(" • ")}", style = MaterialTheme.typography.labelSmall, color = Color(0xFF2E7D32))
                    }
                    if (m.cautions.isNotEmpty()) {
                        Text("⚠ ${m.cautions.joinToString(" • ")}", style = MaterialTheme.typography.labelSmall, color = Color(0xFFC62828))
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(onClick = { onBookmark(selectedEvent.labelEn, m) }) {
                            Icon(Icons.Rounded.BookmarkAdd, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text(if (isHi) "सहेजें" else "Save")
                        }
                        OutlinedButton(onClick = {
                            NativeCalendarHelper.openInsertEvent(
                                context = context,
                                date = m.date,
                                title = "${selectedEvent.labelEn} Muhurat",
                                description = "Score ${m.score}/100 (${m.grade}) • ${m.tithiLabel}, ${m.nakshatraLabel}\nAbhijit: ${m.abhijitWindow}",
                                location = city.name
                            )
                        }) {
                            Icon(Icons.Rounded.Event, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text(if (isHi) "कैलेंडर में जोड़ें" else "Add to Calendar")
                        }
                    }
                }
            }
        }
        item { Spacer(Modifier.height(14.dp)) }
    }
}
