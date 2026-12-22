package com.example.ui.viewmodel

import android.content.Context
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
import com.example.data.model.FestivalReminderType
import com.example.data.model.MuhuratCategory
import com.example.data.model.Rashi
import com.example.data.model.SavedMuhurat
import com.example.data.model.TempleTripChecklistItem
import com.example.data.model.UserPreferences
import com.example.data.model.VedicFestival
import com.example.data.model.VratEntry
import com.example.data.repository.LocalPrefsStore
import com.example.data.repository.PanchangFirestoreRepository
import com.example.data.repository.UpdateCheckResult
import com.example.data.repository.UpdateChecker
import com.example.notifications.CustomReminderReceiver
import com.example.notifications.NotificationHelper
import com.example.ui.share.FestivalIcsExporter
import com.example.ui.share.PanchangShareHelper
import com.example.widget.CurrentSlotWidgetProvider
import com.example.widget.PanchangWidgetProvider
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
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
import java.time.LocalDate
import java.time.YearMonth

sealed interface UiState<out T> {
    data object Loading : UiState<Nothing>
    data class Success<T>(val data: T) : UiState<T>
    data class Error(val message: String) : UiState<Nothing>
}

/**
 * Supports both guest (local DataStore) and authenticated Google Sign-In (Firestore cloud sync)
 * modes. Firestore is NEVER accessed when [currentUserId] is null.
 */
