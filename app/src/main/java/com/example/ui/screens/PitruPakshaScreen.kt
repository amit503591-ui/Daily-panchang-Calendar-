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
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.calc.AstrologyExtendedCalculator
import com.example.data.model.AppLanguage
import com.example.data.model.CityLocation
import com.example.data.model.PitruTithiEntry
import com.example.ui.components.SectionHeader
import com.example.ui.i18n.LocalAppStrings
import java.time.format.DateTimeFormatter
import java.util.UUID

private val LUNAR_MONTHS = listOf(
    "Chaitra", "Vaishakha", "Jyeshtha", "Ashadha", "Shravana", "Bhadrapada",
    "Ashwin", "Kartika", "Margashirsha", "Pausha", "Magha", "Phalguna"
)

@Composable
fun PitruPakshaScreen(
    city: CityLocation,
    entries: List<PitruTithiEntry>,
    onAddEntry: (PitruTithiEntry) -> Unit,
    onDeleteEntry: (String) -> Unit,
    onAddReminder: (title: String, dateIso: String, note: String) -> Unit
) {
    val s = LocalAppStrings.current
    val isHi = s.language == AppLanguage.HINDI || s.language == AppLanguage.SANSKRIT || s.language == AppLanguage.MARATHI
    var showAddDialog by remember { mutableStateOf(false) }
    val dateFmt = remember { DateTimeFormatter.ofPattern("dd MMM yyyy (EEE)") }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            SectionHeader(
                title = if (isHi) "पितृ पक्ष एवं पुण्यतिथि ट्रैकर" else "Pitru Paksha & Punyatithi Tracker",
                subtitle = if (isHi) "पूर्वजों की तिथि सहेजें — हर वर्ष स्वतः अंग्रेजी तारीख पाएं" else "Store ancestral lunar tithis & auto-find next annual Gregorian date"
            )
            Button(
                onClick = { showAddDialog = true },
                modifier = Modifier.fillMaxWidth().testTag("pitru_add_button")
            ) {
                Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(6.dp))
                Text(if (isHi) "पुण्यतिथि जोड़ें" else "Add Ancestral Tithi")
            }
        }

        if (entries.isEmpty()) {
            item {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        if (isHi) "अभी कोई तिथि सहेजी नहीं गई है। ऊपर दिए बटन से दादा/दादी या पूर्वजों की तिथि जोड़ें।"
                        else "No ancestral tithis saved yet. Add a family Punyatithi above to automatically calculate its yearly date and set reminders.",
                        style = MaterialTheme.typography.bodyMedium,
                        modifier = Modifier.padding(16.dp)
                    )
                }
            }
        }

        items(entries, key = { it.id }) { entry ->
            val nextDate = remember(entry, city) {
                AstrologyExtendedCalculator.resolveAnnualTithiDate(
                    monthKeyword = entry.lunarMonth,
                    paksha = entry.paksha,
                    tithiNumber = entry.tithiNumber,
                    city = city
                )
            }
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("${entry.ancestorName} (${entry.relation})", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                            Text(
                                "${entry.lunarMonth} • ${entry.paksha} Paksha • Tithi ${entry.tithiNumber}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        IconButton(onClick = { onDeleteEntry(entry.id) }) {
                            Icon(Icons.Rounded.DeleteOutline, contentDescription = "Delete", tint = MaterialTheme.colorScheme.error)
                        }
                    }

                    Text(
                        if (nextDate != null) "${if (isHi) "अगली तिथि" else "Next date"}: ${nextDate.format(dateFmt)}"
                        else if (isHi) "आगामी 420 दिनों में खोज जारी" else "Checking next lunar cycle",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.SemiBold
                    )

                    if (entry.note.isNotBlank()) {
                        Text(entry.note, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }

                    if (nextDate != null) {
                        OutlinedButton(onClick = {
                            onAddReminder(
                                "${entry.ancestorName} Punyatithi",
                                nextDate.toString(),
                                "${entry.lunarMonth} ${entry.paksha} Tithi ${entry.tithiNumber}"
                            )
                        }) {
                            Icon(Icons.Rounded.NotificationsActive, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(if (isHi) "स्मरण-पत्र सेट करें" else "Set Remembrance Alert")
                        }
                    }
                }
            }
        }
        item { Spacer(Modifier.height(14.dp)) }
    }

    if (showAddDialog) {
        var name by remember { mutableStateOf("") }
        var relation by remember { mutableStateOf(if (isHi) "पितामह" else "Grandfather") }
        var month by remember { mutableStateOf("Ashwin") }
        var paksha by remember { mutableStateOf("Krishna") }
        var tithiNum by remember { mutableIntStateOf(15) }
        var note by remember { mutableStateOf("") }

        AlertDialog(
            onDismissRequest = { showAddDialog = false },
            title = { Text(if (isHi) "नई पुण्यतिथि जोड़ें" else "Add Punyatithi") },
            text = {
                LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    item {
                        OutlinedTextField(name, { name = it }, label = { Text(if (isHi) "नाम" else "Ancestor Name") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
                    }
                    item {
                        OutlinedTextField(relation, { relation = it }, label = { Text(if (isHi) "संबंध" else "Relation") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
                    }
                    item {
                        Text(if (isHi) "मास" else "Lunar Month", style = MaterialTheme.typography.labelLarge)
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            items(LUNAR_MONTHS) { m ->
                                FilterChip(selected = month == m, onClick = { month = m }, label = { Text(m) })
                            }
                        }
                    }
                    item {
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            listOf("Krishna", "Shukla").forEach { pk ->
                                FilterChip(selected = paksha == pk, onClick = { paksha = pk }, label = { Text("$pk Paksha") })
                            }
                        }
                    }
                    item {
                        Text(if (isHi) "तिथि (1–15)" else "Tithi (1–15)", style = MaterialTheme.typography.labelLarge)
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                            items((1..15).toList()) { n ->
                                FilterChip(selected = tithiNum == n, onClick = { tithiNum = n }, label = { Text("$n") })
                            }
                        }
                    }
                    item {
                        OutlinedTextField(note, { note = it }, label = { Text(if (isHi) "टिप्पणी (वैकल्पिक)" else "Note (optional)") }, modifier = Modifier.fillMaxWidth())
                    }
                }
            },
            confirmButton = {
                Button(
                    enabled = name.isNotBlank(),
                    onClick = {
                        onAddEntry(
                            PitruTithiEntry(
                                id = UUID.randomUUID().toString(),
                                ancestorName = name.trim(),
                                relation = relation.trim().ifBlank { "Elder" },
                                lunarMonth = month,
                                paksha = paksha,
                                tithiNumber = tithiNum,
                                note = note.trim()
                            )
                        )
                        showAddDialog = false
                    }
                ) { Text(if (isHi) "सहेजें" else "Save") }
            },
            dismissButton = {
                TextButton(onClick = { showAddDialog = false }) { Text(if (isHi) "रद्द" else "Cancel") }
            }
        )
    }
}
