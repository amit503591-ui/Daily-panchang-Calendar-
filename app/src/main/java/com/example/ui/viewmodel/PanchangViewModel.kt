package com.example.ui.viewmodel

import android.content.Context
import android.net.Uri
import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.R
import com.example.data.calc.PanchangCalculator
import com.example.data.calc.RashifalEngine
import com.example.data.location.LocationHelper
import com.example.data.model.AppLanguage
import com.example.data.model.CalendarSystem
import com.example.data.model.CityLocation
import com.example.data.model.CustomReminder
import com.example.data.model.DailyPanchang
import com.example.data.model.DailyRashifal
import com.example.data.model.FamilyProfile
import com.example.data.model.FestivalReminderType
import com.example.data.model.JaapCampaign
import com.example.data.model.MuhuratCategory
import com.example.data.model.PitruTithiEntry
import com.example.data.model.Rashi
import com.example.data.model.SavedMuhurat
import com.example.data.model.TempleTripChecklistItem
import com.example.data.model.TempleVisitLog
import com.example.data.model.TodaySectionKey
import com.example.data.model.UserPreferences
import com.example.data.model.VedicFestival
import com.example.data.model.VratEntry
import com.example.data.model.YatraCircuit
import com.example.data.repository.LocalPrefsStore
import com.example.data.repository.SmartAlertsConfig
import com.example.data.repository.UpdateCheckResult
import com.example.data.repository.UpdateChecker
import com.example.data.security.EncryptedBackupHelper
import com.example.notifications.CustomReminderReceiver
import com.example.notifications.NotificationHelper
import com.example.ui.share.FestivalIcsExporter
import com.example.ui.share.PanchangShareHelper
import com.example.widget.ChoghadiyaTimelineWidgetProvider
import com.example.widget.CurrentSlotWidgetProvider
import com.example.widget.FestivalCountdownWidgetProvider
import com.example.widget.JaapQuickWidgetProvider
import com.example.widget.PanchangWidgetProvider
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.time.LocalDate
import java.time.YearMonth

import androidx.compose.runtime.Immutable

sealed interface UiState<out T> {
    data object Loading : UiState<Nothing>
    data class Success<T>(val data: T) : UiState<T>
    data class Error(val message: String) : UiState<Nothing>
}

@Immutable
data class JaapUiState(
    val totalCount: Int = 0,
    val completedMalas: Int = 0,
    val target: Int = 108,
    val streakDays: Int = 0,
    val selectedMantraId: String = "om_namah_shivaya"
)

@Immutable
data class ReadingPlanUiState(
    val ramayanPlanDays: Int = 9,
    val ramayanCompletedDays: Set<Int> = emptySet(),
    val sunderkandPlanDays: Int = 1,
    val sunderkandCompletedDays: Set<Int> = emptySet()
)

/**
 * Manages offline-first Vedic Panchang calculations, reminders, bookmarks, vrat notes,
 * and preferences stored privately on the device via DataStore.
 */
