package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoStories
import androidx.compose.material.icons.rounded.ChevronLeft
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.SelfImprovement
import androidx.compose.material.icons.rounded.Spa
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.data.model.AppLanguage
import com.example.ui.components.SectionHeader
import com.example.ui.i18n.LocalAppStrings
import java.time.LocalDate
import java.time.YearMonth
import java.time.format.TextStyle
import java.util.Locale

@Composable
fun SadhanaStreakScreen(
    activityLog: Set<String>,
    jaapStreakDays: Int,
    onToggleTodayActivity: (type: String) -> Unit
) {
    val s = LocalAppStrings.current
    val isHi = s.language == AppLanguage.HINDI || s.language == AppLanguage.SANSKRIT || s.language == AppLanguage.MARATHI
    var month by remember { mutableStateOf(YearMonth.now()) }
    val today = remember { LocalDate.now() }
    val todayIso = today.toString()

    val byDate = remember(activityLog) {
        val map = mutableMapOf<String, MutableSet<String>>()
        activityLog.forEach { raw ->
            val parts = raw.split(":")
            if (parts.size == 2) {
                map.getOrPut(parts[0]) { mutableSetOf() }.add(parts[1])
            }
        }
        map
    }

    val activeDatesThisMonth = remember(byDate, month) {
        byDate.keys.count { it.startsWith(month.toString()) }
    }
    val longestStreak = remember(byDate) {
        val dates = byDate.keys.mapNotNull { runCatching { LocalDate.parse(it) }.getOrNull() }.sorted()
        var best = 0
        var cur = 0
        var prev: LocalDate? = null
        dates.forEach { d ->
            cur = if (prev != null && prev!!.plusDays(1) == d) cur + 1 else 1
            if (cur > best) best = cur
            prev = d
        }
        best
    }

    val jaapColor = MaterialTheme.colorScheme.primary
    val readColor = MaterialTheme.colorScheme.secondary
    val vratColor = MaterialTheme.colorScheme.tertiary

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            SectionHeader(
                title = if (isHi) "साधना एवं नियमितता कैलेंडर" else "Sadhana Streak Calendar",
                subtitle = if (isHi) "जप, पाठ और व्रत की मासिक निरंतरता" else "Monthly heatmap of Jaap, scripture reading & vrats"
            )
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                StatPill(
                    label = if (isHi) "जप स्ट्रीक" else "Jaap Streak",
                    value = "$jaapStreakDays d",
                    icon = Icons.Rounded.LocalFireDepartment,
                    modifier = Modifier.weight(1f)
                )
                StatPill(
                    label = if (isHi) "इस माह सक्रिय" else "This Month",
                    value = "$activeDatesThisMonth d",
                    icon = Icons.Rounded.SelfImprovement,
                    modifier = Modifier.weight(1f)
                )
                StatPill(
                    label = if (isHi) "सर्वश्रेष्ठ" else "Best Streak",
                    value = "$longestStreak d",
                    icon = Icons.Rounded.Spa,
                    modifier = Modifier.weight(1f)
                )
            }
        }

        item {
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconButton(onClick = { month = month.minusMonths(1) }) {
                            Icon(Icons.Rounded.ChevronLeft, contentDescription = "Previous month")
                        }
                        Text(
                            "${month.month.getDisplayName(TextStyle.FULL, Locale.getDefault())} ${month.year}",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        IconButton(onClick = { month = month.plusMonths(1) }) {
                            Icon(Icons.Rounded.ChevronRight, contentDescription = "Next month")
                        }
                    }

                    Row(modifier = Modifier.fillMaxWidth()) {
                        listOf("S", "M", "T", "W", "T", "F", "S").forEach { d ->
                            Text(
                                d,
                                modifier = Modifier.weight(1f),
                                textAlign = TextAlign.Center,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    val firstDow = month.atDay(1).dayOfWeek.value % 7 // Sun=0..Sat=6
                    val daysInMonth = month.lengthOfMonth()
                    val cells = firstDow + daysInMonth
                    val rows = (cells + 6) / 7
                    for (r in 0 until rows) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                            for (c in 0..6) {
                                val idx = r * 7 + c - firstDow + 1
                                if (idx < 1 || idx > daysInMonth) {
                                    Box(modifier = Modifier.weight(1f).aspectRatio(1f))
                                } else {
                                    val date = month.atDay(idx)
                                    val tags = byDate[date.toString()].orEmpty()
                                    val isToday = date == today
                                    Surface(
                                        shape = RoundedCornerShape(10.dp),
                                        color = when {
                                            tags.size >= 3 -> jaapColor.copy(alpha = 0.28f)
                                            tags.isNotEmpty() -> jaapColor.copy(alpha = 0.14f)
                                            else -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f)
                                        },
                                        border = if (isToday) BorderStroke(1.5.dp, jaapColor) else null,
                                        modifier = Modifier.weight(1f).aspectRatio(1f)
                                    ) {
                                        Column(
                                            horizontalAlignment = Alignment.CenterHorizontally,
                                            verticalArrangement = Arrangement.Center
                                        ) {
                                            Text(
                                                "$idx",
                                                style = MaterialTheme.typography.labelMedium,
                                                fontWeight = if (isToday) FontWeight.Bold else FontWeight.Normal
                                            )
                                            if (tags.isNotEmpty()) {
                                                Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                                                    if ("jaap" in tags) Box(Modifier.size(5.dp).clip(CircleShape).background(jaapColor))
                                                    if ("reading" in tags) Box(Modifier.size(5.dp).clip(CircleShape).background(readColor))
                                                    if ("vrat" in tags) Box(Modifier.size(5.dp).clip(CircleShape).background(vratColor))
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth().padding(top = 4.dp),
                        horizontalArrangement = Arrangement.SpaceEvenly
                    ) {
                        LegendDot(jaapColor, if (isHi) "जप" else "Jaap")
                        LegendDot(readColor, if (isHi) "पाठ" else "Reading")
                        LegendDot(vratColor, if (isHi) "व्रत" else "Vrat")
                    }
                }
            }
        }

        item {
            SectionHeader(
                title = if (isHi) "आज की साधना दर्ज करें" else "Today's Quick Check-In",
                subtitle = todayIso
            )
            val todayTags = byDate[todayIso].orEmpty()
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChip(
                    selected = "jaap" in todayTags,
                    onClick = { onToggleTodayActivity("jaap") },
                    leadingIcon = { Icon(Icons.Rounded.SelfImprovement, contentDescription = null, modifier = Modifier.size(16.dp)) },
                    label = { Text(if (isHi) "जप" else "Jaap") },
                    modifier = Modifier.testTag("sadhana_checkin_jaap")
                )
                FilterChip(
                    selected = "reading" in todayTags,
                    onClick = { onToggleTodayActivity("reading") },
                    leadingIcon = { Icon(Icons.Rounded.AutoStories, contentDescription = null, modifier = Modifier.size(16.dp)) },
                    label = { Text(if (isHi) "पाठ" else "Reading") },
                    modifier = Modifier.testTag("sadhana_checkin_reading")
                )
                FilterChip(
                    selected = "vrat" in todayTags,
                    onClick = { onToggleTodayActivity("vrat") },
                    leadingIcon = { Icon(Icons.Rounded.Spa, contentDescription = null, modifier = Modifier.size(16.dp)) },
                    label = { Text(if (isHi) "व्रत" else "Vrat") },
                    modifier = Modifier.testTag("sadhana_checkin_vrat")
                )
            }
        }
        item { Spacer(Modifier.height(16.dp)) }
    }
}

@Composable
private fun StatPill(
    label: String,
    value: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = modifier
    ) {
        Column(modifier = Modifier.padding(10.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(20.dp))
            Text(value, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant, textAlign = TextAlign.Center)
        }
    }
}

@Composable
private fun LegendDot(color: Color, label: String) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(5.dp)) {
        Box(Modifier.size(8.dp).clip(CircleShape).background(color))
        Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}
