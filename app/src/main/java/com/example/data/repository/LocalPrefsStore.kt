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
import com.example.data.model.FestivalReminderType
import com.example.data.model.MuhuratCategory
import com.example.data.model.Rashi
import com.example.data.model.SavedMuhurat
import com.example.data.model.TempleDefaultChecklist
import com.example.data.model.TempleTripChecklistItem
import com.example.data.model.UserPreferences
import com.example.data.model.VratEntry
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
        prefs[keyAdsEnabled] ?: true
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
}
