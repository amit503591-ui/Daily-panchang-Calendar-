package com.example.ui.screens

import android.Manifest
import android.app.TimePickerDialog
import android.net.Uri
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Block
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.CleaningServices
import androidx.compose.material.icons.rounded.Cookie
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.FileUpload
import androidx.compose.material.icons.rounded.Gavel
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.MyLocation
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Reorder
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.SystemUpdate
import androidx.compose.material.icons.rounded.Translate
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material.icons.rounded.Download
import com.example.BuildConfig
import com.example.data.calc.PanchangCalculator
import com.example.data.calc.VedicExtrasCalculator
import com.example.data.location.LocationHelper
import com.example.data.model.AppLanguage
import com.example.data.model.CalendarSystem
import com.example.data.model.CityLocation
import com.example.data.model.TodaySectionKey
import com.example.data.model.UserPreferences
import com.example.notifications.NotificationHelper
import com.example.ui.components.AdsterraBanner
import com.example.ui.components.CityPickerDialog
import com.example.ui.components.LegalDocType
import com.example.ui.components.LegalDocumentDialog
import com.example.ui.components.SectionHeader
import com.example.ui.i18n.LocalAppStrings
import com.example.ui.share.PanchangShareHelper
import com.example.ui.theme.AppColorTheme
import com.example.ui.theme.ThemeMode

