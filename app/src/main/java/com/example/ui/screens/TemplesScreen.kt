package com.example.ui.screens

import android.app.DatePickerDialog
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.AccountBalance
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CheckCircleOutline
import androidx.compose.material.icons.rounded.Checklist
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Directions
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.HistoryEdu
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.LiveTv
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.Map
import androidx.compose.material.icons.rounded.NearMe
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.PhotoLibrary
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.ViewList
import androidx.compose.material.icons.rounded.WbSunny
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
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
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import android.widget.Toast
import com.example.data.calc.VedicExtrasCalculator
import com.example.data.model.AppLanguage
import com.example.data.model.CityLocation
import com.example.data.model.SacredTemple
import com.example.data.model.TempleCatalog
import com.example.data.model.TempleDefaultChecklist
import com.example.data.model.TempleTripChecklistItem
import com.example.data.model.TempleVisitLog
import com.example.ui.components.AdsterraBanner
import com.example.ui.components.SectionHeader
import com.example.ui.components.StatusPill
import com.example.ui.components.TempleMapCard
import com.example.ui.components.YouTubeLiveDarshanPlayer
import com.example.ui.i18n.LocalAppStrings
import com.example.ui.theme.CelestialIndigo
import com.example.ui.theme.GoldLight
import java.time.LocalDate
import java.util.UUID

private val TEMPLE_FILTERS = listOf(
    "All", "Favorites", "Visited", "Jyotirlinga", "Char Dham", "Vaishnava", "Shakti",
    "Ashtavinayak", "Ganesha", "Pancha Bhoota", "Hanuman", "Surya", "Navagraha", "UNESCO"
)

