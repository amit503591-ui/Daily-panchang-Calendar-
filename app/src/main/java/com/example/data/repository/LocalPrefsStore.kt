package com.example.data.repository

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.data.model.AppLanguage
import com.example.data.model.CalendarSystem
import com.example.data.model.CityLocation
import com.example.data.model.CustomReminder
import com.example.data.model.FamilyProfile
import com.example.data.model.FestivalReminderType
import com.example.data.model.JaapCampaign
import com.example.data.model.MuhuratCategory
import com.example.data.model.PitruTithiEntry
import com.example.data.model.Rashi
import com.example.data.model.SavedMuhurat
import com.example.data.model.TempleDefaultChecklist
import com.example.data.model.TempleTripChecklistItem
import com.example.data.model.TempleVisitLog
import com.example.data.model.TodaySectionKey
import com.example.data.model.UserPreferences
import com.example.data.model.VratEntry
import com.example.data.model.YatraCircuit
import com.example.ui.theme.AppColorTheme
import com.example.ui.theme.ThemeMode
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import org.json.JSONArray
import org.json.JSONObject
import java.util.UUID

private val Context.panchangDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "surya_panchang_local_prefs"
)

data class CachedNotificationSettings(
    val enabled: Boolean = true,
    val hour: Int = 7,
    val minute: Int = 0,
    val rashiCode: String = Rashi.MESHA.code,
    val cityName: String = CityLocation.DEFAULT.name
)

data class SmartAlertsConfig(
    val quietHoursEnabled: Boolean = false,
    val quietStartHour: Int = 22,
    val quietEndHour: Int = 6,
    val eveAlertEnabled: Boolean = true,
    val paranaAlertEnabled: Boolean = true
)

class LocalPrefsStore(private val context: Context) {

    private val keyNotifEnabled = booleanPreferencesKey("notif_enabled")
    private val keyNotifHour = intPreferencesKey("notif_hour")
    private val keyNotifMinute = intPreferencesKey("notif_minute")
    private val keyRashi = stringPreferencesKey("rashi_code")
    private val keyCity = stringPreferencesKey("city_name")
    private val keyCalendarSystem = stringPreferencesKey("calendar_system")
    private val keyLastUpdateCheck = longPreferencesKey("last_update_check_ms")
    private val keyAutoUpdate = booleanPreferencesKey("auto_update_enabled")
    private val keyThemeMode = stringPreferencesKey("theme_mode")
    private val keyColorTheme = stringPreferencesKey("color_theme")
    private val keyGithubRepo = stringPreferencesKey("github_repo_slug")
    private val keyLocalMuhurats = stringPreferencesKey("local_saved_muhurats_json")
    private val keyLocalVrats = stringPreferencesKey("local_vrat_entries_json")
    private val keyAppLanguage = stringPreferencesKey("app_language")
    private val keyFavTemples = stringPreferencesKey("favorite_temples_json")
    private val keyTempleChecklists = stringPreferencesKey("temple_checklists_json")
    private val keyFestivalReminders = stringPreferencesKey("festival_reminders_json")
    private val keyCustomReminders = stringPreferencesKey("custom_reminders_json")
    private val keyJaapCount = intPreferencesKey("jaap_total_count")
    private val keyJaapMalas = intPreferencesKey("jaap_completed_malas")
    private val keyJaapMantra = stringPreferencesKey("jaap_mantra_id")
    private val keyAdsEnabled = booleanPreferencesKey("ads_enabled")
    private val keyConsentDecided = booleanPreferencesKey("gdpr_consent_decided")
    private val keyBirthNakshatra = intPreferencesKey("birth_nakshatra_index")
    private val keyJaapTarget = intPreferencesKey("jaap_sankalpa_target")
    private val keyJaapStreak = intPreferencesKey("jaap_streak_days")
    private val keyLastJaapDate = stringPreferencesKey("jaap_last_date_iso")
    private val keyFamilyProfiles = stringPreferencesKey("family_profiles_json")
    private val keyActiveProfileId = stringPreferencesKey("active_family_profile_id")
    private val keyTempleVisits = stringPreferencesKey("temple_visits_json")
    private val keyRamayanPlanDays = intPreferencesKey("ramayan_plan_days")
    private val keyRamayanDoneDays = stringPreferencesKey("ramayan_done_days_json")
    private val keySunderkandPlanDays = intPreferencesKey("sunderkand_plan_days")
    private val keySunderkandDoneDays = stringPreferencesKey("sunderkand_done_days_json")
    private val keyDevanagariNumerals = booleanPreferencesKey("use_devanagari_numerals")
    private val keyTodaySectionOrder = stringPreferencesKey("today_section_order_json")
    private val keyGitaPlanDays = intPreferencesKey("gita_plan_days")
    private val keyGitaDoneDays = stringPreferencesKey("gita_done_days_json")
    private val keyGitaBookmarks = stringPreferencesKey("gita_bookmarks_json")
    private val keySadhanaLog = stringPreferencesKey("sadhana_activity_log_json")
    private val keyPujaChecklistChecked = stringPreferencesKey("puja_checklist_checked_json")
    private val keyYatraCircuits = stringPreferencesKey("yatra_circuits_json")
    private val keyAppLockEnabled = booleanPreferencesKey("app_lock_enabled")
    private val keyPitruTithis = stringPreferencesKey("pitru_tithis_json")
    private val keyJaapCampaigns = stringPreferencesKey("jaap_campaigns_json")
    private val keyNityaKarmaDate = stringPreferencesKey("nitya_karma_date_iso")
    private val keyNityaKarmaDone = stringPreferencesKey("nitya_karma_done_json")
    private val keySecondaryCity = stringPreferencesKey("secondary_city_name")
    private val keyMasteredFlashcards = stringPreferencesKey("mastered_flashcards_json")
    private val keyVerseNotes = stringPreferencesKey("verse_notes_json")
    private val keyQuietHoursEnabled = booleanPreferencesKey("smart_quiet_hours_enabled")
    private val keyQuietStartHour = intPreferencesKey("smart_quiet_start_hour")
    private val keyQuietEndHour = intPreferencesKey("smart_quiet_end_hour")
    private val keyEveAlertEnabled = booleanPreferencesKey("smart_eve_alert_enabled")
    private val keyParanaAlertEnabled = booleanPreferencesKey("smart_parana_alert_enabled")
    private val keyCustomCityOverride = stringPreferencesKey("custom_city_override_json")

    val lastUpdateCheckMs: Flow<Long> = context.panchangDataStore.data.map { prefs ->
        prefs[keyLastUpdateCheck] ?: 0L
    }

    val autoUpdateEnabled: Flow<Boolean> = context.panchangDataStore.data.map { prefs ->
        prefs[keyAutoUpdate] ?: true
    }

    val themeMode: Flow<ThemeMode> = context.panchangDataStore.data.map { prefs ->
        ThemeMode.fromCode(prefs[keyThemeMode])
    }

    val colorTheme: Flow<AppColorTheme> = context.panchangDataStore.data.map { prefs ->
        AppColorTheme.fromCode(prefs[keyColorTheme])
    }

    val githubRepoSlug: Flow<String> = context.panchangDataStore.data.map { prefs ->
        prefs[keyGithubRepo].orEmpty()
    }

    val localUserPreferences: Flow<UserPreferences> = context.panchangDataStore.data.map { prefs ->
        UserPreferences(
            userId = "guest",
            displayName = "",
            selectedRashi = prefs[keyRashi] ?: Rashi.MESHA.code,
            selectedCity = prefs[keyCity] ?: CityLocation.DEFAULT.name,
            calendarSystem = prefs[keyCalendarSystem] ?: CalendarSystem.PURNIMANTA.name,
            dailyNotificationsEnabled = prefs[keyNotifEnabled] ?: true,
            notificationHour = (prefs[keyNotifHour] ?: 7).toLong(),
            notificationMinute = (prefs[keyNotifMinute] ?: 0).toLong(),
            autoUpdateCheckEnabled = prefs[keyAutoUpdate] ?: true
        )
    }

    val localSavedMuhurats: Flow<List<SavedMuhurat>> = context.panchangDataStore.data.map { prefs ->
        decodeMuhurats(prefs[keyLocalMuhurats].orEmpty())
    }

