package com.example.ui.screens

import android.content.Intent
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
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.WarningAmber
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
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.calc.GunMilanResult
import com.example.data.calc.KundaliCalculator
import com.example.data.model.AppLanguage
import com.example.data.model.CityLocation
import com.example.data.model.FamilyProfile
import com.example.ui.components.SectionHeader
import com.example.ui.i18n.LocalAppStrings
import java.time.LocalDate
import java.time.LocalTime

@Composable
fun KundaliMilanScreen(
    defaultCity: CityLocation,
    familyProfiles: List<FamilyProfile>
) {
    val context = LocalContext.current
    val s = LocalAppStrings.current
    val isHi = s.language == AppLanguage.HINDI || s.language == AppLanguage.SANSKRIT || s.language == AppLanguage.MARATHI

    var brideName by remember { mutableStateOf("Radha") }
    var brideDate by remember { mutableStateOf("1997-08-18") }
    var brideTime by remember { mutableStateOf("07:30") }

    var groomName by remember { mutableStateOf("Krishna") }
    var groomDate by remember { mutableStateOf("1995-04-12") }
    var groomTime by remember { mutableStateOf("10:15") }

    var result by remember { mutableStateOf<GunMilanResult?>(null) }
    var brideManglik by remember { mutableStateOf(false) }
    var groomManglik by remember { mutableStateOf(false) }
    var errorMsg by remember { mutableStateOf<String?>(null) }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            SectionHeader(
                title = if (isHi) "कुंडली मिलान (36 गुण अष्टकूट)" else "Kundali Milan (36-Guna Ashtakoot)",
                subtitle = if (isHi) "दोनों जन्म विवरण दर्ज करें या परिवार प्रोफ़ाइल चुनें" else "Compare two charts for Guna score, Nadi & Mangal Dosha"
            )
        }

        if (familyProfiles.isNotEmpty()) {
            item {
                Text(
                    if (isHi) "वधू के लिए प्रोफ़ाइल चुनें:" else "Quick-fill Bride:",
                    style = MaterialTheme.typography.labelLarge
                )
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(familyProfiles, key = { "b_${it.id}" }) { fp ->
                        FilterChip(
                            selected = brideName == fp.name,
                            onClick = {
                                brideName = fp.name
                                brideDate = fp.birthDateIso
                                brideTime = fp.birthTimeIso
                            },
                            label = { Text(fp.name) }
                        )
                    }
                }
                Spacer(Modifier.height(6.dp))
                Text(
                    if (isHi) "वर के लिए प्रोफ़ाइल चुनें:" else "Quick-fill Groom:",
                    style = MaterialTheme.typography.labelLarge
                )
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(familyProfiles, key = { "g_${it.id}" }) { fp ->
                        FilterChip(
                            selected = groomName == fp.name,
                            onClick = {
                                groomName = fp.name
                                groomDate = fp.birthDateIso
                                groomTime = fp.birthTimeIso
                            },
                            label = { Text(fp.name) }
                        )
                    }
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
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(if (isHi) "वधू विवरण" else "Bride Details", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                    OutlinedTextField(brideName, { brideName = it }, label = { Text(if (isHi) "नाम" else "Name") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(brideDate, { brideDate = it }, label = { Text("YYYY-MM-DD") }, modifier = Modifier.weight(1f), singleLine = true)
                        OutlinedTextField(brideTime, { brideTime = it }, label = { Text("HH:MM") }, modifier = Modifier.weight(0.75f), singleLine = true)
                    }
                    Spacer(Modifier.height(4.dp))
                    Text(if (isHi) "वर विवरण" else "Groom Details", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                    OutlinedTextField(groomName, { groomName = it }, label = { Text(if (isHi) "नाम" else "Name") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(groomDate, { groomDate = it }, label = { Text("YYYY-MM-DD") }, modifier = Modifier.weight(1f), singleLine = true)
                        OutlinedTextField(groomTime, { groomTime = it }, label = { Text("HH:MM") }, modifier = Modifier.weight(0.75f), singleLine = true)
                    }

                    errorMsg?.let { Text(it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall) }

                    Button(
                        onClick = {
                            val bRes = runCatching { LocalDate.parse(brideDate.trim()) to LocalTime.parse(brideTime.trim()) }
                            val gRes = runCatching { LocalDate.parse(groomDate.trim()) to LocalTime.parse(groomTime.trim()) }
                            if (bRes.isFailure || gRes.isFailure) {
                                errorMsg = if (isHi) "तिथि YYYY-MM-DD और समय HH:MM प्रारूप में लिखें।" else "Use YYYY-MM-DD for date and HH:MM (24h) for time."
                            } else {
                                errorMsg = null
                                val (bd, bt) = bRes.getOrThrow()
                                val (gd, gt) = gRes.getOrThrow()
                                val bChart = KundaliCalculator.computeKundali(brideName, bd, bt, defaultCity)
                                val gChart = KundaliCalculator.computeKundali(groomName, gd, gt, defaultCity)
                                brideManglik = bChart.mangalDosha
                                groomManglik = gChart.mangalDosha
                                result = KundaliCalculator.computeGunMilan(bChart, gChart)
                            }
                        },
                        modifier = Modifier.fillMaxWidth().testTag("milan_calculate_btn")
                    ) {
                        Icon(Icons.Rounded.Favorite, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(if (isHi) "गुण मिलान करें" else "Calculate 36-Guna Match")
                    }
                }
            }
        }

        result?.let { r ->
            item {
                val badgeColor = when {
                    r.totalScore >= 24.0 -> Color(0xFF2E7D32)
                    r.totalScore >= 18.0 -> Color(0xFFE65100)
                    else -> Color(0xFFC62828)
                }
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f),
                    border = BorderStroke(1.5.dp, badgeColor.copy(alpha = 0.5f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("${r.totalScore.toString().removeSuffix(".0")} / 36 • ${r.verdict}", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold, color = badgeColor)
                        Text("${r.brideName}: ${r.brideRashi.sanskritName} (${r.brideNakshatra})", style = MaterialTheme.typography.bodyMedium)
                        Text("${r.groomName}: ${r.groomRashi.sanskritName} (${r.groomNakshatra})", style = MaterialTheme.typography.bodyMedium)
                        LinearProgressIndicator(
                            progress = { (r.totalScore / 36.0).toFloat().coerceIn(0f, 1f) },
                            modifier = Modifier.fillMaxWidth().height(8.dp).clip(RoundedCornerShape(50)),
                            color = badgeColor
                        )
                        Text(r.summary, style = MaterialTheme.typography.bodySmall)

                        if (brideManglik || groomManglik || r.nadiDosha) {
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Rounded.WarningAmber, contentDescription = null, tint = Color(0xFFE65100), modifier = Modifier.size(18.dp))
                                Text(
                                    buildString {
                                        if (r.nadiDosha) append("Nadi Dosha • ")
                                        if (brideManglik && groomManglik) append("Both charts Manglik (often balances out)")
                                        else if (brideManglik) append("${r.brideName}: Mangal Dosha noted")
                                        else if (groomManglik) append("${r.groomName}: Mangal Dosha noted")
                                    },
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.SemiBold,
                                    color = Color(0xFFE65100)
                                )
                            }
                        }

                        OutlinedButton(
                            onClick = {
                                val text = buildString {
                                    appendLine("Surya Panchang • Kundali Milan")
                                    appendLine("${r.brideName} & ${r.groomName}")
                                    appendLine("Score: ${r.totalScore} / 36 — ${r.verdict}")
                                    r.kootas.forEach { appendLine("- ${it.name}: ${it.obtained}/${it.maxScore}") }
                                    append(r.summary)
                                }
                                context.startActivity(Intent.createChooser(Intent(Intent.ACTION_SEND).apply {
                                    type = "text/plain"
                                    putExtra(Intent.EXTRA_TEXT, text)
                                }, "Share Match Summary"))
                            },
                            modifier = Modifier.testTag("milan_share_btn")
                        ) {
                            Icon(Icons.Rounded.Share, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(if (isHi) "परिणाम साझा करें" else "Share Match Summary")
                        }
                    }
                }
            }

            items(r.kootas, key = { it.name }) { k ->
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(k.name, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                            Text(k.insight, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        Text(
                            "${k.obtained.toString().removeSuffix(".0")} / ${k.maxScore.toString().removeSuffix(".0")}",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }
        }
        item { Spacer(Modifier.height(14.dp)) }
    }
}
