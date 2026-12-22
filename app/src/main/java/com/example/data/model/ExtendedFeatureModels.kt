package com.example.data.model

import java.time.LocalDate

data class FamilyProfile(
    val id: String,
    val name: String,
    val relation: String,
    val birthDateIso: String,
    val birthTimeIso: String,
    val cityName: String,
    val rashiCode: String,
    val nakshatraIndex: Int
)

data class TempleVisitLog(
    val id: String,
    val templeId: String,
    val templeName: String,
    val visitedDateIso: String,
    val notes: String,
    val photoUri: String = ""
)

data class GrahanEvent(
    val date: LocalDate,
    val title: String,
    val titleHi: String,
    val type: String, // "Solar Eclipse" or "Lunar Eclipse"
    val visibility: String,
    val visibilityHi: String,
    val startTime: String,
    val peakTime: String,
    val endTime: String,
    val sutakWindow: String,
    val note: String,
    val noteHi: String
)

data class PlanetaryTransit(
    val date: LocalDate,
    val planet: String,
    val planetHi: String,
    val fromSign: String,
    val toSign: String,
    val highlight: String,
    val highlightHi: String
)

enum class RamayanPlan(val days: Int, val labelEn: String, val labelHi: String, val subtitleEn: String, val subtitleHi: String) {
    ONE_DAY(1, "1 Day", "1 दिन", "Akhand Path • Complete in 1 sitting", "अखंड पाठ • एक दिन में पूर्ण"),
    SEVEN_DAYS(7, "7 Days", "7 दिन", "Saptah Parayan • 1 week journey", "सप्ताह पारायण • 7 दिवस"),
    NINE_DAYS(9, "9 Days", "9 दिन", "Navah Parayan • Traditional 9-day", "नवाह्न पारायण • 9 दिवस"),
    THIRTY_DAYS(30, "30 Days", "30 दिन", "Masik Parayan • Calm daily reading", "मासिक पारायण • 30 दिवस");

    companion object {
        fun fromDays(days: Int): RamayanPlan =
            entries.firstOrNull { it.days == days } ?: NINE_DAYS
    }
}

data class ScriptureSection(
    val id: String,
    val kanda: String,
    val kandaHi: String,
    val title: String,
    val titleHi: String,
    val dohaDevanagari: String,
    val meaningEn: String,
    val meaningHi: String,
    val isSunderkand: Boolean = false
)

data class ReadingDayChunk(
    val dayNumber: Int,
    val heading: String,
    val headingHi: String,
    val sections: List<ScriptureSection>
)

enum class TodaySectionKey(val labelEn: String, val labelHi: String) {
    SUN_MOON("Sunrise & Moon", "सूर्योदय व चंद्र"),
    PANCHANG_GRID("5 Panchang Limbs", "पंचांग के पाँच अंग"),
    LIVE_COUNTDOWN("Live Choghadiya/Hora", "सक्रिय चौघड़िया/होरा"),
    DISHA_SHOOL("Disha Shool & Yogas", "दिशाशूल व योग"),
    PERSONAL_BALA("Tarabala & Subhashitam", "ताराबल व सुभाषितम्"),
    VRAT_TRACKER("Vrat & Sankalpa", "व्रत व संकल्प")
}
