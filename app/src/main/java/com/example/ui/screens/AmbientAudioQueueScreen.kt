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
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.SkipNext
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.model.AppLanguage
import com.example.data.model.DevotionalLibrary
import com.example.data.model.StotraLibrary
import com.example.ui.audio.AmbientDronePlayer
import com.example.ui.audio.DevotionalAudioHelper
import com.example.ui.audio.DroneMode
import com.example.ui.components.SectionHeader
import com.example.ui.i18n.LocalAppStrings

private data class PlaylistTrack(val id: String, val title: String, val spokenText: String)

@Composable
fun AmbientAudioQueueScreen() {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val s = LocalAppStrings.current
    val isHi = s.language == AppLanguage.HINDI || s.language == AppLanguage.SANSKRIT || s.language == AppLanguage.MARATHI

    val drone = remember { AmbientDronePlayer() }
    val speaker = remember { DevotionalAudioHelper.ChantingSpeaker(context) }

    DisposableEffect(Unit) {
        onDispose {
            drone.stop()
            speaker.release()
        }
    }

    var droneMode by remember { mutableStateOf(DroneMode.OM_RESONANCE) }
    var droneRunning by remember { mutableStateOf(false) }
    var droneVol by remember { mutableFloatStateOf(0.25f) }

    val catalog = remember {
        buildList {
            DevotionalLibrary.TEXTS.take(5).forEach { doc ->
                add(PlaylistTrack(doc.id, doc.title, "${doc.openingVerse}. ${doc.verses.take(12).joinToString(". ")}"))
            }
            StotraLibrary.ALL.forEach { st ->
                add(PlaylistTrack(st.id, st.titleEn, "${st.openingLine}. ${st.verses.take(10).joinToString(". ")}"))
            }
        }
    }
    val selectedIds = remember { mutableStateListOf(catalog.first().id, catalog.getOrNull(4)?.id ?: catalog.first().id) }
    var currentIndex by remember { mutableIntStateOf(0) }
    var playingQueue by remember { mutableStateOf(false) }

    val activeQueue = catalog.filter { it.id in selectedIds }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            SectionHeader(
                title = if (isHi) "ॐ / तानपूरा नाद एवं पूजा प्लेलिस्ट" else "Ambient Om Drone & Puja Queue",
                subtitle = if (isHi) "ध्यान, प्राणायाम और पाठ के साथ निरंतर शांत नाद" else "Continuous offline harmonic drone + sequential chanting queue"
            )
        }

        item {
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.4f),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.35f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(Icons.Rounded.GraphicEq, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                        Text(if (isHi) "निरंतर नाद सिंथेसाइज़र" else "Continuous Drone", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        DroneMode.entries.forEach { mode ->
                            FilterChip(
                                selected = droneMode == mode,
                                onClick = {
                                    droneMode = mode
                                    if (droneRunning) drone.start(scope, mode, droneVol)
                                },
                                label = { Text(if (isHi) mode.labelHi else mode.labelEn) }
                            )
                        }
                    }
                    Text("${if (isHi) "ध्वनि स्तर" else "Volume"}: ${(droneVol * 100 / 0.7f).toInt()}%", style = MaterialTheme.typography.labelMedium)
                    Slider(
                        value = droneVol,
                        onValueChange = {
                            droneVol = it
                            if (droneRunning) drone.start(scope, droneMode, it)
                        },
                        valueRange = 0.06f..0.7f
                    )
                    Button(
                        onClick = {
                            if (droneRunning) {
                                drone.stop()
                                droneRunning = false
                            } else {
                                drone.start(scope, droneMode, droneVol)
                                droneRunning = true
                            }
                        },
                        modifier = Modifier.fillMaxWidth().testTag("drone_toggle_btn")
                    ) {
                        Icon(if (droneRunning) Icons.Rounded.Stop else Icons.Rounded.PlayArrow, contentDescription = null)
                        Spacer(Modifier.width(6.dp))
                        Text(if (droneRunning) (if (isHi) "नाद बंद करें" else "Stop Drone") else (if (isHi) "नाद शुरू करें" else "Start Ambient Drone"))
                    }
                }
            }
        }

        item {
            Text(if (isHi) "प्रातः पूजा कतार चुनें (${activeQueue.size})" else "Select Chanting Queue (${activeQueue.size})", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(6.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(
                    enabled = activeQueue.isNotEmpty(),
                    onClick = {
                        currentIndex = 0
                        playingQueue = true
                        speaker.speak(activeQueue[0].spokenText, hindiPreferred = true, speechRate = 0.85f)
                    },
                    modifier = Modifier.testTag("queue_play_btn")
                ) {
                    Icon(Icons.Rounded.PlayArrow, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text(if (isHi) "कतार चलाएँ" else "Play Queue")
                }
                OutlinedButton(
                    enabled = activeQueue.size > 1,
                    onClick = {
                        currentIndex = (currentIndex + 1) % activeQueue.size
                        playingQueue = true
                        speaker.speak(activeQueue[currentIndex].spokenText, hindiPreferred = true, speechRate = 0.85f)
                    }
                ) {
                    Icon(Icons.Rounded.SkipNext, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text(if (isHi) "अगला" else "Next")
                }
                if (playingQueue) {
                    OutlinedButton(onClick = {
                        speaker.stop()
                        playingQueue = false
                    }) {
                        Icon(Icons.Rounded.Stop, contentDescription = null, modifier = Modifier.size(16.dp))
                    }
                }
            }
            if (playingQueue && activeQueue.isNotEmpty()) {
                Spacer(Modifier.height(4.dp))
                Text("Now chanting: ${activeQueue[currentIndex.coerceIn(0, activeQueue.lastIndex)].title}", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
            }
        }

        itemsIndexed(catalog, key = { _, item -> item.id }) { _, track ->
            val checked = track.id in selectedIds
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .clickable {
                        if (checked) selectedIds.remove(track.id) else selectedIds.add(track.id)
                    }
            ) {
                Row(modifier = Modifier.padding(10.dp), verticalAlignment = Alignment.CenterVertically) {
                    Checkbox(
                        checked = checked,
                        onCheckedChange = { if (it) selectedIds.add(track.id) else selectedIds.remove(track.id) }
                    )
                    Text(track.title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Medium)
                }
            }
        }
        item { Spacer(Modifier.height(14.dp)) }
    }
}
