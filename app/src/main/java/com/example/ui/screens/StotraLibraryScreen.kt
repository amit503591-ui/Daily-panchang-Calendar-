package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.material.icons.rounded.AutoStories
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.AppLanguage
import com.example.data.model.StotraItem
import com.example.data.model.StotraLibrary
import com.example.ui.audio.DevotionalAudioHelper
import com.example.ui.components.KeepScreenAwakeEffect
import com.example.ui.components.ReadingComfortToolbar
import com.example.ui.components.ReadingSepiaPalette
import com.example.ui.components.SectionHeader
import com.example.ui.i18n.LocalAppStrings

@Composable
fun StotraLibraryScreen() {
    val context = LocalContext.current
    val s = LocalAppStrings.current
    val isHi = s.language == AppLanguage.HINDI || s.language == AppLanguage.SANSKRIT || s.language == AppLanguage.MARATHI

    var activeStotra by remember { mutableStateOf<StotraItem?>(null) }
    var fontSizeSp by remember { mutableFloatStateOf(18f) }
    var sepiaEnabled by remember { mutableStateOf(false) }
    var keepAwake by remember { mutableStateOf(false) }
    var speechRate by remember { mutableFloatStateOf(0.85f) }
    var isSpeaking by remember { mutableStateOf(false) }

    val speaker = remember { DevotionalAudioHelper.ChantingSpeaker(context) }
    KeepScreenAwakeEffect(keepAwake && activeStotra != null)

    DisposableEffect(Unit) {
        onDispose { speaker.release() }
    }

    val bgColor = if (sepiaEnabled && activeStotra != null) ReadingSepiaPalette.Background else MaterialTheme.colorScheme.background
    val textColor = if (sepiaEnabled && activeStotra != null) ReadingSepiaPalette.Text else MaterialTheme.colorScheme.onSurface
    val accentColor = if (sepiaEnabled && activeStotra != null) ReadingSepiaPalette.Accent else MaterialTheme.colorScheme.primary

    if (activeStotra == null) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                SectionHeader(
                    title = if (isHi) "स्तोत्र एवं कवच संग्रह" else "Stotra & Kavach Library",
                    subtitle = if (isHi) "सत्यापित संस्कृत श्लोक, ऑडियो पाठ और आरामदायक पठन मोड" else "Verified Sanskrit hymns with audio TTS, sepia & font controls"
                )
            }
            items(StotraLibrary.ALL, key = { it.id }) { stotra ->
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(18.dp))
                        .clickable { activeStotra = stotra }
                        .testTag("stotra_card_${stotra.id}")
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = MaterialTheme.colorScheme.primaryContainer,
                            modifier = Modifier.size(48.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(Icons.Rounded.AutoStories, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                            }
                        }
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text(if (isHi) stotra.titleHi else stotra.titleEn, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                            Text("${stotra.deity} • ${stotra.weekdayHint}", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
                            Text(if (isHi) stotra.summaryHi else stotra.summaryEn, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }
            }
            item { Spacer(Modifier.height(14.dp)) }
        }
    } else {
        val doc = activeStotra!!
        LazyColumn(
            modifier = Modifier.fillMaxSize().background(bgColor),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(if (isHi) doc.titleHi else doc.titleEn, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, color = accentColor)
                        Text("${doc.author} • ${doc.weekdayHint}", style = MaterialTheme.typography.bodySmall, color = textColor.copy(alpha = 0.7f))
                    }
                    OutlinedButton(onClick = {
                        speaker.stop()
                        isSpeaking = false
                        activeStotra = null
                    }) {
                        Text(if (isHi) "सूची" else "List")
                    }
                }
            }

            item {
                ReadingComfortToolbar(
                    isHi = isHi,
                    fontSizeSp = fontSizeSp,
                    onFontSizeChange = { fontSizeSp = it },
                    sepiaEnabled = sepiaEnabled,
                    onToggleSepia = { sepiaEnabled = !sepiaEnabled },
                    keepAwake = keepAwake,
                    onToggleKeepAwake = { keepAwake = !keepAwake },
                    isSpeaking = isSpeaking,
                    speechRate = speechRate,
                    onSpeechRateChange = { speechRate = it },
                    onPlayAudio = {
                        val text = buildString {
                            append(doc.openingLine).append(". ")
                            doc.verses.forEach { append(it).append(". ") }
                        }
                        speaker.speak(text, hindiPreferred = true, speechRate = speechRate)
                        isSpeaking = true
                    },
                    onStopAudio = {
                        speaker.stop()
                        isSpeaking = false
                    }
                )
            }

            item {
                Text(
                    doc.openingLine,
                    fontSize = (fontSizeSp + 1f).sp,
                    lineHeight = (fontSizeSp * 1.65f).sp,
                    fontWeight = FontWeight.Bold,
                    color = accentColor
                )
            }

            items(doc.verses.withIndex().toList(), key = { (idx, _) -> "${doc.id}_$idx" }) { (_, verse) ->
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = if (sepiaEnabled) ReadingSepiaPalette.Card else MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        verse,
                        fontSize = fontSizeSp.sp,
                        lineHeight = (fontSizeSp * 1.65f).sp,
                        color = textColor,
                        modifier = Modifier.padding(14.dp)
                    )
                }
            }

            item {
                Text(
                    doc.sourceNote,
                    style = MaterialTheme.typography.bodySmall,
                    color = textColor.copy(alpha = 0.65f)
                )
                Spacer(Modifier.height(14.dp))
            }
        }
    }
}
