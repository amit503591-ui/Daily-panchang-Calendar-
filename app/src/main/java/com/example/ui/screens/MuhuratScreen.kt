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
import androidx.compose.material.icons.rounded.BookmarkAdded
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.model.AppLanguage
import com.example.data.model.ChoghadiyaSlot
import com.example.data.model.DailyPanchang
import com.example.data.model.GowriSlot
import com.example.data.model.HoraSlot
import com.example.data.model.MuhuratWindow
import com.example.data.model.SavedMuhurat
import com.example.ui.components.AdsterraBanner
import com.example.ui.components.SectionHeader
import com.example.ui.components.StatusPill
import com.example.ui.i18n.LocalAppStrings
import com.example.ui.i18n.PanchangTermLocalizer
import java.time.format.DateTimeFormatter
import java.util.Locale

@Composable
fun MuhuratScreen(
    panchang: DailyPanchang,
    savedMuhurats: List<SavedMuhurat>,
    onSaveMuhurat: (window: MuhuratWindow, note: String) -> Unit,
    onDeleteMuhurat: (muhuratId: String) -> Unit
) {
    val s = LocalAppStrings.current
    val isHi = s.language == AppLanguage.HINDI || s.language == AppLanguage.SANSKRIT || s.language == AppLanguage.MARATHI
    var showDayChoghadiya by remember { mutableStateOf(true) }
    var tableMode by remember { mutableStateOf(0) } // 0 = Choghadiya, 1 = Hora (24h), 2 = Gowri
    var bookmarkTarget by remember { mutableStateOf<MuhuratWindow?>(null) }

    val savedKeys = remember(savedMuhurats, panchang.date) {
        savedMuhurats.filter { it.dateIso == panchang.date.toString() }
            .map { it.title }
            .toSet()
    }
    val choghadiyaList = if (showDayChoghadiya) panchang.dayChoghadiya else panchang.nightChoghadiya
    val gowriList = if (showDayChoghadiya) panchang.dayGowri else panchang.nightGowri

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = s.muhuratTitle,
                    style = MaterialTheme.typography.headlineMedium,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Text(
                    text = "${panchang.date.format(DateTimeFormatter.ofPattern("d MMM yyyy", if (isHi) Locale("hi", "IN") else Locale.US))} • ${panchang.city.name} • ${PanchangTermLocalizer.tithi(panchang.tithiName, s.language)}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        // Auspicious Muhurat Section
        item {
            SectionHeader(
                title = s.auspiciousWindows,
                subtitle = if (isHi) "बुकमार्क आइकन टैप कर व्यक्तिगत नोट सहेजें" else "Tap bookmark to save with a personal ceremony note"
            )
        }
        items(panchang.auspiciousMuhurats, key = { it.title }) { window ->
            val isSaved = window.title in savedKeys
            MuhuratCard(
                window = window,
                saved = isSaved,
                onBookmark = { bookmarkTarget = window }
            )
        }

        // Adsterra Banner #1
        item { AdsterraBanner(placementTag = "muhurat_mid") }

        // Inauspicious Windows
        item {
            SectionHeader(
                title = s.cautionWindows,
                subtitle = if (isHi) "नए शुभ आरंभ हेतु पारंपरिक रूप से वर्जित" else "Traditionally avoided for new beginnings"
            )
        }
        items(panchang.inauspiciousMuhurats, key = { it.title }) { window ->
            MuhuratCard(
                window = window,
                saved = false,
                onBookmark = null
            )
        }

        // Choghadiya, Hora & Gowri Panchangam Selector
        item {
            SectionHeader(
                title = if (isHi) "चौघड़िया, होरा एवं गौरी पंचांग" else "Choghadiya, Hora & Gowri",
                subtitle = if (isHi) "ग्रह होरा एवं दक्षिण भारतीय शुभ काल" else "Planetary hours & South Indian auspicious intervals"
            )
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                item {
                    FilterChip(
                        selected = tableMode == 0,
                        onClick = { tableMode = 0 },
                        label = { Text(s.choghadiyaTab) },
                        modifier = Modifier.testTag("table_mode_choghadiya")
                    )
                }
                item {
                    FilterChip(
                        selected = tableMode == 1,
                        onClick = { tableMode = 1 },
                        label = { Text(s.horaTab) },
                        modifier = Modifier.testTag("table_mode_hora")
                    )
                }
                item {
                    FilterChip(
                        selected = tableMode == 2,
                        onClick = { tableMode = 2 },
                        label = { Text(s.gowriTab) },
                        modifier = Modifier.testTag("table_mode_gowri")
                    )
                }
            }
            if (tableMode != 1) {
                Spacer(Modifier.height(6.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(
                        selected = showDayChoghadiya,
                        onClick = { showDayChoghadiya = true },
                        label = { Text(s.dayLabel) },
                        modifier = Modifier.testTag("day_choghadiya_chip")
                    )
                    FilterChip(
                        selected = !showDayChoghadiya,
                        onClick = { showDayChoghadiya = false },
                        label = { Text(s.nightLabel) },
                        modifier = Modifier.testTag("night_choghadiya_chip")
                    )
                }
            }
        }
        when (tableMode) {
            0 -> items(choghadiyaList, key = { "ch_${it.daySlot}_${it.timingWindow}_${it.name}" }) { slot ->
                ChoghadiyaRow(slot = slot)
            }
            1 -> items(panchang.horaSlots, key = { "hr_${it.hourIndex}" }) { slot ->
                HoraRow(slot = slot)
            }
            else -> items(gowriList, key = { "gw_${it.daySlot}_${it.timingWindow}_${it.name}" }) { slot ->
                GowriRow(slot = slot)
            }
        }

        // Adsterra Banner #2
        item { AdsterraBanner(placementTag = "muhurat_lower") }

        // Saved Cloud Bookmarks
        item {
            SectionHeader(
                title = s.savedBookmarksTitle,
                subtitle = if (isHi) "आपके डिवाइस में सुरक्षित सहेजे गए मुहूर्त" else "Synced securely across your devices"
            )
        }
        if (savedMuhurats.isEmpty()) {
            item {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = if (isHi) "अभी कोई बुकमार्क नहीं है। किसी भी शुभ मुहूर्त पर बुकमार्क आइकन टैप करें।"
                        else "No bookmarks yet. Tap the bookmark icon on any auspicious muhurat or festival to save it.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(16.dp)
                    )
                }
            }
        } else {
            items(savedMuhurats, key = { it.id }) { item ->
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(start = 14.dp, end = 6.dp, top = 12.dp, bottom = 12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(3.dp)
                        ) {
                            Text(
                                text = item.title,
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.SemiBold
                            )
                            Text(
                                text = "${item.dateIso}  •  ${item.timingWindow}",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.secondary
                            )
                            if (item.note.isNotBlank()) {
                                Text(
                                    text = item.note,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                        IconButton(onClick = { onDeleteMuhurat(item.id) }) {
                            Icon(
                                imageVector = Icons.Rounded.DeleteOutline,
                                contentDescription = "Remove saved muhurat",
                                tint = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }

        item { Spacer(Modifier.height(12.dp)) }
    }

    bookmarkTarget?.let { target ->
        BookmarkNoteDialog(
            window = target,
            dateIso = panchang.date.toString(),
            onSave = { note ->
                onSaveMuhurat(target, note)
                bookmarkTarget = null
            },
            onDismiss = { bookmarkTarget = null }
        )
    }
}

@Composable
private fun MuhuratCard(
    window: MuhuratWindow,
    saved: Boolean,
    onBookmark: (() -> Unit)?
) {
    val s = LocalAppStrings.current
    val container = if (window.auspicious) MaterialTheme.colorScheme.surface
    else MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.55f)

    Surface(
        shape = RoundedCornerShape(16.dp),
        color = container,
        border = BorderStroke(
            1.dp,
            if (window.auspicious) MaterialTheme.colorScheme.outlineVariant
            else MaterialTheme.colorScheme.error.copy(alpha = 0.25f)
        ),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 14.dp, end = 6.dp, top = 12.dp, bottom = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = if (window.auspicious) Icons.Rounded.Verified else Icons.Rounded.WarningAmber,
                contentDescription = null,
                tint = if (window.auspicious) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.error,
                modifier = Modifier.size(22.dp)
            )
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = PanchangTermLocalizer.muhurat(window.title, s.language),
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Schedule,
                        contentDescription = null,
                        tint = if (window.auspicious) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.error,
                        modifier = Modifier.size(13.dp)
                    )
                    Text(
                        text = window.timingWindow,
                        style = MaterialTheme.typography.labelLarge,
                        color = if (window.auspicious) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.error
                    )
                }
                Text(
                    text = window.description,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            if (onBookmark != null) {
                IconButton(
                    onClick = onBookmark,
                    modifier = Modifier.testTag("bookmark_${window.title.lowercase().replace(" ", "_")}")
                ) {
                    Icon(
                        imageVector = if (saved) Icons.Rounded.BookmarkAdded else Icons.Rounded.BookmarkAdd,
                        contentDescription = "Bookmark muhurat",
                        tint = if (saved) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.secondary
                    )
                }
            }
        }
    }
}