@Composable
fun TemplesScreen(
    selectedTemple: SacredTemple?,
    onSelectTemple: (SacredTemple?) -> Unit,
    userCity: CityLocation = CityLocation.DEFAULT,
    favoriteIds: Set<String> = emptySet(),
    checklists: Map<String, List<TempleTripChecklistItem>> = emptyMap(),
    templeVisits: List<TempleVisitLog> = emptyList(),
    onToggleFavorite: (String) -> Unit = {},
    onToggleChecklist: (templeId: String, itemId: String, checked: Boolean) -> Unit = { _, _, _ -> },
    onAddChecklistItem: (templeId: String, label: String) -> Unit = { _, _ -> },
    onSaveTempleVisit: (TempleVisitLog) -> Unit = {},
    onDeleteTempleVisit: (String) -> Unit = {},
    onSetAartiReminder: (title: String, note: String) -> Unit = { _, _ -> },
    onOpenLiveDarshan: () -> Unit = {}
) {
    val s = LocalAppStrings.current
    val isHi = s.language == AppLanguage.HINDI || s.language == AppLanguage.SANSKRIT || s.language == AppLanguage.MARATHI
    val visitedIds = remember(templeVisits) { templeVisits.map { it.templeId }.toSet() }

    if (selectedTemple != null) {
        BackHandler { onSelectTemple(null) }
        val items = checklists[selectedTemple.id] ?: TempleDefaultChecklist.defaultsFor(selectedTemple.id)
        val visitsForTemple = remember(templeVisits, selectedTemple.id) {
            templeVisits.filter { it.templeId == selectedTemple.id }
        }
        val distKm = remember(selectedTemple.id, userCity) {
            VedicExtrasCalculator.haversineKm(userCity.latitude, userCity.longitude, selectedTemple.latitude, selectedTemple.longitude)
        }
        TempleDetailScreen(
            temple = selectedTemple,
            distanceKm = distKm,
            userCityName = userCity.name,
            isFavorite = selectedTemple.id in favoriteIds,
            checklistItems = items,
            visitLogs = visitsForTemple,
            onToggleFavorite = { onToggleFavorite(selectedTemple.id) },
            onToggleChecklist = { itemId, checked -> onToggleChecklist(selectedTemple.id, itemId, checked) },
            onAddChecklistItem = { label -> onAddChecklistItem(selectedTemple.id, label) },
            onSaveVisit = onSaveTempleVisit,
            onDeleteVisit = onDeleteTempleVisit,
            onSetAartiReminder = onSetAartiReminder,
            onBack = { onSelectTemple(null) }
        )
        return
    }

    var searchQuery by remember { mutableStateOf("") }
    var activeFilter by remember { mutableStateOf("All") }
    var showMapView by remember { mutableStateOf(false) }
    var sortByNearby by remember { mutableStateOf(false) }

    val distancesById = remember(userCity) {
        TempleCatalog.ALL.associate { t ->
            t.id to VedicExtrasCalculator.haversineKm(userCity.latitude, userCity.longitude, t.latitude, t.longitude)
        }
    }

    val filteredTemples = remember(searchQuery, activeFilter, favoriteIds, visitedIds, sortByNearby, distancesById) {
        val base = TempleCatalog.ALL.filter { t ->
            val matchesFilter = when (activeFilter) {
                "All" -> true
                "Favorites" -> t.id in favoriteIds
                "Visited" -> t.id in visitedIds
                else -> t.category.contains(activeFilter, ignoreCase = true)
            }
            val q = searchQuery.trim()
            val matchesQuery = q.isEmpty() ||
                t.name.contains(q, ignoreCase = true) ||
                t.city.contains(q, ignoreCase = true) ||
                t.state.contains(q, ignoreCase = true) ||
                t.deity.contains(q, ignoreCase = true)
            matchesFilter && matchesQuery
        }
        if (sortByNearby) base.sortedBy { distancesById[it.id] ?: Int.MAX_VALUE } else base
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = "${s.sacredTemplesTitle} (${TempleCatalog.ALL.size})",
                    style = MaterialTheme.typography.headlineLarge,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = if (isHi) "${TempleCatalog.ALL.size}+ मंदिर, लाइव दर्शन व यात्रा डायरी"
                        else "Explore ${TempleCatalog.ALL.size}+ shrines, live darshan & diary",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.weight(1f)
                    )
                    StatusPill(
                        text = if (isHi) "${visitedIds.size}/${TempleCatalog.ALL.size} दर्शन पूर्ण" else "${visitedIds.size} / ${TempleCatalog.ALL.size} visited",
                        containerColor = MaterialTheme.colorScheme.tertiaryContainer,
                        contentColor = MaterialTheme.colorScheme.onTertiaryContainer
                    )
                }
            }
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    leadingIcon = {
                        Icon(Icons.Rounded.Search, contentDescription = s.searchPlaceholder)
                    },
                    placeholder = { Text(s.searchPlaceholder) },
                    singleLine = true,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("temple_search_input")
                )
            }
        }

        item {
            LazyRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                item {
                    FilterChip(
                        selected = !showMapView,
                        onClick = { showMapView = false },
                        leadingIcon = { Icon(Icons.Rounded.ViewList, contentDescription = null, modifier = Modifier.size(16.dp)) },
                        label = { Text(s.listView) },
                        modifier = Modifier.testTag("temple_view_list")
                    )
                }
                item {
                    FilterChip(
                        selected = showMapView,
                        onClick = { showMapView = true },
                        leadingIcon = { Icon(Icons.Rounded.Map, contentDescription = null, modifier = Modifier.size(16.dp)) },
                        label = { Text(s.mapView) },
                        modifier = Modifier.testTag("temple_view_map")
                    )
                }
                item {
                    FilterChip(
                        selected = sortByNearby,
                        onClick = { sortByNearby = !sortByNearby },
                        leadingIcon = { Icon(Icons.Rounded.NearMe, contentDescription = null, modifier = Modifier.size(16.dp)) },
                        label = { Text(s.sortNearby) },
                        modifier = Modifier.testTag("temple_sort_nearby")
                    )
                }
                item {
                    FilterChip(
                        selected = false,
                        onClick = onOpenLiveDarshan,
                        leadingIcon = { Icon(Icons.Rounded.LiveTv, contentDescription = null, modifier = Modifier.size(16.dp)) },
                        label = { Text(s.liveDarshan) },
                        modifier = Modifier.testTag("temple_open_live_darshan")
                    )
                }
            }
        }

        item {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(TEMPLE_FILTERS) { label ->
                    val chipText = when {
                        label == "All" -> s.all
                        label == "Favorites" && favoriteIds.isNotEmpty() -> "${s.favorites} (${favoriteIds.size})"
                        label == "Favorites" -> s.favorites
                        label == "Visited" && visitedIds.isNotEmpty() -> if (isHi) "दर्शन पूर्ण (${visitedIds.size})" else "Visited (${visitedIds.size})"
                        label == "Visited" -> if (isHi) "दर्शन पूर्ण" else "Visited"
                        else -> label
                    }
                    FilterChip(
                        selected = activeFilter == label,
                        onClick = { activeFilter = label },
                        leadingIcon = if (label == "Favorites") {
                            { Icon(Icons.Rounded.Favorite, contentDescription = null, modifier = Modifier.size(15.dp)) }
                        } else if (label == "Visited") {
                            { Icon(Icons.Rounded.CheckCircleOutline, contentDescription = null, modifier = Modifier.size(15.dp)) }
                        } else null,
                        label = { Text(chipText) },
                        modifier = Modifier.testTag("temple_filter_${label.lowercase().replace(" ", "_")}")
                    )
                }
            }
        }

        if (showMapView) {
            item {
                if (filteredTemples.isEmpty()) {
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = "No temples match the current filter to plot on the map.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(16.dp)
                        )
                    }
                } else {
                    TempleMapCard(
                        temples = filteredTemples,
                        favoriteIds = favoriteIds,
                        onOpenTemple = { onSelectTemple(it) }
                    )
                }
            }
        } else if (filteredTemples.isEmpty()) {
            item {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = if (activeFilter == "Favorites") {
                            "No favorite temples saved yet. Tap the heart icon on any shrine to save it here."
                        } else {
                            "No temples matched your search. Try clearing the filter or searching by state."
                        },
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(16.dp)
                    )
                }
            }
        } else {
            itemsIndexed(
                items = filteredTemples,
                key = { _, temple -> temple.id }
            ) { index, temple ->
                TempleDirectoryCard(
                    temple = temple,
                    distanceKm = distancesById[temple.id],
                    isFavorite = temple.id in favoriteIds,
                    onToggleFavorite = { onToggleFavorite(temple.id) },
                    onClick = { onSelectTemple(temple) }
                )
                if (index == 1 || index == 4) {
                    Spacer(Modifier.height(10.dp))
                    AdsterraBanner(placementTag = "temples_slot_$index")
                }
            }
        }

        item { AdsterraBanner(placementTag = "temples_bottom") }
        item { Spacer(Modifier.height(12.dp)) }
    }
}

