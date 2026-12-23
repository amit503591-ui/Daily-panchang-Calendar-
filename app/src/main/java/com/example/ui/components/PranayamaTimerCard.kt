package com.example.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Air
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.ui.audio.DevotionalAudioHelper
import kotlinx.coroutines.delay

enum class PranayamaPattern(
    val titleEn: String,
    val titleHi: String,
    val inhaleSec: Int,
    val holdInSec: Int,
    val exhaleSec: Int,
    val holdOutSec: Int
) {
    ANULOM_VILOM("Anulom-Vilom", "अनुलोम-विलोम", 4, 4, 6, 2),
    BOX("Box Breathing", "सम-वृत्ति प्राणायाम", 4, 4, 4, 4),
    CALM_478("Calm 4-7-8", "शांत 4-7-8", 4, 7, 8, 0)
}

@Composable
fun PranayamaTimerCard(isHi: Boolean) {
    val scope = rememberCoroutineScope()
    var pattern by remember { mutableStateOf(PranayamaPattern.ANULOM_VILOM) }
    var running by remember { mutableStateOf(false) }
    var phaseIndex by remember { mutableIntStateOf(0) } // 0=inhale,1=holdIn,2=exhale,3=holdOut
    var secondsLeft by remember { mutableIntStateOf(pattern.inhaleSec) }
    var completedCycles by remember { mutableIntStateOf(0) }
    var bellOnPhase by remember { mutableStateOf(true) }

    val phases = remember(pattern) {
        listOf(
            Triple(if (isHi) "श्वास लें (पूरक)" else "Inhale", pattern.inhaleSec, 1f),
            Triple(if (isHi) "रोकें (अंतर कुंभक)" else "Hold", pattern.holdInSec, 1f),
            Triple(if (isHi) "छोड़ें (रेचक)" else "Exhale", pattern.exhaleSec, 0.35f),
            Triple(if (isHi) "रोकें (बाह्य कुंभक)" else "Pause", pattern.holdOutSec, 0.35f)
        ).filter { it.second > 0 }
    }

    LaunchedEffect(running, pattern) {
        if (!running) return@LaunchedEffect
        phaseIndex = 0
        secondsLeft = phases[0].second
        if (bellOnPhase) DevotionalAudioHelper.playTempleBell(scope)
        while (running) {
            delay(1000L)
            if (secondsLeft > 1) {
                secondsLeft -= 1
            } else {
                val nextIdx = (phaseIndex + 1) % phases.size
                if (nextIdx == 0) {
                    completedCycles += 1
                    if (bellOnPhase) DevotionalAudioHelper.playConchShankh(scope)
                } else if (bellOnPhase) {
                    DevotionalAudioHelper.playTempleBell(scope)
                }
                phaseIndex = nextIdx
                secondsLeft = phases[nextIdx].second
            }
        }
    }

    val safePhase = phases.getOrElse(phaseIndex) { phases.first() }
    val targetScale = if (running) safePhase.third else 0.55f
    val animScale by animateFloatAsState(
        targetValue = targetScale,
        animationSpec = tween(durationMillis = (safePhase.second.coerceAtLeast(1)) * 900, easing = LinearEasing),
        label = "breath_scale"
    )
    val ringColor = MaterialTheme.colorScheme.primary
    val trackColor = MaterialTheme.colorScheme.primaryContainer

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
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Icon(Icons.Rounded.Air, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                    Column {
                        Text(
                            if (isHi) "प्राणायाम एवं ध्यान टाइमर" else "Meditation & Pranayama Timer",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            if (isHi) "$completedCycles चक्र पूर्ण" else "$completedCycles cycles completed",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                FilterChip(
                    selected = bellOnPhase,
                    onClick = { bellOnPhase = !bellOnPhase },
                    label = { Text(if (bellOnPhase) (if (isHi) "घंटी चालू" else "Chime On") else (if (isHi) "मौन" else "Mute")) },
                    modifier = Modifier.testTag("pranayama_chime_chip")
                )
            }

            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(PranayamaPattern.entries, key = { it.name }) { p ->
                    FilterChip(
                        selected = p == pattern,
                        onClick = {
                            running = false
                            pattern = p
                            phaseIndex = 0
                            secondsLeft = p.inhaleSec
                        },
                        label = { Text(if (isHi) p.titleHi else p.titleEn) },
                        modifier = Modifier.testTag("pranayama_pattern_${p.name.lowercase()}")
                    )
                }
            }

            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier.size(164.dp)
            ) {
                Canvas(modifier = Modifier.size(160.dp)) {
                    val stroke = 10.dp.toPx()
                    drawCircle(color = trackColor, radius = (size.minDimension / 2f) - stroke)
                    drawCircle(
                        color = ringColor.copy(alpha = 0.22f),
                        radius = ((size.minDimension / 2f) - stroke) * animScale
                    )
                    drawCircle(
                        color = ringColor,
                        radius = ((size.minDimension / 2f) - stroke) * animScale,
                        style = Stroke(width = stroke, cap = StrokeCap.Round)
                    )
                }
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        if (running) safePhase.first else (if (isHi) "तैयार" else "Ready"),
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.SemiBold
                    )
                    Text(
                        "${if (running) secondsLeft else pattern.inhaleSec}s",
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Button(
                    onClick = { running = !running },
                    modifier = Modifier.testTag("pranayama_start_pause_btn")
                ) {
                    Icon(
                        imageVector = if (running) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(if (running) (if (isHi) "रोकें" else "Pause") else (if (isHi) "प्रारंभ करें" else "Start"))
                }
                OutlinedButton(
                    onClick = {
                        running = false
                        phaseIndex = 0
                        secondsLeft = pattern.inhaleSec
                        completedCycles = 0
                    },
                    modifier = Modifier.testTag("pranayama_reset_btn")
                ) {
                    Icon(Icons.Rounded.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(4.dp))
                    Text(if (isHi) "रीसेट" else "Reset")
                }
            }
        }
    }
}
