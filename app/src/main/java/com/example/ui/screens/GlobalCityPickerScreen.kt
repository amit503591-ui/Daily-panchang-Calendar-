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
import androidx.compose.material3.Button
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.model.AppLanguage
import com.example.data.model.CityLocation
import com.example.data.model.GlobalCitiesCatalog
import com.example.ui.components.SectionHeader
import com.example.ui.i18n.LocalAppStrings

@Composable
fun GlobalCityPickerScreen(
    currentCityName: String,
    onSelectCity: (CityLocation) -> Unit
) {
    val s = LocalAppStrings.current
    val isHi = s.language == AppLanguage.HINDI || s.language == AppLanguage.SANSKRIT || s.language == AppLanguage.MARATHI

    var query by remember { mutableStateOf("") }
    var customName by remember { mutableStateOf("") }
    var customLat by remember { mutableStateOf("") }
    var customLon by remember { mutableStateOf("") }
    var customUtc by remember { mutableStateOf("5.5") }
    var errorMsg by remember { mutableStateOf<String?>(null) }

    val filtered = remember(query) {
        val q = query.trim().lowercase()
        if (q.isEmpty()) GlobalCitiesCatalog.WORLD_CITIES
        else GlobalCitiesCatalog.WORLD_CITIES.filter {
            it.city.name.lowercase().contains(q) || it.city.region.lowercase().contains(q)
        }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            SectionHeader(
                title = if (isHi) "वैश्विक शहर व कस्टम निर्देशांक (DST)" else "Global Cities & Custom GPS (DST)",
                subtitle = if (isHi) "46+ शहर (स्वतः डेलाइट सेविंग टाइम) अथवा सटीक अक्षांश/देशांतर" else "46 worldwide cities with automatic DST + custom coordinates"
            )
            OutlinedTextField(
                value = query,
                onValueChange = { query = it },
                label = { Text(if (isHi) "शहर या देश खोजें..." else "Search city or country...") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth().testTag("global_city_search")
            )
        }

        item {
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(if (isHi) "कस्टम अक्षांश / देशांतर दर्ज करें" else "Custom Coordinates", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                    OutlinedTextField(customName, { customName = it }, label = { Text(if (isHi) "स्थान नाम" else "Location Name") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(customLat, { customLat = it }, label = { Text("Lat (-66..66)") }, singleLine = true, modifier = Modifier.weight(1f))
                        OutlinedTextField(customLon, { customLon = it }, label = { Text("Lon (-180..180)") }, singleLine = true, modifier = Modifier.weight(1f))
                        OutlinedTextField(customUtc, { customUtc = it }, label = { Text("UTC") }, singleLine = true, modifier = Modifier.weight(0.7f))
                    }
                    errorMsg?.let { Text(it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall) }
                    Button(
                        onClick = {
                            val lat = customLat.toDoubleOrNull()
                            val lon = customLon.toDoubleOrNull()
                            val utc = customUtc.toDoubleOrNull()
                            if (lat == null || lon == null || utc == null) {
                                errorMsg = "Enter valid decimal numbers for Lat, Lon, and UTC."
                            } else {
                                GlobalCitiesCatalog.buildCustomCity(customName, lat, lon, utc)
                                    .onSuccess {
                                        errorMsg = null
                                        onSelectCity(it)
                                    }
                                    .onFailure { err -> errorMsg = err.message }
                            }
                        },
                        modifier = Modifier.fillMaxWidth().testTag("apply_custom_city_btn")
                    ) { Text(if (isHi) "कस्टम स्थान लागू करें" else "Apply Custom Location") }
                }
            }
        }

        items(filtered, key = { "${it.city.name}_${it.zoneId}" }) { entry ->
            val resolved = remember(entry) { GlobalCitiesCatalog.withCurrentDstOffset(entry) }
            val active = resolved.name.equals(currentCityName, ignoreCase = true)
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = if (active) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f) else MaterialTheme.colorScheme.surface,
                border = BorderStroke(if (active) 1.5.dp else 1.dp, if (active) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .clickable { onSelectCity(resolved) }
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(resolved.name, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                        Text("${resolved.region} • ${entry.zoneId}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    Text(
                        "UTC${if (resolved.timezoneOffsetHours >= 0) "+" else ""}${resolved.timezoneOffsetHours}",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }
        }
        item { Spacer(Modifier.height(14.dp)) }
    }
}