    val localVratEntries: Flow<List<VratEntry>> = context.panchangDataStore.data.map { prefs ->
        decodeVrats(prefs[keyLocalVrats].orEmpty())
    }

    val appLanguage: Flow<AppLanguage> = context.panchangDataStore.data.map { prefs ->
        AppLanguage.fromCode(prefs[keyAppLanguage])
    }

    val favoriteTempleIds: Flow<Set<String>> = context.panchangDataStore.data.map { prefs ->
        decodeStringSet(prefs[keyFavTemples].orEmpty())
    }

    val templeChecklists: Flow<Map<String, List<TempleTripChecklistItem>>> = context.panchangDataStore.data.map { prefs ->
        decodeChecklists(prefs[keyTempleChecklists].orEmpty())
    }

    val enabledFestivalReminders: Flow<Set<String>> = context.panchangDataStore.data.map { prefs ->
        val raw = prefs[keyFestivalReminders]
        if (raw.isNullOrBlank()) {
            setOf(FestivalReminderType.EKADASHI.name, FestivalReminderType.PURNIMA.name)
        } else {
            decodeStringSet(raw)
        }
    }

    val customReminders: Flow<List<CustomReminder>> = context.panchangDataStore.data.map { prefs ->
        decodeReminders(prefs[keyCustomReminders].orEmpty())
    }

    val jaapTotalCount: Flow<Int> = context.panchangDataStore.data.map { prefs ->
        prefs[keyJaapCount] ?: 0
    }

    val jaapCompletedMalas: Flow<Int> = context.panchangDataStore.data.map { prefs ->
        prefs[keyJaapMalas] ?: 0
    }

    val selectedMantraId: Flow<String> = context.panchangDataStore.data.map { prefs ->
        prefs[keyJaapMantra] ?: "om_namah_shivaya"
    }

    val adsEnabled: Flow<Boolean> = context.panchangDataStore.data.map { prefs ->
        prefs[keyAdsEnabled] ?: false
    }

    val consentDecided: Flow<Boolean> = context.panchangDataStore.data.map { prefs ->
        prefs[keyConsentDecided] ?: false
    }

    val birthNakshatraIndex: Flow<Int> = context.panchangDataStore.data.map { prefs ->
        prefs[keyBirthNakshatra] ?: 0
    }

    val jaapTarget: Flow<Int> = context.panchangDataStore.data.map { prefs ->
        prefs[keyJaapTarget] ?: 108
    }

    val jaapStreakDays: Flow<Int> = context.panchangDataStore.data.map { prefs ->
        prefs[keyJaapStreak] ?: 0
    }

    val familyProfiles: Flow<List<FamilyProfile>> = context.panchangDataStore.data.map { prefs ->
        decodeFamilyProfiles(prefs[keyFamilyProfiles].orEmpty())
    }

    val activeProfileId: Flow<String> = context.panchangDataStore.data.map { prefs ->
        prefs[keyActiveProfileId].orEmpty()
    }

    val templeVisits: Flow<List<TempleVisitLog>> = context.panchangDataStore.data.map { prefs ->
        decodeTempleVisits(prefs[keyTempleVisits].orEmpty())
    }

    val ramayanPlanDays: Flow<Int> = context.panchangDataStore.data.map { prefs ->
        prefs[keyRamayanPlanDays] ?: 9
    }

    val ramayanCompletedDays: Flow<Set<Int>> = context.panchangDataStore.data.map { prefs ->
        decodeIntSet(prefs[keyRamayanDoneDays].orEmpty())
    }

    val sunderkandPlanDays: Flow<Int> = context.panchangDataStore.data.map { prefs ->
        prefs[keySunderkandPlanDays] ?: 1
    }

    val sunderkandCompletedDays: Flow<Set<Int>> = context.panchangDataStore.data.map { prefs ->
        decodeIntSet(prefs[keySunderkandDoneDays].orEmpty())
    }

    val useDevanagariNumerals: Flow<Boolean> = context.panchangDataStore.data.map { prefs ->
        prefs[keyDevanagariNumerals] ?: false
    }

    val todaySectionOrder: Flow<List<TodaySectionKey>> = context.panchangDataStore.data.map { prefs ->
        val raw = prefs[keyTodaySectionOrder].orEmpty()
        decodeSectionOrder(raw)
    }

    val gitaPlanDays: Flow<Int> = context.panchangDataStore.data.map { prefs ->
        prefs[keyGitaPlanDays] ?: 18
    }

    val gitaCompletedDays: Flow<Set<Int>> = context.panchangDataStore.data.map { prefs ->
        decodeIntSet(prefs[keyGitaDoneDays].orEmpty())
    }

    val gitaBookmarks: Flow<Set<Int>> = context.panchangDataStore.data.map { prefs ->
        decodeIntSet(prefs[keyGitaBookmarks].orEmpty())
    }

    /** Entries encoded as ISO_DATE:type (e.g. "2026-12-22:jaap", ":reading", ":vrat"). */
    val sadhanaActivityLog: Flow<Set<String>> = context.panchangDataStore.data.map { prefs ->
        decodeStringSet(prefs[keySadhanaLog].orEmpty())
    }

    val pujaChecklistChecked: Flow<Map<String, Set<String>>> = context.panchangDataStore.data.map { prefs ->
        decodeStringSetMap(prefs[keyPujaChecklistChecked].orEmpty())
    }

    val yatraCircuits: Flow<List<YatraCircuit>> = context.panchangDataStore.data.map { prefs ->
        decodeYatraCircuits(prefs[keyYatraCircuits].orEmpty())
    }

    val appLockEnabled: Flow<Boolean> = context.panchangDataStore.data.map { prefs ->
        prefs[keyAppLockEnabled] ?: false
    }

    val pitruTithis: Flow<List<PitruTithiEntry>> = context.panchangDataStore.data.map { prefs ->
        decodePitruTithis(prefs[keyPitruTithis].orEmpty())
    }

    val jaapCampaigns: Flow<List<JaapCampaign>> = context.panchangDataStore.data.map { prefs ->
        decodeJaapCampaigns(prefs[keyJaapCampaigns].orEmpty())
    }

    val nityaKarmaDoneToday: Flow<Set<String>> = context.panchangDataStore.data.map { prefs ->
        val todayIso = java.time.LocalDate.now().toString()
        if (prefs[keyNityaKarmaDate] == todayIso) decodeStringSet(prefs[keyNityaKarmaDone].orEmpty())
        else emptySet()
    }

    val secondaryCityName: Flow<String> = context.panchangDataStore.data.map { prefs ->
        prefs[keySecondaryCity] ?: "New Delhi"
    }

    val masteredFlashcards: Flow<Set<String>> = context.panchangDataStore.data.map { prefs ->
        decodeStringSet(prefs[keyMasteredFlashcards].orEmpty())
    }

    val verseNotes: Flow<Map<String, String>> = context.panchangDataStore.data.map { prefs ->
        decodeStringMap(prefs[keyVerseNotes].orEmpty())
    }

    val smartAlertsConfig: Flow<SmartAlertsConfig> = context.panchangDataStore.data.map { prefs ->
        SmartAlertsConfig(
            quietHoursEnabled = prefs[keyQuietHoursEnabled] ?: false,
            quietStartHour = (prefs[keyQuietStartHour] ?: 22).coerceIn(0, 23),
            quietEndHour = (prefs[keyQuietEndHour] ?: 6).coerceIn(0, 23),
            eveAlertEnabled = prefs[keyEveAlertEnabled] ?: true,
            paranaAlertEnabled = prefs[keyParanaAlertEnabled] ?: true
        )
    }

    val customCityOverride: Flow<CityLocation?> = context.panchangDataStore.data.map { prefs ->
        decodeCityOverride(prefs[keyCustomCityOverride].orEmpty())
    }

    suspend fun cacheNotificationSettings(
        enabled: Boolean,
        hour: Int,
        minute: Int,
        rashi: Rashi,
        city: CityLocation
    ) {
        context.panchangDataStore.edit { prefs ->
            prefs[keyNotifEnabled] = enabled
            prefs[keyNotifHour] = hour.coerceIn(0, 23)
            prefs[keyNotifMinute] = minute.coerceIn(0, 59)
            prefs[keyRashi] = rashi.code
            prefs[keyCity] = city.name
        }
    }

