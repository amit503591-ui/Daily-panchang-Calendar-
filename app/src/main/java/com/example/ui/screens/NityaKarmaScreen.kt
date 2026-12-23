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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.PictureAsPdf
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.calc.AstrologyExtendedCalculator
import com.example.data.model.AppLanguage
import com.example.data.model.CalendarSystem
import com.example.data.model.CityLocation
import com.example.data.model.DailyPanchang
import com.example.data.model.NityaKarmaCatalog
import com.example.ui.components.SectionHeader
import com.example.ui.i18n.LocalAppStrings
import com.example.ui.share.PanchangPdfExporter

@Composable
fun NityaKarmaScreen(
    panchang: DailyPanchang,
    city: CityLocation,
    calendarSystem: CalendarSystem,
    checkedIds: Set<String>,
    onToggleStep: (String) -> Unit,
    onExportFeedback: (String) -> Unit
) {
    val context = LocalContext.current
    val s = LocalAppStrings.current
    val isHi = s.language == AppLanguage.HINDI || s.language == AppLanguage.SANSKRIT || s.language == AppLanguage.MARATHI

    val slotWindows = remember(panchang.sunriseTime, panchang.sunsetTime) {
        AstrologyExtendedCalculator.computeSandhyaTimes(panchang.sunriseTime, panchang.sunsetTime)
    }
    val completedCount = NityaKarmaCatalog.STEPS.count { it.id in checkedIds }
    val progress = completedCount.toFloat() / NityaKarmaCatalog.STEPS.size.toFloat()

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            SectionHeader(
                title = if (isHi) "नित्य कर्म एवं संध्या दिनचर्या" else "Nitya Karma & Sandhya Routine",
                subtitle = "${panchang.city.name} • Sunrise ${panchang.sunriseTime} • Sunset ${panchang.sunsetTime}"
            )
            LinearProgressIndicator(
                progress = { progress },
                modifier = Modifier.fillMaxWidth().height(8.dp).clip(RoundedCornerShape(50))
            )
            Spacer(Modifier.height(4.dp))
            Text(
                "$completedCount / ${NityaKarmaCatalog.STEPS.size} ${if (isHi) "आज पूर्ण" else "completed today"}",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.primary
            )
        }

        slotWindows.forEach { (slotKey, slotTitle, windowText) ->
            val steps = NityaKarmaCatalog.STEPS.filter { it.slotKey == slotKey }
            item(key = "hdr_$slotKey") {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(slotTitle, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                    Text(windowText, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
            items(steps, key = { it.id }) { step ->
                val done = step.id in checkedIds
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .clickable { onToggleStep(step.id) }
                ) {
                    Row(
                        modifier = Modifier.padding(10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Checkbox(checked = done, onCheckedChange = { onToggleStep(step.id) })
                        Column(modifier = Modifier.weight(1f)) {
                            Text(if (isHi) step.titleHi else step.titleEn, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                            Text(if (isHi) step.descHi else step.descEn, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }
            }
        }

        item {
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.4f),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.35f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        if (isHi) "प्रिंट करने योग्य पंचांग PDF निर्यात" else "Printable Panchang PDF Export",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        if (isHi) "${city.name} के लिए मासिक या वार्षिक A4 PDF बनाएं।" else "Create a clean A4 PDF table with Tithi, Nakshatra, Sunrise/Sunset, Rahu Kaal & festivals.",
                        style = MaterialTheme.typography.bodySmall
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                        Button(
                            onClick = {
                                PanchangPdfExporter.exportAndShare(context, panchang.date.year, panchang.date.monthValue, city, calendarSystem)
                                    .onFailure { onExportFeedback("Unable to generate PDF right now.") }
                            },
                            modifier = Modifier.weight(1f).testTag("export_month_pdf_btn")
                        ) {
                            Icon(Icons.Rounded.PictureAsPdf, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text(if (isHi) "मासिक PDF" else "Month PDF")
                        }
                        OutlinedButton(
                            onClick = {
                                PanchangPdfExporter.exportAndShare(context, panchang.date.year, null, city, calendarSystem)
                                    .onFailure { onExportFeedback("Unable to generate PDF right now.") }
                            },
                            modifier = Modifier.weight(1f).testTag("export_year_pdf_btn")
                        ) {
                            Icon(Icons.Rounded.PictureAsPdf, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text(if (isHi) "वार्षिक PDF" else "Year PDF")
                        }
                    }
                }
            }
        }
        item { Spacer(Modifier.height(14.dp)) }
    }
}
