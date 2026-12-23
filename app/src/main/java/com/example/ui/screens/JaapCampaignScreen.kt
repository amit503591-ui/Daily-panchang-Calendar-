package com.example.ui.screens

import android.content.Intent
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
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.model.AppLanguage
import com.example.data.model.JaapCampaign
import com.example.ui.components.SectionHeader
import com.example.ui.i18n.LocalAppStrings
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.UUID

private val CAMPAIGN_TEMPLATES = listOf(
    Triple("Mahamrityunjaya Anushthan", "ॐ त्र्यम्बकं यजामहे...", 11000),
    Triple("Gayatri Savalakh", "ॐ भूर्भुवः स्वः...", 125000),
    Triple("40-Day Hanuman Chalisa", "जय हनुमान ज्ञान गुन सागर", 40),
    Triple("Om Namah Shivaya Sankalp", "ॐ नमः शिवाय", 10800)
)

@Composable
fun JaapCampaignScreen(
    campaigns: List<JaapCampaign>,
    onUpsertCampaign: (JaapCampaign) -> Unit,
    onDeleteCampaign: (String) -> Unit
) {
    val context = LocalContext.current
    val s = LocalAppStrings.current
    val isHi = s.language == AppLanguage.HINDI || s.language == AppLanguage.SANSKRIT || s.language == AppLanguage.MARATHI
    var showCreate by remember { mutableStateOf(false) }
    val dateFmt = remember { DateTimeFormatter.ofPattern("dd MMM yyyy") }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            SectionHeader(
                title = if (isHi) "मंत्र जप संकल्प अभियान" else "Mantra Japa Sankalp Campaigns",
                subtitle = if (isHi) "सवा लाख गायत्री, महामृत्युंजय अथवा 40-दिवसीय चालीसा लक्ष्य" else "Track multi-day vows with daily pace & projected finish date"
            )
            Button(
                onClick = { showCreate = true },
                modifier = Modifier.fillMaxWidth().testTag("campaign_add_btn")
            ) {
                Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(6.dp))
                Text(if (isHi) "नया संकल्प शुरू करें" else "Start New Sankalp Campaign")
            }
        }

        if (campaigns.isEmpty()) {
            item {
                Text(if (isHi) "शीघ्र प्रारंभ हेतु टेम्पलेट:" else "Quick-start templates:", style = MaterialTheme.typography.labelLarge)
                Spacer(Modifier.height(6.dp))
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(CAMPAIGN_TEMPLATES) { (title, mantra, goal) ->
                        FilterChip(
                            selected = false,
                            onClick = {
                                val daily = if (goal <= 100) 1 else if (goal <= 11000) 108 else 540
                                onUpsertCampaign(
                                    JaapCampaign(
                                        id = UUID.randomUUID().toString(),
                                        title = title,
                                        mantraText = mantra,
                                        totalGoal = goal,
                                        completedCount = 0,
                                        dailyTarget = daily,
                                        startDateIso = LocalDate.now().toString()
                                    )
                                )
                            },
                            label = { Text("$title ($goal)") }
                        )
                    }
                }
            }
        }

        items(campaigns, key = { it.id }) { c ->
            val estDate = LocalDate.now().plusDays(c.daysRemaining.toLong()).format(dateFmt)
            val isDone = c.completedCount >= c.totalGoal
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, if (isDone) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(c.title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                            Text(c.mantraText, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.primary)
                        }
                        IconButton(onClick = { onDeleteCampaign(c.id) }) {
                            Icon(Icons.Rounded.DeleteOutline, contentDescription = "Delete", tint = MaterialTheme.colorScheme.error)
                        }
                    }

                    LinearProgressIndicator(
                        progress = { c.progressFraction },
                        modifier = Modifier.fillMaxWidth().height(8.dp).clip(RoundedCornerShape(50))
                    )
                    Text(
                        "${c.completedCount} / ${c.totalGoal} (${(c.progressFraction * 100).toInt()}%) • " +
                            if (isDone) (if (isHi) "पूर्ण! 🙏" else "Completed! 🙏")
                            else "${if (isHi) "अनुमानित पूर्णता" else "Est. finish"}: $estDate (${c.dailyTarget}/day)",
                        style = MaterialTheme.typography.labelMedium
                    )

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        val step = if (c.totalGoal <= 100) 1 else 108
                        Button(onClick = {
                            onUpsertCampaign(c.copy(completedCount = (c.completedCount + step).coerceAtMost(c.totalGoal)))
                        }) { Text("+$step") }
                        if (step > 1) {
                            OutlinedButton(onClick = {
                                onUpsertCampaign(c.copy(completedCount = (c.completedCount + 540).coerceAtMost(c.totalGoal)))
                            }) { Text("+5 Malas") }
                        }
                        OutlinedButton(onClick = {
                            val shareText = "Surya Panchang Sankalp Update\n${c.title}: ${c.completedCount} / ${c.totalGoal} completed (${(c.progressFraction * 100).toInt()}%)!"
                            context.startActivity(Intent.createChooser(Intent(Intent.ACTION_SEND).apply {
                                type = "text/plain"
                                putExtra(Intent.EXTRA_TEXT, shareText)
                            }, "Share Progress"))
                        }) {
                            Icon(Icons.Rounded.Share, contentDescription = null, modifier = Modifier.size(16.dp))
                        }
                    }
                }
            }
        }
        item { Spacer(Modifier.height(14.dp)) }
    }

    if (showCreate) {
        var title by remember { mutableStateOf("") }
        var mantra by remember { mutableStateOf("ॐ नमः शिवाय") }
        var totalStr by remember { mutableStateOf("11000") }
        var dailyStr by remember { mutableStateOf("108") }

        AlertDialog(
            onDismissRequest = { showCreate = false },
            title = { Text(if (isHi) "नया जप संकल्प" else "New Japa Campaign") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(title, { title = it }, label = { Text(if (isHi) "संकल्प नाम" else "Campaign Title") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(mantra, { mantra = it }, label = { Text(if (isHi) "मंत्र" else "Mantra") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(totalStr, { totalStr = it.filter(Char::isDigit) }, label = { Text(if (isHi) "कुल लक्ष्य" else "Total Goal") }, singleLine = true, modifier = Modifier.weight(1f))
                        OutlinedTextField(dailyStr, { dailyStr = it.filter(Char::isDigit) }, label = { Text(if (isHi) "प्रतिदिन" else "Daily") }, singleLine = true, modifier = Modifier.weight(1f))
                    }
                }
            },
            confirmButton = {
                Button(
                    enabled = title.isNotBlank() && (totalStr.toIntOrNull() ?: 0) > 0,
                    onClick = {
                        onUpsertCampaign(
                            JaapCampaign(
                                id = UUID.randomUUID().toString(),
                                title = title.trim(),
                                mantraText = mantra.trim().ifBlank { "Om" },
                                totalGoal = (totalStr.toIntOrNull() ?: 108).coerceIn(1, 10_000_000),
                                completedCount = 0,
                                dailyTarget = (dailyStr.toIntOrNull() ?: 108).coerceIn(1, 100_000),
                                startDateIso = LocalDate.now().toString()
                            )
                        )
                        showCreate = false
                    }
                ) { Text(if (isHi) "सहेजें" else "Save") }
            },
            dismissButton = { TextButton(onClick = { showCreate = false }) { Text(if (isHi) "रद्द" else "Cancel") } }
        )
    }
}
