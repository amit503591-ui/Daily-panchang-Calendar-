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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Brightness3
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.WbSunny
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.calc.GrahanAndTransitData
import com.example.data.model.AppLanguage
import com.example.data.model.DailyPanchang
import com.example.ui.components.AdsterraBanner
import com.example.ui.components.SectionHeader
import com.example.ui.i18n.LocalAppStrings
import java.time.format.DateTimeFormatter
import java.util.Locale

@Composable
fun GrahanTransitScreen(panchang: DailyPanchang) {
    val s = LocalAppStrings.current
    val isHi = s.language == AppLanguage.HINDI || s.language == AppLanguage.SANSKRIT || s.language == AppLanguage.MARATHI
    val fmt = remember { DateTimeFormatter.ofPattern("d MMM yyyy", Locale.US) }
    val parana = remember(panchang.date, panchang.tithiNumber, panchang.sunriseTime) {
        GrahanAndTransitData.nextEkadashiParanaFrom(panchang)
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            SectionHeader(
                title = if (isHi) "आगामी एकादशी पारण समय" else "Ekadashi & Parana Window",
                subtitle = if (isHi) "सूर्योदय व द्वादशी के अनुसार व्रत खोलने का समय" else "Estimated fast-breaking timing after Dwadashi sunrise"
            )
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.55f),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.secondary.copy(alpha = 0.35f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = if (isHi) parana.titleHi else parana.title,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Ekadashi: ${parana.fastDate.format(fmt)} • Parana: ${parana.date.format(fmt)}",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = "Window: ${parana.paranaWindow}",
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.SemiBold
                    )
                    Text(
                        text = if (isHi) parana.paranaNoteHi else parana.paranaNoteEn,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        item { AdsterraBanner(placementTag = "grahan_mid") }

        item {
            SectionHeader(
                title = if (isHi) "सूर्य व चंद्र ग्रहण (2026–2028)" else "Surya & Chandra Grahan (2026–2028)",
                subtitle = if (isHi) "सूतक समय एवं भारत में दृश्यता" else "Visibility, contact timings & Sutak guidance"
            )
        }

        items(GrahanAndTransitData.GRAHAN_EVENTS, key = { "${it.date}_${it.type}" }) { ev ->
            val isSolar = ev.type.contains("Solar", ignoreCase = true)
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(
                            imageVector = if (isSolar) Icons.Rounded.WbSunny else Icons.Rounded.Brightness3,
                            contentDescription = null,
                            tint = if (isSolar) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(20.dp)
                        )
                        Text(
                            text = if (isHi) ev.titleHi else ev.title,
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.weight(1f)
                        )
                        Text(
                            text = ev.date.format(fmt),
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                    Text(
                        text = if (isHi) ev.visibilityHi else ev.visibility,
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.Medium
                    )
                    Text(
                        text = "${ev.startTime} → Peak ${ev.peakTime} → ${ev.endTime}",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = "Sutak: ${ev.sutakWindow}",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.tertiary
                    )
                    Text(
                        text = if (isHi) ev.noteHi else ev.note,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        item {
            SectionHeader(
                title = if (isHi) "प्रमुख ग्रह गोचर एवं संक्रांति" else "Major Planetary Transits (Gochar)",
                subtitle = if (isHi) "गुरु, शनि, राहु-केतु एवं सूर्य संक्रांति" else "Jupiter, Saturn, Rahu-Ketu & Solar Sankranti dates"
            )
        }

        items(GrahanAndTransitData.PLANETARY_TRANSITS, key = { "${it.date}_${it.planet}" }) { tr ->
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Icon(Icons.Rounded.Public, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = if (isHi) tr.planetHi else tr.planet,
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "${tr.fromSign} → ${tr.toSign}",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.secondary
                        )
                        Text(
                            text = if (isHi) tr.highlightHi else tr.highlight,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Text(tr.date.format(fmt), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                }
            }
        }

        item { Spacer(Modifier.height(14.dp)) }
    }
}
