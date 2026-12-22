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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccountBalance
import androidx.compose.material.icons.rounded.AutoStories
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.SelfImprovement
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.model.AppLanguage
import com.example.data.model.DevotionalLibrary
import com.example.data.model.RamayanLibrary
import com.example.data.model.SacredTemple
import com.example.data.model.TempleCatalog
import com.example.data.model.VedicFestival
import com.example.ui.components.AdsterraBanner
import com.example.ui.components.SectionHeader
import com.example.ui.i18n.LocalAppStrings

private data class SearchHit(
    val id: String,
    val title: String,
    val subtitle: String,
    val icon: ImageVector,
    val onClick: () -> Unit
)

@Composable
fun GlobalSearchScreen(
    monthFestivals: List<VedicFestival>,
    onOpenTemple: (SacredTemple) -> Unit,
    onOpenRamayan: (sunderkand: Boolean) -> Unit,
    onOpenDevotional: () -> Unit,
    onOpenCalendar: () -> Unit
) {
    val s = LocalAppStrings.current
    val isHi = s.language == AppLanguage.HINDI || s.language == AppLanguage.SANSKRIT || s.language == AppLanguage.MARATHI
    var query by remember { mutableStateOf("") }

    val results = remember(query, monthFestivals, isHi) {
        val q = query.trim().lowercase()
        val hits = mutableListOf<SearchHit>()

        TempleCatalog.ALL.filter { t ->
            q.isEmpty() || t.name.lowercase().contains(q) || t.city.lowercase().contains(q) || t.deity.lowercase().contains(q)
        }.take(if (q.isEmpty()) 4 else 12).forEach { t ->
            hits += SearchHit("t_${t.id}", t.name, "${t.city} • ${t.deity}", Icons.Rounded.AccountBalance) {
                onOpenTemple(t)
            }
        }

        RamayanLibrary.RAMAYAN_SECTIONS.filter { r ->
            q.isEmpty() || r.title.lowercase().contains(q) || r.titleHi.contains(q) || r.kanda.lowercase().contains(q)
        }.take(if (q.isEmpty()) 2 else 8).forEach { r ->
            hits += SearchHit("r_${r.id}", if (isHi) r.titleHi else r.title, if (isHi) r.kandaHi else r.kanda, Icons.Rounded.AutoStories) {
                onOpenRamayan(r.isSunderkand)
            }
        }

        RamayanLibrary.SUNDERKAND_SECTIONS.filter { sk ->
            q.isNotEmpty() && (sk.title.lowercase().contains(q) || sk.titleHi.contains(q) || "sunderkand".contains(q) || "सुन्दरकाण्ड".contains(q))
        }.take(6).forEach { sk ->
            hits += SearchHit("sk_${sk.id}", if (isHi) sk.titleHi else sk.title, "Sunderkand", Icons.Rounded.AutoStories) {
                onOpenRamayan(true)
            }
        }

        DevotionalLibrary.TEXTS.filter { d ->
            q.isEmpty() || d.title.lowercase().contains(q) || d.category.name.lowercase().contains(q)
        }.take(if (q.isEmpty()) 2 else 8).forEach { d ->
            hits += SearchHit("d_${d.id}", d.title, d.category.label, Icons.Rounded.SelfImprovement, onOpenDevotional)
        }

        monthFestivals.filter { f ->
            q.isEmpty() || f.name.lowercase().contains(q) || f.subtitle.lowercase().contains(q)
        }.take(if (q.isEmpty()) 2 else 8).forEach { f ->
            hits += SearchHit("f_${f.date}_${f.name}", f.name, "${f.date} • ${f.subtitle}", Icons.Rounded.CalendarMonth, onOpenCalendar)
        }

        hits
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            OutlinedTextField(
                value = query,
                onValueChange = { query = it },
                leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
                placeholder = { Text(if (isHi) "मंदिर, रामायण, सुंदरकाण्ड, आरती, व्रत खोजें…" else "Search temples, Ramayan, Sunderkand, Aarti, festivals…") },
                singleLine = true,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("global_search_input")
            )
        }

        item {
            SectionHeader(
                title = if (query.isBlank()) (if (isHi) "लोकप्रिय परिणाम" else "Quick Suggestions")
                else (if (isHi) "परिणाम (${results.size})" else "Results (${results.size})")
            )
        }

        items(results, key = { it.id }) { hit ->
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .clickable(onClick = hit.onClick)
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Icon(hit.icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                    Column(modifier = Modifier.weight(1f)) {
                        Text(hit.title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                        Text(hit.subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    Icon(Icons.Rounded.ChevronRight, contentDescription = null)
                }
            }
        }

        item { AdsterraBanner(placementTag = "search_bottom") }
        item { Spacer(Modifier.height(14.dp)) }
    }
}
