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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.BookmarkBorder
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.RadioButtonUnchecked
import androidx.compose.material.icons.rounded.RecordVoiceOver
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.model.AppLanguage
import com.example.data.model.BhagavadGitaLibrary
import com.example.data.model.GitaChapter
import com.example.ui.audio.DevotionalAudioHelper
import com.example.ui.components.SectionHeader
import com.example.ui.i18n.LocalAppStrings
import java.time.LocalDate

private val GITA_PLAN_OPTIONS = listOf(1, 7, 18, 30)

@Composable
fun BhagavadGitaScreen(
    planDays: Int,
    completedDays: Set<Int>,
    bookmarks: Set<Int>,
    onSelectPlanDays: (Int) -> Unit,
    onToggleDayDone: (Int) -> Unit,
    onToggleBookmark: (Int) -> Unit
) {
    val context = LocalContext.current
    val s = LocalAppStrings.current
    val isHi = s.language == AppLanguage.HINDI || s.language == AppLanguage.SANSKRIT || s.language == AppLanguage.MARATHI
    var filterBookmarks by remember { mutableStateOf(false) }
    var selectedChapter by remember { mutableStateOf<GitaChapter?>(null) }

    val speaker = remember { DevotionalAudioHelper.ChantingSpeaker(context) }
    DisposableEffect(Unit) { onDispose { speaker.release() } }

    val dailyShloka = remember { BhagavadGitaLibrary.shlokaFor(LocalDate.now()) }
    val daySchedule = remember(planDays) { BhagavadGitaLibrary.divideIntoDays(planDays) }
    val progress = (completedDays.size.toFloat() / planDays.coerceAtLeast(1).toFloat()).coerceIn(0f, 1f)

    val displayedSchedule = remember(daySchedule, filterBookmarks, bookmarks) {
        if (!filterBookmarks) daySchedule
        else daySchedule.filter { (_, chs) -> chs.any { it.number in bookmarks } }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item(key = "gita_daily_shloka") {
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.35f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            if (isHi) "आज का गीता श्लोक • ${dailyShloka.keyVerseRef}" else "Daily Gita Shloka • ${dailyShloka.keyVerseRef}",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.Bold
                        )
                        IconButton(
                            onClick = { onToggleBookmark(dailyShloka.number) },
                            modifier = Modifier.testTag("gita_daily_bookmark_btn")
                        ) {
                            Icon(
                                imageVector = if (dailyShloka.number in bookmarks) Icons.Rounded.Bookmark else Icons.Rounded.BookmarkBorder,
                                contentDescription = "Bookmark",
                                tint = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                    Text(
                        dailyShloka.shloka,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        dailyShloka.transliteration,
                        style = MaterialTheme.typography.bodySmall,
                        fontStyle = FontStyle.Italic,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        if (isHi) dailyShloka.meaningHi else dailyShloka.meaningEn,
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(
                            onClick = { speaker.speak(dailyShloka.shloka, hindiPreferred = true) },
                            modifier = Modifier.testTag("gita_daily_listen_btn")
                        ) {
                            Icon(Icons.Rounded.RecordVoiceOver, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(s.listen)
                        }
                        OutlinedButton(onClick = { selectedChapter = dailyShloka }) {
                            Text(if (isHi) "अध्याय पढ़ें" else "Read Ch. ${dailyShloka.number}")
                        }
                    }
                }
            }
        }

        item(key = "gita_plan_controls") {
            SectionHeader(
                title = if (isHi) "श्रीमद्भगवद्गीता — 18 अध्याय" else "Bhagavad Gita — 18 Chapters",
                subtitle = if (isHi) "${completedDays.size}/$planDays दिन पूर्ण" else "${completedDays.size}/$planDays days completed"
            )
            LinearProgressIndicator(
                progress = { progress },
                modifier = Modifier.fillMaxWidth().height(8.dp).clip(RoundedCornerShape(4.dp))
            )
            Spacer(Modifier.height(10.dp))
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(GITA_PLAN_OPTIONS, key = { it }) { days ->
                    FilterChip(
                        selected = planDays == days,
                        onClick = { onSelectPlanDays(days) },
                        label = { Text(if (isHi) "$days दिन" else if (days == 1) "1 Day" else "$days Days") },
                        modifier = Modifier.testTag("gita_plan_${days}d")
                    )
                }
                item {
                    FilterChip(
                        selected = filterBookmarks,
                        onClick = { filterBookmarks = !filterBookmarks },
                        leadingIcon = {
                            Icon(Icons.Rounded.Bookmark, contentDescription = null, modifier = Modifier.size(16.dp))
                        },
                        label = { Text(if (isHi) "सहेजे (${bookmarks.size})" else "Saved (${bookmarks.size})") },
                        modifier = Modifier.testTag("gita_filter_bookmarks")
                    )
                }
            }
        }

        if (displayedSchedule.isEmpty()) {
            item(key = "gita_empty_saved") {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        if (isHi) "अभी कोई अध्याय बुकमार्क नहीं है।" else "No bookmarked chapters yet. Tap the bookmark icon on any chapter.",
                        style = MaterialTheme.typography.bodyMedium,
                        modifier = Modifier.padding(16.dp)
                    )
                }
            }
        } else {
            items(displayedSchedule, key = { (day, _) -> "day_$day" }, contentType = { "gita_day" }) { (day, chapters) ->
                val done = day in completedDays
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = if (done) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.35f) else MaterialTheme.colorScheme.surface,
                    border = BorderStroke(
                        1.dp,
                        if (done) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant
                    ),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                if (isHi) "दिन $day" else "Day $day",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                            IconButton(
                                onClick = { onToggleDayDone(day) },
                                modifier = Modifier.testTag("gita_done_day_$day")
                            ) {
                                Icon(
                                    imageVector = if (done) Icons.Rounded.CheckCircle else Icons.Rounded.RadioButtonUnchecked,
                                    contentDescription = if (done) "Mark incomplete" else "Mark complete",
                                    tint = if (done) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                        chapters.forEach { ch ->
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(12.dp))
                                    .clickable { selectedChapter = ch }
                                    .testTag("gita_chapter_${ch.number}")
                            ) {
                                Row(
                                    modifier = Modifier.padding(12.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                        Text(
                                            if (isHi) "अध्याय ${ch.number}: ${ch.titleHi}" else "Ch. ${ch.number}: ${ch.titleEn}",
                                            style = MaterialTheme.typography.titleSmall,
                                            fontWeight = FontWeight.SemiBold
                                        )
                                        Text(
                                            "${ch.titleSanskrit} • ${ch.totalVerses} verses",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                    IconButton(onClick = { onToggleBookmark(ch.number) }) {
                                        Icon(
                                            imageVector = if (ch.number in bookmarks) Icons.Rounded.Bookmark else Icons.Rounded.BookmarkBorder,
                                            contentDescription = "Bookmark chapter ${ch.number}",
                                            tint = MaterialTheme.colorScheme.primary
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
        item { Spacer(Modifier.height(16.dp)) }
    }

    selectedChapter?.let { ch ->
        AlertDialog(
            onDismissRequest = {
                speaker.stop()
                selectedChapter = null
            },
            title = {
                Text(if (isHi) "अध्याय ${ch.number}: ${ch.titleHi}" else "Chapter ${ch.number}: ${ch.titleEn}")
            },
            text = {
                LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    item {
                        Text(
                            "${ch.titleSanskrit} • ${ch.totalVerses} verses • Key Verse ${ch.keyVerseRef}",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                    item {
                        Text(
                            if (isHi) ch.summaryHi else ch.summaryEn,
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }
                    item {
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Text(ch.shloka, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                Text(ch.transliteration, style = MaterialTheme.typography.bodySmall, fontStyle = FontStyle.Italic)
                            }
                        }
                    }
                    item {
                        Text(if (isHi) "हिन्दी भावार्थ" else "Meaning", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
                        Text(if (isHi) ch.meaningHi else ch.meaningEn, style = MaterialTheme.typography.bodyMedium)
                    }
                    if (!isHi) {
                        item {
                            Text("हिन्दी अर्थ", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
                            Text(ch.meaningHi, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                    item {
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedButton(onClick = { speaker.speak(ch.shloka, hindiPreferred = true) }) {
                                Icon(Icons.Rounded.RecordVoiceOver, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(4.dp))
                                Text(s.listen)
                            }
                            OutlinedButton(onClick = { speaker.stop() }) {
                                Icon(Icons.Rounded.Stop, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(4.dp))
                                Text(if (isHi) "रोकें" else "Stop")
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    speaker.stop()
                    selectedChapter = null
                }) { Text(if (isHi) "बंद करें" else "Close") }
            },
            dismissButton = {
                TextButton(onClick = { onToggleBookmark(ch.number) }) {
                    Text(if (ch.number in bookmarks) (if (isHi) "हटाएँ" else "Remove Bookmark") else (if (isHi) "बुकमार्क करें" else "Bookmark"))
                }
            }
        )
    }
}
