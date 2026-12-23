package com.example.ui.components

import android.app.Activity
import android.view.WindowManager
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.BrightnessMedium
import androidx.compose.material.icons.rounded.RecordVoiceOver
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.delay

/** Warm sepia colors for calm, low-glare devotional reading. */
object ReadingSepiaPalette {
    val Background = Color(0xFFFBF3E4)
    val Card = Color(0xFFF5E8D0)
    val Text = Color(0xFF3A2614)
    val Accent = Color(0xFF8B4513)
}

@Composable
fun KeepScreenAwakeEffect(enabled: Boolean) {
    val view = LocalView.current
    val context = LocalContext.current
    DisposableEffect(enabled, view) {
        val window = (context as? Activity)?.window
        if (enabled) {
            view.keepScreenOn = true
            window?.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        }
        onDispose {
            view.keepScreenOn = false
            window?.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        }
    }
}

@Composable
fun ReadingComfortToolbar(
    isHi: Boolean,
    fontSizeSp: Float,
    onFontSizeChange: (Float) -> Unit,
    sepiaEnabled: Boolean,
    onToggleSepia: () -> Unit,
    keepAwake: Boolean,
    onToggleKeepAwake: () -> Unit,
    isSpeaking: Boolean,
    speechRate: Float,
    onSpeechRateChange: (Float) -> Unit,
    onPlayAudio: () -> Unit,
    onStopAudio: () -> Unit
) {
    var sleepTimerMin by remember { mutableIntStateOf(0) } // 0 = off, 5, 10, 15
    var remainingSec by remember { mutableIntStateOf(0) }
    var activeTimer by remember { mutableStateOf(false) }

    LaunchedEffect(activeTimer, sleepTimerMin) {
        if (!activeTimer || sleepTimerMin <= 0) {
            remainingSec = 0
            return@LaunchedEffect
        }
        remainingSec = sleepTimerMin * 60
        while (remainingSec > 0 && activeTimer) {
            delay(1000L)
            remainingSec--
        }
        if (remainingSec == 0 && activeTimer) {
            onStopAudio()
            activeTimer = false
        }
    }

    Surface(
        shape = RoundedCornerShape(16.dp),
        color = if (sepiaEnabled) ReadingSepiaPalette.Card else MaterialTheme.colorScheme.surfaceVariant,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    if (isHi) "फ़ॉन्ट आकार (${fontSizeSp.toInt()}sp)" else "Text Size (${fontSizeSp.toInt()}sp)",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.SemiBold,
                    color = if (sepiaEnabled) ReadingSepiaPalette.Text else MaterialTheme.colorScheme.onSurface
                )
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    FilterChip(
                        selected = sepiaEnabled,
                        onClick = onToggleSepia,
                        leadingIcon = { Icon(Icons.Rounded.BrightnessMedium, contentDescription = null, modifier = Modifier.size(16.dp)) },
                        label = { Text(if (isHi) "सेपिया" else "Sepia") },
                        modifier = Modifier.testTag("reading_sepia_toggle")
                    )
                    FilterChip(
                        selected = keepAwake,
                        onClick = onToggleKeepAwake,
                        label = { Text(if (isHi) "स्क्रीन ऑन" else "Awake") },
                        modifier = Modifier.testTag("reading_awake_toggle")
                    )
                }
            }

            Slider(
                value = fontSizeSp,
                onValueChange = onFontSizeChange,
                valueRange = 14f..28f,
                steps = 6,
                modifier = Modifier.testTag("reading_font_slider")
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (isSpeaking) {
                    OutlinedButton(
                        onClick = {
                            onStopAudio()
                            activeTimer = false
                        },
                        modifier = Modifier.testTag("reading_tts_stop")
                    ) {
                        Icon(Icons.Rounded.Stop, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text(if (isHi) "रोकें" else "Stop")
                    }
                } else {
                    Button(
                        onClick = {
                            onPlayAudio()
                            if (sleepTimerMin > 0) activeTimer = true
                        },
                        modifier = Modifier.testTag("reading_tts_play")
                    ) {
                        Icon(Icons.Rounded.RecordVoiceOver, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text(if (isHi) "सुनें" else "Listen")
                    }
                }

                listOf(0.75f to "0.75×", 0.9f to "0.9×", 1.15f to "1.15×").forEach { (rate, label) ->
                    FilterChip(
                        selected = kotlin.math.abs(speechRate - rate) < 0.05f,
                        onClick = { onSpeechRateChange(rate) },
                        label = { Text(label) }
                    )
                }
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Icon(Icons.Rounded.Timer, contentDescription = null, modifier = Modifier.size(16.dp))
                Text(
                    if (remainingSec > 0) "${remainingSec / 60}m ${remainingSec % 60}s"
                    else if (isHi) "स्लीप टाइमर:" else "Sleep:",
                    style = MaterialTheme.typography.labelMedium
                )
                listOf(0, 5, 10, 15).forEach { mins ->
                    FilterChip(
                        selected = sleepTimerMin == mins,
                        onClick = {
                            sleepTimerMin = mins
                            activeTimer = mins > 0 && isSpeaking
                        },
                        label = { Text(if (mins == 0) (if (isHi) "बंद" else "Off") else "${mins}m") }
                    )
                }
            }
        }
    }
}