@Composable
private fun TempleDirectoryCard(
    temple: SacredTemple,
    distanceKm: Int?,
    isFavorite: Boolean,
    onToggleFavorite: () -> Unit,
    onClick: () -> Unit
) {
    val s = LocalAppStrings.current
    Card(
        shape = RoundedCornerShape(22.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .testTag("temple_card_${temple.id}")
    ) {
        Column {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(185.dp)
            ) {
                Image(
                    painter = painterResource(id = temple.imageRes),
                    contentDescription = temple.name,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                listOf(
                                    Color.Transparent,
                                    CelestialIndigo.copy(alpha = 0.72f)
                                )
                            )
                        )
                )
                Row(
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(12.dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    StatusPill(
                        text = temple.category,
                        containerColor = Color.Black.copy(alpha = 0.55f),
                        contentColor = GoldLight
                    )
                    if (distanceKm != null) {
                        StatusPill(
                            text = "$distanceKm ${s.kmAwaySuffix}",
                            containerColor = Color.Black.copy(alpha = 0.55f),
                            contentColor = Color.White
                        )
                    }
                }
                IconButton(
                    onClick = onToggleFavorite,
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(6.dp)
                        .testTag("temple_fav_${temple.id}")
                ) {
                    Surface(
                        shape = CircleShape,
                        color = Color.Black.copy(alpha = 0.45f),
                        modifier = Modifier.size(34.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = if (isFavorite) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                                contentDescription = if (isFavorite) "Remove favorite" else "Save favorite",
                                tint = if (isFavorite) Color(0xFFFF6B7A) else Color.White,
                                modifier = Modifier.size(19.dp)
                            )
                        }
                    }
                }
                Column(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(14.dp)
                ) {
                    Text(
                        text = temple.name,
                        style = MaterialTheme.typography.headlineSmall,
                        color = Color(0xFFFFFBF5)
                    )
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.LocationOn,
                            contentDescription = null,
                            tint = GoldLight,
                            modifier = Modifier.size(14.dp)
                        )
                        Text(
                            text = "${temple.city}, ${temple.state}",
                            style = MaterialTheme.typography.labelMedium,
                            color = Color(0xFFF3E7D4)
                        )
                    }
                }
            }

            Column(
                modifier = Modifier.padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    text = temple.deity,
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.primary
                )
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Schedule,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.secondary,
                        modifier = Modifier.size(15.dp)
                    )
                    Text(
                        text = temple.visitationTimings,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 2
                    )
                }
                Text(
                    text = "Tap for history, Aarti timings, best season & instructions →",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.secondary
                )
            }
        }
    }
}