@Composable
private fun ChoghadiyaRow(slot: ChoghadiyaSlot) {
    val s = LocalAppStrings.current
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = PanchangTermLocalizer.choghadiya(slot.name, s.language),
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = slot.guidance,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Spacer(Modifier.width(8.dp))
            Column(horizontalAlignment = Alignment.End, verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = slot.timingWindow,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurface
                )
                StatusPill(
                    text = slot.quality.label,
                    containerColor = if (slot.quality.isFavorable) MaterialTheme.colorScheme.tertiaryContainer
                    else MaterialTheme.colorScheme.errorContainer,
                    contentColor = if (slot.quality.isFavorable) MaterialTheme.colorScheme.onTertiaryContainer
                    else MaterialTheme.colorScheme.onErrorContainer
                )
            }
        }
    }
}

@Composable
private fun HoraRow(slot: HoraSlot) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = "${slot.sanskritPlanet} (${slot.planetName}) • ${if (slot.isDaytime) "Day" else "Night"}",
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = slot.guidance,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Spacer(Modifier.width(8.dp))
            Column(horizontalAlignment = Alignment.End, verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(slot.timingWindow, style = MaterialTheme.typography.labelSmall)
                StatusPill(
                    text = slot.qualityLabel,
                    containerColor = if (slot.favorable) MaterialTheme.colorScheme.tertiaryContainer
                    else MaterialTheme.colorScheme.errorContainer,
                    contentColor = if (slot.favorable) MaterialTheme.colorScheme.onTertiaryContainer
                    else MaterialTheme.colorScheme.onErrorContainer
                )
            }
        }
    }
}

