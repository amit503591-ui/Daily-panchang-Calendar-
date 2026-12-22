package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.outlined.AccountBalance
import androidx.compose.material.icons.outlined.Explore
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.WbSunny
import androidx.compose.material.icons.rounded.AccountBalance
import androidx.compose.material.icons.rounded.Explore
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.WbSunny
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.data.model.AppLanguage
import com.example.data.model.CityLocation
import com.example.data.model.MuhuratCategory
import com.example.data.model.Rashi
import com.example.data.model.SacredTemple
import com.example.data.model.copy
import com.example.data.repository.LocalPrefsStore
import com.example.data.repository.UpdateChecker
import com.example.notifications.NotificationHelper
import com.example.ui.components.AdsterraRuntimeState
import com.example.ui.components.GdprConsentDialog
import com.example.ui.components.LegalDocType
import com.example.ui.components.LegalDocumentDialog
import com.example.ui.components.UpdateResultDialog
import com.example.ui.components.WhatsNewChangelogDialog
import com.example.ui.i18n.LocalAppStrings
import com.example.ui.i18n.stringsFor
import androidx.compose.runtime.CompositionLocalProvider
import com.example.ui.screens.CalendarScreen
import com.example.ui.screens.CompassScreen
import com.example.ui.screens.DevotionalScreen
import com.example.ui.screens.EventMuhuratFinderScreen
import com.example.ui.screens.ExploreDestination
import com.example.ui.screens.ExploreHubScreen
import com.example.ui.screens.FamilyProfilesScreen
import com.example.ui.screens.GlobalSearchScreen
import com.example.ui.screens.GrahanTransitScreen
import com.example.ui.screens.KundaliScreen
import com.example.ui.screens.LiveDarshanScreen
import com.example.ui.screens.MuhuratScreen
import com.example.ui.screens.NaamkaranScreen
import com.example.ui.screens.RamayanScreen
import com.example.ui.screens.RashifalScreen
import com.example.ui.screens.RemindersScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.TemplesScreen
import com.example.ui.screens.TodayPanchangScreen
import com.example.ui.theme.AppColorTheme
import com.example.ui.theme.SuryaPanchangTheme
import com.example.ui.theme.ThemeMode
import com.example.ui.viewmodel.PanchangViewModel
import com.example.ui.viewmodel.UiState
import kotlinx.coroutines.launch
import java.time.LocalDate

private enum class AppTab(
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val testTag: String
) {
    TODAY(Icons.Rounded.WbSunny, Icons.Outlined.WbSunny, "nav_today"),
    TEMPLES(Icons.Rounded.AccountBalance, Icons.Outlined.AccountBalance, "nav_temples"),
    MUHURAT(Icons.Rounded.Schedule, Icons.Outlined.Schedule, "nav_muhurat"),
    EXPLORE(Icons.Rounded.Explore, Icons.Outlined.Explore, "nav_explore"),
    SETTINGS(Icons.Rounded.Settings, Icons.Outlined.Settings, "nav_settings")
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        NotificationHelper.ensureChannel(this)
        setContent {
            val context = LocalContext.current
            val prefsStore = remember { LocalPrefsStore(context.applicationContext) }
            val scope = rememberCoroutineScope()
            val themeMode by prefsStore.themeMode.collectAsStateWithLifecycle(initialValue = ThemeMode.LIGHT)
            val colorTheme by prefsStore.colorTheme.collectAsStateWithLifecycle(initialValue = AppColorTheme.ROYAL_MAROON)

            SuryaPanchangTheme(
                themeMode = themeMode,
                colorTheme = colorTheme
            ) {
                SuryaPanchangApp(
                    themeMode = themeMode,
                    colorTheme = colorTheme,
                    onSelectThemeMode = { mode -> scope.launch { prefsStore.setThemeMode(mode) } },
                    onSelectColorTheme = { palette -> scope.launch { prefsStore.setColorTheme(palette) } }
                )
            }
        }
    }
}

