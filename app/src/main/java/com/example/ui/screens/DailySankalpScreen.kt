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
import androidx.compose.material.icons.rounded.RecordVoiceOver
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.calc.AstrologyExtendedCalculator
import com.example.data.calc.SankalpInput
import com.example.data.model.AppLanguage
import com.example.data.model.DailyPanchang
import com.example.ui.audio.DevotionalAudioHelper
import com.example.ui.components.SectionHeader
import com.example.ui.i18n.LocalAppStrings

private val PURPOSE_PRESETS = listOf(
    "Family peace & health" to "सपरिवार सुख, शांति एवं उत्तम आरोग्य",
    "Daily Puja / Path" to "नित्य पूजन एवं इष्ट देवता की प्रसन्नता",
    "Ekadashi Vrat" to "एकादशी व्रत एवं श्रीहरि कृपा प्राप्ति",
    "Rudrabhishek / Shiva Puja" to "भगवान शिव कृपा एवं सकल कष्ट निवारण"
)

@Composable
fun DailySankalpScreen(panchang: DailyPanchang) {
    val context = LocalContext.current
    val s = LocalAppStrings.current
    val isHi = s.language == AppLanguage.HINDI || s.language == AppLanguage.SANSKRIT || s.language == AppLanguage.MARATHI

    var devoteeName by remember { mutableStateOf("") }
    var gotra by remember { mutableStateOf("") }
    var selectedPreset by remember { mutableStateOf(PURPOSE_PRESETS.first()) }
    var useHindiText by remember { mutableStateOf(true) }
    var isSpeaking by remember { mutableStateOf(false) }

    val speaker = remember { DevotionalAudioHelper.ChantingSpeaker(context) }
    DisposableEffect(Unit) { onDispose { speaker.release() } }

    val input = SankalpInput(
        devoteeName = devoteeName,
        gotra = gotra,
        purposeEn = selectedPreset.first,
        purposeHi = selectedPreset.second,
        panchang = panchang
    )
    val generatedText = remember(devoteeName, gotra, selectedPreset, useHindiText, panchang) {
        if (useHindiText) AstrologyExtendedCalculator.buildSankalpHindi(input)
        else AstrologyExtendedCalculator.buildSankalpEnglish(input)
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            SectionHeader(
                title = if (isHi) "दैनिक पूजा संकल्प निर्माता" else "Personalized Daily Sankalp",
                subtitle = if (isHi) "आज का संवत्, मास, तिथि, नक्षत्र व नगर स्वतः सम्मिलित" else "Auto-fills Samvat, Masa, Tithi, Nakshatra, Vara & your city"
            )
        }

        item {
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(devoteeName, { devoteeName = it }, label = { Text(if (isHi) "आपका नाम" else "Your Name") }, modifier = Modifier.fillMaxWidth().testTag("sankalp_name_input"), singleLine = true)
                    OutlinedTextField(gotra, { gotra = it }, label = { Text(if (isHi) "गोत्र (उदा. भारद्वाज, कश्यप)" else "Gotra (e.g., Bharadwaj, Kashyapa)") }, modifier = Modifier.fillMaxWidth().testTag("sankalp_gotra_input"), singleLine = true)
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(PURPOSE_PRESETS) { pair ->
                            FilterChip(
                                selected = selectedPreset == pair,
                                onClick = { selectedPreset = pair },
                                label = { Text(if (isHi) pair.second.take(18) else pair.first) }
                            )
                        }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        FilterChip(selected = useHindiText, onClick = { useHindiText = true }, label = { Text("संस्कृत / हिंदी") })
                        FilterChip(selected = !useHindiText, onClick = { useHindiText = false }, label = { Text("English") })
                    }
                }
            }
        }

        item {
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.35f),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.35f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    generatedText,
                    fontSize = 16.sp,
                    lineHeight = 26.sp,
                    fontWeight = FontWeight.Medium,
                    modifier = Modifier.padding(16.dp)
                )
            }
        }

        item {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Button(
                    onClick = {
                        if (isSpeaking) {
                            speaker.stop()
                            isSpeaking = false
                        } else {
                            speaker.speak(generatedText, hindiPreferred = useHindiText, speechRate = 0.85f)
                            isSpeaking = true
                        }
                    },
                    modifier = Modifier.weight(1f).testTag("sankalp_speak_btn")
                ) {
                    Icon(if (isSpeaking) Icons.Rounded.Stop else Icons.Rounded.RecordVoiceOver, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(if (isSpeaking) (if (isHi) "रोकें" else "Stop") else (if (isHi) "संकल्प सुनें" else "Speak Sankalp"))
                }
                OutlinedButton(
                    onClick = {
                        context.startActivity(Intent.createChooser(Intent(Intent.ACTION_SEND).apply {
                            type = "text/plain"
                            putExtra(Intent.EXTRA_TEXT, generatedText)
                        }, "Share Sankalp"))
                    },
                    modifier = Modifier.weight(1f).testTag("sankalp_share_btn")
                ) {
                    Icon(Icons.Rounded.Share, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(if (isHi) "साझा करें" else "Share")
                }
            }
        }
        item { Spacer(Modifier.height(14.dp)) }
    }
}