    suspend fun setLocalRashi(rashi: Rashi) {
        context.panchangDataStore.edit { prefs ->
            prefs[keyRashi] = rashi.code
        }
    }

    suspend fun setLocalCity(city: CityLocation) {
        context.panchangDataStore.edit { prefs ->
            prefs[keyCity] = city.name.take(80)
            prefs.remove(keyCustomCityOverride)
        }
    }

    suspend fun setGlobalOrCustomCity(city: CityLocation) {
        context.panchangDataStore.edit { prefs ->
            prefs[keyCity] = city.name.take(80)
            prefs[keyCustomCityOverride] = encodeCityOverride(city)
        }
    }

    suspend fun setLocalCalendarSystem(system: CalendarSystem) {
        context.panchangDataStore.edit { prefs ->
            prefs[keyCalendarSystem] = system.name
        }
    }

    suspend fun setLocalNotificationSettings(enabled: Boolean, hour: Int, minute: Int) {
        context.panchangDataStore.edit { prefs ->
            prefs[keyNotifEnabled] = enabled
            prefs[keyNotifHour] = hour.coerceIn(0, 23)
            prefs[keyNotifMinute] = minute.coerceIn(0, 59)
        }
    }

    suspend fun saveLocalMuhurat(
        dateIso: String,
        title: String,
        category: MuhuratCategory,
        timingWindow: String,
        tithiName: String,
        nakshatraName: String,
        note: String,
        reminderEnabled: Boolean
    ) {
        val entry = SavedMuhurat(
            id = UUID.randomUUID().toString(),
            userId = "guest",
            dateIso = dateIso,
            title = title.trim().take(120),
            category = category.name,
            timingWindow = timingWindow.trim().take(60),
            tithiName = tithiName.trim().take(80),
            nakshatraName = nakshatraName.trim().take(80),
            note = note.trim().take(400),
            reminderEnabled = reminderEnabled
        )
        context.panchangDataStore.edit { prefs ->
            val list = decodeMuhurats(prefs[keyLocalMuhurats].orEmpty()).toMutableList()
            list.add(0, entry)
            prefs[keyLocalMuhurats] = encodeMuhurats(list.sortedByDescending { it.dateIso })
        }
    }

    suspend fun deleteLocalMuhurat(muhuratId: String) {
        context.panchangDataStore.edit { prefs ->
            val list = decodeMuhurats(prefs[keyLocalMuhurats].orEmpty())
                .filterNot { it.id == muhuratId }
            prefs[keyLocalMuhurats] = encodeMuhurats(list)
        }
    }

    suspend fun addLocalVratEntry(dateIso: String, vratTitle: String, sankalpa: String) {
        val entry = VratEntry(
            id = UUID.randomUUID().toString(),
            userId = "guest",
            dateIso = dateIso,
            vratTitle = vratTitle.trim().take(100),
            sankalpa = sankalpa.trim().take(500),
            completed = false
        )
        context.panchangDataStore.edit { prefs ->
            val list = decodeVrats(prefs[keyLocalVrats].orEmpty()).toMutableList()
            list.add(0, entry)
            prefs[keyLocalVrats] = encodeVrats(list.sortedByDescending { it.dateIso })
        }
    }

    suspend fun toggleLocalVratCompleted(entryId: String, completed: Boolean) {
        context.panchangDataStore.edit { prefs ->
            val list = decodeVrats(prefs[keyLocalVrats].orEmpty()).map { item ->
                if (item.id == entryId) item.copy(completed = completed) else item
            }
            prefs[keyLocalVrats] = encodeVrats(list)
        }
    }

    suspend fun deleteLocalVratEntry(entryId: String) {
        context.panchangDataStore.edit { prefs ->
            val list = decodeVrats(prefs[keyLocalVrats].orEmpty())
                .filterNot { it.id == entryId }
            prefs[keyLocalVrats] = encodeVrats(list)
        }
    }

    suspend fun readNotificationSettings(): CachedNotificationSettings {
        val prefs = context.panchangDataStore.data.first()
        return CachedNotificationSettings(
            enabled = prefs[keyNotifEnabled] ?: true,
            hour = prefs[keyNotifHour] ?: 7,
            minute = prefs[keyNotifMinute] ?: 0,
            rashiCode = prefs[keyRashi] ?: Rashi.MESHA.code,
            cityName = prefs[keyCity] ?: CityLocation.DEFAULT.name
        )
    }

    suspend fun setLastUpdateCheckMs(epochMs: Long) {
        context.panchangDataStore.edit { prefs ->
            prefs[keyLastUpdateCheck] = epochMs
        }
    }

    suspend fun setAutoUpdateEnabled(enabled: Boolean) {
        context.panchangDataStore.edit { prefs ->
            prefs[keyAutoUpdate] = enabled
        }
    }

    suspend fun setThemeMode(mode: ThemeMode) {
        context.panchangDataStore.edit { prefs ->
            prefs[keyThemeMode] = mode.name
        }
    }

    suspend fun setColorTheme(theme: AppColorTheme) {
        context.panchangDataStore.edit { prefs ->
            prefs[keyColorTheme] = theme.name
        }
    }

    suspend fun setGithubRepoSlug(slug: String) {
        context.panchangDataStore.edit { prefs ->
            prefs[keyGithubRepo] = slug.trim()
        }
    }

    suspend fun setAppLanguage(language: AppLanguage) {
        context.panchangDataStore.edit { prefs ->
            prefs[keyAppLanguage] = language.code
        }
    }

    suspend fun toggleFavoriteTemple(templeId: String) {
        context.panchangDataStore.edit { prefs ->
            val set = decodeStringSet(prefs[keyFavTemples].orEmpty()).toMutableSet()
            if (!set.add(templeId)) set.remove(templeId)
            prefs[keyFavTemples] = JSONArray(set.toList()).toString()
        }
    }

    suspend fun toggleChecklistItem(templeId: String, itemId: String, checked: Boolean) {
        context.panchangDataStore.edit { prefs ->
            val map = decodeChecklists(prefs[keyTempleChecklists].orEmpty()).toMutableMap()
            val list = (map[templeId] ?: TempleDefaultChecklist.defaultsFor(templeId)).map { item ->
                if (item.id == itemId) item.copy(checked = checked) else item
            }
            map[templeId] = list
            prefs[keyTempleChecklists] = encodeChecklists(map)
        }
    }

    suspend fun addChecklistItem(templeId: String, label: String) {
        val clean = label.trim().take(80)
        if (clean.isEmpty()) return
        context.panchangDataStore.edit { prefs ->
            val map = decodeChecklists(prefs[keyTempleChecklists].orEmpty()).toMutableMap()
            val list = (map[templeId] ?: TempleDefaultChecklist.defaultsFor(templeId)).toMutableList()
            list += TempleTripChecklistItem(
                id = UUID.randomUUID().toString(),
                templeId = templeId,
                label = clean,
                checked = false
            )
            map[templeId] = list
            prefs[keyTempleChecklists] = encodeChecklists(map)
        }
    }

    suspend fun toggleFestivalReminder(type: FestivalReminderType, enabled: Boolean) {
        context.panchangDataStore.edit { prefs ->
            val raw = prefs[keyFestivalReminders]
            val set = if (raw.isNullOrBlank()) {
                mutableSetOf(FestivalReminderType.EKADASHI.name, FestivalReminderType.PURNIMA.name)
            } else {
                decodeStringSet(raw).toMutableSet()
            }
            if (enabled) set.add(type.name) else set.remove(type.name)
            prefs[keyFestivalReminders] = JSONArray(set.toList()).toString()
        }
    }

    suspend fun addCustomReminder(title: String, dateIso: String, note: String, category: String): CustomReminder {
        val reminder = CustomReminder(
            id = UUID.randomUUID().toString(),
            title = title.trim().take(80),
            dateIso = dateIso,
            note = note.trim().take(200),
            category = category,
            enabled = true
        )
        context.panchangDataStore.edit { prefs ->
            val list = decodeReminders(prefs[keyCustomReminders].orEmpty()).toMutableList()
            list.add(0, reminder)
            prefs[keyCustomReminders] = encodeReminders(list.sortedBy { it.dateIso })
        }
        return reminder
    }