@Composable
fun SettingsScreen(
    prefs: UserPreferences,
    themeMode: ThemeMode,
    colorTheme: AppColorTheme,
    githubRepoSlug: String,
    onSelectThemeMode: (ThemeMode) -> Unit,
    onSelectColorTheme: (AppColorTheme) -> Unit,
    onCitySelected: (CityLocation) -> Unit,
    onCalendarSystemSelected: (CalendarSystem) -> Unit,
    onUpdateNotificationSettings: (enabled: Boolean, hour: Int, minute: Int) -> Unit,
    onSendTestNotification: () -> Unit,
    onToggleAutoUpdate: (Boolean) -> Unit,
    onSaveGithubRepo: (String) -> Unit,
    onManualUpdateCheck: () -> Unit,
    onOpenReleasesPage: () -> Unit = {},
    language: AppLanguage = AppLanguage.ENGLISH,
    adsEnabled: Boolean = false,
    appLockEnabled: Boolean = false,
    birthNakshatraIndex: Int = 0,
    useDevanagariNumerals: Boolean = false,
    todaySectionOrder: List<TodaySectionKey> = TodaySectionKey.entries,
    onToggleAds: (Boolean) -> Unit = {},
    onToggleAppLock: (Boolean) -> Unit = {},
    onManageConsent: () -> Unit = {},
    onSelectBirthNakshatra: (Int) -> Unit = {},
    onToggleDevanagariNumerals: (Boolean) -> Unit = {},
    onSaveTodaySectionOrder: (List<TodaySectionKey>) -> Unit = {},
    onOpenFamilyProfiles: () -> Unit = {},
    onExportBackup: (Uri) -> Unit = {},
    onImportBackup: (Uri) -> Unit = {},
    onOpenWhatsNew: () -> Unit = {},
    onSelectLanguage: (AppLanguage) -> Unit = {},
    onGpsDetectCity: () -> Unit = {}
) {
    val context = LocalContext.current
    val s = LocalAppStrings.current
    val isHi = language == AppLanguage.HINDI || language == AppLanguage.SANSKRIT || language == AppLanguage.MARATHI
    var showCityPicker by remember { mutableStateOf(false) }
    var showLayoutDialog by remember { mutableStateOf(false) }
    var activeLegalDoc by remember { mutableStateOf<LegalDocType?>(null) }
    var repoDraft by remember(githubRepoSlug) { mutableStateOf(githubRepoSlug) }
    var cacheClearedLabel by remember { mutableStateOf<String?>(null) }

    val exportBackupLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/json")
    ) { uri ->
        if (uri != null) onExportBackup(uri)
    }

    val importBackupLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) onImportBackup(uri)
    }

    LaunchedEffect(githubRepoSlug) {
        if (repoDraft.isBlank() && githubRepoSlug.isNotBlank()) repoDraft = githubRepoSlug
    }

    val currentCity = CityLocation.findByName(prefs.selectedCity)
    val currentSystem = CalendarSystem.entries.firstOrNull { it.name == prefs.calendarSystem }
        ?: CalendarSystem.PURNIMANTA

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            onUpdateNotificationSettings(
                true,
                prefs.notificationHour.toInt(),
                prefs.notificationMinute.toInt()
            )
            onSendTestNotification()
        }
    }

    val locationLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) onGpsDetectCity()
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Appearance & Multi-Color Themes (Light mode default!)
        item {
            SectionHeader(
                title = s.appearanceSectionTitle,
                subtitle = if (isHi) "लाइट मोड डिफ़ॉल्ट • 6 पावन थीम पैलेट" else "Light mode default with 6 sacred palettes"
            )
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Palette,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(20.dp)
                        )
                        Text("Theme Mode", style = MaterialTheme.typography.titleSmall)
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        ThemeMode.entries.forEach { mode ->
                            FilterChip(
                                selected = mode == themeMode,
                                onClick = { onSelectThemeMode(mode) },
                                label = { Text(mode.label) },
                                modifier = Modifier.testTag("theme_mode_${mode.name.lowercase()}")
                            )
                        }
                    }

                    Text("Color Palette", style = MaterialTheme.typography.titleSmall)
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        items(AppColorTheme.entries, key = { it.name }) { palette ->
                            val selected = palette == colorTheme
                            Surface(
                                shape = RoundedCornerShape(16.dp),
                                color = palette.swatchSurface,
                                border = BorderStroke(
                                    width = if (selected) 2.5.dp else 1.dp,
                                    color = if (selected) palette.swatchPrimary
                                    else MaterialTheme.colorScheme.outlineVariant
                                ),
                                modifier = Modifier
                                    .width(114.dp)
                                    .clip(RoundedCornerShape(16.dp))
                                    .clickable { onSelectColorTheme(palette) }
                                    .testTag("color_theme_${palette.name.lowercase()}")
                            ) {
                                Column(
                                    modifier = Modifier.padding(12.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Row(horizontalArrangement = Arrangement.spacedBy((-6).dp)) {
                                            Box(
                                                modifier = Modifier
                                                    .size(24.dp)
                                                    .clip(CircleShape)
                                                    .background(palette.swatchPrimary)
                                                    .border(1.5.dp, Color.White, CircleShape)
                                            )
                                            Box(
                                                modifier = Modifier
                                                    .size(24.dp)
                                                    .clip(CircleShape)
                                                    .background(palette.swatchSecondary)
                                                    .border(1.5.dp, Color.White, CircleShape)
                                            )
                                        }
                                        if (selected) {
                                            Icon(
                                                imageVector = Icons.Rounded.Check,
                                                contentDescription = "Selected theme",
                                                tint = palette.swatchPrimary,
                                                modifier = Modifier.size(18.dp)
                                            )
                                        }
                                    }
                                    Column {
                                        Text(
                                            text = palette.displayName,
                                            style = MaterialTheme.typography.titleSmall,
                                            fontWeight = FontWeight.Bold,
                                            color = Color(0xFF231712)
                                        )
                                        Text(
                                            text = palette.subtitle,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = Color(0xFF5C473C),
                                            maxLines = 1
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // Panchang Preferences
        item {
            SectionHeader(title = s.locationSectionTitle)
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .clickable { showCityPicker = true }
                            .padding(vertical = 6.dp)
                            .testTag("settings_city_row"),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.LocationOn,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.secondary
                        )
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(if (isHi) "पंचांग शहर" else "Panchang City", style = MaterialTheme.typography.titleSmall)
                            Text(
                                text = "${currentCity.name}, ${currentCity.region}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Icon(Icons.Rounded.ChevronRight, contentDescription = null)
                    }

                    OutlinedButton(
                        onClick = {
                            if (LocationHelper.hasCoarseLocationPermission(context)) {
                                onGpsDetectCity()
                            } else {
                                locationLauncher.launch(Manifest.permission.ACCESS_COARSE_LOCATION)
                            }
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("settings_gps_detect_button")
                    ) {
                        Icon(Icons.Rounded.MyLocation, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text(if (isHi) "निकटतम शहर स्वतः खोजें (${s.gpsDetect})" else "Auto-Detect Nearest City (Coarse Location)")
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Language,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.secondary,
                            modifier = Modifier.size(20.dp)
                        )
                        Text(s.languageSectionTitle, style = MaterialTheme.typography.titleSmall)
                    }
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(AppLanguage.entries, key = { it.code }) { lang ->
                            FilterChip(
                                selected = lang == language,
                                onClick = { onSelectLanguage(lang) },
                                label = { Text("${lang.nativeLabel} (${lang.englishLabel})") },
                                modifier = Modifier.testTag("lang_chip_${lang.code}")
                            )
                        }
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Star,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.secondary,
                            modifier = Modifier.size(20.dp)
                        )
                        Text(
                            text = if (isHi) "जन्म नक्षत्र (ताराबल हेतु)" else "Birth Nakshatra (for Tarabala)",
                            style = MaterialTheme.typography.titleSmall
                        )
                    }
                    val nakList = if (isHi) VedicExtrasCalculator.NAKSHATRA_NAMES_HI else VedicExtrasCalculator.NAKSHATRA_NAMES
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        itemsIndexed(
                            items = nakList,
                            key = { idx, _ -> idx },
                            contentType = { _, _ -> "nak_chip" }
                        ) { idx, nakName ->
                            FilterChip(
                                selected = idx == birthNakshatraIndex,
                                onClick = { onSelectBirthNakshatra(idx) },
                                label = { Text(nakName) },
                                modifier = Modifier.testTag("birth_nak_$idx")
                            )
                        }
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.CalendarMonth,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.secondary,
                            modifier = Modifier.size(20.dp)
                        )
                        Text(if (isHi) "चंद्र मास पद्धति" else "Lunar Month System", style = MaterialTheme.typography.titleSmall)
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        CalendarSystem.entries.forEach { system ->
                            FilterChip(
                                selected = system == currentSystem,
                                onClick = { onCalendarSystemSelected(system) },
                                label = { Text(system.label) },
                                modifier = Modifier.testTag("system_${system.name.lowercase()}")
                            )
                        }
                    }
                    Text(
                        text = currentSystem.description,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Translate,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.secondary,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = if (isHi) "देवनागरी अंक (१२३)" else "Devanagari Numerals (१२३)",
                                style = MaterialTheme.typography.titleSmall
                            )
                            Text(
                                text = if (isHi) "तिथि, समय व पाठ संख्या में भारतीय अंक दिखाएं" else "Display Indian numerals across Panchang & scripture plans",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Switch(
                            checked = useDevanagariNumerals,
                            onCheckedChange = onToggleDevanagariNumerals,
                            modifier = Modifier.testTag("settings_devanagari_numerals_switch")
                        )
                    }

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .clickable(onClick = onOpenFamilyProfiles)
                            .heightIn(min = 48.dp)
                            .padding(vertical = 8.dp)
                            .testTag("settings_family_profiles_row"),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Rounded.Groups, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(if (isHi) "परिवार जन्म प्रोफ़ाइल" else "Family Profiles", style = MaterialTheme.typography.titleSmall)
                            Text(
                                text = if (isHi) "सदस्यों के बीच तुरंत राशि व ताराबल बदलें" else "Switch Rashi, Tarabala & Kundali in one tap",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Icon(Icons.Rounded.ChevronRight, contentDescription = null)
                    }

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .clickable { showLayoutDialog = true }
                            .heightIn(min = 48.dp)
                            .padding(vertical = 8.dp)
                            .testTag("settings_customize_today_row"),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Rounded.Reorder, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(if (isHi) "आज स्क्रीन लेआउट क्रम" else "Customize Today Screen Layout", style = MaterialTheme.typography.titleSmall)
                            Text(
                                text = if (isHi) "पंचांग कार्ड का क्रम अपनी सुविधा अनुसार बदलें" else "Reorder Today cards up or down",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Icon(Icons.Rounded.ChevronRight, contentDescription = null)
                    }
                }
            }
        }

        // Local JSON Backup & Restore (SAF - zero storage permissions)
        item {
            SectionHeader(
                title = if (isHi) "स्थानीय बैकअप एवं पुनर्स्थापना" else "Local Backup & Restore (JSON)",
                subtitle = if (isHi) "कोई खाता नहीं — अपनी फाइल स्वयं सुरक्षित रखें" else "Zero-permission offline export for profiles, jaap, visits & reading progress"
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
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Button(
                            onClick = { exportBackupLauncher.launch("surya_panchang_backup.json") },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("settings_export_backup_button")
                        ) {
                            Icon(Icons.Rounded.Download, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(if (isHi) "निर्यात करें" else "Export JSON")
                        }
                        OutlinedButton(
                            onClick = { importBackupLauncher.launch(arrayOf("application/json", "text/plain", "*/*")) },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("settings_import_backup_button")
                        ) {
                            Icon(Icons.Rounded.FileUpload, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(if (isHi) "आयात करें" else "Restore JSON")
                        }
                    }
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .clickable {
                                val bytes = PanchangShareHelper.clearShareCache(context)
                                JournalThumbnailCache.clear()
                                PanchangCalculator.clearCache()
                                val kb = bytes / 1024L
                                cacheClearedLabel = if (isHi) {
                                    "अस्थायी कैश साफ किया गया ($kb KB मुक्त)"
                                } else {
                                    "Temporary cache cleared ($kb KB freed)"
                                }
                            }
                            .heightIn(min = 48.dp)
                            .padding(horizontal = 4.dp, vertical = 6.dp)
                            .testTag("settings_clear_cache_row"),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.CleaningServices,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.secondary
                        )
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = if (isHi) "अस्थायी शेयर कैश साफ करें" else "Optimize Storage & Clear Cache",
                                style = MaterialTheme.typography.titleSmall
                            )
                            Text(
                                text = cacheClearedLabel
                                    ?: if (isHi) "पुराने कार्ड, कैलेंडर फ़ाइलें और स्मृति कैश हटाएँ"
                                    else "Removes temporary share cards, .ics files & cached thumbnails",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Icon(Icons.Rounded.ChevronRight, contentDescription = null)
                    }
                }
            }
        }

        // Daily Push Notifications
        item {
            SectionHeader(title = s.notificationsSectionTitle)
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.NotificationsActive,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.secondary
                        )
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Morning Tithi & Rashifal", style = MaterialTheme.typography.titleSmall)
                            Text(
                                text = "Scheduled daily via battery-friendly alerts",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Switch(
                            checked = prefs.dailyNotificationsEnabled,
                            onCheckedChange = { enable ->
                                if (enable && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
                                    !NotificationHelper.hasNotificationPermission(context)
                                ) {
                                    permissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                                } else {
                                    onUpdateNotificationSettings(
                                        enable,
                                        prefs.notificationHour.toInt(),
                                        prefs.notificationMinute.toInt()
                                    )
                                }
                            },
                            modifier = Modifier.testTag("daily_notif_switch")
                        )
                    }

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .clickable {
                                TimePickerDialog(
                                    context,
                                    { _, h, m ->
                                        onUpdateNotificationSettings(
                                            prefs.dailyNotificationsEnabled,
                                            h,
                                            m
                                        )
                                    },
                                    prefs.notificationHour.toInt(),
                                    prefs.notificationMinute.toInt(),
                                    false
                                ).show()
                            }
                            .padding(vertical = 8.dp)
                            .heightIn(min = 48.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Schedule,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(Modifier.width(12.dp))
                        Text(
                            text = "Alert Time: %02d:%02d".format(
                                prefs.notificationHour.toInt(),
                                prefs.notificationMinute.toInt()
                            ),
                            style = MaterialTheme.typography.titleSmall,
                            modifier = Modifier.weight(1f)
                        )
                        Text("Change", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.secondary)
                    }

                    OutlinedButton(
                        onClick = {
                            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
                                !NotificationHelper.hasNotificationPermission(context)
                            ) {
                                permissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                            } else {
                                onSendTestNotification()
                            }
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("send_test_notification_button")
                    ) {
                        Text("Send Sample Notification Now")
                    }
                }
            }
        }

        // Ads & GDPR / Cookie Consent Toggle
        item {
            SectionHeader(title = s.adsSectionTitle)
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Block,
                            contentDescription = null,
                            tint = if (adsEnabled) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.tertiary
                        )
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(s.showAdsLabel, style = MaterialTheme.typography.titleSmall)
                            Text(
                                text = s.showAdsSubtitle,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Switch(
                            checked = adsEnabled,
                            onCheckedChange = onToggleAds,
                            modifier = Modifier.testTag("settings_ads_switch")
                        )
                    }
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .clickable(onClick = onManageConsent)
                            .heightIn(min = 48.dp)
                            .padding(vertical = 8.dp)
                            .testTag("settings_manage_consent_row"),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Rounded.Cookie, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                        Spacer(Modifier.width(12.dp))
                        Text(s.manageConsentLabel, style = MaterialTheme.typography.titleSmall, modifier = Modifier.weight(1f))
                        Icon(Icons.Rounded.ChevronRight, contentDescription = null)
                    }
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Rounded.Lock, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                if (isHi) "ऐप लॉक (पिन / बायोमेट्रिक)" else "App Lock (PIN / Biometric)",
                                style = MaterialTheme.typography.titleSmall
                            )
                            Text(
                                if (isHi) "फ़ोन स्क्रीन लॉक से व्यक्तिगत डेटा सुरक्षित रखें" else "Require device screen lock when opening app",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Switch(
                            checked = appLockEnabled,
                            onCheckedChange = onToggleAppLock,
                            modifier = Modifier.testTag("settings_app_lock_switch")
                        )
                    }
                }
            }
        }

        // Adsterra Banner inside Settings (auto-hidden when user turns off ads!)
        item { AdsterraBanner(placementTag = "settings_mid") }

        // App Updates (Google Play compliant GitHub Releases Check & Browser Download)
        item {
            SectionHeader(
                title = s.updatesSectionTitle,
                subtitle = if (isHi) "HTTPS द्वारा GitHub Releases जांच व ब्राउज़र डाउनलोड" else "Checks GitHub Releases over HTTPS & opens downloads in your browser"
            )
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.SystemUpdate,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary
                        )
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Auto-check daily", style = MaterialTheme.typography.titleSmall)
                            Text(
                                text = "Installed: v${BuildConfig.VERSION_NAME} (Code ${BuildConfig.VERSION_CODE})",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Switch(
                            checked = prefs.autoUpdateCheckEnabled,
                            onCheckedChange = onToggleAutoUpdate,
                            modifier = Modifier.testTag("auto_update_switch")
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        OutlinedTextField(
                            value = repoDraft,
                            onValueChange = { repoDraft = it },
                            label = { Text("GitHub Repo (owner/repo)") },
                            singleLine = true,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("github_repo_input")
                        )
                        OutlinedButton(
                            onClick = { onSaveGithubRepo(repoDraft) },
                            modifier = Modifier.testTag("save_github_repo_button")
                        ) {
                            Text("Save")
                        }
                    }

                    Text(
                        text = "Tip: Keep the same signing keystore secrets in GitHub Actions so newer signed APKs upgrade seamlessly over your installed version.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    AdsterraBanner(placementTag = "settings_download")

                    Button(
                        onClick = {
                            if (repoDraft.trim() != githubRepoSlug) {
                                onSaveGithubRepo(repoDraft)
                            }
                            onManualUpdateCheck()
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("manual_update_check_button")
                    ) {
                        Icon(Icons.Rounded.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text(s.checkUpdates)
                    }

                    OutlinedButton(
                        onClick = {
                            if (repoDraft.trim() != githubRepoSlug) {
                                onSaveGithubRepo(repoDraft)
                            }
                            onOpenReleasesPage()
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("download_latest_release_button")
                    ) {
                        Icon(Icons.Rounded.Download, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text(s.downloadLatestRelease)
                    }

                    OutlinedButton(
                        onClick = onOpenWhatsNew,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("settings_whats_new_button")
                    ) {
                        Icon(Icons.Rounded.History, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text(s.whatsNew)
                    }
                }
            }
        }

        // Included Features Overview
        item {
            SectionHeader(
                title = "Included Vedic Features",
                subtitle = "Available offline anytime under the Explore tab & widgets"
            )
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.65f),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.secondary.copy(alpha = 0.25f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    SuggestedItem("Home-screen Panchang Widget", "Add Surya Panchang widget for live Tithi & Muhurat")
                    SuggestedItem("8 Regional Languages", "English, Hindi, Sanskrit, Marathi, Gujarati, Tamil, Telugu & Bengali")
                    SuggestedItem("Kundali & 36-pt Gun Milan", "North Indian diamond chart & Ashtakoot compatibility")
                    SuggestedItem("Devotional Library & Jaap Mala", "Aarti, Chalisa, Kathas & 108-bead haptic counter")
                    SuggestedItem("Hora & Gowri Panchangam", "24-hour planetary Hora and South Indian Gowri slots")
                    SuggestedItem("Pilgrimage Map & Checklist", "Interactive India map, favorites, trip notes & live darshan links")
                }
            }
        }

        // Legal, Privacy, Terms, Open Source & Data Deletion
        item {
            SectionHeader(title = s.legalSectionTitle)
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .clickable { activeLegalDoc = LegalDocType.PRIVACY_POLICY }
                            .heightIn(min = 48.dp)
                            .padding(vertical = 8.dp)
                            .testTag("settings_privacy_row"),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Rounded.VerifiedUser, contentDescription = null, tint = MaterialTheme.colorScheme.tertiary)
                        Spacer(Modifier.width(12.dp))
                        Text(s.privacyPolicyLabel, style = MaterialTheme.typography.titleSmall, modifier = Modifier.weight(1f))
                        Icon(Icons.Rounded.ChevronRight, contentDescription = null)
                    }

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .clickable { activeLegalDoc = LegalDocType.TERMS_OF_SERVICE }
                            .heightIn(min = 48.dp)
                            .padding(vertical = 8.dp)
                            .testTag("settings_terms_row"),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Rounded.Gavel, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                        Spacer(Modifier.width(12.dp))
                        Text(s.termsOfServiceLabel, style = MaterialTheme.typography.titleSmall, modifier = Modifier.weight(1f))
                        Icon(Icons.Rounded.ChevronRight, contentDescription = null)
                    }

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .clickable { activeLegalDoc = LegalDocType.OPEN_SOURCE_TERMS }
                            .heightIn(min = 48.dp)
                            .padding(vertical = 8.dp)
                            .testTag("settings_oss_row"),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Rounded.Description, contentDescription = null, tint = MaterialTheme.colorScheme.secondary)
                        Spacer(Modifier.width(12.dp))
                        Text(s.openSourceTermsLabel, style = MaterialTheme.typography.titleSmall, modifier = Modifier.weight(1f))
                        Icon(Icons.Rounded.ChevronRight, contentDescription = null)
                    }

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .clickable(onClick = onManageConsent)
                            .heightIn(min = 48.dp)
                            .padding(vertical = 8.dp)
                            .testTag("settings_cookie_consent_row"),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Rounded.Cookie, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                        Spacer(Modifier.width(12.dp))
                        Text(s.cookieConsentLabel, style = MaterialTheme.typography.titleSmall, modifier = Modifier.weight(1f))
                        Icon(Icons.Rounded.ChevronRight, contentDescription = null)
                    }

                    Text(
                        text = if (isHi) "कोई साइन-इन आवश्यक नहीं है। आपकी सभी पसंद, सहेजे गए मुहूर्त और व्रत नोट्स पूरी तरह निजी रूप से केवल आपके डिवाइस पर सहेजे जाते हैं।"
                        else "No account or sign-in required. All preferences, saved muhurats, and vrat notes stay strictly private on your device.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(top = 4.dp)
                    )
                }
            }
        }

        item { Spacer(Modifier.height(14.dp)) }
    }

    if (showCityPicker) {
        CityPickerDialog(
            currentCity = currentCity,
            onSelect = onCitySelected,
            onDismiss = { showCityPicker = false }
        )
    }

    if (showLayoutDialog) {
        TodayLayoutOrderDialog(
            initialOrder = todaySectionOrder,
            isHi = isHi,
            onSave = {
                onSaveTodaySectionOrder(it)
                showLayoutDialog = false
            },
            onDismiss = { showLayoutDialog = false }
        )
    }

    activeLegalDoc?.let { doc ->
        LegalDocumentDialog(docType = doc, onDismiss = { activeLegalDoc = null })
    }
}
