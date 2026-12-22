package com.example.data.model

data class UserPreferences(
    val userId: String = "local",
    val displayName: String = "",
    val selectedRashi: String = Rashi.MESHA.code,
    val selectedCity: String = CityLocation.DEFAULT.name,
    val calendarSystem: String = CalendarSystem.PURNIMANTA.name,
    val dailyNotificationsEnabled: Boolean = true,
    val notificationHour: Long = 7L,
    val notificationMinute: Long = 0L,
    val autoUpdateCheckEnabled: Boolean = true
)

data class SavedMuhurat(
    val id: String = "",
    val userId: String = "local",
    val dateIso: String = "",
    val title: String = "",
    val category: String = MuhuratCategory.ABHIJIT.name,
    val timingWindow: String = "",
    val tithiName: String = "",
    val nakshatraName: String = "",
    val note: String = "",
    val reminderEnabled: Boolean = true
)

data class VratEntry(
    val id: String = "",
    val userId: String = "local",
    val dateIso: String = "",
    val vratTitle: String = "",
    val sankalpa: String = "",
    val completed: Boolean = false
)