    suspend fun deleteCustomReminder(id: String) {
        context.panchangDataStore.edit { prefs ->
            val list = decodeReminders(prefs[keyCustomReminders].orEmpty()).filterNot { it.id == id }
            prefs[keyCustomReminders] = encodeReminders(list)
        }
    }

    suspend fun incrementJaap(goal: Int = 108) {
        val today = java.time.LocalDate.now()
        val todayIso = today.toString()
        val yesterdayIso = today.minusDays(1).toString()
        context.panchangDataStore.edit { prefs ->
            val next = (prefs[keyJaapCount] ?: 0) + 1
            prefs[keyJaapCount] = next
            if (next % goal == 0) {
                prefs[keyJaapMalas] = (prefs[keyJaapMalas] ?: 0) + 1
            }
            val lastDate = prefs[keyLastJaapDate]
            if (lastDate != todayIso) {
                val curStreak = prefs[keyJaapStreak] ?: 0
                prefs[keyJaapStreak] = if (lastDate == yesterdayIso) curStreak + 1 else 1
                prefs[keyLastJaapDate] = todayIso
            }
            val log = decodeStringSet(prefs[keySadhanaLog].orEmpty()).toMutableSet()
            log.add("$todayIso:jaap")
            prefs[keySadhanaLog] = JSONArray(log.toList().sorted().takeLast(365)).toString()
        }
    }

    suspend fun resetJaapCurrent() {
        context.panchangDataStore.edit { prefs ->
            prefs[keyJaapCount] = 0
        }
    }

    suspend fun setSelectedMantraId(id: String) {
        context.panchangDataStore.edit { prefs ->
            prefs[keyJaapMantra] = id
        }
    }

    suspend fun setAdsEnabled(enabled: Boolean) {
        context.panchangDataStore.edit { prefs ->
            prefs[keyAdsEnabled] = enabled
            // Explicit user choice in Settings should take effect immediately without waiting on consent banner.
            prefs[keyConsentDecided] = true
        }
    }

    suspend fun setConsentChoice(acceptedAds: Boolean) {
        context.panchangDataStore.edit { prefs ->
            prefs[keyConsentDecided] = true
            prefs[keyAdsEnabled] = acceptedAds
        }
    }

    suspend fun resetConsent() {
        context.panchangDataStore.edit { prefs ->
            prefs[keyConsentDecided] = false
        }
    }

    suspend fun setBirthNakshatraIndex(index: Int) {
        context.panchangDataStore.edit { prefs ->
            prefs[keyBirthNakshatra] = index.coerceIn(0, 26)
        }
    }

    suspend fun setJaapTarget(target: Int) {
        context.panchangDataStore.edit { prefs ->
            prefs[keyJaapTarget] = target.coerceIn(108, 1_000_000)
        }
    }

    suspend fun addFamilyProfile(profile: FamilyProfile) {
        context.panchangDataStore.edit { prefs ->
            val list = decodeFamilyProfiles(prefs[keyFamilyProfiles].orEmpty())
                .filterNot { it.id == profile.id }
                .toMutableList()
            list.add(0, profile.copy(name = profile.name.trim().take(60), relation = profile.relation.trim().take(40)))
            prefs[keyFamilyProfiles] = encodeFamilyProfiles(list)
        }
    }

    suspend fun deleteFamilyProfile(id: String) {
        context.panchangDataStore.edit { prefs ->
            val list = decodeFamilyProfiles(prefs[keyFamilyProfiles].orEmpty()).filterNot { it.id == id }
            prefs[keyFamilyProfiles] = encodeFamilyProfiles(list)
            if (prefs[keyActiveProfileId] == id) prefs[keyActiveProfileId] = ""
        }
    }

    suspend fun setActiveProfileId(id: String) {
        context.panchangDataStore.edit { prefs ->
            prefs[keyActiveProfileId] = id
        }
    }

    suspend fun upsertTempleVisit(log: TempleVisitLog) {
        context.panchangDataStore.edit { prefs ->
            val list = decodeTempleVisits(prefs[keyTempleVisits].orEmpty())
                .filterNot { it.templeId == log.templeId && it.id == log.id }
                .toMutableList()
            list.add(0, log.copy(notes = log.notes.trim().take(600)))
            prefs[keyTempleVisits] = encodeTempleVisits(list.sortedByDescending { it.visitedDateIso })
        }
    }

    suspend fun deleteTempleVisit(id: String) {
        context.panchangDataStore.edit { prefs ->
            val list = decodeTempleVisits(prefs[keyTempleVisits].orEmpty()).filterNot { it.id == id }
            prefs[keyTempleVisits] = encodeTempleVisits(list)
        }
    }

    suspend fun setRamayanPlanDays(days: Int) {
        val safe = if (days in listOf(1, 7, 9, 30)) days else 9
        context.panchangDataStore.edit { prefs ->
            if ((prefs[keyRamayanPlanDays] ?: 9) != safe) {
                prefs[keyRamayanPlanDays] = safe
                prefs[keyRamayanDoneDays] = "[]"
            }
        }
    }

    suspend fun toggleRamayanDayDone(day: Int) {
        val todayIso = java.time.LocalDate.now().toString()
        context.panchangDataStore.edit { prefs ->
            val set = decodeIntSet(prefs[keyRamayanDoneDays].orEmpty()).toMutableSet()
            val added = set.add(day)
            if (!added) set.remove(day)
            prefs[keyRamayanDoneDays] = JSONArray(set.sorted()).toString()
            if (added) {
                val log = decodeStringSet(prefs[keySadhanaLog].orEmpty()).toMutableSet()
                log.add("$todayIso:reading")
                prefs[keySadhanaLog] = JSONArray(log.toList().sorted().takeLast(365)).toString()
            }
        }
    }

    suspend fun setSunderkandPlanDays(days: Int) {
        val safe = if (days in listOf(1, 7, 9, 30)) days else 1
        context.panchangDataStore.edit { prefs ->
            if ((prefs[keySunderkandPlanDays] ?: 1) != safe) {
                prefs[keySunderkandPlanDays] = safe
                prefs[keySunderkandDoneDays] = "[]"
            }
        }
    }

    suspend fun toggleSunderkandDayDone(day: Int) {
        val todayIso = java.time.LocalDate.now().toString()
        context.panchangDataStore.edit { prefs ->
            val set = decodeIntSet(prefs[keySunderkandDoneDays].orEmpty()).toMutableSet()
            val added = set.add(day)
            if (!added) set.remove(day)
            prefs[keySunderkandDoneDays] = JSONArray(set.sorted()).toString()
            if (added) {
                val log = decodeStringSet(prefs[keySadhanaLog].orEmpty()).toMutableSet()
                log.add("$todayIso:reading")
                prefs[keySadhanaLog] = JSONArray(log.toList().sorted().takeLast(365)).toString()
            }
        }
    }

    suspend fun setGitaPlanDays(days: Int) {
        val safe = if (days in listOf(1, 7, 18, 30)) days else 18
        context.panchangDataStore.edit { prefs ->
            if ((prefs[keyGitaPlanDays] ?: 18) != safe) {
                prefs[keyGitaPlanDays] = safe
                prefs[keyGitaDoneDays] = "[]"
            }
        }
    }

    suspend fun toggleGitaDayDone(day: Int) {
        val todayIso = java.time.LocalDate.now().toString()
        context.panchangDataStore.edit { prefs ->
            val set = decodeIntSet(prefs[keyGitaDoneDays].orEmpty()).toMutableSet()
            val added = set.add(day)
            if (!added) set.remove(day)
            prefs[keyGitaDoneDays] = JSONArray(set.sorted()).toString()
            if (added) {
                val log = decodeStringSet(prefs[keySadhanaLog].orEmpty()).toMutableSet()
                log.add("$todayIso:reading")
                prefs[keySadhanaLog] = JSONArray(log.toList().sorted().takeLast(365)).toString()
            }
        }
    }

    suspend fun toggleGitaBookmark(chapterNumber: Int) {
        context.panchangDataStore.edit { prefs ->
            val set = decodeIntSet(prefs[keyGitaBookmarks].orEmpty()).toMutableSet()
            if (!set.add(chapterNumber)) set.remove(chapterNumber)
            prefs[keyGitaBookmarks] = JSONArray(set.sorted()).toString()
        }
    }

