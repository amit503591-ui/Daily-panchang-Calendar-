package com.example.ui.screens

import android.content.Context
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoStories
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.RecordVoiceOver
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.SelfImprovement
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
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
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.data.model.AppLanguage
import com.example.data.model.DevotionalCategory
import com.example.data.model.DevotionalLibrary
import com.example.data.model.DevotionalText
import com.example.ui.audio.DevotionalAudioHelper
import com.example.ui.components.AdsterraBanner
import com.example.ui.components.AdsterraRuntimeState
import com.example.ui.components.PranayamaTimerCard
import com.example.ui.components.SectionHeader
import com.example.ui.components.VratVidhiSection
import com.example.ui.i18n.LocalAppStrings

private val SANKALPA_TARGETS = listOf(108, 1008, 11000, 125000)

@Composable
fun DevotionalScreen(
    jaapTotalCount: Int,
    jaapCompletedMalas: Int,
    selectedMantraId: String,
    onSelectMantra: (String) -> Unit,
    onTapBead: () -> Unit,
    onResetJaap: () -> Unit,
    jaapTarget: Int = 108,
    jaapStreakDays: Int = 0,
    onSetJaapTarget: (Int) -> Unit = {},
    onOpenRamayan: (sunderkand: Boolean) -> Unit = {}
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val s = LocalAppStrings.current
    val isHi = s.language == AppLanguage.HINDI || s.language == AppLanguage.SANSKRIT || s.language == AppLanguage.MARATHI

    var selectedCategory by remember { mutableStateOf<DevotionalCategory?>(null) }
    var readingText by remember { mutableStateOf<DevotionalText?>(null) }
    var focusMode by remember { mutableStateOf(false) }

    val speaker = remember { DevotionalAudioHelper.ChantingSpeaker(context) }
    DisposableEffect(Unit) {
        onDispose {
            AdsterraRuntimeState.focusModeHidden = false
            speaker.release()
        }
    }
    DisposableEffect(focusMode) {
        AdsterraRuntimeState.focusModeHidden = focusMode
        onDispose {}
    }

    val selectedMantra = remember(selectedMantraId) {
        DevotionalLibrary.MANTRAS.firstOrNull { it.id == selectedMantraId } ?: DevotionalLibrary.MANTRAS.first()
    }
    val currentBead = jaapTotalCount % selectedMantra.countGoal
    val progress = currentBead.toFloat() / selectedMantra.countGoal.toFloat()
    val targetProgress = (jaapTotalCount.toFloat() / jaapTarget.coerceAtLeast(108).toFloat()).coerceIn(0f, 1f)
    val filteredTexts = remember(selectedCategory) {
        if (selectedCategory == null) DevotionalLibrary.TEXTS
        else DevotionalLibrary.TEXTS.filter { it.category == selectedCategory }
    }

    val ringColor = MaterialTheme.colorScheme.primary
    val trackColor = MaterialTheme.colorScheme.surfaceVariant

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            SectionHeader(
                title = s.jaapMalaTitle,
                subtitle = if (isHi) "108 मनके = 1 माला • घंटी व उच्चारण सुविधा" else "108 beads = 1 Mala • Bell chime & TTS",
                trailing = {
                    FilterChip(
                        selected = focusMode,
                        onClick = { focusMode = !focusMode },
                        leadingIcon = { Icon(Icons.Rounded.VisibilityOff, contentDescription = null, modifier = Modifier.size(16.dp)) },
                        label = { Text(if (focusMode) s.exitReadingMode else s.readingMode) },
                        modifier = Modifier.testTag("devotional_focus_mode_chip")
                    )
                }
            )
            Surface(
                shape = RoundedCornerShape(22.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(DevotionalLibrary.MANTRAS, key = { it.id }) { m ->
                            FilterChip(
                                selected = m.id == selectedMantra.id,
                                onClick = { onSelectMantra(m.id) },
                                label = { Text(m.title) }
                            )
                        }
                    }

                    Text(
                        text = selectedMantra.sanskrit,
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary,
                        textAlign = TextAlign.Center
                    )
                    Text(
                        text = selectedMantra.meaning,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center
                    )

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(
                            onClick = { DevotionalAudioHelper.playTempleBell(scope) },
                            modifier = Modifier.testTag("play_temple_bell_button")
                        ) {
                            Icon(Icons.Rounded.NotificationsActive, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text(s.playChime)
                        }
                        OutlinedButton(
                            onClick = { DevotionalAudioHelper.playConchShankh(scope) },
                            modifier = Modifier.testTag("play_shankh_button")
                        ) {
                            Text(if (isHi) "शंख" else "Shankh")
                        }
                        OutlinedButton(
                            onClick = { speaker.speak(selectedMantra.sanskrit, hindiPreferred = true) },
                            modifier = Modifier.testTag("listen_mantra_button")
                        ) {
                            Icon(Icons.Rounded.RecordVoiceOver, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text(s.listen)
                        }
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        FilterChip(
                            selected = false,
                            onClick = { onOpenRamayan(false) },
                            leadingIcon = { Icon(Icons.Rounded.AutoStories, contentDescription = null, modifier = Modifier.size(16.dp)) },
                            label = { Text(if (isHi) "रामायण (1/7/9/30)" else "Ramayan") },
                            modifier = Modifier.testTag("devotional_open_ramayan")
                        )
                        FilterChip(
                            selected = false,
                            onClick = { onOpenRamayan(true) },
                            label = { Text(if (isHi) "सुन्दरकाण्ड पाठ" else "Sunderkand") },
                            modifier = Modifier.testTag("devotional_open_sunderkand")
                        )
                    }

                    Box(
                        modifier = Modifier
                            .size(188.dp)
                            .clip(CircleShape)
                            .clickable {
                                val completingMala = (jaapTotalCount + 1) % 108 == 0
                                vibrateGentle(context, completingMala)
                                if (completingMala) {
                                    DevotionalAudioHelper.playTempleBell(scope)
                                    DevotionalAudioHelper.playConchShankh(scope)
                                }
                                onTapBead()
                            }
                            .testTag("jaap_bead_button"),
                        contentAlignment = Alignment.Center
                    ) {
                        Canvas(modifier = Modifier.fillMaxSize()) {
                            val stroke = Stroke(width = 16.dp.toPx(), cap = StrokeCap.Round)
                            drawArc(trackColor, 0f, 360f, false, style = stroke)
                            drawArc(ringColor, -90f, progress * 360f, false, style = stroke)
                        }
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(
                                imageVector = Icons.Rounded.SelfImprovement,
                                contentDescription = s.tapToChant,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(28.dp)
                            )
                            Text(
                                text = "$currentBead / ${selectedMantra.countGoal}",
                                style = MaterialTheme.typography.headlineMedium,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = s.tapToChant,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text("$jaapCompletedMalas", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                            Text(s.malasDone, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text("$jaapTotalCount", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                            Text(s.totalChants, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text("$jaapStreakDays", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                            Text(s.streakDays, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }

                    Column(modifier = Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text("${s.sankalpaTarget}: $jaapTotalCount / $jaapTarget", style = MaterialTheme.typography.labelLarge)
                        LinearProgressIndicator(
                            progress = { targetProgress },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(6.dp)
                                .clip(RoundedCornerShape(50))
                        )
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            items(
                                items = SANKALPA_TARGETS,
                                key = { it },
                                contentType = { "sankalpa_chip" }
                            ) { goal ->
                                FilterChip(
                                    selected = jaapTarget == goal,
                                    onClick = { onSetJaapTarget(goal) },
                                    label = { Text("$goal") }
                                )
                            }
                        }
                    }

                    OutlinedButton(onClick = onResetJaap, modifier = Modifier.testTag("jaap_reset_button")) {
                        Icon(Icons.Rounded.Refresh, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text(s.reset)
                    }
                }
            }
        }

        item(key = "pranayama_timer_card") {
            PranayamaTimerCard(isHi = isHi)
        }

        if (!focusMode) {
            item { AdsterraBanner(placementTag = "devotional_mid") }
        }

        item {
            SectionHeader(title = s.libraryTitle)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChip(
                    selected = selectedCategory == null,
                    onClick = { selectedCategory = null },
                    label = { Text(s.all) }
                )
                DevotionalCategory.entries.forEach { cat ->
                    val label = when (cat) {
                        DevotionalCategory.AARTI -> s.aartiLabel
                        DevotionalCategory.CHALISA -> s.chalisaLabel
                        DevotionalCategory.KATHA -> s.kathaLabel
                    }
                    FilterChip(
                        selected = selectedCategory == cat,
                        onClick = { selectedCategory = cat },
                        label = { Text(label) }
                    )
                }
            }
        }

        items(
            items = filteredTexts,
            key = { it.id },
            contentType = { "devotional_doc" }
        ) { doc ->
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .clickable { readingText = doc }
                    .testTag("devotional_item_${doc.id}")
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = MaterialTheme.colorScheme.primaryContainer,
                        modifier = Modifier.size(44.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(Icons.Rounded.AutoStories, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                        }
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(doc.title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                        Text("${doc.deity} • ${doc.weekdayHint}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    Text(
                        text = when (doc.category) {
                            DevotionalCategory.AARTI -> s.aartiLabel
                            DevotionalCategory.CHALISA -> s.chalisaLabel
                            DevotionalCategory.KATHA -> s.kathaLabel
                        },
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }

        item { VratVidhiSection() }

        item { Spacer(Modifier.height(14.dp)) }
    }

    readingText?.let { doc ->
        var readerFontSp by remember(doc.id) { mutableStateOf(17f) }
        var readerSepia by remember(doc.id) { mutableStateOf(false) }
        var readerAwake by remember(doc.id) { mutableStateOf(false) }
        var readerSpeed by remember(doc.id) { mutableStateOf(0.85f) }
        var readerSpeaking by remember(doc.id) { mutableStateOf(false) }
        com.example.ui.components.KeepScreenAwakeEffect(readerAwake)

        val bg = if (readerSepia) com.example.ui.components.ReadingSepiaPalette.Background else MaterialTheme.colorScheme.surface
        val fg = if (readerSepia) com.example.ui.components.ReadingSepiaPalette.Text else MaterialTheme.colorScheme.onSurface
        val accent = if (readerSepia) com.example.ui.components.ReadingSepiaPalette.Accent else MaterialTheme.colorScheme.primary

        AlertDialog(
            containerColor = bg,
            onDismissRequest = {
                speaker.stop()
                readerSpeaking = false
                readingText = null
            },
            title = { Text(doc.title, style = MaterialTheme.typography.headlineSmall, color = accent) },
            text = {
                LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    item {
                        com.example.ui.components.ReadingComfortToolbar(
                            isHi = isHi,
                            fontSizeSp = readerFontSp,
                            onFontSizeChange = { readerFontSp = it },
                            sepiaEnabled = readerSepia,
                            onToggleSepia = { readerSepia = !readerSepia },
                            keepAwake = readerAwake,
                            onToggleKeepAwake = { readerAwake = !readerAwake },
                            isSpeaking = readerSpeaking,
                            speechRate = readerSpeed,
                            onSpeechRateChange = { readerSpeed = it },
                            onPlayAudio = {
                                val fullText = buildString {
                                    append(doc.openingVerse).append(". ")
                                    doc.verses.forEach { append(it).append(". ") }
                                }
                                speaker.speak(fullText, hindiPreferred = doc.category != DevotionalCategory.KATHA, speechRate = readerSpeed)
                                readerSpeaking = true
                            },
                            onStopAudio = {
                                speaker.stop()
                                readerSpeaking = false
                            }
                        )
                    }
                    item {
                        Text(
                            doc.openingVerse,
                            fontSize = androidx.compose.ui.unit.TextUnit(readerFontSp + 1f, androidx.compose.ui.unit.TextUnitType.Sp),
                            lineHeight = androidx.compose.ui.unit.TextUnit(readerFontSp * 1.6f, androidx.compose.ui.unit.TextUnitType.Sp),
                            fontWeight = FontWeight.Bold,
                            color = accent
                        )
                    }
                    items(
                        items = doc.verses.withIndex().toList(),
                        key = { (idx, _) -> "verse_$idx" },
                        contentType = { "verse" }
                    ) { (_, verse) ->
                        Text(
                            verse,
                            fontSize = androidx.compose.ui.unit.TextUnit(readerFontSp, androidx.compose.ui.unit.TextUnitType.Sp),
                            lineHeight = androidx.compose.ui.unit.TextUnit(readerFontSp * 1.6f, androidx.compose.ui.unit.TextUnitType.Sp),
                            color = fg
                        )
                    }
                    item {
                        Text(doc.benefitNote, style = MaterialTheme.typography.bodySmall, color = fg.copy(alpha = 0.7f))
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    speaker.stop()
                    readerSpeaking = false
                    readingText = null
                }) {
                    Icon(Icons.Rounded.Stop, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text(s.close)
                }
            }
        )
    }
}

private fun vibrateGentle(context: Context, longPulse: Boolean) {
    runCatching {
        val vibrator = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            val vm = context.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as? VibratorManager
            vm?.defaultVibrator
        } else {
            @Suppress("DEPRECATION")
            context.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
        } ?: return
        val ms = if (longPulse) 140L else 28L
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            vibrator.vibrate(VibrationEffect.createOneShot(ms, VibrationEffect.DEFAULT_AMPLITUDE))
        } else {
            @Suppress("DEPRECATION")
            vibrator.vibrate(ms)
        }
    }
}
