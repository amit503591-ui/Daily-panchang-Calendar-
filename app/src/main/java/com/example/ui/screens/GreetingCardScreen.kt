package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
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
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.data.calc.VedicExtrasCalculator
import com.example.data.model.AppLanguage
import com.example.data.model.DailyPanchang
import com.example.ui.components.SectionHeader
import com.example.ui.i18n.LocalAppStrings
import com.example.ui.share.CardThemePreset
import com.example.ui.share.GreetingCardHelper

private val OCCASION_PRESETS = listOf(
    "Shubh Suprabhat" to "May the rising Sun brighten your home with health, clarity, and peaceful strength.",
    "शुभ प्रभात" to "भगवान सूर्य की प्रथम किरण आपके जीवन में सुख, शांति, उत्तम स्वास्थ्य और समृद्धि लाए।",
    "Happy Ekadashi" to "May this sacred Ekadashi bring stillness of mind, gratitude, and Lord Vishnu's blessings.",
    "Shubh Guruwar" to "May wisdom, humility, and grace guide every step of your family today."
)

@Composable
fun GreetingCardScreen(todayPanchang: DailyPanchang) {
    val context = LocalContext.current
    val s = LocalAppStrings.current
    val isHi = s.language == AppLanguage.HINDI || s.language == AppLanguage.SANSKRIT || s.language == AppLanguage.MARATHI

    val dailySubhashitam = remember(todayPanchang.date) { VedicExtrasCalculator.subhashitamFor(todayPanchang.date) }
    var theme by remember { mutableStateOf(CardThemePreset.SAFFRON) }
    var occasion by remember { mutableStateOf(if (isHi) "शुभ प्रभात" else "Shubh Suprabhat") }
    var quote by remember {
        mutableStateOf(if (isHi) dailySubhashitam.meaningHi else dailySubhashitam.meaningEn)
    }
    var familyName by remember { mutableStateOf("") }
    val dateSummary = "${todayPanchang.date} • ${todayPanchang.paksha} ${todayPanchang.tithiName} • ${todayPanchang.nakshatraName}"

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            SectionHeader(
                title = if (isHi) "शुभकामना कार्ड निर्माता" else "Greeting Card Maker",
                subtitle = if (isHi) "WhatsApp पर साझा करने हेतु सुंदर PNG कार्ड" else "Customize & share crisp PNG cards on WhatsApp"
            )
            // Live card preview
            Surface(
                shape = RoundedCornerShape(22.dp),
                border = BorderStroke(2.dp, Color(theme.accentColor).copy(alpha = 0.7f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            Brush.linearGradient(
                                colors = listOf(Color(theme.startColor), Color(theme.endColor))
                            )
                        )
                        .padding(24.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text("ॐ", style = MaterialTheme.typography.headlineLarge, color = Color(theme.accentColor), fontWeight = FontWeight.Bold)
                        Text(
                            occasion.ifBlank { "Shubh Suprabhat" },
                            style = MaterialTheme.typography.headlineSmall,
                            color = Color(theme.accentColor),
                            fontWeight = FontWeight.Bold,
                            textAlign = TextAlign.Center
                        )
                        Text(
                            quote,
                            style = MaterialTheme.typography.bodyLarge,
                            color = Color(theme.textColor),
                            textAlign = TextAlign.Center
                        )
                        Text(
                            dateSummary,
                            style = MaterialTheme.typography.labelMedium,
                            color = Color(theme.textColor).copy(alpha = 0.85f),
                            textAlign = TextAlign.Center
                        )
                        if (familyName.isNotBlank()) {
                            Text(
                                "— ${familyName.trim()}",
                                style = MaterialTheme.typography.titleSmall,
                                fontStyle = FontStyle.Italic,
                                fontWeight = FontWeight.SemiBold,
                                color = Color(theme.accentColor)
                            )
                        }
                    }
                }
            }
        }

        item {
            Text(if (isHi) "थीम चुनें" else "Theme Preset", style = MaterialTheme.typography.labelLarge)
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(CardThemePreset.entries, key = { it.name }) { preset ->
                    FilterChip(
                        selected = theme == preset,
                        onClick = { theme = preset },
                        label = { Text(preset.label) },
                        modifier = Modifier.testTag("card_theme_${preset.name.lowercase()}")
                    )
                }
            }
        }

        item {
            Text(if (isHi) "त्वरित अवसर" else "Quick Occasions", style = MaterialTheme.typography.labelLarge)
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(OCCASION_PRESETS, key = { it.first }) { (title, text) ->
                    FilterChip(
                        selected = occasion == title,
                        onClick = {
                            occasion = title
                            quote = text
                        },
                        label = { Text(title) }
                    )
                }
            }
        }

        item {
            OutlinedTextField(
                value = occasion,
                onValueChange = { occasion = it.take(50) },
                label = { Text(if (isHi) "शीर्षक" else "Card Title") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth().testTag("greeting_title_input")
            )
            Spacer(Modifier.height(8.dp))
            OutlinedTextField(
                value = quote,
                onValueChange = { quote = it.take(220) },
                label = { Text(if (isHi) "संदेश / सुभाषित" else "Blessing / Quote") },
                minLines = 2,
                maxLines = 4,
                modifier = Modifier.fillMaxWidth().testTag("greeting_quote_input")
            )
            Spacer(Modifier.height(8.dp))
            OutlinedTextField(
                value = familyName,
                onValueChange = { familyName = it.take(40) },
                label = { Text(if (isHi) "परिवार / प्रेषक का नाम (वैकल्पिक)" else "Family / Sender Name (optional)") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth().testTag("greeting_family_input")
            )
        }

        item {
            Button(
                onClick = {
                    GreetingCardHelper.shareCardPng(
                        context = context,
                        theme = theme,
                        occasionTitle = occasion,
                        quote = quote,
                        dateSummary = dateSummary,
                        familyName = familyName
                    )
                },
                modifier = Modifier.fillMaxWidth().testTag("share_greeting_card_btn")
            ) {
                Icon(Icons.Rounded.Share, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(8.dp))
                Text(if (isHi) "PNG कार्ड साझा करें" else "Share PNG Greeting Card")
            }
            Spacer(Modifier.height(16.dp))
        }
    }
}