    suspend fun logSadhanaActivity(type: String, dateIso: String = java.time.LocalDate.now().toString()) {
        val safeType = type.trim().lowercase().take(16)
        if (safeType.isBlank()) return
        context.panchangDataStore.edit { prefs ->
            val log = decodeStringSet(prefs[keySadhanaLog].orEmpty()).toMutableSet()
            val entry = "$dateIso:$safeType"
            if (!log.add(entry)) log.remove(entry)
            prefs[keySadhanaLog] = JSONArray(log.toList().sorted().takeLast(365)).toString()
        }
    }

    suspend fun togglePujaChecklistEntry(pujaId: String, itemKey: String) {
        context.panchangDataStore.edit { prefs ->
            val map = decodeStringSetMap(prefs[keyPujaChecklistChecked].orEmpty()).toMutableMap()
            val set = map[pujaId].orEmpty().toMutableSet()
            if (!set.add(itemKey)) set.remove(itemKey)
            map[pujaId] = set
            prefs[keyPujaChecklistChecked] = encodeStringSetMap(map)
        }
    }

    suspend fun resetPujaChecklist(pujaId: String) {
        context.panchangDataStore.edit { prefs ->
            val map = decodeStringSetMap(prefs[keyPujaChecklistChecked].orEmpty()).toMutableMap()
            map.remove(pujaId)
            prefs[keyPujaChecklistChecked] = encodeStringSetMap(map)
        }
    }

    suspend fun upsertYatraCircuit(circuit: YatraCircuit) {
        context.panchangDataStore.edit { prefs ->
            val list = decodeYatraCircuits(prefs[keyYatraCircuits].orEmpty())
                .filterNot { it.id == circuit.id }
                .toMutableList()
            list.add(0, circuit.copy(name = circuit.name.trim().take(80)))
            prefs[keyYatraCircuits] = encodeYatraCircuits(list)
        }
    }

    suspend fun deleteYatraCircuit(id: String) {
        context.panchangDataStore.edit { prefs ->
            val list = decodeYatraCircuits(prefs[keyYatraCircuits].orEmpty()).filterNot { it.id == id }
            prefs[keyYatraCircuits] = encodeYatraCircuits(list)
        }
    }

    suspend fun setAppLockEnabled(enabled: Boolean) {
        context.panchangDataStore.edit { prefs ->
            prefs[keyAppLockEnabled] = enabled
        }
    }

    suspend fun addPitruTithi(entry: PitruTithiEntry) {
        context.panchangDataStore.edit { prefs ->
            val list = decodePitruTithis(prefs[keyPitruTithis].orEmpty()).filterNot { it.id == entry.id }.toMutableList()
            list.add(0, entry.copy(ancestorName = entry.ancestorName.trim().take(80)))
            prefs[keyPitruTithis] = encodePitruTithis(list)
        }
    }

    suspend fun deletePitruTithi(id: String) {
        context.panchangDataStore.edit { prefs ->
            val list = decodePitruTithis(prefs[keyPitruTithis].orEmpty()).filterNot { it.id == id }
            prefs[keyPitruTithis] = encodePitruTithis(list)
        }
    }

    suspend fun upsertJaapCampaign(campaign: JaapCampaign) {
        val todayIso = java.time.LocalDate.now().toString()
        context.panchangDataStore.edit { prefs ->
            val list = decodeJaapCampaigns(prefs[keyJaapCampaigns].orEmpty()).filterNot { it.id == campaign.id }.toMutableList()
            list.add(0, campaign.copy(title = campaign.title.trim().take(80)))
            prefs[keyJaapCampaigns] = encodeJaapCampaigns(list)
            val log = decodeStringSet(prefs[keySadhanaLog].orEmpty()).toMutableSet()
            log.add("$todayIso:jaap")
            prefs[keySadhanaLog] = JSONArray(log.toList().sorted().takeLast(365)).toString()
        }
    }

    suspend fun deleteJaapCampaign(id: String) {
        context.panchangDataStore.edit { prefs ->
            val list = decodeJaapCampaigns(prefs[keyJaapCampaigns].orEmpty()).filterNot { it.id == id }
            prefs[keyJaapCampaigns] = encodeJaapCampaigns(list)
        }
    }

    suspend fun toggleNityaKarmaStep(stepId: String) {
        val todayIso = java.time.LocalDate.now().toString()
        context.panchangDataStore.edit { prefs ->
            val base = if (prefs[keyNityaKarmaDate] == todayIso) decodeStringSet(prefs[keyNityaKarmaDone].orEmpty()).toMutableSet() else mutableSetOf()
            if (!base.add(stepId)) base.remove(stepId)
            prefs[keyNityaKarmaDate] = todayIso
            prefs[keyNityaKarmaDone] = JSONArray(base.toList().sorted()).toString()
        }
    }

    suspend fun setSecondaryCityName(cityName: String) {
        context.panchangDataStore.edit { prefs ->
            prefs[keySecondaryCity] = cityName.trim().take(80)
        }
    }

    suspend fun setFlashcardMastered(cardId: String, mastered: Boolean) {
        val cleanId = cardId.trim().take(60)
        if (cleanId.isEmpty()) return
        context.panchangDataStore.edit { prefs ->
            val set = decodeStringSet(prefs[keyMasteredFlashcards].orEmpty()).toMutableSet()
            if (mastered) set.add(cleanId) else set.remove(cleanId)
            prefs[keyMasteredFlashcards] = JSONArray(set.toList().sorted()).toString()
        }
    }

    suspend fun saveVerseNote(verseId: String, note: String) {
        val cleanId = verseId.trim().take(80)
        if (cleanId.isEmpty()) return
        val cleanNote = note.trim().take(1500)
        context.panchangDataStore.edit { prefs ->
            val map = decodeStringMap(prefs[keyVerseNotes].orEmpty()).toMutableMap()
            if (cleanNote.isEmpty()) map.remove(cleanId) else map[cleanId] = cleanNote
            val obj = JSONObject()
            map.forEach { (k, v) -> obj.put(k, v) }
            prefs[keyVerseNotes] = obj.toString()
        }
    }

    suspend fun updateSmartAlerts(
        quietEnabled: Boolean,
        startHour: Int,
        endHour: Int,
        eveEnabled: Boolean,
        paranaEnabled: Boolean
    ) {
        context.panchangDataStore.edit { prefs ->
            prefs[keyQuietHoursEnabled] = quietEnabled
            prefs[keyQuietStartHour] = startHour.coerceIn(0, 23)
            prefs[keyQuietEndHour] = endHour.coerceIn(0, 23)
            prefs[keyEveAlertEnabled] = eveEnabled
            prefs[keyParanaAlertEnabled] = paranaEnabled
        }
    }

    suspend fun setUseDevanagariNumerals(enabled: Boolean) {
        context.panchangDataStore.edit { prefs ->
            prefs[keyDevanagariNumerals] = enabled
        }
    }

    suspend fun setTodaySectionOrder(order: List<TodaySectionKey>) {
        val full = (order + TodaySectionKey.entries).distinct()
        context.panchangDataStore.edit { prefs ->
            prefs[keyTodaySectionOrder] = JSONArray(full.map { it.name }).toString()
        }
    }

