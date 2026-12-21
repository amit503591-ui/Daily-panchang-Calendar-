package com.example.ui.screens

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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.outlined.WbTwilight
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Explore
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.MyLocation
import androidx.compose.material.icons.rounded.NightsStay
import androidx.compose.material.icons.rounded.RadioButtonUnchecked
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material.icons.rounded.WbSunny
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import android.Manifest
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.ui.platform.LocalContext
import com.example.R
import com.example.data.location.LocationHelper
import com.example.data.model.AppLanguage
import com.example.data.model.CityLocation
import com.example.data.model.DailyPanchang
import com.example.data.model.SacredTemple
import com.example.data.model.TempleCatalog
import com.example.data.model.VratEntry
import com.example.data.model.copy
import com.example.ui.components.AdsterraBanner
import com.example.ui.components.CityPickerDialog
import com.example.ui.components.DaylightArcCanvas
import com.example.ui.components.SectionHeader
import com.example.ui.components.StatusPill
import com.example.ui.theme.CelestialIndigo
import com.example.ui.theme.GoldLight
import com.example.ui.theme.SacredSaffron
import com.example.ui.theme.TempleMaroon
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale

private val FULL_DATE_FMT = DateTimeFormatter.ofPattern("EEEE, d MMMM yyyy", Locale.US)

