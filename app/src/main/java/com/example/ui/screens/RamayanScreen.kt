package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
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
import androidx.compose.material.icons.rounded.AutoStories
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.RadioButtonUnchecked
import androidx.compose.material.icons.rounded.RecordVoiceOver
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material.icons.rounded.TextDecrease
import androidx.compose.material.icons.rounded.TextIncrease
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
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
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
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
import androidx.compose.ui.unit.sp
import com.example.data.model.AppLanguage
import com.example.data.model.RamayanLibrary
import com.example.data.model.RamayanPlan
import com.example.ui.audio.DevotionalAudioHelper
import com.example.ui.components.AdsterraBanner
import com.example.ui.components.AdsterraRuntimeState
import com.example.ui.components.SectionHeader
import com.example.ui.i18n.LocalAppStrings
import com.example.ui.i18n.NumeralFormatter

@Composable
fun RamayanScreen(
    ramayanPlanDays: Int,
    ramayanDoneDays: Set<Int>,
    sunderkandPlanDays: Int,
    sunderkandDoneDays: Set<Int>,
    useDevanagariNumerals: Boolean = false,
    onSelectRamayanPlan: (Int) -> Unit,
    onToggleRamayanDay: (Int) -> Unit,
    onSelectSunderkandPlan: (Int) -> Unit,
    onToggleSunderkandDay: (Int) -> Unit,
    initialSunderkand: Boolean = false
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val s = LocalAppStrings.current
    val isHi = s.language == AppLanguage.HINDI || s.language == AppLanguage.SANSKRIT || s.language == AppLanguage.MARATHI
    val fmt: (String) -> String = { NumeralFormatter.format(it, useDevanagariNumerals) }

    var showSunderkand by remember { mutableStateOf(initialSunderkand) }
    var focusMode by remember { mutableStateOf(false) }
    var fontScale by remember { mutableFloatStateOf(1.0f) }
    var expandedDay by remember(showSunderkand, ramayanPlanDays, sunderkandPlanDays) { mutableIntStateOf(1) }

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

    val activePlanDays = if (showSunderkand) sunderkandPlanDays else ramayanPlanDays
    val activePlan = RamayanPlan.fromDays(activePlanDays)
    val doneSet = if (showSunderkand) sunderkandDoneDays else ramayanDoneDays
    val baseSections = if (showSunderkand) RamayanLibrary.SUNDERKAND_SECTIONS else RamayanLibrary.RAMAYAN_SECTIONS
    val chunks = remember(showSunderkand, activePlan) {
        RamayanLibrary.divideIntoDays(baseSections, activePlan)
    }
    val completedCount = chunks.count { it.dayNumber in doneSet }
    val progress = if (chunks.isEmpty()) 0f else completedCount.toFloat() / chunks.size.toFloat()

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Mode Switch: Ramayan vs Sunderkand
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChip(
                    selected = !showSunderkand,
                    onClick = { showSunderkand = false },
                    leadingIcon = { Icon(Icons.Rounded.AutoStories, contentDescription = null, modifier = Modifier.size(16.dp)) },
                    label = { Text(if (isHi) "श्रीरामचरितमानस (रामायण)" else "Ramayan (7 Kandas)") },
                    modifier = Modifier.testTag("scripture_tab_ramayan")
                )
                FilterChip(
                    selected = showSunderkand,
                    onClick = { showSunderkand = true },
                    label = { Text(if (isHi) "सुन्दरकाण्ड पाठ" else "Sunderkand") },
                    modifier = Modifier.testTag("scripture_tab_sunderkand")
                )
            }
        }

        // Reading Plan Selector (1 / 7 / 9 / 30 days)
        item {
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.25f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = if (showSunderkand) {
                                    if (isHi) "सुन्दरकाण्ड पठन योजना" else "Sunderkand Reading Plan"
                                } else {
                                    if (isHi) "रामायण पारायण योजना" else "Ramayan Reading Plan"
                                },
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = if (isHi) activePlan.subtitleHi else activePlan.subtitleEn,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Text(
                            text = fmt("$completedCount/${chunks.size}"),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }

                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(RamayanPlan.entries, key = { it.days }) { plan ->
                            FilterChip(
                                selected = plan == activePlan,
                                onClick = {
                                    if (showSunderkand) onSelectSunderkandPlan(plan.days)
                                    else onSelectRamayanPlan(plan.days)
                                },
                                label = { Text(fmt(if (isHi) plan.labelHi else plan.labelEn)) },
                                modifier = Modifier.testTag("ramayan_plan_${plan.days}")
                            )
                        }
                    }

                    LinearProgressIndicator(
                        progress = { progress },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(8.dp)
                            .clip(RoundedCornerShape(8.dp))
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            IconButton(
                                onClick = { fontScale = (fontScale - 0.1f).coerceAtLeast(0.85f) },
                                modifier = Modifier.testTag("ramayan_font_dec")
                            ) {
                                Icon(Icons.Rounded.TextDecrease, contentDescription = "Smaller text")
                            }
                            IconButton(
                                onClick = { fontScale = (fontScale + 0.1f).coerceAtMost(1.45f) },
                                modifier = Modifier.testTag("ramayan_font_inc")
                            ) {
                                Icon(Icons.Rounded.TextIncrease, contentDescription = "Larger text")
                            }
                            IconButton(
                                onClick = { DevotionalAudioHelper.playTempleBell(scope) },
                                modifier = Modifier.testTag("ramayan_bell_button")
                            ) {
                                Icon(Icons.Rounded.NotificationsActive, contentDescription = "Play bell")
                            }
                            IconButton(
                                onClick = { DevotionalAudioHelper.playConchShankh(scope) },
                                modifier = Modifier.testTag("ramayan_shankh_button")
                            ) {
                                Icon(Icons.Rounded.VolumeUp, contentDescription = "Play shankh")
                            }
                        }
                        FilterChip(
                            selected = focusMode,
                            onClick = { focusMode = !focusMode },
                            leadingIcon = { Icon(Icons.Rounded.VisibilityOff, contentDescription = null, modifier = Modifier.size(16.dp)) },
                            label = { Text(if (focusMode) s.exitReadingMode else s.readingMode) },
                            modifier = Modifier.testTag("ramayan_focus_mode")
                        )
                    }
                }
            }
        }

        if (!focusMode) {
            item { AdsterraBanner(placementTag = "ramayan_top") }
        }

        item {
            SectionHeader(
                title = fmt(
                    if (isHi) "${activePlan.days}-दिवसीय विभाजन (${chunks.size} दिवस)"
                    else "${activePlan.days}-Day Schedule (${chunks.size} ${if (chunks.size == 1) "Day" else "Days"})"
                ),
                subtitle = if (isHi) "किसी भी दिवस को खोलकर दोहा, चौपाई, अर्थ पढ़ें व सुनें"
                else "Tap any day to read Doha, Chaupai, meaning & listen via audio"
            )
        }

        items(chunks, key = { "${showSunderkand}_${activePlan.days}_${it.dayNumber}" }) { chunk ->
            val isDone = chunk.dayNumber in doneSet
            val isExpanded = expandedDay == chunk.dayNumber

            Surface(
                shape = RoundedCornerShape(18.dp),
                color = if (isDone) MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.45f)
                else MaterialTheme.colorScheme.surface,
                border = BorderStroke(
                    1.dp,
                    if (isExpanded) MaterialTheme.colorScheme.primary
                    else MaterialTheme.colorScheme.outlineVariant
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("ramayan_day_card_${chunk.dayNumber}")
            ) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { expandedDay = if (isExpanded) -1 else chunk.dayNumber }
                            .padding(horizontal = 12.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        IconButton(
                            onClick = {
                                if (showSunderkand) onToggleSunderkandDay(chunk.dayNumber)
                                else onToggleRamayanDay(chunk.dayNumber)
                            },
                            modifier = Modifier.testTag("ramayan_mark_done_${chunk.dayNumber}")
                        ) {
                            Icon(
                                imageVector = if (isDone) Icons.Rounded.CheckCircle else Icons.Rounded.RadioButtonUnchecked,
                                contentDescription = if (isDone) "Completed" else "Mark read",
                                tint = if (isDone) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = fmt(if (isHi) "दिवस ${chunk.dayNumber}" else "Day ${chunk.dayNumber}"),
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.primary,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = if (isHi) chunk.headingHi else chunk.heading,
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.SemiBold
                            )
                            Text(
                                text = fmt(
                                    if (isHi) "${chunk.sections.size} प्रसंग"
                                    else "${chunk.sections.size} ${if (chunk.sections.size == 1) "chapter" else "chapters"}"
                                ),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Icon(
                            imageVector = if (isExpanded) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                            contentDescription = if (isExpanded) "Collapse" else "Expand"
                        )
                    }

                    AnimatedVisibility(visible = isExpanded) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp)
                                .padding(bottom = 14.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            chunk.sections.forEachIndexed { idx, sec ->
                                if (idx > 0) HorizontalDivider()
                                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Text(
                                        text = if (isHi) "${sec.kandaHi} • ${sec.titleHi}" else "${sec.kanda} • ${sec.title}",
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                    Surface(
                                        shape = RoundedCornerShape(14.dp),
                                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Text(
                                            text = sec.dohaDevanagari,
                                            style = MaterialTheme.typography.bodyLarge.copy(
                                                fontSize = (16f * fontScale).sp,
                                                lineHeight = (25f * fontScale).sp
                                            ),
                                            fontWeight = FontWeight.Medium,
                                            modifier = Modifier.padding(12.dp)
                                        )
                                    }
                                    Text(
                                        text = if (isHi) sec.meaningHi else sec.meaningEn,
                                        style = MaterialTheme.typography.bodyMedium.copy(
                                            fontSize = (14f * fontScale).sp,
                                            lineHeight = (21f * fontScale).sp
                                        ),
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        OutlinedButton(
                                            onClick = {
                                                val speakBody = if (isHi) "${sec.dohaDevanagari}. ${sec.meaningHi}"
                                                else "${sec.title}. ${sec.meaningEn}"
                                                speaker.speak(speakBody, hindiPreferred = isHi)
                                            }
                                        ) {
                                            Icon(Icons.Rounded.RecordVoiceOver, contentDescription = null, modifier = Modifier.size(16.dp))
                                            Spacer(Modifier.width(4.dp))
                                            Text(s.listen)
                                        }
                                        TextButton(onClick = { speaker.stop() }) {
                                            Icon(Icons.Rounded.Stop, contentDescription = null, modifier = Modifier.size(16.dp))
                                            Spacer(Modifier.width(2.dp))
                                            Text(s.stop)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        if (!focusMode) {
            item { AdsterraBanner(placementTag = "ramayan_bottom") }
        }
        item { Spacer(Modifier.height(14.dp)) }
    }
}
