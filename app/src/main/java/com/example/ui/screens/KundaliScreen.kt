package com.example.ui.screens

import android.app.DatePickerDialog
import android.app.TimePickerDialog
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.calc.GunMilanResult
import com.example.data.calc.JanamKundali
import com.example.data.calc.KundaliCalculator
import com.example.data.model.CityLocation
import com.example.data.model.FamilyProfile
import com.example.ui.components.AdsterraBanner
import com.example.ui.components.CityPickerDialog
import com.example.ui.components.SectionHeader
import java.time.LocalDate
import java.time.LocalTime
import java.time.format.DateTimeFormatter
import java.util.Locale

@Composable
fun KundaliScreen(
    defaultCity: CityLocation,
    familyProfiles: List<FamilyProfile> = emptyList()
) {
    var mode by remember { mutableIntStateOf(0) } // 0 = Janam Kundali, 1 = Gun Milan

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChip(
                    selected = mode == 0,
                    onClick = { mode = 0 },
                    label = { Text("Janam Kundali") },
                    modifier = Modifier.testTag("kundali_tab_chart")
                )
                FilterChip(
                    selected = mode == 1,
                    onClick = { mode = 1 },
                    label = { Text("Gun Milan (36 pt)") },
                    modifier = Modifier.testTag("kundali_tab_milan")
                )
            }
        }

        if (mode == 0) {
            item { KundaliGeneratorSection(defaultCity = defaultCity, familyProfiles = familyProfiles) }
        } else {
            item { GunMilanSection(defaultCity = defaultCity) }
        }

        item { AdsterraBanner(placementTag = "kundali_mid") }

        item {
            Text(
                text = "Note: Planetary houses and Ashta Koota scores use approximate classical Lahiri sidereal formulas for educational and spiritual planning. Consult a qualified Jyotishi for formal marriage or ceremonial decisions.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(horizontal = 4.dp)
            )
        }
        item { Spacer(Modifier.height(14.dp)) }
    }
}

