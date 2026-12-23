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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material3.Checkbox
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import com.example.data.model.AppLanguage
import com.example.data.model.PujaChecklistCatalog
import com.example.ui.components.SectionHeader
import com.example.ui.i18n.LocalAppStrings

@Composable
fun PujaChecklistScreen(
    checkedMap: Map<String, Set<String>>,
    onToggleEntry: (pujaId: String, itemKey: String) -> Unit,
    onResetPuja: (pujaId: String) -> Unit
) {
    val s = LocalAppStrings.current
    val isHi = s.language == AppLanguage.HINDI || s.language == AppLanguage.SANSKRIT || s.language == AppLanguage.MARATHI
    var selectedId by remember { mutableStateOf(PujaChecklistCatalog.TEMPLATES.first().id) }
    val template = remember(selectedId) {
        PujaChecklistCatalog.TEMPLATES.firstOrNull { it.id == selectedId } ?: PujaChecklistCatalog.TEMPLATES.first()
    }
    val checked = checkedMap[template.id].orEmpty()
    val totalCount = template.samagri.size + template.vidhiSteps.size
    val doneCount = (template.samagri.count { it.key in checked }) + (template.vidhiSteps.count { it.key in checked })
    val progress = if (totalCount > 0) doneCount.toFloat() / totalCount else 0f

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(PujaChecklistCatalog.TEMPLATES, key = { it.id }) { t ->
                    FilterChip(
                        selected = t.id == selectedId,
                        onClick = { selectedId = t.id },
                        label = { Text(if (isHi) t.titleHi else t.titleEn) },
                        modifier = Modifier.testTag("puja_tab_${t.id}")
                    )
                }
            }
        }

        item {
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.4f),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(if (isHi) template.titleHi else template.titleEn, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                            Text(if (isHi) template.timingHintHi else template.timingHintEn, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        OutlinedButton(
                            onClick = { onResetPuja(template.id) },
                            modifier = Modifier.testTag("puja_reset_btn")
                        ) {
                            Icon(Icons.Rounded.Refresh, contentDescription = null)
                            Spacer(Modifier.width(4.dp))
                            Text(if (isHi) "रीसेट" else "Reset")
                        }
                    }
                    LinearProgressIndicator(
                        progress = { progress },
                        modifier = Modifier.fillMaxWidth().height(8.dp).clip(RoundedCornerShape(4.dp))
                    )
                    Text(
                        if (isHi) "$doneCount / $totalCount पूर्ण" else "$doneCount / $totalCount completed",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }
        }

        item {
            SectionHeader(title = if (isHi) "पूजा सामग्री सूची" else "Puja Samagri Checklist")
        }
        items(template.samagri, key = { "sam_${template.id}_${it.key}" }) { entry ->
            val isChecked = entry.key in checked
            ChecklistRow(
                label = if (isHi) entry.labelHi else entry.labelEn,
                checked = isChecked,
                tag = "puja_sam_${entry.key}",
                onToggle = { onToggleEntry(template.id, entry.key) }
            )
        }

        item {
            SectionHeader(title = if (isHi) "चरणबद्ध पूजा विधि" else "Step-by-Step Vidhi")
        }
        items(template.vidhiSteps, key = { "vid_${template.id}_${it.key}" }) { entry ->
            val isChecked = entry.key in checked
            ChecklistRow(
                label = if (isHi) entry.labelHi else entry.labelEn,
                checked = isChecked,
                tag = "puja_vid_${entry.key}",
                onToggle = { onToggleEntry(template.id, entry.key) }
            )
        }
        item { Spacer(Modifier.height(16.dp)) }
    }
}

@Composable
private fun ChecklistRow(
    label: String,
    checked: Boolean,
    tag: String,
    onToggle: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = if (checked) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.28f) else MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onToggle)
            .heightIn(min = 48.dp)
            .testTag(tag)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Checkbox(checked = checked, onCheckedChange = { onToggle() })
            Text(
                label,
                style = MaterialTheme.typography.bodyMedium,
                textDecoration = if (checked) TextDecoration.LineThrough else TextDecoration.None,
                color = if (checked) MaterialTheme.colorScheme.onSurfaceVariant else MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.weight(1f).padding(end = 10.dp)
            )
        }
    }
}