@Composable
fun TodayPanchangScreen(
    panchang: DailyPanchang,
    vratEntries: List<VratEntry>,
    onPrevDay: () -> Unit,
    onNextDay: () -> Unit,
    onJumpToday: () -> Unit,
    onCitySelected: (CityLocation) -> Unit,
    onAddVrat: (dateIso: String, title: String, sankalpa: String) -> Unit,
    onToggleVrat: (entryId: String, completed: Boolean) -> Unit,
    onDeleteVrat: (entryId: String) -> Unit,
    onOpenMuhuratTab: () -> Unit,
    onOpenRashifalTab: () -> Unit,
    onOpenCalendar: () -> Unit,
    onOpenTemple: (SacredTemple) -> Unit,
    language: AppLanguage = AppLanguage.ENGLISH,
    onGpsDetect: () -> Unit = {},
    onShareCard: () -> Unit = {}
) {
    val context = LocalContext.current
    val l10n = remember(language) { language.copy() }
    var showCityPicker by remember { mutableStateOf(false) }
    var showAddVratDialog by remember { mutableStateOf(false) }

    val locationLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) onGpsDetect()
    }

    val isToday = panchang.date == LocalDate.now()
    val abhijit = panchang.auspiciousMuhurats.firstOrNull { it.title == "Abhijit Muhurat" }
    val todayVrats = remember(vratEntries, panchang.date) {
        val iso = panchang.date.toString()
        vratEntries.filter { it.dateIso == iso }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Editorial Sunrise Hero Banner
        item {
            Card(
                shape = RoundedCornerShape(24.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 3.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(220.dp)
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.img_panchang_hero),
                        contentDescription = "Temple sunrise panchang header",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.verticalGradient(
                                    colors = listOf(
                                        TempleMaroon.copy(alpha = 0.25f),
                                        CelestialIndigo.copy(alpha = 0.85f)
                                    )
                                )
                            )
                    )
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(18.dp),
                        verticalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Surface(
                                    shape = RoundedCornerShape(50),
                                    color = Color.Black.copy(alpha = 0.38f),
                                    border = BorderStroke(1.dp, GoldLight.copy(alpha = 0.45f)),
                                    modifier = Modifier
                                        .clickable { showCityPicker = true }
                                        .testTag("select_city_button")
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.LocationOn,
                                            contentDescription = "Change city",
                                            tint = GoldLight,
                                            modifier = Modifier.size(15.dp)
                                        )
                                        Text(
                                            text = panchang.city.name,
                                            style = MaterialTheme.typography.labelMedium,
                                            color = Color(0xFFFFF8EC)
                                        )
                                    }
                                }
                                IconButton(
                                    onClick = {
                                        if (LocationHelper.hasCoarseLocationPermission(context)) {
                                            onGpsDetect()
                                        } else {
                                            locationLauncher.launch(Manifest.permission.ACCESS_COARSE_LOCATION)
                                        }
                                    },
                                    modifier = Modifier.testTag("today_gps_button")
                                ) {
                                    Surface(
                                        shape = CircleShape,
                                        color = Color.Black.copy(alpha = 0.42f),
                                        border = BorderStroke(1.dp, GoldLight.copy(alpha = 0.45f)),
                                        modifier = Modifier.size(32.dp)
                                    ) {
                                        Box(contentAlignment = Alignment.Center) {
                                            Icon(
                                                imageVector = Icons.Rounded.MyLocation,
                                                contentDescription = l10n.gpsDetectLabel,
                                                tint = GoldLight,
                                                modifier = Modifier.size(16.dp)
                                            )
                                        }
                                    }
                                }
                            }
                            StatusPill(
                                text = "Samvat ${panchang.vikramSamvat}",
                                containerColor = SacredSaffron.copy(alpha = 0.9f),
                                contentColor = Color.White
                            )
                        }

                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(
                                text = "${panchang.lunarMonthName} • ${panchang.paksha}",
                                style = MaterialTheme.typography.labelLarge,
                                color = GoldLight
                            )
                            Text(
                                text = panchang.tithiName,
                                style = MaterialTheme.typography.displayLarge,
                                color = Color(0xFFFFFBF5)
                            )
                            Text(
                                text = "${panchang.nakshatraName} (Pada ${panchang.nakshatraPada})  •  Ends ${panchang.tithiEndTime}",
                                style = MaterialTheme.typography.bodyMedium,
                                color = Color(0xFFF3E4CE)
                            )
                        }
                    }
                }
            }
        }

        // Date Switcher Bar
        item {
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 4.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    IconButton(
                        onClick = onPrevDay,
                        modifier = Modifier.testTag("prev_day_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowLeft,
                            contentDescription = "Previous day"
                        )
                    }
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(10.dp))
                            .clickable { if (!isToday) onJumpToday() }
                            .padding(vertical = 4.dp)
                    ) {
                        Text(
                            text = panchang.date.format(FULL_DATE_FMT),
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = if (isToday) "${panchang.varaSanskrit} • Today"
                            else "${panchang.varaSanskrit} • Tap for Today",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.secondary
                        )
                    }
                    IconButton(
                        onClick = onNextDay,
                        modifier = Modifier.testTag("next_day_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                            contentDescription = "Next day"
                        )
                    }
                    IconButton(
                        onClick = onShareCard,
                        modifier = Modifier.testTag("share_panchang_card_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Share,
                            contentDescription = l10n.shareCardLabel,
                            tint = MaterialTheme.colorScheme.secondary
                        )
                    }
                    IconButton(
                        onClick = onOpenCalendar,
                        modifier = Modifier.testTag("open_calendar_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.CalendarMonth,
                            contentDescription = "Open full monthly calendar",
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }
        }

        // Sun & Moon Arc Card
        item {
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    DaylightArcCanvas(progress = panchang.daylightProgress)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        CelestialTimeColumn(
                            icon = Icons.Rounded.WbSunny,
                            label = l10n.sunriseLabel,
                            value = panchang.sunriseTime,
                            tint = SacredSaffron
                        )
                        CelestialTimeColumn(
                            icon = Icons.Rounded.NightsStay,
                            label = "Moonrise",
                            value = panchang.moonriseTime,
                            tint = MaterialTheme.colorScheme.primary
                        )
                        CelestialTimeColumn(
                            icon = Icons.Outlined.WbTwilight,
                            label = l10n.sunsetLabel,
                            value = panchang.sunsetTime,
                            tint = MaterialTheme.colorScheme.secondary
                        )
                    }
                }
            }
        }

        // Adsterra Banner #1 between Sun/Moon and Panchang 5 Angas
        item { AdsterraBanner(placementTag = "today_top") }

        // Five Angas of Panchang
        item {
            SectionHeader(
                title = "Panchang Elements",
                subtitle = "${panchang.calendarSystem.label} • ${panchang.rituName}"
            )
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    AngaCard(
                        title = l10n.tithiLabel,
                        value = panchang.tithiName,
                        meta = "${panchang.paksha} • Till ${panchang.tithiEndTime}",
                        modifier = Modifier.weight(1f)
                    )
                    AngaCard(
                        title = l10n.nakshatraLabel,
                        value = panchang.nakshatraName,
                        meta = "Pada ${panchang.nakshatraPada} • Till ${panchang.nakshatraEndTime}",
                        modifier = Modifier.weight(1f)
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    AngaCard(
                        title = l10n.yogaLabel,
                        value = panchang.yogaName,
                        meta = panchang.ayana,
                        modifier = Modifier.weight(1f)
                    )
                    AngaCard(
                        title = l10n.karanaLabel,
                        value = panchang.karanaName,
                        meta = "Shaka ${panchang.shakaSamvat}",
                        modifier = Modifier.weight(1f)
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    AngaCard(
                        title = "Moon Sign",
                        value = "${panchang.moonSign.symbol} ${panchang.moonSign.sanskritName}",
                        meta = panchang.moonSign.englishName,
                        modifier = Modifier.weight(1f)
                    )
                    AngaCard(
                        title = "Sun Sign",
                        value = "${panchang.sunSign.symbol} ${panchang.sunSign.sanskritName}",
                        meta = "Disha Shool: ${panchang.dishaShool}",
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        // Auspicious & Rahu Kaal Highlights
        item {
            SectionHeader(
                title = "Key Muhurat Windows",
                subtitle = "Plan important beginnings mindfully",
                trailing = {
                    TextButton(
                        onClick = onOpenMuhuratTab,
                        modifier = Modifier.testTag("see_all_muhurats_button")
                    ) {
                        Text("All Timings")
                    }
                }
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = MaterialTheme.colorScheme.tertiaryContainer,
                    modifier = Modifier
                        .weight(1f)
                        .clickable { onOpenMuhuratTab() }
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Star,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.tertiary,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = l10n.abhijitLabel,
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onTertiaryContainer
                            )
                        }
                        Text(
                            text = abhijit?.timingWindow ?: "11:50 AM - 12:35 PM",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onTertiaryContainer
                        )
                        Text(
                            text = "Most auspicious",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onTertiaryContainer.copy(alpha = 0.8f)
                        )
                    }
                }

                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = MaterialTheme.colorScheme.errorContainer,
                    modifier = Modifier
                        .weight(1f)
                        .clickable { onOpenMuhuratTab() }
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.WarningAmber,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.error,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = l10n.rahuKaalLabel,
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onErrorContainer
                            )
                        }
                        Text(
                            text = panchang.rahuKaal.timingWindow,
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onErrorContainer
                        )
                        Text(
                            text = "Pause new starts",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onErrorContainer.copy(alpha = 0.8f)
                        )
                    }
                }
            }
        }

        // Festivals on this date
        if (panchang.festivals.isNotEmpty()) {
            item {
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = MaterialTheme.colorScheme.secondaryContainer,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.secondary.copy(alpha = 0.35f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = "Today's Observances",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onSecondaryContainer
                        )
                        panchang.festivals.forEach { fest ->
                            Text(
                                text = "• ${fest.name} — ${fest.subtitle}",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSecondaryContainer
                            )
                        }
                    }
                }
            }
        }

        // Quick Rashifal CTA
        item {
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = CelestialIndigo,
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onOpenRashifalTab() }
                    .testTag("open_rashifal_banner")
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(CircleShape)
                            .background(GoldLight.copy(alpha = 0.18f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.AutoAwesome,
                            contentDescription = null,
                            tint = GoldLight
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Daily Rashifal Updated",
                            style = MaterialTheme.typography.titleMedium,
                            color = Color(0xFFFFF8EC)
                        )
                        Text(
                            text = "Moon transiting ${panchang.moonSign.sanskritName} (${panchang.moonSign.englishName})",
                            style = MaterialTheme.typography.bodySmall,
                            color = GoldLight.copy(alpha = 0.85f)
                        )
                    }
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                        contentDescription = "Open Rashifal",
                        tint = GoldLight
                    )
                }
            }
        }

        // Featured Sacred Temples Strip
        item {
            SectionHeader(
                title = "Sacred Temples",
                subtitle = "Famous shrines, history & darshan timings"
            )
            LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                items(TempleCatalog.ALL.take(5), key = { it.id }) { temple ->
                    Card(
                        shape = RoundedCornerShape(18.dp),
                        modifier = Modifier
                            .width(196.dp)
                            .clickable { onOpenTemple(temple) }
                            .testTag("featured_temple_${temple.id}")
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(132.dp)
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
                                            listOf(Color.Transparent, CelestialIndigo.copy(alpha = 0.82f))
                                        )
                                    )
                            )
                            Column(
                                modifier = Modifier
                                    .align(Alignment.BottomStart)
                                    .padding(10.dp)
                            ) {
                                Text(
                                    text = temple.name,
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.SemiBold,
                                    color = Color.White,
                                    maxLines = 1
                                )
                                Text(
                                    text = temple.city,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = GoldLight
                                )
                            }
                        }
                    }
                }
            }
        }

        // Adsterra Banner #2 between content and Vrat/Sankalpa log
        item { AdsterraBanner(placementTag = "today_mid") }

        // Personal Vrat & Sankalpa Tracker
        item {
            SectionHeader(
                title = "Vrat & Sankalpa Log",
                subtitle = "Cloud-synced personal fasting & daily intentions",
                trailing = {
                    TextButton(
                        onClick = { showAddVratDialog = true },
                        modifier = Modifier.testTag("add_vrat_button")
                    ) {
                        Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Add")
                    }
                }
            )
        }

        if (todayVrats.isEmpty()) {
            item {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Explore,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = "Set a gentle morning Sankalpa or track today's vrat & prayer routine.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        } else {
            items(todayVrats, key = { it.id }) { entry ->
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 8.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconButton(
                            onClick = { onToggleVrat(entry.id, !entry.completed) }
                        ) {
                            Icon(
                                imageVector = if (entry.completed) Icons.Rounded.CheckCircle
                                else Icons.Rounded.RadioButtonUnchecked,
                                contentDescription = "Toggle completion",
                                tint = if (entry.completed) MaterialTheme.colorScheme.tertiary
                                else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = entry.vratTitle,
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            if (entry.sankalpa.isNotBlank()) {
                                Text(
                                    text = entry.sankalpa,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                        IconButton(onClick = { onDeleteVrat(entry.id) }) {
                            Icon(
                                imageVector = Icons.Rounded.DeleteOutline,
                                contentDescription = "Delete entry",
                                tint = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }

        item { Spacer(Modifier.height(12.dp)) }
    }

    if (showCityPicker) {
        CityPickerDialog(
            currentCity = panchang.city,
            onSelect = onCitySelected,
            onDismiss = { showCityPicker = false }
        )
    }

    if (showAddVratDialog) {
        AddVratDialog(
            defaultDateIso = panchang.date.toString(),
            onSave = { title, sankalpa ->
                onAddVrat(panchang.date.toString(), title, sankalpa)
                showAddVratDialog = false
            },
            onDismiss = { showAddVratDialog = false }
        )
    }
}

@Composable
private fun CelestialTimeColumn(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    value: String,
    tint: Color
) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Icon(
            imageVector = icon,
            contentDescription = label,
            tint = tint,
            modifier = Modifier.size(18.dp)
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(
            text = value,
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.onSurface
        )
    }
}

@Composable
private fun AngaCard(
    title: String,
    value: String,
    meta: String,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(
                text = title.uppercase(Locale.US),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.secondary
            )
            Text(
                text = value,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurface
            )
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.Schedule,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(12.dp)
                )
                Text(
                    text = meta,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
private fun AddVratDialog(
    defaultDateIso: String,
    onSave: (title: String, sankalpa: String) -> Unit,
    onDismiss: () -> Unit
) {
    var title by remember { mutableStateOf("") }
    var sankalpa by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("New Vrat / Sankalpa", style = MaterialTheme.typography.headlineSmall) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "For $defaultDateIso",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.secondary
                )
                OutlinedTextField(
                    value = title,
                    onValueChange = { if (it.length <= 100) title = it },
                    label = { Text("Title (e.g., Ekadashi Fast)") },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("vrat_title_input")
                )
                OutlinedTextField(
                    value = sankalpa,
                    onValueChange = { if (it.length <= 500) sankalpa = it },
                    label = { Text("Sankalpa / Reflection (Optional)") },
                    maxLines = 3,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("vrat_sankalpa_input")
                )
            }
        },
        confirmButton = {
            Button(
                onClick = { if (title.isNotBlank()) onSave(title, sankalpa) },
                enabled = title.isNotBlank(),
                modifier = Modifier.testTag("save_vrat_button")
            ) {
                Text("Save")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}