    suspend fun exportAllDataJson(): String {
        val p = context.panchangDataStore.data.first()
        return JSONObject().apply {
            put("app", "SuryaPanchang")
            put("schemaVersion", 2)
            put("exportedAtEpochMs", System.currentTimeMillis())
            put("rashi", p[keyRashi] ?: Rashi.MESHA.code)
            put("city", p[keyCity] ?: CityLocation.DEFAULT.name)
            put("calendarSystem", p[keyCalendarSystem] ?: CalendarSystem.PURNIMANTA.name)
            put("language", p[keyAppLanguage] ?: AppLanguage.ENGLISH.code)
            put("birthNakshatra", p[keyBirthNakshatra] ?: 0)
            put("devanagariNumerals", p[keyDevanagariNumerals] ?: false)
            put("jaapCount", p[keyJaapCount] ?: 0)
            put("jaapMalas", p[keyJaapMalas] ?: 0)
            put("jaapTarget", p[keyJaapTarget] ?: 108)
            put("jaapStreak", p[keyJaapStreak] ?: 0)
            put("ramayanPlanDays", p[keyRamayanPlanDays] ?: 9)
            put("ramayanDoneDays", p[keyRamayanDoneDays] ?: "[]")
            put("sunderkandPlanDays", p[keySunderkandPlanDays] ?: 1)
            put("sunderkandDoneDays", p[keySunderkandDoneDays] ?: "[]")
            put("muhurats", p[keyLocalMuhurats] ?: "[]")
            put("vrats", p[keyLocalVrats] ?: "[]")
            put("favTemples", p[keyFavTemples] ?: "[]")
            put("templeChecklists", p[keyTempleChecklists] ?: "{}")
            put("templeVisits", p[keyTempleVisits] ?: "[]")
            put("familyProfiles", p[keyFamilyProfiles] ?: "[]")
            put("customReminders", p[keyCustomReminders] ?: "[]")
            put("festivalReminders", p[keyFestivalReminders] ?: "[]")
            put("todaySectionOrder", p[keyTodaySectionOrder] ?: "[]")
            put("gitaPlanDays", p[keyGitaPlanDays] ?: 18)
            put("gitaDoneDays", p[keyGitaDoneDays] ?: "[]")
            put("gitaBookmarks", p[keyGitaBookmarks] ?: "[]")
            put("sadhanaLog", p[keySadhanaLog] ?: "[]")
            put("pujaChecklistChecked", p[keyPujaChecklistChecked] ?: "{}")
            put("yatraCircuits", p[keyYatraCircuits] ?: "[]")
            put("appLockEnabled", p[keyAppLockEnabled] ?: false)
            put("pitruTithis", p[keyPitruTithis] ?: "[]")
            put("jaapCampaigns", p[keyJaapCampaigns] ?: "[]")
            put("secondaryCity", p[keySecondaryCity] ?: "New Delhi")
            put("masteredFlashcards", p[keyMasteredFlashcards] ?: "[]")
            put("verseNotes", p[keyVerseNotes] ?: "{}")
            put("quietHoursEnabled", p[keyQuietHoursEnabled] ?: false)
            put("quietStartHour", p[keyQuietStartHour] ?: 22)
            put("quietEndHour", p[keyQuietEndHour] ?: 6)
            put("eveAlertEnabled", p[keyEveAlertEnabled] ?: true)
            put("paranaAlertEnabled", p[keyParanaAlertEnabled] ?: true)
            put("customCityOverride", p[keyCustomCityOverride] ?: "")
        }.toString(2)
    }

    suspend fun importAllDataJson(raw: String): Result<Int> = runCatching {
        require(raw.length <= 1_000_000) { "Backup file exceeds 1 MB limit." }
        val root = JSONObject(raw)
        require(root.optString("app") == "SuryaPanchang") { "Unrecognized backup format." }
        var restored = 0
        context.panchangDataStore.edit { p ->
            root.optString("rashi").takeIf { it.isNotBlank() }?.let { p[keyRashi] = Rashi.fromCode(it).code; restored++ }
            root.optString("city").takeIf { it.isNotBlank() }?.let { p[keyCity] = CityLocation.findByName(it).name; restored++ }
            root.optString("calendarSystem").takeIf { it.isNotBlank() }?.let { p[keyCalendarSystem] = it; restored++ }
            root.optString("language").takeIf { it.isNotBlank() }?.let { p[keyAppLanguage] = AppLanguage.fromCode(it).code; restored++ }
            if (root.has("birthNakshatra")) { p[keyBirthNakshatra] = root.optInt("birthNakshatra", 0).coerceIn(0, 26); restored++ }
            if (root.has("devanagariNumerals")) { p[keyDevanagariNumerals] = root.optBoolean("devanagariNumerals", false); restored++ }
            if (root.has("jaapCount")) { p[keyJaapCount] = root.optInt("jaapCount", 0).coerceAtLeast(0); restored++ }
            if (root.has("jaapMalas")) { p[keyJaapMalas] = root.optInt("jaapMalas", 0).coerceAtLeast(0); restored++ }
            if (root.has("jaapTarget")) { p[keyJaapTarget] = root.optInt("jaapTarget", 108).coerceIn(108, 1_000_000); restored++ }
            if (root.has("jaapStreak")) { p[keyJaapStreak] = root.optInt("jaapStreak", 0).coerceAtLeast(0); restored++ }
            if (root.has("ramayanPlanDays")) { p[keyRamayanPlanDays] = root.optInt("ramayanPlanDays", 9).takeIf { it in listOf(1, 7, 9, 30) } ?: 9; restored++ }
            root.optString("ramayanDoneDays").takeIf { it.startsWith("[") }?.let { p[keyRamayanDoneDays] = it; restored++ }
            if (root.has("sunderkandPlanDays")) { p[keySunderkandPlanDays] = root.optInt("sunderkandPlanDays", 1).takeIf { it in listOf(1, 7, 9, 30) } ?: 1; restored++ }
            root.optString("sunderkandDoneDays").takeIf { it.startsWith("[") }?.let { p[keySunderkandDoneDays] = it; restored++ }
            root.optString("muhurats").takeIf { it.startsWith("[") }?.let { p[keyLocalMuhurats] = it; restored++ }
            root.optString("vrats").takeIf { it.startsWith("[") }?.let { p[keyLocalVrats] = it; restored++ }
            root.optString("favTemples").takeIf { it.startsWith("[") }?.let { p[keyFavTemples] = it; restored++ }
            root.optString("templeChecklists").takeIf { it.startsWith("{") }?.let { p[keyTempleChecklists] = it; restored++ }
            root.optString("templeVisits").takeIf { it.startsWith("[") }?.let { p[keyTempleVisits] = it; restored++ }
            root.optString("familyProfiles").takeIf { it.startsWith("[") }?.let { p[keyFamilyProfiles] = it; restored++ }
            root.optString("customReminders").takeIf { it.startsWith("[") }?.let { p[keyCustomReminders] = it; restored++ }
            root.optString("festivalReminders").takeIf { it.startsWith("[") }?.let { p[keyFestivalReminders] = it; restored++ }
            root.optString("todaySectionOrder").takeIf { it.startsWith("[") }?.let { p[keyTodaySectionOrder] = it; restored++ }
            if (root.has("gitaPlanDays")) { p[keyGitaPlanDays] = root.optInt("gitaPlanDays", 18).takeIf { it in listOf(1, 7, 18, 30) } ?: 18; restored++ }
            root.optString("gitaDoneDays").takeIf { it.startsWith("[") }?.let { p[keyGitaDoneDays] = it; restored++ }
            root.optString("gitaBookmarks").takeIf { it.startsWith("[") }?.let { p[keyGitaBookmarks] = it; restored++ }
            root.optString("sadhanaLog").takeIf { it.startsWith("[") }?.let { p[keySadhanaLog] = it; restored++ }
            root.optString("pujaChecklistChecked").takeIf { it.startsWith("{") }?.let { p[keyPujaChecklistChecked] = it; restored++ }
            root.optString("yatraCircuits").takeIf { it.startsWith("[") }?.let { p[keyYatraCircuits] = it; restored++ }
            if (root.has("appLockEnabled")) { p[keyAppLockEnabled] = root.optBoolean("appLockEnabled", false); restored++ }
            root.optString("pitruTithis").takeIf { it.startsWith("[") }?.let { p[keyPitruTithis] = it; restored++ }
            root.optString("jaapCampaigns").takeIf { it.startsWith("[") }?.let { p[keyJaapCampaigns] = it; restored++ }
            root.optString("secondaryCity").takeIf { it.isNotBlank() }?.let { p[keySecondaryCity] = it; restored++ }
            root.optString("masteredFlashcards").takeIf { it.startsWith("[") }?.let { p[keyMasteredFlashcards] = it; restored++ }
            root.optString("verseNotes").takeIf { it.startsWith("{") }?.let { p[keyVerseNotes] = it; restored++ }
            if (root.has("quietHoursEnabled")) { p[keyQuietHoursEnabled] = root.optBoolean("quietHoursEnabled", false); restored++ }
            if (root.has("quietStartHour")) { p[keyQuietStartHour] = root.optInt("quietStartHour", 22).coerceIn(0, 23); restored++ }
            if (root.has("quietEndHour")) { p[keyQuietEndHour] = root.optInt("quietEndHour", 6).coerceIn(0, 23); restored++ }
            if (root.has("eveAlertEnabled")) { p[keyEveAlertEnabled] = root.optBoolean("eveAlertEnabled", true); restored++ }
            if (root.has("paranaAlertEnabled")) { p[keyParanaAlertEnabled] = root.optBoolean("paranaAlertEnabled", true); restored++ }
            root.optString("customCityOverride").takeIf { it.startsWith("{") }?.let { rawCity ->
                decodeCityOverride(rawCity)?.let { validCity ->
                    p[keyCustomCityOverride] = encodeCityOverride(validCity)
                    p[keyCity] = validCity.name
                    restored++
                }
            }
        }
        restored
    }