class PanchangViewModel(
    private val localPrefs: LocalPrefsStore,
    private val updateChecker: UpdateChecker,
    private val appContext: Context
) : ViewModel() {

    private val _selectedDate = MutableStateFlow(LocalDate.now())
    val selectedDate: StateFlow<LocalDate> = _selectedDate.asStateFlow()

    private val _visibleMonth = MutableStateFlow(YearMonth.now())
    val visibleMonth: StateFlow<YearMonth> = _visibleMonth.asStateFlow()

    init {
        viewModelScope.launch(Dispatchers.IO) {
            runCatching {
                val shareDir = java.io.File(appContext.cacheDir, "shares")
                val cutoff = System.currentTimeMillis() - 24L * 60L * 60L * 1000L
                shareDir.listFiles()?.forEach { file ->
                    if (file.isFile && file.lastModified() < cutoff) file.delete()
                }
            }
        }
        viewModelScope.launch(Dispatchers.Default) {
            runCatching {
                val saved = localPrefs.readNotificationSettings()
                val city = CityLocation.findByName(saved.cityName)
                val now = LocalDate.now()
                PanchangCalculator.getFestivalsForMonth(now.year, now.monthValue, city)
            }
        }
    }

    private val _selectedRashifalRashi = MutableStateFlow<Rashi?>(null)

    private val _updateState = MutableStateFlow<UpdateCheckResult>(UpdateCheckResult.Idle)
    val updateState: StateFlow<UpdateCheckResult> = _updateState.asStateFlow()

    private val _messages = MutableSharedFlow<String>(extraBufferCapacity = 4)
    val messages = _messages.asSharedFlow()

    val preferencesState: StateFlow<UiState<UserPreferences?>> =
        localPrefs.localUserPreferences
            .map<UserPreferences, UiState<UserPreferences?>> { UiState.Success(it) }
            .catch { emit(UiState.Success(UserPreferences())) }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS),
                initialValue = UiState.Loading
            )

    val savedMuhuratsState: StateFlow<UiState<List<SavedMuhurat>>> =
        localPrefs.localSavedMuhurats
            .map<List<SavedMuhurat>, UiState<List<SavedMuhurat>>> { UiState.Success(it) }
            .catch { emit(UiState.Success(emptyList())) }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS),
                initialValue = UiState.Loading
            )

    val vratEntriesState: StateFlow<UiState<List<VratEntry>>> =
        localPrefs.localVratEntries
            .map<List<VratEntry>, UiState<List<VratEntry>>> { UiState.Success(it) }
            .catch { emit(UiState.Success(emptyList())) }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS),
                initialValue = UiState.Loading
            )

    val activePrefs: StateFlow<UserPreferences> = preferencesState
        .map { state ->
            (state as? UiState.Success)?.data ?: UserPreferences()
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS),
            initialValue = UserPreferences()
        )

    val customCityOverride: StateFlow<CityLocation?> = localPrefs.customCityOverride
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), null)

    val activeCity: StateFlow<CityLocation> = combine(
        activePrefs,
        customCityOverride
    ) { prefs, override ->
        override ?: CityLocation.findByName(prefs.selectedCity)
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS),
        initialValue = CityLocation.DEFAULT
    )

    val dailyPanchang: StateFlow<DailyPanchang> = combine(
        _selectedDate,
        activePrefs,
        activeCity
    ) { date, prefs, city ->
        val system = CalendarSystem.entries.firstOrNull { it.name == prefs.calendarSystem }
            ?: CalendarSystem.PURNIMANTA
        PanchangCalculator.calculate(date, city, system)
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS),
        initialValue = PanchangCalculator.calculate(LocalDate.now())
    )

    val todayPanchang: StateFlow<DailyPanchang> = combine(
        activePrefs,
        activeCity
    ) { prefs, city ->
        val system = CalendarSystem.entries.firstOrNull { it.name == prefs.calendarSystem }
            ?: CalendarSystem.PURNIMANTA
        PanchangCalculator.calculate(LocalDate.now(), city, system)
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS),
        initialValue = PanchangCalculator.calculate(LocalDate.now())
    )

    val activeRashifalRashi: StateFlow<Rashi> = combine(
        _selectedRashifalRashi,
        activePrefs
    ) { overrideRashi, prefs ->
        overrideRashi ?: Rashi.fromCode(prefs.selectedRashi)
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS),
        initialValue = Rashi.MESHA
    )

    val dailyRashifal: StateFlow<DailyRashifal> = combine(
        activeRashifalRashi,
        dailyPanchang
    ) { rashi, panchang ->
        RashifalEngine.compute(rashi, panchang)
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS),
        initialValue = RashifalEngine.compute(Rashi.MESHA, PanchangCalculator.calculate(LocalDate.now()))
    )

    val monthFestivals: StateFlow<List<VedicFestival>> = combine(
        _visibleMonth,
        activePrefs,
        activeCity
    ) { ym, prefs, city ->
        val system = CalendarSystem.entries.firstOrNull { it.name == prefs.calendarSystem }
            ?: CalendarSystem.PURNIMANTA
        PanchangCalculator.getFestivalsForMonth(ym.year, ym.monthValue, city, system)
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS),
        initialValue = emptyList()
    )

    init {
        viewModelScope.launch {
            activePrefs.collect { prefs ->
                NotificationHelper.scheduleDailyReminder(
                    context = appContext,
                    enabled = prefs.dailyNotificationsEnabled,
                    hour = prefs.notificationHour.toInt(),
                    minute = prefs.notificationMinute.toInt()
                )
                PanchangWidgetProvider.refreshAll(appContext)
                CurrentSlotWidgetProvider.refreshAll(appContext)
                FestivalCountdownWidgetProvider.refreshAll(appContext)
                JaapQuickWidgetProvider.refreshAll(appContext)
                ChoghadiyaTimelineWidgetProvider.refreshAll(appContext)
            }
        }
        viewModelScope.launch {
            maybeRunAutoUpdateCheck()
        }
    }

    fun selectDate(date: LocalDate) {
        _selectedDate.value = date
        _visibleMonth.value = YearMonth.from(date)
    }

    fun shiftDate(days: Long) {
        val next = _selectedDate.value.plusDays(days)
        _selectedDate.value = next
        _visibleMonth.value = YearMonth.from(next)
    }

    fun shiftMonth(months: Long) {
        _visibleMonth.value = _visibleMonth.value.plusMonths(months)
    }

    fun previewRashifalFor(rashi: Rashi) {
        _selectedRashifalRashi.value = rashi
    }

    fun updateDefaultRashi(rashi: Rashi) {
        _selectedRashifalRashi.value = rashi
        viewModelScope.launch {
            localPrefs.setLocalRashi(rashi)
            _messages.tryEmit("Default Rashi saved: ${rashi.sanskritName}")
        }
    }

    fun updateCity(city: CityLocation) {
        viewModelScope.launch {
            localPrefs.setLocalCity(city)
            PanchangWidgetProvider.refreshAll(appContext)
            FestivalCountdownWidgetProvider.refreshAll(appContext)
            ChoghadiyaTimelineWidgetProvider.refreshAll(appContext)
            _messages.tryEmit("Location updated to ${city.name}")
        }
    }

    fun selectGlobalOrCustomCity(city: CityLocation) {
        viewModelScope.launch {
            localPrefs.setGlobalOrCustomCity(city)
            PanchangWidgetProvider.refreshAll(appContext)
            FestivalCountdownWidgetProvider.refreshAll(appContext)
            ChoghadiyaTimelineWidgetProvider.refreshAll(appContext)
            val sign = if (city.timezoneOffsetHours >= 0) "+" else ""
            _messages.tryEmit("Location set to ${city.name} (UTC$sign${"%.1f".format(city.timezoneOffsetHours)})")
        }
    }

    val appLanguage: StateFlow<AppLanguage> = localPrefs.appLanguage
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), AppLanguage.ENGLISH)

    val favoriteTempleIds: StateFlow<Set<String>> = localPrefs.favoriteTempleIds
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), emptySet())

    val templeChecklists: StateFlow<Map<String, List<TempleTripChecklistItem>>> = localPrefs.templeChecklists
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), emptyMap())

    val enabledFestivalReminders: StateFlow<Set<String>> = localPrefs.enabledFestivalReminders
        .stateIn(
            viewModelScope,
            SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS),
            setOf(FestivalReminderType.EKADASHI.name, FestivalReminderType.PURNIMA.name)
        )

    val customReminders: StateFlow<List<CustomReminder>> = localPrefs.customReminders
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), emptyList())

    val jaapState: StateFlow<JaapUiState> = combine(
        localPrefs.jaapTotalCount,
        localPrefs.jaapCompletedMalas,
        localPrefs.jaapTarget,
        localPrefs.jaapStreakDays,
        localPrefs.selectedMantraId
    ) { total, malas, target, streak, mantra ->
        JaapUiState(
            totalCount = total,
            completedMalas = malas,
            target = target,
            streakDays = streak,
            selectedMantraId = mantra
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), JaapUiState())

    val adsEnabled: StateFlow<Boolean> = localPrefs.adsEnabled
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), false)

    val consentDecided: StateFlow<Boolean> = localPrefs.consentDecided
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), true)

    val canShowAds: StateFlow<Boolean> = combine(
        localPrefs.adsEnabled,
        localPrefs.consentDecided
    ) { enabled, decided -> enabled && decided }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), false)

    val birthNakshatraIndex: StateFlow<Int> = localPrefs.birthNakshatraIndex
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), 0)

    val familyProfiles: StateFlow<List<FamilyProfile>> = localPrefs.familyProfiles
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), emptyList())

    val activeProfileId: StateFlow<String> = localPrefs.activeProfileId
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), "")

    val templeVisits: StateFlow<List<TempleVisitLog>> = localPrefs.templeVisits
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), emptyList())

    val readingPlanState: StateFlow<ReadingPlanUiState> = combine(
        localPrefs.ramayanPlanDays,
        localPrefs.ramayanCompletedDays,
        localPrefs.sunderkandPlanDays,
        localPrefs.sunderkandCompletedDays
    ) { rPlan, rDone, sPlan, sDone ->
        ReadingPlanUiState(
            ramayanPlanDays = rPlan,
            ramayanCompletedDays = rDone,
            sunderkandPlanDays = sPlan,
            sunderkandCompletedDays = sDone
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), ReadingPlanUiState())

    val useDevanagariNumerals: StateFlow<Boolean> = localPrefs.useDevanagariNumerals
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), false)

    val todaySectionOrder: StateFlow<List<TodaySectionKey>> = localPrefs.todaySectionOrder
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), TodaySectionKey.entries)

    val gitaPlanDays: StateFlow<Int> = localPrefs.gitaPlanDays
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), 18)

    val gitaCompletedDays: StateFlow<Set<Int>> = localPrefs.gitaCompletedDays
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), emptySet())

    val gitaBookmarks: StateFlow<Set<Int>> = localPrefs.gitaBookmarks
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), emptySet())

    val sadhanaActivityLog: StateFlow<Set<String>> = localPrefs.sadhanaActivityLog
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), emptySet())

    val pujaChecklistChecked: StateFlow<Map<String, Set<String>>> = localPrefs.pujaChecklistChecked
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), emptyMap())

    val yatraCircuits: StateFlow<List<YatraCircuit>> = localPrefs.yatraCircuits
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), emptyList())

    val appLockEnabled: StateFlow<Boolean> = localPrefs.appLockEnabled
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), false)

    val pitruTithis: StateFlow<List<PitruTithiEntry>> = localPrefs.pitruTithis
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), emptyList())

    val jaapCampaigns: StateFlow<List<JaapCampaign>> = localPrefs.jaapCampaigns
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), emptyList())

    val nityaKarmaDoneToday: StateFlow<Set<String>> = localPrefs.nityaKarmaDoneToday
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), emptySet())

    val secondaryCityName: StateFlow<String> = localPrefs.secondaryCityName
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), "New Delhi")

    val masteredFlashcards: StateFlow<Set<String>> = localPrefs.masteredFlashcards
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), emptySet())

    val verseNotes: StateFlow<Map<String, String>> = localPrefs.verseNotes
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), emptyMap())

    val smartAlertsConfig: StateFlow<SmartAlertsConfig> = localPrefs.smartAlertsConfig
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), SmartAlertsConfig())

    private val _releaseHistory = MutableStateFlow<List<com.example.data.repository.ReleaseHistoryItem>>(emptyList())
    val releaseHistory: StateFlow<List<com.example.data.repository.ReleaseHistoryItem>> = _releaseHistory.asStateFlow()

    private val _releaseHistoryLoading = MutableStateFlow(false)
    val releaseHistoryLoading: StateFlow<Boolean> = _releaseHistoryLoading.asStateFlow()

    fun updateLanguage(language: AppLanguage) {
        viewModelScope.launch {
            localPrefs.setAppLanguage(language)
            _messages.tryEmit("Language set to ${language.nativeLabel}")
        }
    }

    fun toggleFavoriteTemple(templeId: String) {
        viewModelScope.launch {
            localPrefs.toggleFavoriteTemple(templeId)
        }
    }

    fun toggleChecklistItem(templeId: String, itemId: String, checked: Boolean) {
        viewModelScope.launch {
            localPrefs.toggleChecklistItem(templeId, itemId, checked)
        }
    }

    fun addChecklistItem(templeId: String, label: String) {
        viewModelScope.launch {
            localPrefs.addChecklistItem(templeId, label)
        }
    }

    fun toggleFestivalReminder(type: FestivalReminderType, enabled: Boolean) {
        viewModelScope.launch {
            localPrefs.toggleFestivalReminder(type, enabled)
            _messages.tryEmit(
                if (enabled) "${type.title} reminders enabled"
                else "${type.title} reminders paused"
            )
        }
    }

    fun addCustomReminder(title: String, dateIso: String, note: String, category: String) {
        viewModelScope.launch {
            val saved = localPrefs.addCustomReminder(title, dateIso, note, category)
            CustomReminderReceiver.scheduleForDate(
                context = appContext,
                requestCode = saved.id.hashCode(),
                dateIso = saved.dateIso,
                title = saved.title,
                body = saved.note.ifBlank { "$category reminder" }
            )
            _messages.tryEmit("Reminder set for ${saved.dateIso}")
        }
    }

    fun deleteCustomReminder(id: String) {
        viewModelScope.launch {
            CustomReminderReceiver.cancel(appContext, id.hashCode())
            localPrefs.deleteCustomReminder(id)
            _messages.tryEmit("Reminder removed")
        }
    }

    fun incrementJaap() {
        viewModelScope.launch {
            localPrefs.incrementJaap(108)
            JaapQuickWidgetProvider.refreshAll(appContext)
        }
    }

    fun resetJaapCurrent() {
        viewModelScope.launch {
            localPrefs.resetJaapCurrent()
            JaapQuickWidgetProvider.refreshAll(appContext)
            _messages.tryEmit("Jaap counter reset")
        }
    }

    fun selectMantra(id: String) {
        viewModelScope.launch {
            localPrefs.setSelectedMantraId(id)
        }
    }

    fun detectCityViaGps(context: Context) {
        val nearest = LocationHelper.resolveNearestCity(context)
        if (nearest != null) {
            updateCity(nearest)
        } else {
            _messages.tryEmit("No recent coarse location found. Pick a city manually.")
        }
    }

    fun setAdsEnabled(enabled: Boolean) {
        viewModelScope.launch {
            localPrefs.setAdsEnabled(enabled)
            _messages.tryEmit(if (enabled) "Sponsored banners enabled" else "Ads disabled — ad-free mode active")
        }
    }

    fun setConsentChoice(acceptedAds: Boolean) {
        viewModelScope.launch {
            localPrefs.setConsentChoice(acceptedAds)
        }
    }

    fun resetConsentPrompt() {
        viewModelScope.launch {
            localPrefs.resetConsent()
        }
    }

    fun setBirthNakshatraIndex(index: Int) {
        viewModelScope.launch {
            localPrefs.setBirthNakshatraIndex(index)
        }
    }

    fun setJaapTarget(target: Int) {
        viewModelScope.launch {
            localPrefs.setJaapTarget(target)
        }
    }

    fun addFamilyProfile(profile: FamilyProfile) {
        viewModelScope.launch {
            localPrefs.addFamilyProfile(profile)
            _messages.tryEmit("Saved profile: ${profile.name}")
        }
    }

    fun deleteFamilyProfile(id: String) {
        viewModelScope.launch {
            localPrefs.deleteFamilyProfile(id)
            _messages.tryEmit("Profile removed")
        }
    }

    fun activateFamilyProfile(profile: FamilyProfile) {
        viewModelScope.launch {
            localPrefs.setActiveProfileId(profile.id)
            val rashi = Rashi.fromCode(profile.rashiCode)
            _selectedRashifalRashi.value = rashi
            localPrefs.setLocalRashi(rashi)
            localPrefs.setBirthNakshatraIndex(profile.nakshatraIndex)
            _messages.tryEmit("Switched to ${profile.name} (${rashi.sanskritName})")
        }
    }

    fun saveTempleVisit(log: TempleVisitLog) {
        viewModelScope.launch {
            localPrefs.upsertTempleVisit(log)
            _messages.tryEmit("Darshan visit saved for ${log.templeName}")
        }
    }

    fun deleteTempleVisit(id: String) {
        viewModelScope.launch {
            localPrefs.deleteTempleVisit(id)
            _messages.tryEmit("Visit log removed")
        }
    }

    fun setRamayanPlanDays(days: Int) {
        viewModelScope.launch {
            localPrefs.setRamayanPlanDays(days)
            _messages.tryEmit("Ramayan plan set to $days day(s)")
        }
    }

    fun toggleRamayanDayDone(day: Int) {
        viewModelScope.launch {
            localPrefs.toggleRamayanDayDone(day)
        }
    }

    fun setSunderkandPlanDays(days: Int) {
        viewModelScope.launch {
            localPrefs.setSunderkandPlanDays(days)
            _messages.tryEmit("Sunderkand plan set to $days day(s)")
        }
    }

    fun toggleSunderkandDayDone(day: Int) {
        viewModelScope.launch {
            localPrefs.toggleSunderkandDayDone(day)
        }
    }

    fun setGitaPlanDays(days: Int) {
        viewModelScope.launch {
            localPrefs.setGitaPlanDays(days)
            _messages.tryEmit("Gita reading plan set to $days day(s)")
        }
    }

    fun toggleGitaDayDone(day: Int) {
        viewModelScope.launch { localPrefs.toggleGitaDayDone(day) }
    }

    fun toggleGitaBookmark(chapterNumber: Int) {
        viewModelScope.launch { localPrefs.toggleGitaBookmark(chapterNumber) }
    }

    fun toggleSadhanaActivityToday(type: String) {
        viewModelScope.launch { localPrefs.logSadhanaActivity(type) }
    }

    fun togglePujaChecklistEntry(pujaId: String, itemKey: String) {
        viewModelScope.launch { localPrefs.togglePujaChecklistEntry(pujaId, itemKey) }
    }

    fun resetPujaChecklist(pujaId: String) {
        viewModelScope.launch {
            localPrefs.resetPujaChecklist(pujaId)
            _messages.tryEmit("Checklist reset")
        }
    }

    fun upsertYatraCircuit(circuit: YatraCircuit) {
        viewModelScope.launch { localPrefs.upsertYatraCircuit(circuit) }
    }

    fun deleteYatraCircuit(id: String) {
        viewModelScope.launch {
            localPrefs.deleteYatraCircuit(id)
            _messages.tryEmit("Circuit removed")
        }
    }

    fun setAppLockEnabled(enabled: Boolean) {
        viewModelScope.launch {
            localPrefs.setAppLockEnabled(enabled)
            _messages.tryEmit(if (enabled) "Device lock enabled" else "Device lock disabled")
        }
    }

    fun addPitruTithi(entry: PitruTithiEntry) {
        viewModelScope.launch {
            localPrefs.addPitruTithi(entry)
            _messages.tryEmit("Saved Punyatithi for ${entry.ancestorName}")
        }
    }

    fun deletePitruTithi(id: String) {
        viewModelScope.launch {
            localPrefs.deletePitruTithi(id)
            _messages.tryEmit("Entry removed")
        }
    }

    fun upsertJaapCampaign(campaign: JaapCampaign) {
        viewModelScope.launch {
            localPrefs.upsertJaapCampaign(campaign)
        }
    }

    fun deleteJaapCampaign(id: String) {
        viewModelScope.launch {
            localPrefs.deleteJaapCampaign(id)
            _messages.tryEmit("Campaign removed")
        }
    }

    fun toggleNityaKarmaStep(stepId: String) {
        viewModelScope.launch {
            localPrefs.toggleNityaKarmaStep(stepId)
        }
    }

    fun setSecondaryCityName(cityName: String) {
        viewModelScope.launch {
            localPrefs.setSecondaryCityName(cityName)
        }
    }

    fun setFlashcardMastered(cardId: String, mastered: Boolean) {
        viewModelScope.launch {
            localPrefs.setFlashcardMastered(cardId, mastered)
        }
    }

    fun saveVerseNote(verseId: String, note: String) {
        viewModelScope.launch {
            localPrefs.saveVerseNote(verseId, note)
            _messages.tryEmit(if (note.isBlank()) "Reflection note cleared" else "Reflection note saved")
        }
    }

    fun updateSmartAlerts(
        quietEnabled: Boolean,
        startHour: Int,
        endHour: Int,
        eveEnabled: Boolean,
        paranaEnabled: Boolean
    ) {
        viewModelScope.launch {
            localPrefs.updateSmartAlerts(quietEnabled, startHour, endHour, eveEnabled, paranaEnabled)
            _messages.tryEmit("Smart vrat & quiet hour preferences saved")
        }
    }

    fun exportEncryptedBackupToUri(context: Context, uri: Uri, password: String) {
        viewModelScope.launch {
            val res = runCatching {
                val plain = localPrefs.exportAllDataJson()
                val envelope = withContext(Dispatchers.Default) {
                    EncryptedBackupHelper.encrypt(plain, password).getOrThrow()
                }
                withContext(Dispatchers.IO) {
                    context.contentResolver.openOutputStream(uri)?.use { out ->
                        out.write(envelope.toByteArray(Charsets.UTF_8))
                    } ?: error("Unable to open destination file.")
                }
            }
            if (res.isSuccess) {
                _messages.tryEmit("Encrypted backup saved securely")
            } else {
                _messages.tryEmit("Encrypted export failed: ${res.exceptionOrNull()?.message ?: "check password"}")
            }
        }
    }

    fun importEncryptedBackupFromUri(context: Context, uri: Uri, password: String) {
        viewModelScope.launch {
            val readRes = runCatching {
                withContext(Dispatchers.IO) {
                    context.contentResolver.openInputStream(uri)?.use { input ->
                        val bytes = ByteArray(1_500_001)
                        var total = 0
                        while (total < bytes.size) {
                            val n = input.read(bytes, total, bytes.size - total)
                            if (n <= 0) break
                            total += n
                        }
                        if (total > 1_500_000) error("Backup exceeds 1.5 MB limit.")
                        String(bytes, 0, total, Charsets.UTF_8)
                    } ?: error("Unable to read backup file.")
                }
            }
            readRes.onFailure {
                _messages.tryEmit("Restore failed: ${it.message ?: "unreadable file"}")
                return@launch
            }
            val raw = readRes.getOrThrow()
            val plainRes = withContext(Dispatchers.Default) {
                if (EncryptedBackupHelper.isEncryptedEnvelope(raw)) {
                    EncryptedBackupHelper.decrypt(raw, password)
                } else {
                    Result.success(raw)
                }
            }
            plainRes.onFailure {
                _messages.tryEmit("Could not unlock backup — wrong password or corrupted file.")
                return@launch
            }
            val imported = localPrefs.importAllDataJson(plainRes.getOrThrow())
            imported.onSuccess { count ->
                PanchangWidgetProvider.refreshAll(appContext)
                CurrentSlotWidgetProvider.refreshAll(appContext)
                FestivalCountdownWidgetProvider.refreshAll(appContext)
                JaapQuickWidgetProvider.refreshAll(appContext)
                ChoghadiyaTimelineWidgetProvider.refreshAll(appContext)
                _messages.tryEmit("Restored $count setting section(s) safely")
            }.onFailure {
                _messages.tryEmit("Invalid backup content: ${it.message ?: "check file format"}")
            }
        }
    }

    fun emitMessage(msg: String) {
        _messages.tryEmit(msg)
    }

    fun setUseDevanagariNumerals(enabled: Boolean) {
        viewModelScope.launch {
            localPrefs.setUseDevanagariNumerals(enabled)
        }
    }

    fun setTodaySectionOrder(order: List<TodaySectionKey>) {
        viewModelScope.launch {
            localPrefs.setTodaySectionOrder(order)
            _messages.tryEmit("Today screen layout updated")
        }
    }

    fun exportBackupToUri(context: Context, uri: Uri) {
        viewModelScope.launch {
            val res = runCatching {
                val json = localPrefs.exportAllDataJson()
                withContext(Dispatchers.IO) {
                    context.contentResolver.openOutputStream(uri)?.use { out ->
                        out.write(json.toByteArray(Charsets.UTF_8))
                    } ?: error("Unable to open destination file.")
                }
            }
            if (res.isSuccess) {
                _messages.tryEmit("Backup exported successfully")
            } else {
                _messages.tryEmit("Export failed: ${res.exceptionOrNull()?.message ?: "unknown error"}")
            }
        }
    }

    fun importBackupFromUri(context: Context, uri: Uri) {
        viewModelScope.launch {
            val readRes = runCatching {
                withContext(Dispatchers.IO) {
                    context.contentResolver.openInputStream(uri)?.use { input ->
                        val bytes = ByteArray(1_000_001)
                        var total = 0
                        while (total < bytes.size) {
                            val n = input.read(bytes, total, bytes.size - total)
                            if (n <= 0) break
                            total += n
                        }
                        if (total > 1_000_000) error("Backup exceeds 1 MB limit.")
                        String(bytes, 0, total, Charsets.UTF_8)
                    } ?: error("Unable to read backup file.")
                }
            }
            readRes.onFailure {
                _messages.tryEmit("Restore failed: ${it.message ?: "unreadable file"}")
                return@launch
            }
            val imported = localPrefs.importAllDataJson(readRes.getOrThrow())
            imported.onSuccess { count ->
                PanchangWidgetProvider.refreshAll(appContext)
                CurrentSlotWidgetProvider.refreshAll(appContext)
                FestivalCountdownWidgetProvider.refreshAll(appContext)
                JaapQuickWidgetProvider.refreshAll(appContext)
                ChoghadiyaTimelineWidgetProvider.refreshAll(appContext)
                _messages.tryEmit("Restored $count setting section(s) from backup")
            }.onFailure {
                _messages.tryEmit("Invalid backup: ${it.message ?: "check file format"}")
            }
        }
    }

    fun loadWhatsNewReleases() {
        viewModelScope.launch {
            _releaseHistoryLoading.value = true
            val slug = localPrefs.githubRepoSlug.first()
            _releaseHistory.value = updateChecker.fetchReleaseHistory(overrideRepoSlug = slug)
            _releaseHistoryLoading.value = false
        }
    }

    fun exportYearlyFestivalsIcs(context: Context) {
        val prefs = activePrefs.value
        val city = activeCity.value
        val system = CalendarSystem.entries.firstOrNull { it.name == prefs.calendarSystem } ?: CalendarSystem.PURNIMANTA
        val ok = FestivalIcsExporter.exportAndShare(context, city, system)
        if (!ok) {
            _messages.tryEmit("Unable to export festival calendar right now.")
        }
    }

    fun shareDailyCard(context: Context) {
        PanchangShareHelper.shareDailyCard(
            context = context,
            panchang = dailyPanchang.value,
            rashifal = dailyRashifal.value
        ).onFailure {
            _messages.tryEmit("Unable to share daily card right now.")
        }
    }

    fun updateCalendarSystem(system: CalendarSystem) {
        viewModelScope.launch {
            localPrefs.setLocalCalendarSystem(system)
            _messages.tryEmit("Calendar system: ${system.label}")
        }
    }

    fun updateNotificationSettings(enabled: Boolean, hour: Int, minute: Int) {
        viewModelScope.launch {
            localPrefs.setLocalNotificationSettings(enabled, hour, minute)
            NotificationHelper.scheduleDailyReminder(appContext, enabled, hour, minute)
            _messages.tryEmit(
                if (enabled) "Daily Rashifal alert set for %02d:%02d".format(hour, minute)
                else "Daily Rashifal alerts paused"
            )
        }
    }

    fun sendTestNotification() {
        val prefs = activePrefs.value
        NotificationHelper.showDailyPanchangNotification(
            context = appContext,
            rashi = Rashi.fromCode(prefs.selectedRashi),
            city = activeCity.value
        )
        _messages.tryEmit("Daily Panchang notification dispatched.")
    }

    fun setAutoUpdateEnabled(enabled: Boolean) {
        viewModelScope.launch {
            localPrefs.setAutoUpdateEnabled(enabled)
        }
    }

    private val defaultGithubRepo: String = appContext.getString(R.string.github_releases_repo).trim()

    val githubRepoSlug: StateFlow<String> = localPrefs.githubRepoSlug
        .map { stored -> stored.trim().ifBlank { defaultGithubRepo } }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS),
            initialValue = defaultGithubRepo
        )

    fun saveGithubRepoSlug(slug: String) {
        viewModelScope.launch {
            localPrefs.setGithubRepoSlug(slug)
            _messages.tryEmit(
                if (slug.isBlank()) "Reset to default repo: $defaultGithubRepo"
                else "Release repo saved: ${slug.trim()}"
            )
        }
    }

    fun checkForUpdatesManually() {
        if (_updateState.value is UpdateCheckResult.Checking) return
        viewModelScope.launch {
            _updateState.value = UpdateCheckResult.Checking
            val savedSlug = localPrefs.githubRepoSlug.first()
            val res = updateChecker.checkForUpdates(overrideRepoSlug = savedSlug)
            localPrefs.setLastUpdateCheckMs(System.currentTimeMillis())
            _updateState.value = res
        }
    }

    fun dismissUpdateDialog() {
        _updateState.value = UpdateCheckResult.Idle
    }

    fun openReleaseUrl(context: Context, url: String) {
        if (!updateChecker.openSafeReleasePage(context, url)) {
            _messages.tryEmit("Unable to open release link.")
        }
    }

    fun openLatestReleasesPage(context: Context) {
        val url = updateChecker.getReleasesPageUrl(overrideRepoSlug = githubRepoSlug.value)
        openReleaseUrl(context, url)
    }

    fun saveMuhurat(
        dateIso: String,
        title: String,
        category: MuhuratCategory,
        timingWindow: String,
        tithiName: String,
        nakshatraName: String,
        note: String,
        reminderEnabled: Boolean
    ) {
        viewModelScope.launch {
            localPrefs.saveLocalMuhurat(
                dateIso = dateIso,
                title = title,
                category = category,
                timingWindow = timingWindow,
                tithiName = tithiName,
                nakshatraName = nakshatraName,
                note = note,
                reminderEnabled = reminderEnabled
            )
            _messages.tryEmit("Saved \"$title\" on this device")
        }
    }

    fun deleteMuhurat(muhuratId: String) {
        viewModelScope.launch {
            localPrefs.deleteLocalMuhurat(muhuratId)
            _messages.tryEmit("Bookmark removed")
        }
    }

    fun addVratEntry(dateIso: String, title: String, sankalpa: String) {
        viewModelScope.launch {
            localPrefs.addLocalVratEntry(dateIso, title, sankalpa)
            localPrefs.logSadhanaActivity("vrat", dateIso)
            _messages.tryEmit("Sankalpa saved on this device")
        }
    }

    fun toggleVratEntry(entryId: String, completed: Boolean) {
        viewModelScope.launch {
            localPrefs.toggleLocalVratCompleted(entryId, completed)
        }
    }

    fun deleteVratEntry(entryId: String) {
        viewModelScope.launch {
            localPrefs.deleteLocalVratEntry(entryId)
        }
    }

    private suspend fun maybeRunAutoUpdateCheck() {
        val autoEnabled = localPrefs.autoUpdateEnabled.first()
        if (!autoEnabled) return
        val lastMs = localPrefs.lastUpdateCheckMs.first()
        val now = System.currentTimeMillis()
        if (now - lastMs >= UpdateChecker.AUTO_CHECK_INTERVAL_MS) {
            localPrefs.setLastUpdateCheckMs(now)
            val savedSlug = localPrefs.githubRepoSlug.first()
            val result = updateChecker.checkForUpdates(overrideRepoSlug = savedSlug)
            if (result is UpdateCheckResult.UpdateAvailable) {
                _updateState.value = result
            }
        }
    }

    private companion object {
        const val TAG = "PanchangVM"
        const val STOP_TIMEOUT_MS = 5000L
    }
}