class PanchangViewModel(
    private val repository: PanchangFirestoreRepository?,
    private val localPrefs: LocalPrefsStore,
    private val updateChecker: UpdateChecker,
    private val appContext: Context,
    private val currentUserId: String?,
    private val initialDisplayName: String
) : ViewModel() {

    val isSignedIn: Boolean = !currentUserId.isNullOrBlank() && repository != null

    private val _selectedDate = MutableStateFlow(LocalDate.now())
    val selectedDate: StateFlow<LocalDate> = _selectedDate.asStateFlow()

    private val _visibleMonth = MutableStateFlow(YearMonth.now())
    val visibleMonth: StateFlow<YearMonth> = _visibleMonth.asStateFlow()

    private val _selectedRashifalRashi = MutableStateFlow<Rashi?>(null)

    private val _updateState = MutableStateFlow<UpdateCheckResult>(UpdateCheckResult.Idle)
    val updateState: StateFlow<UpdateCheckResult> = _updateState.asStateFlow()

    private val _messages = MutableSharedFlow<String>(extraBufferCapacity = 4)
    val messages = _messages.asSharedFlow()

    val preferencesState: StateFlow<UiState<UserPreferences?>> =
        if (isSignedIn && repository != null && currentUserId != null) {
            repository.observeUserPreferences(currentUserId)
                .map<UserPreferences?, UiState<UserPreferences?>> { UiState.Success(it) }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val rootError = firestoreError ?: error
                    Log.w(TAG, "Error observing preferences", rootError)
                    emit(UiState.Error(rootError.message ?: "Unable to load preferences"))
                }
        } else {
            localPrefs.localUserPreferences
                .map<UserPreferences, UiState<UserPreferences?>> { UiState.Success(it) }
                .catch { emit(UiState.Success(UserPreferences(userId = "guest"))) }
        }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS),
            initialValue = UiState.Loading
        )

    val savedMuhuratsState: StateFlow<UiState<List<SavedMuhurat>>> =
        if (isSignedIn && repository != null && currentUserId != null) {
            repository.observeSavedMuhurats(currentUserId)
                .map<List<SavedMuhurat>, UiState<List<SavedMuhurat>>> { UiState.Success(it) }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val rootError = firestoreError ?: error
                    Log.w(TAG, "Error observing saved muhurats", rootError)
                    emit(UiState.Error(rootError.message ?: "Unable to load saved muhurats"))
                }
        } else {
            localPrefs.localSavedMuhurats
                .map<List<SavedMuhurat>, UiState<List<SavedMuhurat>>> { UiState.Success(it) }
                .catch { emit(UiState.Success(emptyList())) }
        }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS),
            initialValue = UiState.Loading
        )

    val vratEntriesState: StateFlow<UiState<List<VratEntry>>> =
        if (isSignedIn && repository != null && currentUserId != null) {
            repository.observeVratEntries(currentUserId)
                .map<List<VratEntry>, UiState<List<VratEntry>>> { UiState.Success(it) }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val rootError = firestoreError ?: error
                    Log.w(TAG, "Error observing vrat entries", rootError)
                    emit(UiState.Error(rootError.message ?: "Unable to load vrat entries"))
                }
        } else {
            localPrefs.localVratEntries
                .map<List<VratEntry>, UiState<List<VratEntry>>> { UiState.Success(it) }
                .catch { emit(UiState.Success(emptyList())) }
        }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS),
            initialValue = UiState.Loading
        )

    val activePrefs: StateFlow<UserPreferences> = preferencesState
        .map { state ->
            (state as? UiState.Success)?.data ?: UserPreferences(
                userId = currentUserId ?: "guest",
                displayName = initialDisplayName
            )
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS),
            initialValue = UserPreferences(
                userId = currentUserId ?: "guest",
                displayName = initialDisplayName
            )
        )

    val dailyPanchang: StateFlow<DailyPanchang> = combine(
        _selectedDate,
        activePrefs
    ) { date, prefs ->
        val city = CityLocation.findByName(prefs.selectedCity)
        val system = CalendarSystem.entries.firstOrNull { it.name == prefs.calendarSystem }
            ?: CalendarSystem.PURNIMANTA
        PanchangCalculator.calculate(date, city, system)
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS),
        initialValue = PanchangCalculator.calculate(LocalDate.now())
    )

    val todayPanchang: StateFlow<DailyPanchang> = activePrefs.map { prefs ->
        val city = CityLocation.findByName(prefs.selectedCity)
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
        activePrefs
    ) { ym, prefs ->
        val city = CityLocation.findByName(prefs.selectedCity)
        val system = CalendarSystem.entries.firstOrNull { it.name == prefs.calendarSystem }
            ?: CalendarSystem.PURNIMANTA
        PanchangCalculator.getFestivalsForMonth(ym.year, ym.monthValue, city, system)
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS),
        initialValue = emptyList()
    )

    init {
        if (isSignedIn && repository != null) {
            viewModelScope.launch {
                repository.ensureDefaultPreferences(initialDisplayName)
            }
        }
        viewModelScope.launch {
            activePrefs.collect { prefs ->
                val rashi = Rashi.fromCode(prefs.selectedRashi)
                val city = CityLocation.findByName(prefs.selectedCity)
                if (isSignedIn) {
                    localPrefs.cacheNotificationSettings(
                        enabled = prefs.dailyNotificationsEnabled,
                        hour = prefs.notificationHour.toInt(),
                        minute = prefs.notificationMinute.toInt(),
                        rashi = rashi,
                        city = city
                    )
                    localPrefs.setAutoUpdateEnabled(prefs.autoUpdateCheckEnabled)
                }
                NotificationHelper.scheduleDailyReminder(
                    context = appContext,
                    enabled = prefs.dailyNotificationsEnabled,
                    hour = prefs.notificationHour.toInt(),
                    minute = prefs.notificationMinute.toInt()
                )
                PanchangWidgetProvider.refreshAll(appContext)
                CurrentSlotWidgetProvider.refreshAll(appContext)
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
            val uid = currentUserId
            if (isSignedIn && repository != null && uid != null) {
                repository.updatePreferences(uid, selectedRashi = rashi)
                    .onSuccess { _messages.tryEmit("Default Rashi synced: ${rashi.sanskritName}") }
                    .onFailure { _messages.tryEmit("Saved locally. Cloud sync unavailable.") }
            } else {
                _messages.tryEmit("Default Rashi saved: ${rashi.sanskritName}")
            }
        }
    }

    fun updateCity(city: CityLocation) {
        viewModelScope.launch {
            localPrefs.setLocalCity(city)
            PanchangWidgetProvider.refreshAll(appContext)
            val uid = currentUserId
            if (isSignedIn && repository != null && uid != null) {
                repository.updatePreferences(uid, selectedCity = city)
                    .onSuccess { _messages.tryEmit("Location updated to ${city.name}") }
                    .onFailure { _messages.tryEmit("Updated locally to ${city.name}.") }
            } else {
                _messages.tryEmit("Location updated to ${city.name}")
            }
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

    val jaapTotalCount: StateFlow<Int> = localPrefs.jaapTotalCount
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), 0)

    val jaapCompletedMalas: StateFlow<Int> = localPrefs.jaapCompletedMalas
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), 0)

    val selectedMantraId: StateFlow<String> = localPrefs.selectedMantraId
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), "om_namah_shivaya")

    val adsEnabled: StateFlow<Boolean> = localPrefs.adsEnabled
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), true)

    val consentDecided: StateFlow<Boolean> = localPrefs.consentDecided
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), true)

    val birthNakshatraIndex: StateFlow<Int> = localPrefs.birthNakshatraIndex
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), 0)

    val jaapTarget: StateFlow<Int> = localPrefs.jaapTarget
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), 108)

    val jaapStreakDays: StateFlow<Int> = localPrefs.jaapStreakDays
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), 0)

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
        }
    }

    fun resetJaapCurrent() {
        viewModelScope.launch {
            localPrefs.resetJaapCurrent()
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
        val city = CityLocation.findByName(prefs.selectedCity)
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
            val uid = currentUserId
            if (isSignedIn && repository != null && uid != null) {
                repository.updatePreferences(uid, calendarSystem = system)
                    .onSuccess { _messages.tryEmit("Calendar system: ${system.label}") }
                    .onFailure { _messages.tryEmit("Saved locally: ${system.label}") }
            } else {
                _messages.tryEmit("Calendar system: ${system.label}")
            }
        }
    }

    fun updateNotificationSettings(enabled: Boolean, hour: Int, minute: Int) {
        viewModelScope.launch {
            localPrefs.setLocalNotificationSettings(enabled, hour, minute)
            NotificationHelper.scheduleDailyReminder(appContext, enabled, hour, minute)
            val uid = currentUserId
            if (isSignedIn && repository != null && uid != null) {
                repository.updatePreferences(
                    userId = uid,
                    dailyNotificationsEnabled = enabled,
                    notificationHour = hour,
                    notificationMinute = minute
                )
            }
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
            city = CityLocation.findByName(prefs.selectedCity)
        )
        _messages.tryEmit("Daily Panchang notification dispatched.")
    }

    fun setAutoUpdateEnabled(enabled: Boolean) {
        viewModelScope.launch {
            localPrefs.setAutoUpdateEnabled(enabled)
            val uid = currentUserId
            if (isSignedIn && repository != null && uid != null) {
                repository.updatePreferences(uid, autoUpdateCheckEnabled = enabled)
            }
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
            val uid = currentUserId
            if (isSignedIn && repository != null && uid != null) {
                repository.saveMuhurat(
                    userId = uid,
                    dateIso = dateIso,
                    title = title,
                    category = category,
                    timingWindow = timingWindow,
                    tithiName = tithiName,
                    nakshatraName = nakshatraName,
                    note = note,
                    reminderEnabled = reminderEnabled
                ).onSuccess {
                    _messages.tryEmit("Saved \"$title\" to cloud Panchang")
                }.onFailure {
                    _messages.tryEmit(it.message ?: "Failed to save muhurat")
                }
            } else {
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
    }

    fun deleteMuhurat(muhuratId: String) {
        viewModelScope.launch {
            val uid = currentUserId
            if (isSignedIn && repository != null && uid != null) {
                repository.deleteMuhurat(uid, muhuratId)
                    .onSuccess { _messages.tryEmit("Bookmark removed") }
                    .onFailure { _messages.tryEmit("Failed to remove bookmark") }
            } else {
                localPrefs.deleteLocalMuhurat(muhuratId)
                _messages.tryEmit("Bookmark removed")
            }
        }
    }

    fun addVratEntry(dateIso: String, title: String, sankalpa: String) {
        viewModelScope.launch {
            val uid = currentUserId
            if (isSignedIn && repository != null && uid != null) {
                repository.addVratEntry(uid, dateIso, title, sankalpa)
                    .onSuccess { _messages.tryEmit("Sankalpa synced") }
                    .onFailure { _messages.tryEmit(it.message ?: "Could not save Sankalpa") }
            } else {
                localPrefs.addLocalVratEntry(dateIso, title, sankalpa)
                _messages.tryEmit("Sankalpa saved on this device")
            }
        }
    }

    fun toggleVratEntry(entryId: String, completed: Boolean) {
        viewModelScope.launch {
            val uid = currentUserId
            if (isSignedIn && repository != null && uid != null) {
                repository.toggleVratCompleted(uid, entryId, completed)
            } else {
                localPrefs.toggleLocalVratCompleted(entryId, completed)
            }
        }
    }

    fun deleteVratEntry(entryId: String) {
        viewModelScope.launch {
            val uid = currentUserId
            if (isSignedIn && repository != null && uid != null) {
                repository.deleteVratEntry(uid, entryId)
            } else {
                localPrefs.deleteLocalVratEntry(entryId)
            }
        }
    }

    suspend fun deleteAllCloudData(): Result<Unit> {
        NotificationHelper.scheduleDailyReminder(appContext, false, 7, 0)
        val uid = currentUserId
        return if (isSignedIn && repository != null && uid != null) {
            repository.deleteAllUserData(uid)
        } else {
            Result.success(Unit)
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
