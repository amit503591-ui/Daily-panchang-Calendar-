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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Route
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.model.AppLanguage
import com.example.data.model.SacredTemple
import com.example.data.model.TempleCatalog
import com.example.data.model.YatraCircuit
import com.example.data.model.YatraCircuitCatalog
import com.example.ui.components.SectionHeader
import com.example.ui.i18n.LocalAppStrings
import java.util.UUID

@Composable
fun YatraPlannerScreen(
    savedCircuits: List<YatraCircuit>,
    onUpsertCircuit: (YatraCircuit) -> Unit,
    onDeleteCircuit: (String) -> Unit,
    onOpenTemple: (SacredTemple) -> Unit
) {
    val s = LocalAppStrings.current
    val isHi = s.language == AppLanguage.HINDI || s.language == AppLanguage.SANSKRIT || s.language == AppLanguage.MARATHI

    // Merge preset templates with saved edits so users can tick packing items on presets too!
    val allCircuits = remember(savedCircuits) {
        val byId = savedCircuits.associateBy { it.id }
        val presetsMerged = YatraCircuitCatalog.PRESETS.map { p -> byId[p.id] ?: p }
        val customOnly = savedCircuits.filterNot { it.isPreset }
        customOnly + presetsMerged
    }

    var activeId by remember { mutableStateOf(allCircuits.first().id) }
    val active = allCircuits.firstOrNull { it.id == activeId } ?: allCircuits.first()
    val stops = remember(active.templeIds) { YatraCircuitCatalog.resolveStops(active.templeIds) }
    val totalKm = remember(stops) { YatraCircuitCatalog.totalDistanceKm(stops) }

    var showCreateDialog by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            SectionHeader(
                title = if (isHi) "तीर्थ यात्रा सर्किट योजनाकार" else "Tirth Yatra Circuit Planner",
                subtitle = if (isHi) "12 ज्योतिर्लिंग, चार धाम व कस्टम मार्ग" else "Presets, custom stops, distance & shared packing list",
                trailing = {
                    OutlinedButton(
                        onClick = { showCreateDialog = true },
                        modifier = Modifier.testTag("yatra_new_circuit_btn")
                    ) {
                        Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text(if (isHi) "नया" else "New")
                    }
                }
            )
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(allCircuits, key = { it.id }) { c ->
                    FilterChip(
                        selected = c.id == active.id,
                        onClick = { activeId = c.id },
                        label = { Text(c.name) },
                        modifier = Modifier.testTag("yatra_circuit_${c.id}")
                    )
                }
            }
        }

        item {
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(active.name, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        Text(active.subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text(
                            "${stops.size} stops • ~$totalKm km ordered straight-line",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                    if (!active.isPreset) {
                        IconButton(onClick = {
                            onDeleteCircuit(active.id)
                            activeId = YatraCircuitCatalog.PRESETS.first().id
                        }) {
                            Icon(Icons.Rounded.Delete, contentDescription = "Delete circuit", tint = MaterialTheme.colorScheme.error)
                        }
                    }
                }
            }
        }

        item {
            SectionHeader(title = if (isHi) "यात्रा पड़ाव (क्रमबद्ध)" else "Ordered Pilgrimage Stops")
        }
        items(stops.withIndex().toList(), key = { (i, t) -> "${active.id}_${i}_${t.id}" }) { (idx, temple) ->
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .clickable { onOpenTemple(temple) }
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = MaterialTheme.colorScheme.primaryContainer
                    ) {
                        Text(
                            "${idx + 1}",
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(temple.name, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                        Text("${temple.city}, ${temple.state}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    Icon(Icons.Rounded.Route, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(18.dp))
                }
            }
        }

        item {
            SectionHeader(
                title = if (isHi) "साझा पैकिंग चेकलिस्ट" else "Shared Packing Checklist",
                subtitle = "${active.checkedPackingItems.size}/${YatraCircuitCatalog.DEFAULT_PACKING_ITEMS.size} packed"
            )
        }
        items(YatraCircuitCatalog.DEFAULT_PACKING_ITEMS, key = { "${active.id}_pack_$it" }) { item ->
            val checked = item in active.checkedPackingItems
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .heightIn(min = 48.dp)
                    .clickable {
                        val next = active.checkedPackingItems.toMutableSet()
                        if (!next.add(item)) next.remove(item)
                        onUpsertCircuit(active.copy(checkedPackingItems = next))
                    }
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(horizontal = 8.dp)) {
                    Checkbox(
                        checked = checked,
                        onCheckedChange = {
                            val next = active.checkedPackingItems.toMutableSet()
                            if (!next.add(item)) next.remove(item)
                            onUpsertCircuit(active.copy(checkedPackingItems = next))
                        }
                    )
                    Text(item, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.weight(1f))
                }
            }
        }
        item { Spacer(Modifier.height(16.dp)) }
    }

    if (showCreateDialog) {
        CreateYatraDialog(
            isHi = isHi,
            onDismiss = { showCreateDialog = false },
            onSave = { name, ids ->
                val created = YatraCircuit(
                    id = UUID.randomUUID().toString(),
                    name = name,
                    subtitle = "${ids.size} custom stops",
                    templeIds = ids,
                    isPreset = false
                )
                onUpsertCircuit(created)
                activeId = created.id
                showCreateDialog = false
            }
        )
    }
}

@Composable
private fun CreateYatraDialog(
    isHi: Boolean,
    onDismiss: () -> Unit,
    onSave: (name: String, templeIds: List<String>) -> Unit
) {
    var name by remember { mutableStateOf("") }
    val selectedIds = remember { mutableStateListOf<String>() }
    val candidates = remember { TempleCatalog.ALL.take(24) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (isHi) "नया तीर्थ सर्किट बनाएँ" else "Create Custom Yatra Circuit") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it.take(60) },
                    label = { Text(if (isHi) "सर्किट का नाम" else "Circuit Name") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Text(
                    if (isHi) "पड़ाव चुनें (${selectedIds.size})" else "Select Stops (${selectedIds.size})",
                    style = MaterialTheme.typography.labelLarge
                )
                LazyColumn(modifier = Modifier.height(220.dp)) {
                    items(candidates, key = { it.id }) { temple ->
                        val picked = temple.id in selectedIds
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 48.dp)
                                .clickable {
                                    if (picked) selectedIds.remove(temple.id) else selectedIds.add(temple.id)
                                }
                        ) {
                            Checkbox(
                                checked = picked,
                                onCheckedChange = {
                                    if (picked) selectedIds.remove(temple.id) else selectedIds.add(temple.id)
                                }
                            )
                            Text("${temple.name} (${temple.city})", style = MaterialTheme.typography.bodySmall)
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { onSave(name.trim().ifBlank { "My Yatra" }, selectedIds.toList()) },
                enabled = selectedIds.size >= 2
            ) { Text(if (isHi) "सहेजें" else "Save") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(if (isHi) "रद्द करें" else "Cancel") }
        }
    )
}
