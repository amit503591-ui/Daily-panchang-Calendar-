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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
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
import androidx.compose.ui.unit.sp
import com.example.data.model.AppLanguage
import com.example.ui.components.SectionHeader
import com.example.ui.i18n.LocalAppStrings

private data class StudyFlashcard(
    val id: String,
    val category: String,
    val front: String,
    val backEn: String,
    val backHi: String
)

private val FLASHCARDS = listOf(
    StudyFlashcard("fc_gita_2_47", "Bhagavad Gita 2.47", "कर्मण्येवाधिकारस्ते मा फलेषु कदाचन।", "You have a right to action alone, never to its fruits.", "कर्म करने में ही तुम्हारा अधिकार है, फल में कभी नहीं।"),
    StudyFlashcard("fc_gita_4_7", "Bhagavad Gita 4.7", "यदा यदा हि धर्मस्य ग्लानिर्भवति भारत।", "Whenever righteousness declines, I manifest to restore balance.", "जब-जब धर्म की हानि होती है, मैं प्रकट होता हूँ।"),
    StudyFlashcard("fc_tithi", "Panchang Term", "तिथि (Tithi)", "Lunar day spanning 12° angular separation between Moon & Sun.", "सूर्य और चंद्र के 12° अंतर से बनने वाला चंद्र दिवस।"),
    StudyFlashcard("fc_nakshatra", "Panchang Term", "नक्षत्र (Nakshatra)", "One of 27 lunar mansions (13°20' each) along the ecliptic.", "27 चंद्र तारामंडलों में से प्रत्येक (13°20' विस्तार)।"),
    StudyFlashcard("fc_abhijit", "Muhurat Term", "अभिजित मुहूर्त", "Most auspicious ~48-min midday window around solar noon.", "दोपहर का अत्यंत शुभ ~48 मिनट का कार्य-सिद्धि मुहूर्त।"),
    StudyFlashcard("fc_gayatri", "Vedic Mantra", "ॐ भूर्भुवः स्वः तत्सवितुर्वरेण्यम्", "We meditate upon the radiant grace of the Divine Sun to illumine our minds.", "सविता देव के दिव्य तेज का ध्यान, जो हमारी बुद्धि को प्रकाशित करे।"),
    StudyFlashcard("fc_mahamrityunjaya", "Healing Mantra", "ॐ त्र्यम्बकं यजामहे सुगन्धिं पुष्टिवर्धनम्", "Prayer to three-eyed Lord Shiva for nourishment, grace & liberation.", "भगवान शिव से आरोग्य, पुष्टि एवं मोक्ष की प्रार्थना।"),
    StudyFlashcard("fc_sankalpa", "Ritual Term", "संकल्प (Sankalp)", "Focused sacred intention spoken before beginning any puja or vrat.", "पूजा या व्रत आरंभ करने से पूर्व लिया जाने वाला पवित्र निश्चय।"),
    StudyFlashcard("fc_amanta", "Calendar Term", "अमांत एवं पूर्णिमांत", "Amanta ends month on New Moon; Purnimanta ends month on Full Moon.", "अमांत मास अमावस्या पर व पूर्णिमांत पूर्णिमा पर समाप्त होता है।"),
    StudyFlashcard("fc_tarabala", "Jyotish Term", "ताराबल (Tarabala)", "Favorability score derived from counting birth to today's Nakshatra.", "जन्म नक्षत्र से वर्तमान नक्षत्र की गणना द्वारा शुभता स्तर।")
)

@Composable
fun MantraFlashcardsScreen(
    masteredIds: Set<String>,
    onMarkCard: (cardId: String, mastered: Boolean) -> Unit
) {
    val s = LocalAppStrings.current
    val isHi = s.language == AppLanguage.HINDI || s.language == AppLanguage.SANSKRIT || s.language == AppLanguage.MARATHI

    var index by remember { mutableIntStateOf(0) }
    var flipped by remember { mutableStateOf(false) }

    val card = FLASHCARDS[index % FLASHCARDS.size]
    val masteredCount = FLASHCARDS.count { it.id in masteredIds }
    val progress = masteredCount.toFloat() / FLASHCARDS.size.toFloat()

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            SectionHeader(
                title = if (isHi) "संस्कृत एवं मंत्र फ्लैशकार्ड" else "Sanskrit & Mantra Flashcards",
                subtitle = if (isHi) "गीता श्लोक, मंत्र और वैदिक शब्दावली का अभ्यास" else "Tap card to reveal meaning & track mastery"
            )
            LinearProgressIndicator(
                progress = { progress },
                modifier = Modifier.fillMaxWidth().height(8.dp).clip(RoundedCornerShape(50))
            )
            Spacer(Modifier.height(4.dp))
            Text(
                "$masteredCount / ${FLASHCARDS.size} ${if (isHi) "कंठस्थ" else "mastered"} • Card ${(index % FLASHCARDS.size) + 1} of ${FLASHCARDS.size}",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.primary
            )
        }

        item {
            Surface(
                shape = RoundedCornerShape(24.dp),
                color = if (flipped) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f) else MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.45f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(250.dp)
                    .clip(RoundedCornerShape(24.dp))
                    .clickable { flipped = !flipped }
                    .testTag("flashcard_surface")
            ) {
                Column(
                    modifier = Modifier.fillMaxSize().padding(24.dp),
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(card.category, style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(14.dp))
                    Text(
                        text = if (!flipped) card.front else (if (isHi) card.backHi else card.backEn),
                        fontSize = if (!flipped) 22.sp else 18.sp,
                        lineHeight = 30.sp,
                        fontWeight = if (!flipped) FontWeight.Bold else FontWeight.Medium,
                        textAlign = TextAlign.Center
                    )
                    Spacer(Modifier.height(16.dp))
                    Text(
                        if (!flipped) (if (isHi) "अर्थ देखने हेतु टैप करें" else "Tap to flip")
                        else (if (isHi) "पुनः प्रश्न देखने हेतु टैप करें" else "Tap to see verse"),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        item {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedButton(
                    onClick = {
                        onMarkCard(card.id, false)
                        flipped = false
                        index = (index + 1) % FLASHCARDS.size
                    },
                    modifier = Modifier.weight(1f).testTag("flashcard_again_btn")
                ) { Text(if (isHi) "पुनः दोहराएँ" else "Review Again") }
                Button(
                    onClick = {
                        onMarkCard(card.id, true)
                        flipped = false
                        index = (index + 1) % FLASHCARDS.size
                    },
                    modifier = Modifier.weight(1f).testTag("flashcard_mastered_btn")
                ) { Text(if (isHi) "कंठस्थ ✓" else "Mastered ✓") }
            }
        }

        item {
            Text(
                if (card.id in masteredIds) "Status: Mastered" else "Status: Learning",
                style = MaterialTheme.typography.labelMedium,
                color = if (card.id in masteredIds) Color(0xFF2E7D32) else MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        item { Spacer(Modifier.height(14.dp)) }
    }
}