@Composable
private fun GowriRow(slot: GowriSlot) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(slot.name, style = MaterialTheme.typography.titleSmall)
                Text(slot.guidance, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Spacer(Modifier.width(8.dp))
            Column(horizontalAlignment = Alignment.End, verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(slot.timingWindow, style = MaterialTheme.typography.labelSmall)
                StatusPill(
                    text = slot.qualityLabel,
                    containerColor = if (slot.favorable) MaterialTheme.colorScheme.tertiaryContainer
                    else MaterialTheme.colorScheme.errorContainer,
                    contentColor = if (slot.favorable) MaterialTheme.colorScheme.onTertiaryContainer
                    else MaterialTheme.colorScheme.onErrorContainer
                )
            }
        }
    }
}

@Composable
private fun BookmarkNoteDialog(
    window: MuhuratWindow,
    dateIso: String,
    onSave: (String) -> Unit,
    onDismiss: () -> Unit
) {
    val s = LocalAppStrings.current
    val isHi = s.language == AppLanguage.HINDI || s.language == AppLanguage.SANSKRIT || s.language == AppLanguage.MARATHI
    var note by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                "${s.save}: ${PanchangTermLocalizer.muhurat(window.title, s.language)}",
                style = MaterialTheme.typography.headlineSmall
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "$dateIso  •  ${window.timingWindow}",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.secondary
                )
                OutlinedTextField(
                    value = note,
                    onValueChange = { if (it.length <= 400) note = it },
                    label = { Text(if (isHi) "व्यक्तिगत नोट या पूजा विवरण (वैकल्पिक)" else "Personal note or puja detail (optional)") },
                    maxLines = 3,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(onClick = { onSave(note) }) { Text(s.save) }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(s.cancel) }
        }
    )
}