@Composable
private fun SuryaPanchangApp(
    themeMode: ThemeMode,
    colorTheme: AppColorTheme,
    onSelectThemeMode: (ThemeMode) -> Unit,
    onSelectColorTheme: (AppColorTheme) -> Unit
) {
    var currentTab by remember { mutableStateOf(AppTab.TODAY) }
    var activeExploreDest by remember { mutableStateOf<ExploreDestination?>(null) }
    var selectedTemple by remember { mutableStateOf<SacredTemple?>(null) }

    PanchangShell(
        currentTab = currentTab,
        activeExploreDest = activeExploreDest,
        selectedTemple = selectedTemple,
        onChangeTab = { currentTab = it },
        onSetExploreDest = { activeExploreDest = it },
        onSelectTemple = { selectedTemple = it },
        themeMode = themeMode,
        colorTheme = colorTheme,
        onSelectThemeMode = onSelectThemeMode,
        onSelectColorTheme = onSelectColorTheme
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun PanchangShell(
    currentTab: AppTab,
    activeExploreDest: ExploreDestination?,
    selectedTemple: SacredTemple?,
    onChangeTab: (AppTab) -> Unit,
    onSetExploreDest: (ExploreDestination?) -> Unit,
    onSelectTemple: (SacredTemple?) -> Unit,
    themeMode: ThemeMode,
    colorTheme: AppColorTheme,
    onSelectThemeMode: (ThemeMode) -> Unit,
    onSelectColorTheme: (AppColorTheme) -> Unit
) {
    val context = LocalContext.current
    val snackbarHostState = remember { SnackbarHostState() }

    val vm: PanchangViewModel = viewModel(
        factory = viewModelFactory {
            initializer {
                val app = checkNotNull(this[APPLICATION_KEY]) {
                    "APPLICATION_KEY missing from CreationExtras"
                }
                PanchangViewModel(
                    localPrefs = LocalPrefsStore(app),
                    updateChecker = UpdateChecker(app),
                    appContext = app
                )
            }
        }
    )

    val panchang by vm.dailyPanchang.collectAsStateWithLifecycle()
    val todayPanchang by vm.todayPanchang.collectAsStateWithLifecycle()
    val prefs by vm.activePrefs.collectAsStateWithLifecycle()
    val visibleMonth by vm.visibleMonth.collectAsStateWithLifecycle()
    val selectedDate by vm.selectedDate.collectAsStateWithLifecycle()
    val monthFestivals by vm.monthFestivals.collectAsStateWithLifecycle()
    val rashifal by vm.dailyRashifal.collectAsStateWithLifecycle()
    val savedMuhuratsState by vm.savedMuhuratsState.collectAsStateWithLifecycle()
    val vratEntriesState by vm.vratEntriesState.collectAsStateWithLifecycle()
    val updateState by vm.updateState.collectAsStateWithLifecycle()
    val githubRepoSlug by vm.githubRepoSlug.collectAsStateWithLifecycle()
    val appLanguage by vm.appLanguage.collectAsStateWithLifecycle()
    val favoriteTempleIds by vm.favoriteTempleIds.collectAsStateWithLifecycle()
    val templeChecklists by vm.templeChecklists.collectAsStateWithLifecycle()
    val enabledFestivals by vm.enabledFestivalReminders.collectAsStateWithLifecycle()
    val customReminders by vm.customReminders.collectAsStateWithLifecycle()
    val jaapTotalCount by vm.jaapTotalCount.collectAsStateWithLifecycle()
    val jaapCompletedMalas by vm.jaapCompletedMalas.collectAsStateWithLifecycle()
    val selectedMantraId by vm.selectedMantraId.collectAsStateWithLifecycle()
    val adsEnabled by vm.adsEnabled.collectAsStateWithLifecycle()
    val consentDecided by vm.consentDecided.collectAsStateWithLifecycle()
    val canShowAds by vm.canShowAds.collectAsStateWithLifecycle()
    val birthNakshatraIndex by vm.birthNakshatraIndex.collectAsStateWithLifecycle()
    val jaapTarget by vm.jaapTarget.collectAsStateWithLifecycle()
    val jaapStreakDays by vm.jaapStreakDays.collectAsStateWithLifecycle()
    val familyProfiles by vm.familyProfiles.collectAsStateWithLifecycle()
    val activeProfileId by vm.activeProfileId.collectAsStateWithLifecycle()
    val templeVisits by vm.templeVisits.collectAsStateWithLifecycle()
    val ramayanPlanDays by vm.ramayanPlanDays.collectAsStateWithLifecycle()
    val ramayanCompletedDays by vm.ramayanCompletedDays.collectAsStateWithLifecycle()
    val sunderkandPlanDays by vm.sunderkandPlanDays.collectAsStateWithLifecycle()
    val sunderkandCompletedDays by vm.sunderkandCompletedDays.collectAsStateWithLifecycle()
    val useDevanagariNumerals by vm.useDevanagariNumerals.collectAsStateWithLifecycle()
    val todaySectionOrder by vm.todaySectionOrder.collectAsStateWithLifecycle()
    val releaseHistory by vm.releaseHistory.collectAsStateWithLifecycle()
    val releaseHistoryLoading by vm.releaseHistoryLoading.collectAsStateWithLifecycle()

    var showWhatsNewDialog by remember { mutableStateOf(false) }
    var showPrivacyFromConsent by remember { mutableStateOf(false) }

    LaunchedEffect(canShowAds) {
        AdsterraRuntimeState.adsEnabled = canShowAds
    }

    val savedMuhurats = (savedMuhuratsState as? UiState.Success)?.data.orEmpty()
    val vratEntries = (vratEntriesState as? UiState.Success)?.data.orEmpty()
    val appStrings = remember(appLanguage) { stringsFor(appLanguage) }

    BackHandler(enabled = activeExploreDest != null || selectedTemple != null || currentTab != AppTab.TODAY) {
        when {
            activeExploreDest != null -> onSetExploreDest(null)
            selectedTemple != null -> onSelectTemple(null)
            else -> onChangeTab(AppTab.TODAY)
        }
    }

    LaunchedEffect(vm) {
        vm.messages.collect { msg ->
            snackbarHostState.showSnackbar(msg)
        }
    }

    CompositionLocalProvider(LocalAppStrings provides appStrings) {
    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        bottomBar = {
            NavigationBar {
                AppTab.entries.forEach { tab ->
                    val label = when (tab) {
                        AppTab.TODAY -> appStrings.tabToday
                        AppTab.TEMPLES -> appStrings.tabTemples
                        AppTab.MUHURAT -> appStrings.tabMuhurat
                        AppTab.EXPLORE -> appStrings.tabExplore
                        AppTab.SETTINGS -> appStrings.tabSettings
                    }
                    val selected = tab == currentTab && activeExploreDest == null
                    NavigationBarItem(
                        selected = selected,
                        onClick = {
                            onSetExploreDest(null)
                            if (tab != AppTab.TEMPLES) onSelectTemple(null)
                            onChangeTab(tab)
                        },
                        icon = {
                            Icon(
                                imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                contentDescription = label
                            )
                        },
                        label = { Text(label, maxLines = 1) },
                        modifier = Modifier.testTag(tab.testTag)
                    )
                }
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .statusBarsPadding()
        ) {
            if (activeExploreDest != null) {
                val isHi = appLanguage == AppLanguage.HINDI || appLanguage == AppLanguage.SANSKRIT || appLanguage == AppLanguage.MARATHI
                val subTitle = when (activeExploreDest) {
                    ExploreDestination.LIVE_DARSHAN -> appStrings.exploreLiveDarshanTitle
                    ExploreDestination.RASHIFAL -> appStrings.exploreRashifalTitle
                    ExploreDestination.KUNDALI -> appStrings.exploreKundaliTitle
                    ExploreDestination.DEVOTIONAL -> appStrings.exploreDevotionalTitle
                    ExploreDestination.RAMAYAN -> if (isHi) "श्री रामचरितमानस" else "Ramayan Reading Plan"
                    ExploreDestination.SUNDERKAND -> if (isHi) "श्री सुंदरकांड पाठ" else "Sunderkand Reading Plan"
                    ExploreDestination.SEARCH -> if (isHi) "त्वरित खोज" else "Global Search"
                    ExploreDestination.GRAHAN -> if (isHi) "ग्रहण व ग्रह गोचर" else "Grahan & Transits"
                    ExploreDestination.COMPASS -> if (isHi) "वास्तु कम्पास" else "Vastu Compass"
                    ExploreDestination.NAAMKARAN -> if (isHi) "नामकरण (नक्षत्र अक्षर)" else "Baby Naming (Naamkaran)"
                    ExploreDestination.FAMILY_PROFILES -> if (isHi) "परिवार प्रोफ़ाइल" else "Family Profiles"
                    ExploreDestination.MUHURAT_FINDER -> appStrings.exploreMuhuratFinderTitle
                    ExploreDestination.REMINDERS -> appStrings.exploreRemindersTitle
                    ExploreDestination.CALENDAR -> appStrings.calendarTitle
                }
                Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
                    Column(modifier = Modifier.fillMaxSize()) {
                        TopAppBar(
                            title = { Text(subTitle, style = MaterialTheme.typography.headlineSmall) },
                            navigationIcon = {
                                IconButton(
                                    onClick = { onSetExploreDest(null) },
                                    modifier = Modifier.testTag("explore_subscreen_back")
                                ) {
                                    Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back")
                                }
                            }
                        )
                        when (activeExploreDest) {
                            ExploreDestination.LIVE_DARSHAN -> LiveDarshanScreen(
                                onOpenTempleDetail = { temple ->
                                    onSetExploreDest(null)
                                    onSelectTemple(temple)
                                    onChangeTab(AppTab.TEMPLES)
                                }
                            )

                            ExploreDestination.RASHIFAL -> RashifalScreen(
                                rashifal = rashifal,
                                defaultRashi = Rashi.fromCode(prefs.selectedRashi),
                                dailyNotificationsEnabled = prefs.dailyNotificationsEnabled,
                                onPreviewRashi = vm::previewRashifalFor,
                                onSetDefaultRashi = vm::updateDefaultRashi,
                                onToggleNotifications = { enable ->
                                    vm.updateNotificationSettings(
                                        enabled = enable,
                                        hour = prefs.notificationHour.toInt(),
                                        minute = prefs.notificationMinute.toInt()
                                    )
                                }
                            )

                            ExploreDestination.KUNDALI -> KundaliScreen(
                                defaultCity = CityLocation.findByName(prefs.selectedCity),
                                familyProfiles = familyProfiles
                            )

                            ExploreDestination.DEVOTIONAL -> DevotionalScreen(
                                jaapTotalCount = jaapTotalCount,
                                jaapCompletedMalas = jaapCompletedMalas,
                                jaapTarget = jaapTarget,
                                jaapStreakDays = jaapStreakDays,
                                selectedMantraId = selectedMantraId,
                                onSelectMantra = vm::selectMantra,
                                onTapBead = vm::incrementJaap,
                                onResetJaap = vm::resetJaapCurrent,
                                onSetJaapTarget = vm::setJaapTarget,
                                onOpenRamayan = { sunderkand ->
                                    onSetExploreDest(if (sunderkand) ExploreDestination.SUNDERKAND else ExploreDestination.RAMAYAN)
                                }
                            )

                            ExploreDestination.RAMAYAN -> RamayanScreen(
                                ramayanPlanDays = ramayanPlanDays,
                                ramayanDoneDays = ramayanCompletedDays,
                                sunderkandPlanDays = sunderkandPlanDays,
                                sunderkandDoneDays = sunderkandCompletedDays,
                                useDevanagariNumerals = useDevanagariNumerals,
                                onSelectRamayanPlan = vm::setRamayanPlanDays,
                                onToggleRamayanDay = vm::toggleRamayanDayDone,
                                onSelectSunderkandPlan = vm::setSunderkandPlanDays,
                                onToggleSunderkandDay = vm::toggleSunderkandDayDone,
                                initialSunderkand = false
                            )

                            ExploreDestination.SUNDERKAND -> RamayanScreen(
                                ramayanPlanDays = ramayanPlanDays,
                                ramayanDoneDays = ramayanCompletedDays,
                                sunderkandPlanDays = sunderkandPlanDays,
                                sunderkandDoneDays = sunderkandCompletedDays,
                                useDevanagariNumerals = useDevanagariNumerals,
                                onSelectRamayanPlan = vm::setRamayanPlanDays,
                                onToggleRamayanDay = vm::toggleRamayanDayDone,
                                onSelectSunderkandPlan = vm::setSunderkandPlanDays,
                                onToggleSunderkandDay = vm::toggleSunderkandDayDone,
                                initialSunderkand = true
                            )

                            ExploreDestination.SEARCH -> GlobalSearchScreen(
                                monthFestivals = monthFestivals,
                                onOpenTemple = { temple ->
                                    onSetExploreDest(null)
                                    onSelectTemple(temple)
                                    onChangeTab(AppTab.TEMPLES)
                                },
                                onOpenRamayan = { sunderkand ->
                                    onSetExploreDest(if (sunderkand) ExploreDestination.SUNDERKAND else ExploreDestination.RAMAYAN)
                                },
                                onOpenDevotional = { onSetExploreDest(ExploreDestination.DEVOTIONAL) },
                                onOpenCalendar = { onSetExploreDest(ExploreDestination.CALENDAR) }
                            )

                            ExploreDestination.GRAHAN -> GrahanTransitScreen(
                                panchang = todayPanchang
                            )

                            ExploreDestination.COMPASS -> CompassScreen(
                                panchang = todayPanchang,
                                userCity = CityLocation.findByName(prefs.selectedCity)
                            )

                            ExploreDestination.NAAMKARAN -> NaamkaranScreen(
                                defaultCity = CityLocation.findByName(prefs.selectedCity)
                            )

                            ExploreDestination.FAMILY_PROFILES -> FamilyProfilesScreen(
                                profiles = familyProfiles,
                                activeProfileId = activeProfileId,
                                defaultCity = CityLocation.findByName(prefs.selectedCity),
                                onAddProfile = vm::addFamilyProfile,
                                onDeleteProfile = vm::deleteFamilyProfile,
                                onActivateProfile = vm::activateFamilyProfile
                            )

                            ExploreDestination.MUHURAT_FINDER -> EventMuhuratFinderScreen(
                                city = CityLocation.findByName(prefs.selectedCity),
                                onBookmarkFound = { found ->
                                    vm.saveMuhurat(
                                        dateIso = found.date.toString(),
                                        title = "${found.eventType.title} Muhurat",
                                        category = found.category,
                                        timingWindow = found.timingWindow,
                                        tithiName = found.tithiLabel,
                                        nakshatraName = found.nakshatraLabel,
                                        note = "${found.rating} • ${found.reason}",
                                        reminderEnabled = true
                                    )
                                }
                            )

                            ExploreDestination.REMINDERS -> RemindersScreen(
                                enabledFestivals = enabledFestivals,
                                customReminders = customReminders,
                                onToggleFestival = vm::toggleFestivalReminder,
                                onAddCustomReminder = vm::addCustomReminder,
                                onDeleteCustomReminder = vm::deleteCustomReminder
                            )

                            ExploreDestination.CALENDAR -> CalendarScreen(
                                visibleMonth = visibleMonth,
                                selectedDate = selectedDate,
                                selectedPanchang = panchang,
                                todayPanchang = todayPanchang,
                                vratEntries = vratEntries,
                                monthFestivals = monthFestivals,
                                onPrevMonth = { vm.shiftMonth(-1) },
                                onNextMonth = { vm.shiftMonth(1) },
                                onSelectDate = vm::selectDate,
                                onBookmarkFestival = { fest ->
                                    vm.saveMuhurat(
                                        dateIso = fest.date.toString(),
                                        title = fest.name,
                                        category = MuhuratCategory.FESTIVAL,
                                        timingWindow = "All Day",
                                        tithiName = todayPanchang.tithiName,
                                        nakshatraName = todayPanchang.nakshatraName,
                                        note = fest.subtitle,
                                        reminderEnabled = true
                                    )
                                },
                                onExportCalendarIcs = { vm.exportYearlyFestivalsIcs(context) }
                            )
                        }
                    }
                }
            } else {
                when (currentTab) {
                    AppTab.TODAY -> TodayPanchangScreen(
                        panchang = panchang,
                        vratEntries = vratEntries,
                        language = appLanguage,
                        birthRashi = Rashi.fromCode(prefs.selectedRashi),
                        birthNakshatraIndex = birthNakshatraIndex,
                        useDevanagariNumerals = useDevanagariNumerals,
                        todaySectionOrder = todaySectionOrder,
                        onOpenSearch = { onSetExploreDest(ExploreDestination.SEARCH) },
                        onPrevDay = { vm.shiftDate(-1) },
                        onNextDay = { vm.shiftDate(1) },
                        onJumpToday = { vm.selectDate(LocalDate.now()) },
                        onCitySelected = vm::updateCity,
                        onGpsDetect = { vm.detectCityViaGps(context) },
                        onShareCard = { vm.shareDailyCard(context) },
                        onAddVrat = vm::addVratEntry,
                        onToggleVrat = vm::toggleVratEntry,
                        onDeleteVrat = vm::deleteVratEntry,
                        onScheduleSlotAlert = { title, win ->
                            vm.addCustomReminder(title, panchang.date.toString(), "Auspicious window: $win", "Muhurat")
                        },
                        onOpenMuhuratTab = { onChangeTab(AppTab.MUHURAT) },
                        onOpenRashifalTab = { onSetExploreDest(ExploreDestination.RASHIFAL) },
                        onOpenCalendar = { onSetExploreDest(ExploreDestination.CALENDAR) },
                        onOpenTemple = { temple ->
                            onSelectTemple(temple)
                            onChangeTab(AppTab.TEMPLES)
                        }
                    )

                    AppTab.TEMPLES -> TemplesScreen(
                        selectedTemple = selectedTemple,
                        onSelectTemple = onSelectTemple,
                        userCity = CityLocation.findByName(prefs.selectedCity),
                        favoriteIds = favoriteTempleIds,
                        checklists = templeChecklists,
                        templeVisits = templeVisits,
                        onToggleFavorite = vm::toggleFavoriteTemple,
                        onToggleChecklist = vm::toggleChecklistItem,
                        onAddChecklistItem = vm::addChecklistItem,
                        onSaveTempleVisit = vm::saveTempleVisit,
                        onDeleteTempleVisit = vm::deleteTempleVisit,
                        onSetAartiReminder = { title, note ->
                            vm.addCustomReminder(title, LocalDate.now().toString(), note, "Aarti")
                        },
                        onOpenLiveDarshan = { onSetExploreDest(ExploreDestination.LIVE_DARSHAN) }
                    )

                    AppTab.MUHURAT -> MuhuratScreen(
                        panchang = panchang,
                        savedMuhurats = savedMuhurats,
                        onSaveMuhurat = { window, note ->
                            vm.saveMuhurat(
                                dateIso = panchang.date.toString(),
                                title = window.title,
                                category = window.category,
                                timingWindow = window.timingWindow,
                                tithiName = panchang.tithiName,
                                nakshatraName = panchang.nakshatraName,
                                note = note,
                                reminderEnabled = true
                            )
                        },
                        onDeleteMuhurat = vm::deleteMuhurat
                    )

                    AppTab.EXPLORE -> ExploreHubScreen(
                        onNavigate = { dest -> onSetExploreDest(dest) },
                        onShareDailyCard = { vm.shareDailyCard(context) },
                        onExportCalendarIcs = { vm.exportYearlyFestivalsIcs(context) }
                    )

                    AppTab.SETTINGS -> SettingsScreen(
                        prefs = prefs,
                        themeMode = themeMode,
                        colorTheme = colorTheme,
                        githubRepoSlug = githubRepoSlug,
                        language = appLanguage,
                        adsEnabled = adsEnabled,
                        birthNakshatraIndex = birthNakshatraIndex,
                        useDevanagariNumerals = useDevanagariNumerals,
                        todaySectionOrder = todaySectionOrder,
                        onToggleAds = vm::setAdsEnabled,
                        onManageConsent = vm::resetConsentPrompt,
                        onSelectBirthNakshatra = vm::setBirthNakshatraIndex,
                        onToggleDevanagariNumerals = vm::setUseDevanagariNumerals,
                        onSaveTodaySectionOrder = vm::setTodaySectionOrder,
                        onOpenFamilyProfiles = { onSetExploreDest(ExploreDestination.FAMILY_PROFILES) },
                        onExportBackup = { uri -> vm.exportBackupToUri(context, uri) },
                        onImportBackup = { uri -> vm.importBackupFromUri(context, uri) },
                        onOpenWhatsNew = {
                            showWhatsNewDialog = true
                            vm.loadWhatsNewReleases()
                        },
                        onSelectLanguage = vm::updateLanguage,
                        onGpsDetectCity = { vm.detectCityViaGps(context) },
                        onSelectThemeMode = onSelectThemeMode,
                        onSelectColorTheme = onSelectColorTheme,
                        onCitySelected = vm::updateCity,
                        onCalendarSystemSelected = vm::updateCalendarSystem,
                        onUpdateNotificationSettings = vm::updateNotificationSettings,
                        onSendTestNotification = vm::sendTestNotification,
                        onToggleAutoUpdate = vm::setAutoUpdateEnabled,
                        onSaveGithubRepo = vm::saveGithubRepoSlug,
                        onManualUpdateCheck = vm::checkForUpdatesManually,
                        onOpenReleasesPage = { vm.openLatestReleasesPage(context) }
                    )
                }
            }
        }
    }

    UpdateResultDialog(
        state = updateState,
        onOpenRelease = { url -> vm.openReleaseUrl(context, url) },
        onDismiss = vm::dismissUpdateDialog
    )

    if (showWhatsNewDialog) {
        WhatsNewChangelogDialog(
            releases = releaseHistory,
            loading = releaseHistoryLoading,
            onOpenUrl = { url -> vm.openReleaseUrl(context, url) },
            onDismiss = { showWhatsNewDialog = false }
        )
    }

    if (!consentDecided) {
        GdprConsentDialog(
            onAcceptAll = { vm.setConsentChoice(acceptedAds = true) },
            onEssentialOnly = { vm.setConsentChoice(acceptedAds = false) },
            onOpenPrivacyPolicy = { showPrivacyFromConsent = true }
        )
    }

    if (showPrivacyFromConsent) {
        LegalDocumentDialog(
            docType = LegalDocType.PRIVACY_POLICY,
            onDismiss = { showPrivacyFromConsent = false }
        )
    }
    }
}