@Composable
private fun KundaliGeneratorSection(
    defaultCity: CityLocation,
    familyProfiles: List<FamilyProfile>
) {
    val context = LocalContext.current
    var name by remember { mutableStateOf("") }
    var date by remember { mutableStateOf(LocalDate.of(1996, 6, 15)) }
    var time by remember { mutableStateOf(LocalTime.of(8, 30)) }
    var city by remember { mutableStateOf(defaultCity) }
    var showCityPicker by remember { mutableStateOf(false) }
    var southIndianStyle by remember { mutableStateOf(false) }
    var kundali by remember {
        mutableStateOf<JanamKundali?>(
            KundaliCalculator.computeKundali("Sample Chart", date, time, city)
        )
    }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        if (familyProfiles.isNotEmpty()) {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(familyProfiles, key = { it.id }) { fp ->
                    FilterChip(
                        selected = name == fp.name,
                        onClick = {
                            name = fp.name
                            runCatching { LocalDate.parse(fp.birthDateIso) }.getOrNull()?.let { date = it }
                            runCatching { LocalTime.parse(fp.birthTimeIso) }.getOrNull()?.let { time = it }
                            city = CityLocation.findByName(fp.cityName)
                            kundali = KundaliCalculator.computeKundali(name, date, time, city)
                        },
                        label = { Text("${fp.name} (${fp.relation})") }
                    )
                }
            }
        }
        Surface(
            shape = RoundedCornerShape(18.dp),
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("Birth Details", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Full Name") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(
                        onClick = {
                            DatePickerDialog(
                                context,
                                { _, y, m, d -> date = LocalDate.of(y, m + 1, d) },
                                date.year, date.monthValue - 1, date.dayOfMonth
                            ).show()
                        },
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(Icons.Rounded.CalendarMonth, contentDescription = null)
                        Spacer(Modifier.padding(2.dp))
                        Text(date.format(DateTimeFormatter.ofPattern("d MMM yyyy", Locale.US)))
                    }
                    OutlinedButton(
                        onClick = {
                            TimePickerDialog(
                                context,
                                { _, h, min -> time = LocalTime.of(h, min) },
                                time.hour, time.minute, false
                            ).show()
                        },
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(Icons.Rounded.Schedule, contentDescription = null)
                        Spacer(Modifier.padding(2.dp))
                        Text(time.format(DateTimeFormatter.ofPattern("hh:mm a", Locale.US)))
                    }
                }
                OutlinedButton(
                    onClick = { showCityPicker = true },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Rounded.LocationOn, contentDescription = null)
                    Spacer(Modifier.padding(4.dp))
                    Text("Birth City: ${city.name}")
                }
                Button(
                    onClick = {
                        kundali = KundaliCalculator.computeKundali(name, date, time, city)
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("generate_kundali_button")
                ) {
                    Text("Generate Janam Kundali")
                }
            }
        }

        kundali?.let { chart ->
            SectionHeader(
                title = "${chart.name} — Lagna Chart",
                subtitle = if (southIndianStyle) "South Indian fixed-sign grid" else "North Indian diamond style (Houses 1–12)",
                trailing = {
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        FilterChip(
                            selected = !southIndianStyle,
                            onClick = { southIndianStyle = false },
                            label = { Text("North") },
                            modifier = Modifier.testTag("kundali_style_north")
                        )
                        FilterChip(
                            selected = southIndianStyle,
                            onClick = { southIndianStyle = true },
                            label = { Text("South") },
                            modifier = Modifier.testTag("kundali_style_south")
                        )
                    }
                }
            )
            if (southIndianStyle) {
                SouthIndianKundaliChart(signPlanets = chart.signPlanets)
            } else {
                NorthIndianKundaliChart(housePlanets = chart.housePlanets)
            }

            Surface(
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.65f),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    SummaryPair("Lagna (Ascendant)", "${chart.lagnaRashi.sanskritName} (${chart.lagnaRashi.englishName})")
                    SummaryPair("Moon Rashi", "${chart.moonRashi.sanskritName} (${chart.moonRashi.englishName})")
                    SummaryPair("Janam Nakshatra", "${chart.nakshatraName} • Pada ${chart.nakshatraPada}")
                    SummaryPair("Sun Sign", "${chart.sunRashi.sanskritName} (${chart.sunRashi.englishName})")
                    SummaryPair("Opening Mahadasha", chart.openingMahadasha)
                    SummaryPair("Mangal Dosha", if (chart.mangalDosha) "Present (Consult Jyotishi)" else "Not Present")
                }
            }

            if (chart.dashas.isNotEmpty()) {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text("Vimshottari Mahadasha Timeline", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                        chart.dashas.forEach { d ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = if (d.isCurrent) "● ${d.lord} (Current)" else d.lord,
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = if (d.isCurrent) FontWeight.Bold else FontWeight.Normal,
                                    color = if (d.isCurrent) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = "${d.startYear}–${d.endYear} (${d.durationYears}y)",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }

            Surface(
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Planetary Placements", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                    chart.planets.forEach { p ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("${p.planet} (${p.sanskrit})", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Medium)
                            Text(
                                "${p.rashi.sanskritName} ${"%.1f".format(p.degreeInSign)}° • H${p.house}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }
    }

    if (showCityPicker) {
        CityPickerDialog(
            currentCity = city,
            onSelect = { city = it },
            onDismiss = { showCityPicker = false }
        )
    }
}

@Composable
private fun GunMilanSection(defaultCity: CityLocation) {
    val context = LocalContext.current
    var brideName by remember { mutableStateOf("Bride") }
    var groomName by remember { mutableStateOf("Groom") }
    var brideDate by remember { mutableStateOf(LocalDate.of(1998, 4, 12)) }
    var groomDate by remember { mutableStateOf(LocalDate.of(1995, 11, 8)) }
    var result by remember {
        mutableStateOf<GunMilanResult?>(
            KundaliCalculator.computeGunMilan(
                KundaliCalculator.computeKundali("Bride", LocalDate.of(1998, 4, 12), LocalTime.of(9, 0), defaultCity),
                KundaliCalculator.computeKundali("Groom", LocalDate.of(1995, 11, 8), LocalTime.of(11, 0), defaultCity)
            )
        )
    }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Surface(
            shape = RoundedCornerShape(18.dp),
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("Ashta Koota Matching", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = brideName,
                        onValueChange = { brideName = it },
                        label = { Text("Bride Name") },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = groomName,
                        onValueChange = { groomName = it },
                        label = { Text("Groom Name") },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(
                        onClick = {
                            DatePickerDialog(
                                context,
                                { _, y, m, d -> brideDate = LocalDate.of(y, m + 1, d) },
                                brideDate.year, brideDate.monthValue - 1, brideDate.dayOfMonth
                            ).show()
                        },
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("Bride: ${brideDate.format(DateTimeFormatter.ofPattern("d MMM yy", Locale.US))}")
                    }
                    OutlinedButton(
                        onClick = {
                            DatePickerDialog(
                                context,
                                { _, y, m, d -> groomDate = LocalDate.of(y, m + 1, d) },
                                groomDate.year, groomDate.monthValue - 1, groomDate.dayOfMonth
                            ).show()
                        },
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("Groom: ${groomDate.format(DateTimeFormatter.ofPattern("d MMM yy", Locale.US))}")
                    }
                }
                Button(
                    onClick = {
                        val b = KundaliCalculator.computeKundali(brideName, brideDate, LocalTime.of(9, 0), defaultCity)
                        val g = KundaliCalculator.computeKundali(groomName, groomDate, LocalTime.of(9, 0), defaultCity)
                        result = KundaliCalculator.computeGunMilan(b, g)
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("calculate_gun_milan_button")
                ) {
                    Icon(Icons.Rounded.Favorite, contentDescription = null)
                    Spacer(Modifier.padding(4.dp))
                    Text("Match Kundalis")
                }
            }
        }

        result?.let { r ->
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.7f),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(r.verdict, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                    Text(
                        "${if (r.totalScore % 1.0 == 0.0) r.totalScore.toInt() else r.totalScore} / 36 Gunas",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )
                    LinearProgressIndicator(
                        progress = { (r.totalScore / 36.0).toFloat().coerceIn(0f, 1f) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(10.dp)
                            .clip(RoundedCornerShape(8.dp))
                    )
                    Text(
                        "${r.brideName}: ${r.brideRashi.sanskritName} (${r.brideNakshatra})  •  ${r.groomName}: ${r.groomRashi.sanskritName} (${r.groomNakshatra})",
                        style = MaterialTheme.typography.bodySmall,
                        textAlign = TextAlign.Center
                    )
                    Text(
                        r.summary,
                        style = MaterialTheme.typography.bodySmall,
                        textAlign = TextAlign.Center,
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                r.kootas.forEach { k ->
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(k.name, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                                Text(k.insight, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            Text(
                                "${if (k.obtained % 1.0 == 0.0) k.obtained.toInt() else k.obtained} / ${k.maxScore.toInt()}",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun NorthIndianKundaliChart(housePlanets: Map<Int, List<String>>) {
    val lineColor = MaterialTheme.colorScheme.primary
    val fillColor = MaterialTheme.colorScheme.surface
    val textColor = MaterialTheme.colorScheme.onSurface

    // Approximate normalized centers for houses 1..12 in a North Indian diamond Kundali
    val centers = mapOf(
        1 to Pair(0.50f, 0.25f),
        2 to Pair(0.25f, 0.12f),
        3 to Pair(0.12f, 0.25f),
        4 to Pair(0.25f, 0.50f),
        5 to Pair(0.12f, 0.75f),
        6 to Pair(0.25f, 0.88f),
        7 to Pair(0.50f, 0.75f),
        8 to Pair(0.75f, 0.88f),
        9 to Pair(0.88f, 0.75f),
        10 to Pair(0.75f, 0.50f),
        11 to Pair(0.88f, 0.25f),
        12 to Pair(0.75f, 0.12f)
    )

    Surface(
        shape = RoundedCornerShape(16.dp),
        color = fillColor,
        border = BorderStroke(1.5.dp, lineColor.copy(alpha = 0.7f)),
        modifier = Modifier
            .fillMaxWidth()
            .aspectRatio(1f)
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val w = size.width
                val h = size.height
                val stroke = Stroke(width = 3.5f)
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
                drawPath(diamond, color = lineColor, style = stroke)
            }
            centers.forEach { (house, pos) ->
                val items = housePlanets[house].orEmpty().joinToString(" ")
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                ) {
                    Text(
                        text = if (items.isBlank()) "H$house" else "H$house\n$items",
                        color = if (items.isBlank()) textColor.copy(alpha = 0.45f) else textColor,
                        fontSize = 11.sp,
                        lineHeight = 13.sp,
                        fontWeight = if (items.isNotBlank()) FontWeight.Bold else FontWeight.Normal,
                        textAlign = TextAlign.Center,
                        modifier = Modifier
                            .align(Alignment.TopStart)
                            .padding(
                                start = (pos.first * 270).dp.coerceAtLeast(8.dp),
                                top = (pos.second * 270).dp.coerceAtLeast(8.dp)
                            )
                    )
                }
            }
        }
    }
}

@Composable
private fun SouthIndianKundaliChart(signPlanets: Map<Int, List<String>>) {
    val lineColor = MaterialTheme.colorScheme.primary
    val fillColor = MaterialTheme.colorScheme.surface
    val textColor = MaterialTheme.colorScheme.onSurface
    val signLabels = mapOf(
        1 to "Mesha", 2 to "Vrish", 3 to "Mith", 4 to "Kark",
        5 to "Simha", 6 to "Kanya", 7 to "Tula", 8 to "Vrishc",
        9 to "Dhanu", 10 to "Makar", 11 to "Kumbh", 12 to "Meena"
    )
    // Fixed South Indian 4x4 sign layout (0 = hollow center)
    val gridRows = listOf(
        listOf(12, 1, 2, 3),
        listOf(11, 0, 0, 4),
        listOf(10, 0, 0, 5),
        listOf(9, 8, 7, 6)
    )

    Surface(
        shape = RoundedCornerShape(16.dp),
        color = fillColor,
        border = BorderStroke(1.5.dp, lineColor.copy(alpha = 0.7f)),
        modifier = Modifier
            .fillMaxWidth()
            .aspectRatio(1f)
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            gridRows.forEachIndexed { rowIdx, row ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                ) {
                    row.forEachIndexed { colIdx, signNum ->
                        val isCenter = signNum == 0
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxSize()
                                .background(
                                    if (isCenter) MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.35f)
                                    else Color.Transparent
                                )
                                .let { mod ->
                                    if (isCenter) mod else mod
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            if (!isCenter) {
                                // Draw crisp border box for outer sign cells
                                Canvas(modifier = Modifier.fillMaxSize()) {
                                    drawRect(
                                        color = lineColor.copy(alpha = 0.55f),
                                        style = Stroke(width = 2.5f)
                                    )
                                }
                                val planets = signPlanets[signNum].orEmpty().joinToString("\n")
                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.Center,
                                    modifier = Modifier.padding(4.dp)
                                ) {
                                    Text(
                                        text = signLabels[signNum].orEmpty(),
                                        fontSize = 10.sp,
                                        color = lineColor.copy(alpha = 0.8f),
                                        fontWeight = FontWeight.Medium,
                                        textAlign = TextAlign.Center,
                                        maxLines = 1
                                    )
                                    if (planets.isNotBlank()) {
                                        Text(
                                            text = planets,
                                            fontSize = 11.sp,
                                            lineHeight = 13.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = textColor,
                                            textAlign = TextAlign.Center
                                        )
                                    }
                                }
                            } else if (rowIdx == 1 && colIdx == 1) {
                                Text(
                                    text = "Rashi",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = lineColor
                                )
                            } else if (rowIdx == 2 && colIdx == 2) {
                                Text(
                                    text = "Chakra",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = lineColor
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SummaryPair(label: String, value: String) {
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(label, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSecondaryContainer.copy(alpha = 0.8f))
        Text(value, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSecondaryContainer)
    }
}
