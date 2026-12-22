package com.example.data.model

enum class FestivalReminderType(val title: String, val subtitle: String) {
    EKADASHI("Ekadashi Vrat", "Both Shukla & Krishna Ekadashi alerts"),
    PRADOSH("Pradosh Vrat", "Trayodashi twilight Shiva puja alert"),
    PURNIMA("Purnima", "Full moon Satyanarayan puja & charity"),
    AMAVASYA("Amavasya", "New moon Tarpan & ancestral prayers"),
    SANKASHTI("Sankashti Chaturthi", "Monthly Ganesha moonrise fast alert"),
    RAHU_KAAL_10M("Rahu Kaal (10-min warning)", "Alert 10 minutes before Rahu Kaal begins"),
    ABHIJIT_START("Abhijit Muhurat Start", "Daily midday auspicious window alert"),
    EKADASHI_PARANA("Ekadashi Parana Window", "Morning Dwadashi fast-breaking alert"),
    SANKASHTI_MOONRISE("Sankashti Moonrise", "Evening Arghya reminder before moonrise")
}

data class CustomReminder(
    val id: String,
    val title: String,
    val dateIso: String,
    val note: String,
    val category: String = "Puja",
    val enabled: Boolean = true
)

data class TempleTripChecklistItem(
    val id: String,
    val templeId: String,
    val label: String,
    val checked: Boolean = false
)

object TempleDefaultChecklist {
    fun defaultsFor(templeId: String): List<TempleTripChecklistItem> = listOf(
        TempleTripChecklistItem("${templeId}_id", templeId, "Government photo ID proof"),
        TempleTripChecklistItem("${templeId}_pass", templeId, "Online Darshan / Aarti ticket print"),
        TempleTripChecklistItem("${templeId}_attire", templeId, "Traditional modest attire"),
        TempleTripChecklistItem("${templeId}_prasad", templeId, "Prasad / offering pouch & water bottle"),
        TempleTripChecklistItem("${templeId}_lock", templeId, "Small bag for phone/watch locker deposit")
    )
}