@Composable
private fun TempleDetailScreen(
    temple: SacredTemple,
    distanceKm: Int,
    userCityName: String,
    isFavorite: Boolean,
    checklistItems: List<TempleTripChecklistItem>,
    visitLogs: List<TempleVisitLog>,
    onToggleFavorite: () -> Unit,
    onToggleChecklist: (itemId: String, checked: Boolean) -> Unit,
    onAddChecklistItem: (label: String) -> Unit,
    onSaveVisit: (TempleVisitLog) -> Unit,
    onDeleteVisit: (String) -> Unit,
    onSetAartiReminder: (title: String, note: String) -> Unit,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val clipboard = LocalClipboardManager.current
    val s = LocalAppStrings.current
    val isHi = s.language == AppLanguage.HINDI || s.language == AppLanguage.SANSKRIT || s.language == AppLanguage.MARATHI
    val aartiTimings = remember { VedicExtrasCalculator.standardAartiTimings() }
    var newChecklistLabel by remember { mutableStateOf("") }
    var visitDate by remember { mutableStateOf(LocalDate.now()) }
    var visitNotes by remember { mutableStateOf("") }
    var visitPhotoUri by remember { mutableStateOf("") }
    val photoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            runCatching {
                context.contentResolver.takePersistableUriPermission(uri, Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            visitPhotoUri = uri.toString()
        }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Full-bleed hero image with back overlay
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(280.dp)
            ) {
                Image(
                    painter = painterResource(id = temple.imageRes),
                    contentDescription = temple.name,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                listOf(
                                    Color.Black.copy(alpha = 0.45f),
                                    Color.Transparent,
                                    CelestialIndigo.copy(alpha = 0.88f)
                                )
                            )
                        )
                )
                Surface(
                    shape = CircleShape,
                    color = Color.Black.copy(alpha = 0.45f),
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(14.dp)
                ) {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier.testTag("temple_detail_back")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = "Back to temples",
                            tint = Color.White
                        )
                    }
                }
                Surface(
                    shape = CircleShape,
                    color = Color.Black.copy(alpha = 0.45f),
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(14.dp)
                ) {
                    IconButton(
                        onClick = onToggleFavorite,
                        modifier = Modifier.testTag("temple_detail_fav")
                    ) {
                        Icon(
                            imageVector = if (isFavorite) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                            contentDescription = if (isFavorite) "Remove favorite" else "Save favorite",
                            tint = if (isFavorite) Color(0xFFFF6B7A) else Color.White
                        )
                    }
                }
                Column(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    StatusPill(
                        text = temple.category,
                        containerColor = MaterialTheme.colorScheme.primary,
                        contentColor = MaterialTheme.colorScheme.onPrimary
                    )
                    Text(
                        text = temple.name,
                        style = MaterialTheme.typography.displayMedium,
                        color = Color(0xFFFFFBF5)
                    )
                    Text(
                        text = "${temple.city}, ${temple.state}  •  ${temple.deity}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = GoldLight
                    )
                }
            }
        }

        // Location & Directions Action Card
        item {
            Column(
                modifier = Modifier.padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(Icons.Rounded.Map, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                            Column(modifier = Modifier.weight(1f)) {
                                Text("Location & Transit", style = MaterialTheme.typography.titleSmall)
                                Text(
                                    text = temple.nearestTransit,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                        Button(
                            onClick = {
                                val mapsUrl = "https://www.google.com/maps/search/?api=1&query=${temple.latitude},${temple.longitude}"
                                runCatching {
                                    context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(mapsUrl)))
                                }
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("open_temple_maps_button")
                        ) {
                            Icon(Icons.Rounded.Directions, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(8.dp))
                            Text("Open Directions in Maps")
                        }
                        if (temple.officialPortalUrl.startsWith("https://")) {
                            OutlinedButton(
                                onClick = {
                                    runCatching {
                                        context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(temple.officialPortalUrl)))
                                    }
                                },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("open_temple_live_darshan_button")
                            ) {
                                Icon(Icons.Rounded.LiveTv, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(8.dp))
                                Text("Official Live Darshan / Trust Portal")
                            }
                        }
                    }
                }

                // Timings & Best Time
                TempleInfoSection(
                    icon = Icons.Rounded.Schedule,
                    title = if (isHi) "दर्शन एवं आरती समय" else "Visitation & Aarti Timings",
                    body = "Darshan: ${temple.visitationTimings}\n\nAarti Schedule: ${temple.aartiSchedule}\n\nEntry: ${temple.entryInfo}\n\n${if (isHi) "$userCityName से दूरी" else "Approx. distance from $userCityName"}: $distanceKm ${s.kmAwaySuffix}"
                )

                // Daily Aarti Timings with one-tap reminder buttons
                SectionHeader(title = s.aartiTimingsTitle)
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        aartiTimings.forEach { aarti ->
                            val aartiName = if (isHi) aarti.nameHi else aarti.name
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(aartiName, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                                    Text(aarti.displayTime, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.primary)
                                }
                                OutlinedButton(
                                    onClick = {
                                        onSetAartiReminder("${temple.name} — $aartiName", "${aarti.displayTime} ($aartiName)")
                                        Toast.makeText(context, if (isHi) "आरती रिमाइंडर जोड़ा गया" else "Aarti reminder saved", Toast.LENGTH_SHORT).show()
                                    },
                                    modifier = Modifier.testTag("aarti_remind_${aarti.hour}_${aarti.minute}")
                                ) {
                                    Icon(Icons.Rounded.NotificationsActive, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(Modifier.width(4.dp))
                                    Text(s.setAartiReminder)
                                }
                            }
                        }
                    }
                }

                // Darshan Etiquette & Packing Card (Copyable)
                SectionHeader(
                    title = s.etiquetteTitle,
                    trailing = {
                        TextButton(
                            onClick = {
                                val text = buildString {
                                    append("${temple.name} — ${s.etiquetteTitle}\n")
                                    temple.instructions.forEachIndexed { idx, tip -> append("${idx + 1}. $tip\n") }
                                    append("\n${if (isHi) "यात्रा सामग्री:" else "Packing:"} ")
                                    append(checklistItems.joinToString(", ") { it.label })
                                }
                                clipboard.setText(AnnotatedString(text))
                                Toast.makeText(context, if (isHi) "सूची कॉपी हो गई" else "Checklist copied", Toast.LENGTH_SHORT).show()
                            },
                            modifier = Modifier.testTag("copy_etiquette_button")
                        ) {
                            Icon(Icons.Rounded.ContentCopy, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text(s.copyEtiquette)
                        }
                    }
                )

                TempleInfoSection(
                    icon = Icons.Rounded.WbSunny,
                    title = if (isHi) "दर्शन हेतु श्रेष्ठ समय" else "Best Time to Visit",
                    body = temple.bestTimeToVisit
                )

                // Embedded YouTube Live Darshan Player
                SectionHeader(
                    title = s.liveDarshan,
                    subtitle = if (temple.youtubeLiveChannelId.isNotBlank()) "Play official embedded broadcast below"
                    else "Official YouTube live feed & darshan search"
                )
                YouTubeLiveDarshanPlayer(
                    title = temple.name,
                    subtitle = "${temple.city}, ${temple.state} • ${temple.deity}",
                    channelId = temple.youtubeLiveChannelId.ifBlank { null },
                    fallbackYouTubeUrl = temple.youtubeLiveUrl,
                    autoStart = false
                )

                AdsterraBanner(placementTag = "temple_detail_mid")

                TempleInfoSection(
                    icon = Icons.Rounded.HistoryEdu,
                    title = "History & Legend",
                    body = temple.history
                )

                TempleInfoSection(
                    icon = Icons.Rounded.AccountBalance,
                    title = "Sacred Architecture",
                    body = temple.architecture
                )

                // Key Facts
                SectionHeader(title = "Remarkable Facts")
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.65f),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.secondary.copy(alpha = 0.25f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        temple.facts.forEach { fact ->
                            Row(
                                verticalAlignment = Alignment.Top,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.AutoAwesome,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.secondary,
                                    modifier = Modifier
                                        .padding(top = 2.dp)
                                        .size(16.dp)
                                )
                                Text(
                                    text = fact,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSecondaryContainer
                                )
                            }
                        }
                    }
                }

                // Visitor Instructions
                SectionHeader(title = "Pilgrim Instructions & Dress Code")
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        temple.instructions.forEach { tip ->
                            Row(
                                verticalAlignment = Alignment.Top,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.CheckCircleOutline,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.tertiary,
                                    modifier = Modifier
                                        .padding(top = 2.dp)
                                        .size(16.dp)
                                )
                                Text(
                                    text = tip,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                    }
                }

                // Trip Planner Checklist
                SectionHeader(
                    title = "Trip Planner Checklist",
                    subtitle = "Track booking, prasad, dress & travel essentials locally"
                )
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        checklistItems.forEach { item ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { onToggleChecklist(item.id, !item.checked) }
                                    .padding(vertical = 2.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Checkbox(
                                    checked = item.checked,
                                    onCheckedChange = { onToggleChecklist(item.id, it) }
                                )
                                Text(
                                    text = item.label,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = if (item.checked) MaterialTheme.colorScheme.onSurfaceVariant
                                    else MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                        Spacer(Modifier.height(4.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            OutlinedTextField(
                                value = newChecklistLabel,
                                onValueChange = { if (it.length <= 80) newChecklistLabel = it },
                                placeholder = { Text("Add checklist item…") },
                                singleLine = true,
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("temple_checklist_input")
                            )
                            Button(
                                onClick = {
                                    if (newChecklistLabel.isNotBlank()) {
                                        onAddChecklistItem(newChecklistLabel)
                                        newChecklistLabel = ""
                                    }
                                },
                                enabled = newChecklistLabel.isNotBlank(),
                                modifier = Modifier.testTag("temple_checklist_add_button")
                            ) {
                                Icon(Icons.Rounded.Add, contentDescription = "Add item", modifier = Modifier.size(18.dp))
                            }
                        }
                    }
                }

                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.Top
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Info,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = "Temple schedules can change during eclipses (Grahan) and major festivals. Verify official temple trust portals before booking travel.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                // Pilgrimage Visit Journal with zero-permission Photo Picker
                SectionHeader(
                    title = if (isHi) "तीर्थ यात्रा डायरी एवं फोटो" else "Pilgrimage Visit Journal",
                    subtitle = if (isHi) "दर्शन तिथि, प्रसाद अनुभव और फोटो केवल आपके डिवाइस पर" else "Log darshan dates, notes & photos privately on device"
                )
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedButton(
                                onClick = {
                                    DatePickerDialog(
                                        context,
                                        { _, y, m, d -> visitDate = LocalDate.of(y, m + 1, d) },
                                        visitDate.year, visitDate.monthValue - 1, visitDate.dayOfMonth
                                    ).show()
                                },
                                modifier = Modifier.weight(1f)
                            ) {
                                Text(visitDate.toString())
                            }
                            OutlinedButton(
                                onClick = {
                                    photoPicker.launch(
                                        PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                    )
                                },
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("temple_journal_pick_photo")
                            ) {
                                Icon(Icons.Rounded.PhotoLibrary, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(4.dp))
                                Text(if (visitPhotoUri.isBlank()) (if (isHi) "फोटो जोड़ें" else "Attach Photo") else (if (isHi) "फोटो बदलो" else "Change Photo"))
                            }
                        }
                        if (visitPhotoUri.isNotBlank()) {
                            JournalPhotoThumbnail(uriString = visitPhotoUri, contentDescription = temple.name)
                        }
                        OutlinedTextField(
                            value = visitNotes,
                            onValueChange = { if (it.length <= 500) visitNotes = it },
                            placeholder = { Text(if (isHi) "दर्शन अनुभव, प्रसाद या प्रार्थना नोट…" else "Darshan experience, prasadam or prayer notes…") },
                            minLines = 2,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("temple_journal_notes_input")
                        )
                        Button(
                            onClick = {
                                onSaveVisit(
                                    TempleVisitLog(
                                        id = UUID.randomUUID().toString(),
                                        templeId = temple.id,
                                        templeName = temple.name,
                                        visitedDateIso = visitDate.toString(),
                                        notes = visitNotes.ifBlank { if (isHi) "दर्शन पूर्ण" else "Darshan completed" },
                                        photoUri = visitPhotoUri
                                    )
                                )
                                visitNotes = ""
                                visitPhotoUri = ""
                                Toast.makeText(context, if (isHi) "यात्रा अनुभव सहेजा गया" else "Visit logged locally", Toast.LENGTH_SHORT).show()
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("temple_journal_save_button")
                        ) {
                            Icon(Icons.Rounded.CheckCircleOutline, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(if (isHi) "दर्शन लॉग सहेजें" else "Save Darshan Visit")
                        }
                        if (visitLogs.isNotEmpty()) {
                            visitLogs.forEach { log ->
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.45f),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Column(
                                        modifier = Modifier.padding(10.dp),
                                        verticalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Text(
                                                text = log.visitedDateIso,
                                                style = MaterialTheme.typography.labelLarge,
                                                color = MaterialTheme.colorScheme.primary
                                            )
                                            IconButton(onClick = { onDeleteVisit(log.id) }) {
                                                Icon(
                                                    imageVector = Icons.Rounded.DeleteOutline,
                                                    contentDescription = "Delete visit log",
                                                    tint = MaterialTheme.colorScheme.error
                                                )
                                            }
                                        }
                                        if (log.photoUri.isNotBlank()) {
                                            JournalPhotoThumbnail(uriString = log.photoUri, contentDescription = log.templeName)
                                        }
                                        Text(log.notes, style = MaterialTheme.typography.bodySmall)
                                    }
                                }
                            }
                        }
                    }
                }

                AdsterraBanner(placementTag = "temple_detail_bottom")
            }
        }
    }
}

@Composable
private fun JournalPhotoThumbnail(uriString: String, contentDescription: String) {
    val context = LocalContext.current
    val bitmap: Bitmap? = remember(uriString) {
        runCatching {
            val uri = Uri.parse(uriString)
            val opts = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            context.contentResolver.openInputStream(uri)?.use { stream ->
                BitmapFactory.decodeStream(stream, null, opts)
            }
            var sample = 1
            while (opts.outWidth / sample > 800 || opts.outHeight / sample > 800) {
                sample *= 2
            }
            val decodeOpts = BitmapFactory.Options().apply { inSampleSize = sample }
            context.contentResolver.openInputStream(uri)?.use { stream ->
                BitmapFactory.decodeStream(stream, null, decodeOpts)
            }
        }.getOrNull()
    }
    if (bitmap != null) {
        Image(
            bitmap = bitmap.asImageBitmap(),
            contentDescription = contentDescription,
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .fillMaxWidth()
                .height(140.dp)
                .clip(RoundedCornerShape(12.dp))
        )
    }
}

@Composable
private fun TempleInfoSection(
    icon: ImageVector,
    title: String,
    body: String
) {
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(15.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(20.dp)
                )
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
            Text(
                text = body,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