    private fun decodeIntSet(raw: String): Set<Int> {
        if (raw.isBlank()) return emptySet()
        return runCatching {
            val arr = JSONArray(raw)
            buildSet {
                for (i in 0 until arr.length()) add(arr.optInt(i))
            }
        }.getOrDefault(emptySet())
    }

    private fun decodeSectionOrder(raw: String): List<TodaySectionKey> {
        val defaults = TodaySectionKey.entries
        if (raw.isBlank()) return defaults
        return runCatching {
            val arr = JSONArray(raw)
            val parsed = buildList {
                for (i in 0 until arr.length()) {
                    val name = arr.optString(i)
                    TodaySectionKey.entries.firstOrNull { it.name == name }?.let(::add)
                }
            }
            (parsed + defaults).distinct()
        }.getOrDefault(defaults)
    }

    private fun encodeFamilyProfiles(list: List<FamilyProfile>): String {
        val arr = JSONArray()
        list.forEach { fp ->
            arr.put(JSONObject().apply {
                put("id", fp.id)
                put("name", fp.name)
                put("relation", fp.relation)
                put("birthDateIso", fp.birthDateIso)
                put("birthTimeIso", fp.birthTimeIso)
                put("cityName", fp.cityName)
                put("rashiCode", fp.rashiCode)
                put("nakshatraIndex", fp.nakshatraIndex)
            })
        }
        return arr.toString()
    }

    private fun decodeFamilyProfiles(raw: String): List<FamilyProfile> {
        if (raw.isBlank()) return emptyList()
        return runCatching {
            val arr = JSONArray(raw)
            buildList {
                for (i in 0 until arr.length()) {
                    val o = arr.optJSONObject(i) ?: continue
                    add(
                        FamilyProfile(
                            id = o.optString("id"),
                            name = o.optString("name"),
                            relation = o.optString("relation", "Self"),
                            birthDateIso = o.optString("birthDateIso", "1995-01-01"),
                            birthTimeIso = o.optString("birthTimeIso", "08:00"),
                            cityName = o.optString("cityName", CityLocation.DEFAULT.name),
                            rashiCode = o.optString("rashiCode", Rashi.MESHA.code),
                            nakshatraIndex = o.optInt("nakshatraIndex", 0).coerceIn(0, 26)
                        )
                    )
                }
            }
        }.getOrDefault(emptyList())
    }

    private fun encodeTempleVisits(list: List<TempleVisitLog>): String {
        val arr = JSONArray()
        list.forEach { v ->
            arr.put(JSONObject().apply {
                put("id", v.id)
                put("templeId", v.templeId)
                put("templeName", v.templeName)
                put("visitedDateIso", v.visitedDateIso)
                put("notes", v.notes)
                put("photoUri", v.photoUri)
            })
        }
        return arr.toString()
    }

    private fun decodeTempleVisits(raw: String): List<TempleVisitLog> {
        if (raw.isBlank()) return emptyList()
        return runCatching {
            val arr = JSONArray(raw)
            buildList {
                for (i in 0 until arr.length()) {
                    val o = arr.optJSONObject(i) ?: continue
                    add(
                        TempleVisitLog(
                            id = o.optString("id"),
                            templeId = o.optString("templeId"),
                            templeName = o.optString("templeName"),
                            visitedDateIso = o.optString("visitedDateIso"),
                            notes = o.optString("notes"),
                            photoUri = o.optString("photoUri")
                        )
                    )
                }
            }
        }.getOrDefault(emptyList())
    }

    private fun decodeStringSet(raw: String): Set<String> {
        if (raw.isBlank()) return emptySet()
        return runCatching {
            val arr = JSONArray(raw)
            buildSet {
                for (i in 0 until arr.length()) {
                    val v = arr.optString(i)
                    if (v.isNotBlank()) add(v)
                }
            }
        }.getOrDefault(emptySet())
    }

    private fun encodeChecklists(map: Map<String, List<TempleTripChecklistItem>>): String {
        val root = JSONObject()
        map.forEach { (templeId, items) ->
            val arr = JSONArray()
            items.forEach { item ->
                arr.put(
                    JSONObject().apply {
                        put("id", item.id)
                        put("label", item.label)
                        put("checked", item.checked)
                    }
                )
            }
            root.put(templeId, arr)
        }
        return root.toString()
    }

    private fun decodeChecklists(raw: String): Map<String, List<TempleTripChecklistItem>> {
        if (raw.isBlank()) return emptyMap()
        return runCatching {
            val root = JSONObject(raw)
            val result = mutableMapOf<String, List<TempleTripChecklistItem>>()
            val keys = root.keys()
            while (keys.hasNext()) {
                val templeId = keys.next()
                val arr = root.optJSONArray(templeId) ?: continue
                result[templeId] = buildList {
                    for (i in 0 until arr.length()) {
                        val obj = arr.optJSONObject(i) ?: continue
                        add(
                            TempleTripChecklistItem(
                                id = obj.optString("id"),
                                templeId = templeId,
                                label = obj.optString("label"),
                                checked = obj.optBoolean("checked", false)
                            )
                        )
                    }
                }
            }
            result
        }.getOrDefault(emptyMap())
    }

    private fun encodeReminders(list: List<CustomReminder>): String {
        val arr = JSONArray()
        list.forEach { r ->
            arr.put(
                JSONObject().apply {
                    put("id", r.id)
                    put("title", r.title)
                    put("dateIso", r.dateIso)
                    put("note", r.note)
                    put("category", r.category)
                    put("enabled", r.enabled)
                }
            )
        }
        return arr.toString()
    }

    private fun decodeReminders(raw: String): List<CustomReminder> {
        if (raw.isBlank()) return emptyList()
        return runCatching {
            val arr = JSONArray(raw)
            buildList {
                for (i in 0 until arr.length()) {
                    val obj = arr.optJSONObject(i) ?: continue
                    add(
                        CustomReminder(
                            id = obj.optString("id"),
                            title = obj.optString("title"),
                            dateIso = obj.optString("dateIso"),
                            note = obj.optString("note"),
                            category = obj.optString("category", "Puja"),
                            enabled = obj.optBoolean("enabled", true)
                        )
                    )
                }
            }
        }.getOrDefault(emptyList())
    }

    private fun encodeMuhurats(list: List<SavedMuhurat>): String {
        val arr = JSONArray()
        list.forEach { m ->
            arr.put(
                JSONObject().apply {
                    put("id", m.id)
                    put("dateIso", m.dateIso)
                    put("title", m.title)
                    put("category", m.category)
                    put("timingWindow", m.timingWindow)
                    put("tithiName", m.tithiName)
                    put("nakshatraName", m.nakshatraName)
                    put("note", m.note)
                    put("reminderEnabled", m.reminderEnabled)
                }
            )
        }
        return arr.toString()
    }

    private fun decodeMuhurats(raw: String): List<SavedMuhurat> {
        if (raw.isBlank()) return emptyList()
        return runCatching {
            val arr = JSONArray(raw)
            buildList {
                for (i in 0 until arr.length()) {
                    val obj = arr.optJSONObject(i) ?: continue
                    add(
                        SavedMuhurat(
                            id = obj.optString("id"),
                            userId = "guest",
                            dateIso = obj.optString("dateIso"),
                            title = obj.optString("title"),
                            category = obj.optString("category", MuhuratCategory.ABHIJIT.name),
                            timingWindow = obj.optString("timingWindow"),
                            tithiName = obj.optString("tithiName"),
                            nakshatraName = obj.optString("nakshatraName"),
                            note = obj.optString("note"),
                            reminderEnabled = obj.optBoolean("reminderEnabled", true)
                        )
                    )
                }
            }
        }.getOrDefault(emptyList())
    }

