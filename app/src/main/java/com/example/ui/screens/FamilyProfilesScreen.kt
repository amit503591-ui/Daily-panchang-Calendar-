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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Person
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
import com.example.data.calc.VedicExtrasCalculator
import com.example.data.model.AppLanguage
import com.example.data.model.CityLocation
import com.example.data.model.FamilyProfile
import com.example.ui.components.AdsterraBanner
import com.example.ui.components.SectionHeader
import com.example.ui.i18n.LocalAppStrings
import java.time.LocalDate
import java.time.LocalTime
import java.util.UUID

@Composable
fun FamilyProfilesScreen(
    profiles: List<FamilyProfile>,
    activeProfileId: String,
    defaultCity: CityLocation,
    onAddProfile: (FamilyProfile) -> Unit,
    onDeleteProfile: (String) -> Unit,
    onActivateProfile: (FamilyProfile) -> Unit
) {
    val s = LocalAppStrings.current
    val isHi = s.language == AppLanguage.HINDI || s.language == AppLanguage.SANSKRIT || s.language == AppLanguage.MARATHI
    var showAdd by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            SectionHeader(
                title = if (isHi) "परिवार जन्म प्रोफ़ाइल" else "Family Profiles",
                subtitle = if (isHi) "स्थानीय रूप से सहेजें — तुरंत राशि, ताराबल व कुंडली बदलें" else "Save locally to switch Rashi, Tarabala & Kundali in one tap",
                trailing = {
                    Button(
                        onClick = { showAdd = true },
                        modifier = Modifier.testTag("add_family_profile_button")
                    ) {
                        Icon(Icons.Rounded.Add, contentDescription = null)
                        Spacer(Modifier.padding(2.dp))
                        Text(s.add)
                    }
                }
            )
        }

        if (profiles.isEmpty()) {
            item {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = if (isHi) "अभी कोई प्रोफ़ाइल नहीं है। स्वयं या परिवार के सदस्य की जन्म जानकारी जोड़ें।"
                        else "No profiles saved yet. Add yourself or family members to quickly switch Rashifal, Tarabala, and Kundali charts offline.",
                        style = MaterialTheme.typography.bodySmall,
                        modifier = Modifier.padding(16.dp)
                    )
                }
            }
        } else {
            items(profiles, key = { it.id }) { fp ->
                val isActive = fp.id == activeProfileId
                val nakName = VedicExtrasCalculator.NAKSHATRA_NAMES.getOrElse(fp.nakshatraIndex) { "Ashwini" }
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = if (isActive) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f)
                    else MaterialTheme.colorScheme.surface,
                    border = BorderStroke(
                        1.dp,
                        if (isActive) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant
                    ),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(
                            imageVector = if (isActive) Icons.Rounded.CheckCircle else Icons.Rounded.Person,
                            contentDescription = null,
                            tint = if (isActive) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text("${fp.name} (${fp.relation})", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                            Text(
                                text = "${fp.rashiCode} • $nakName • ${fp.birthDateIso}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        if (!isActive) {
                            OutlinedButton(onClick = { onActivateProfile(fp) }) {
                                Text(if (isHi) "चुनें" else "Use")
                            }
                        }
                        IconButton(onClick = { onDeleteProfile(fp.id) }) {
                            Icon(Icons.Rounded.DeleteOutline, contentDescription = "Delete profile", tint = MaterialTheme.colorScheme.error)
                        }
                    }
                }
            }
        }

        item { AdsterraBanner(placementTag = "profiles_bottom") }
        item { Spacer(Modifier.height(14.dp)) }
    }

    if (showAdd) {
        AddProfileDialog(
            defaultCity = defaultCity,
            onSave = { fp ->
                onAddProfile(fp)
                showAdd = false
            },
            onDismiss = { showAdd = false }
        )
    }
}

@Composable
private fun AddProfileDialog(
    defaultCity: CityLocation,
    onSave: (FamilyProfile) -> Unit,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    var name by remember { mutableStateOf("") }
    var relation by remember { mutableStateOf("Self") }
    var date by remember { mutableStateOf(LocalDate.of(1995, 5, 10)) }
    var time by remember { mutableStateOf(LocalTime.of(8, 0)) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Add Family Member", style = MaterialTheme.typography.headlineSmall) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Name") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf("Self", "Spouse", "Child", "Parent").forEach { rel ->
                        FilterChip(
                            selected = relation == rel,
                            onClick = { relation = rel },
                            label = { Text(rel) }
                        )
                    }
                }
                OutlinedButton(
                    onClick = {
                        DatePickerDialog(
                            context,
                            { _, y, m, d -> date = LocalDate.of(y, m + 1, d) },
                            date.year, date.monthValue - 1, date.dayOfMonth
                        ).show()
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Birth Date: $date")
                }
                OutlinedButton(
                    onClick = {
                        TimePickerDialog(
                            context,
                            { _, h, min -> time = LocalTime.of(h, min) },
                            time.hour, time.minute, false
                        ).show()
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Birth Time: $time")
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val computed = KundaliCalculator.computeKundali(name.trim(), date, time, defaultCity)
                    onSave(
                        FamilyProfile(
                            id = UUID.randomUUID().toString(),
                            name = name.trim(),
                            relation = relation,
                            birthDateIso = date.toString(),
                            birthTimeIso = time.toString(),
                            cityName = defaultCity.name,
                            rashiCode = computed.moonRashi.code,
                            nakshatraIndex = computed.nakshatraIndex
                        )
                    )
                },
                enabled = name.isNotBlank()
            ) {
                Text("Save")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}
