package com.example.ui.screens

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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.model.AppLanguage
import com.example.data.model.BhagavadGitaLibrary
import com.example.data.model.DevotionalLibrary
import com.example.data.model.RamayanLibrary
import com.example.data.model.StotraLibrary
import com.example.ui.components.SectionHeader
import com.example.ui.i18n.LocalAppStrings

private data class IndexedVerse(
    val id: String,
    val source: String,
    val title: String,
    val text: String,
    val meaning: String
)

@Composable
fun ScriptureSearchNotesScreen(
    verseNotes: Map<String, String>,
    onSaveNote: (verseId: String, note: String) -> Unit
) {
    val s = LocalAppStrings.current
    val isHi = s.language == AppLanguage.HINDI || s.language == AppLanguage.SANSKRIT || s.language == AppLanguage.MARATHI

    var query by remember { mutableStateOf("") }
    var editingId by remember { mutableStateOf<String?>(null) }
    var noteDraft by remember { mutableStateOf("") }

    val corpus = remember {
        buildList {
            BhagavadGitaLibrary.CHAPTERS.forEach { ch ->
                add(IndexedVerse("gita_${ch.number}", "Bhagavad Gita", "Ch ${ch.number}: ${ch.titleEn}", ch.shloka, "${ch.meaningEn}\n${ch.meaningHi}"))
            }
            RamayanLibrary.RAMAYAN_SECTIONS.forEach { sec ->
                add(IndexedVerse("rk_${sec.id}", "Ramayan (${sec.kanda})", sec.title, sec.dohaDevanagari, sec.meaningEn))
            }
            RamayanLibrary.SUNDERKAND_SECTIONS.forEach { sec ->
                add(IndexedVerse("sk_${sec.id}", "Sunderkand", sec.title, sec.dohaDevanagari, sec.meaningEn))
            }
            DevotionalLibrary.TEXTS.forEach { d ->
                add(IndexedVerse("dev_${d.id}", d.category.name, d.title, d.openingVerse + "\n" + d.verses.take(4).joinToString(" "), d.benefitNote))
            }
            StotraLibrary.ALL.forEach { st ->
                add(IndexedVerse("st_${st.id}", "Stotra", st.titleEn, st.verses.take(3).joinToString("\n"), st.summaryEn))
            }
        }
    }

    val results = remember(query, corpus, verseNotes) {
        val q = query.trim().lowercase()
        if (q.isEmpty()) {
            // Show noted verses first, then featured verses
            val noted = corpus.filter { verseNotes.containsKey(it.id) }
            (noted + corpus.take(12)).distinctBy { it.id }
        } else {
            corpus.filter {
                it.title.lowercase().contains(q) ||
                    it.text.lowercase().contains(q) ||
                    it.meaning.lowercase().contains(q) ||
                    it.source.lowercase().contains(q)
            }.take(30)
        }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            SectionHeader(
                title = if (isHi) "ग्रंथ श्लोक खोज एवं चिंतन डायरी" else "Full-Text Scripture Search & Notes",
                subtitle = if (isHi) "गीता, रामायण, सुंदरकांड, आरती, चालीसा व स्तोत्र में तुरंत खोजें" else "Search across all scriptures & save personal reflection notes"
            )
            OutlinedTextField(
                value = query,
                onValueChange = { query = it },
                label = { Text(if (isHi) "शब्द खोजें (उदा. कर्म, हनुमान, शिव, शांति)..." else "Search verse, word, or chapter...") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth().testTag("scripture_search_input")
            )
        }

        items(results, key = { it.id }) { v ->
            val savedNote = verseNotes[v.id].orEmpty()
            val isEditing = editingId == v.id
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, if (savedNote.isNotBlank()) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("${v.source} • ${v.title}", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
                    Text(v.text.take(260), style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Medium)
                    Text(v.meaning.take(180), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    if (savedNote.isNotBlank() && !isEditing) {
                        Text("Note: $savedNote", style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.primary)
                    }
                    if (isEditing) {
                        OutlinedTextField(
                            value = noteDraft,
                            onValueChange = { noteDraft = it },
                            label = { Text(if (isHi) "आपका चिंतन / नोट" else "Your reflection note") },
                            modifier = Modifier.fillMaxWidth()
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Button(onClick = {
                                onSaveNote(v.id, noteDraft.trim())
                                editingId = null
                            }) { Text(if (isHi) "सहेजें" else "Save") }
                            OutlinedButton(onClick = { editingId = null }) { Text(if (isHi) "रद्द" else "Cancel") }
                        }
                    } else {
                        OutlinedButton(onClick = {
                            noteDraft = savedNote
                            editingId = v.id
                        }) {
                            Text(if (savedNote.isBlank()) (if (isHi) "नोट जोड़ें" else "Add Reflection Note") else (if (isHi) "नोट संपादित करें" else "Edit Note"))
                        }
                    }
                }
            }
        }
        item { Spacer(Modifier.height(14.dp)) }
    }
}