    private fun encodeVrats(list: List<VratEntry>): String {
        val arr = JSONArray()
        list.forEach { v ->
            arr.put(
                JSONObject().apply {
                    put("id", v.id)
                    put("dateIso", v.dateIso)
                    put("vratTitle", v.vratTitle)
                    put("sankalpa", v.sankalpa)
                    put("completed", v.completed)
                }
            )
        }
        return arr.toString()
    }

    private fun decodeVrats(raw: String): List<VratEntry> {
        if (raw.isBlank()) return emptyList()
        return runCatching {
            val arr = JSONArray(raw)
            buildList {
                for (i in 0 until arr.length()) {
                    val obj = arr.optJSONObject(i) ?: continue
                    add(
                        VratEntry(
                            id = obj.optString("id"),
                            userId = "guest",
                            dateIso = obj.optString("dateIso"),
                            vratTitle = obj.optString("vratTitle"),
                            sankalpa = obj.optString("sankalpa"),
                            completed = obj.optBoolean("completed", false)
                        )
                    )
                }
            }
        }.getOrDefault(emptyList())
    }

    private fun encodeStringSetMap(map: Map<String, Set<String>>): String {
        val root = JSONObject()
        map.forEach { (k, set) ->
            root.put(k, JSONArray(set.toList().sorted()))
        }
        return root.toString()
    }

    private fun decodeStringSetMap(raw: String): Map<String, Set<String>> {
        if (raw.isBlank()) return emptyMap()
        return runCatching {
            val root = JSONObject(raw)
            val result = mutableMapOf<String, Set<String>>()
            val keys = root.keys()
            while (keys.hasNext()) {
                val k = keys.next()
                val arr = root.optJSONArray(k) ?: continue
                result[k] = buildSet {
                    for (i in 0 until arr.length()) {
                        val v = arr.optString(i)
                        if (v.isNotBlank()) add(v)
                    }
                }
            }
            result
        }.getOrDefault(emptyMap())
    }

    private fun encodeYatraCircuits(list: List<YatraCircuit>): String {
        val arr = JSONArray()
        list.forEach { c ->
            arr.put(JSONObject().apply {
                put("id", c.id)
                put("name", c.name)
                put("subtitle", c.subtitle)
                put("templeIds", JSONArray(c.templeIds))
                put("checkedPackingItems", JSONArray(c.checkedPackingItems.toList().sorted()))
                put("isPreset", c.isPreset)
            })
        }
        return arr.toString()
    }

    private fun decodeYatraCircuits(raw: String): List<YatraCircuit> {
        if (raw.isBlank()) return emptyList()
        return runCatching {
            val arr = JSONArray(raw)
            buildList {
                for (i in 0 until arr.length()) {
                    val o = arr.optJSONObject(i) ?: continue
                    val tArr = o.optJSONArray("templeIds") ?: JSONArray()
                    val tIds = buildList {
                        for (j in 0 until tArr.length()) {
                            val tid = tArr.optString(j)
                            if (tid.isNotBlank()) add(tid)
                        }
                    }
                    val pArr = o.optJSONArray("checkedPackingItems") ?: JSONArray()
                    val packed = buildSet {
                        for (j in 0 until pArr.length()) {
                            val item = pArr.optString(j)
                            if (item.isNotBlank()) add(item)
                        }
                    }
                    add(
                        YatraCircuit(
                            id = o.optString("id"),
                            name = o.optString("name"),
                            subtitle = o.optString("subtitle"),
                            templeIds = tIds,
                            checkedPackingItems = packed,
                            isPreset = o.optBoolean("isPreset", false)
                        )
                    )
                }
            }
        }.getOrDefault(emptyList())
    }

    private fun encodePitruTithis(list: List<PitruTithiEntry>): String {
        val arr = JSONArray()
        list.forEach { e ->
            arr.put(JSONObject().apply {
                put("id", e.id)
                put("ancestorName", e.ancestorName)
                put("relation", e.relation)
                put("lunarMonth", e.lunarMonth)
                put("paksha", e.paksha)
                put("tithiNumber", e.tithiNumber)
                put("note", e.note)
            })
        }
        return arr.toString()
    }

    private fun decodePitruTithis(raw: String): List<PitruTithiEntry> {
        if (raw.isBlank()) return emptyList()
        return runCatching {
            val arr = JSONArray(raw)
            buildList {
                for (i in 0 until arr.length()) {
                    val o = arr.optJSONObject(i) ?: continue
                    add(
                        PitruTithiEntry(
                            id = o.optString("id"),
                            ancestorName = o.optString("ancestorName"),
                            relation = o.optString("relation", "Elder"),
                            lunarMonth = o.optString("lunarMonth", "Ashwin"),
                            paksha = o.optString("paksha", "Krishna"),
                            tithiNumber = o.optInt("tithiNumber", 15).coerceIn(1, 15),
                            note = o.optString("note")
                        )
                    )
                }
            }
        }.getOrDefault(emptyList())
    }

    private fun encodeJaapCampaigns(list: List<JaapCampaign>): String {
        val arr = JSONArray()
        list.forEach { c ->
            arr.put(JSONObject().apply {
                put("id", c.id)
                put("title", c.title)
                put("mantraText", c.mantraText)
                put("totalGoal", c.totalGoal)
                put("completedCount", c.completedCount)
                put("dailyTarget", c.dailyTarget)
                put("startDateIso", c.startDateIso)
            })
        }
        return arr.toString()
    }

    private fun decodeJaapCampaigns(raw: String): List<JaapCampaign> {
        if (raw.isBlank()) return emptyList()
        return runCatching {
            val arr = JSONArray(raw)
            buildList {
                for (i in 0 until arr.length()) {
                    val o = arr.optJSONObject(i) ?: continue
                    add(
                        JaapCampaign(
                            id = o.optString("id"),
                            title = o.optString("title"),
                            mantraText = o.optString("mantraText"),
                            totalGoal = o.optInt("totalGoal", 108).coerceAtLeast(1),
                            completedCount = o.optInt("completedCount", 0).coerceAtLeast(0),
                            dailyTarget = o.optInt("dailyTarget", 108).coerceAtLeast(1),
                            startDateIso = o.optString("startDateIso")
                        )
                    )
                }
            }
        }.getOrDefault(emptyList())
    }

    private fun decodeStringMap(raw: String): Map<String, String> {
        if (raw.isBlank()) return emptyMap()
        return runCatching {
            val obj = JSONObject(raw)
            buildMap {
                val keys = obj.keys()
                while (keys.hasNext()) {
                    val k = keys.next()
                    val v = obj.optString(k)
                    if (k.isNotBlank() && v.isNotBlank()) put(k, v)
                }
            }
        }.getOrDefault(emptyMap())
    }

    private fun encodeCityOverride(city: CityLocation): String = JSONObject().apply {
        put("name", city.name.take(80))
        put("region", city.region.take(60))
        put("lat", city.latitude)
        put("lon", city.longitude)
        put("offset", city.timezoneOffsetHours)
    }.toString()

    private fun decodeCityOverride(raw: String): CityLocation? {
        if (raw.isBlank()) return null
        return runCatching {
            val o = JSONObject(raw)
            val name = o.optString("name").trim().take(80)
            val region = o.optString("region", o.optString("state", "Global")).trim().take(60)
            val lat = o.optDouble("lat", Double.NaN)
            val lon = o.optDouble("lon", Double.NaN)
            val offset = o.optDouble("offset", Double.NaN)
            if (name.isEmpty() || !lat.isFinite() || !lon.isFinite() || !offset.isFinite()) return@runCatching null
            if (lat !in -66.0..66.0 || lon !in -180.0..180.0 || offset !in -12.0..14.0) return@runCatching null
            CityLocation(name, region, lat, lon, offset)
        }.getOrNull()
    }
}
