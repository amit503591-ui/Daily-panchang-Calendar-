package com.example.data.model

import java.time.LocalDate

enum class CalendarSystem(val label: String, val description: String) {
    PURNIMANTA("Purnimanta", "Month ends on Purnima (North India)"),
    AMANTA("Amanta", "Month ends on Amavasya (South & West India)")
}

enum class MuhuratCategory(val label: String) {
    ABHIJIT("Abhijit"),
    BRAHMA("Brahma"),
    AMRIT("Amrit Kaal"),
    VIJAYA("Vijaya"),
    GODHULI("Godhuli"),
    SHUBH("Shubh"),
    FESTIVAL("Festival"),
    CUSTOM("Personal")
}

enum class ChoghadiyaQuality(val label: String, val isFavorable: Boolean) {
    AMRIT("Best (Amrit)", true),
    SHUBH("Good (Shubh)", true),
    LABH("Gain (Labh)", true),
    CHAR("Neutral (Char)", true),
    UDVEG("Caution (Udveg)", false),
    ROGA("Avoid (Rog)", false),
    KAAL("Avoid (Kaal)", false)
}

enum class Rashi(
    val code: String,
    val sanskritName: String,
    val englishName: String,
    val symbol: String,
    val element: String,
    val ruler: String
) {
    MESHA("MESHA", "Mesha", "Aries", "♈", "Fire", "Mars (Mangal)"),
    VRISHABHA("VRISHABHA", "Vrishabha", "Taurus", "♉", "Earth", "Venus (Shukra)"),
    MITHUNA("MITHUNA", "Mithuna", "Gemini", "♊", "Air", "Mercury (Budh)"),
    KARKA("KARKA", "Karka", "Cancer", "♋", "Water", "Moon (Chandra)"),
    SIMHA("SIMHA", "Simha", "Leo", "♌", "Fire", "Sun (Surya)"),
    KANYA("KANYA", "Kanya", "Virgo", "♍", "Earth", "Mercury (Budh)"),
    TULA("TULA", "Tula", "Libra", "♎", "Air", "Venus (Shukra)"),
    VRISHCHIKA("VRISHCHIKA", "Vrishchika", "Scorpio", "♏", "Water", "Mars (Mangal)"),
    DHANU("DHANU", "Dhanu", "Sagittarius", "♐", "Fire", "Jupiter (Guru)"),
    MAKARA("MAKARA", "Makara", "Capricorn", "♑", "Earth", "Saturn (Shani)"),
    KUMBHA("KUMBHA", "Kumbha", "Aquarius", "♒", "Air", "Saturn (Shani)"),
    MEENA("MEENA", "Meena", "Pisces", "♓", "Water", "Jupiter (Guru)");

    companion object {
        fun fromCode(raw: String?): Rashi =
            entries.firstOrNull { it.code.equals(raw, ignoreCase = true) } ?: MESHA
    }
}

data class CityLocation(
    val name: String,
    val region: String,
    val latitude: Double,
    val longitude: Double,
    val timezoneOffsetHours: Double
) {
    companion object {
        val DEFAULT = CityLocation("Varanasi", "Uttar Pradesh, IN", 25.3176, 82.9739, 5.5)
        val ALL = listOf(
            DEFAULT,
            CityLocation("New Delhi", "Delhi, IN", 28.6139, 77.2090, 5.5),
            CityLocation("Ujjain", "Madhya Pradesh, IN", 23.1765, 75.7885, 5.5),
            CityLocation("Ayodhya", "Uttar Pradesh, IN", 26.7922, 82.1998, 5.5),
            CityLocation("Mumbai", "Maharashtra, IN", 19.0760, 72.8777, 5.5),
            CityLocation("Bengaluru", "Karnataka, IN", 12.9716, 77.5946, 5.5),
            CityLocation("Kolkata", "West Bengal, IN", 22.5726, 88.3639, 5.5),
            CityLocation("Chennai", "Tamil Nadu, IN", 13.0827, 80.2707, 5.5),
            CityLocation("Jaipur", "Rajasthan, IN", 26.9124, 75.7873, 5.5),
            CityLocation("London", "United Kingdom", 51.5072, -0.1276, 0.0),
            CityLocation("New York", "United States", 40.7128, -74.0060, -5.0)
        )

        fun findByName(name: String?): CityLocation =
            ALL.firstOrNull { it.name.equals(name, ignoreCase = true) } ?: DEFAULT
    }
}

data class MuhuratWindow(
    val title: String,
    val category: MuhuratCategory,
    val timingWindow: String,
    val description: String,
    val auspicious: Boolean
)

data class ChoghadiyaSlot(
    val name: String,
    val timingWindow: String,
    val quality: ChoghadiyaQuality,
    val guidance: String,
    val daySlot: Boolean
)

data class HoraSlot(
    val hourIndex: Int,
    val planetName: String,
    val sanskritPlanet: String,
    val timingWindow: String,
    val qualityLabel: String,
    val favorable: Boolean,
    val isDaytime: Boolean,
    val guidance: String
)

data class GowriSlot(
    val name: String,
    val timingWindow: String,
    val qualityLabel: String,
    val favorable: Boolean,
    val daySlot: Boolean,
    val guidance: String
)

data class VedicFestival(
    val date: LocalDate,
    val name: String,
    val subtitle: String,
    val major: Boolean
)

data class DailyPanchang(
    val date: LocalDate,
    val city: CityLocation,
    val calendarSystem: CalendarSystem,
    val varaSanskrit: String,
    val varaEnglish: String,
    val paksha: String,
    val tithiNumber: Int,
    val tithiName: String,
    val tithiEndTime: String,
    val nakshatraIndex: Int,
    val nakshatraName: String,
    val nakshatraPada: Int,
    val nakshatraEndTime: String,
    val yogaName: String,
    val karanaName: String,
    val lunarMonthName: String,
    val vikramSamvat: Int,
    val shakaSamvat: Int,
    val rituName: String,
    val ayana: String,
    val sunSign: Rashi,
    val moonSign: Rashi,
    val moonSignIndex: Int,
    val sunriseTime: String,
    val sunsetTime: String,
    val moonriseTime: String,
    val daylightProgress: Float,
    val dishaShool: String,
    val rahuKaal: MuhuratWindow,
    val yamaganda: MuhuratWindow,
    val gulikaKaal: MuhuratWindow,
    val auspiciousMuhurats: List<MuhuratWindow>,
    val inauspiciousMuhurats: List<MuhuratWindow>,
    val dayChoghadiya: List<ChoghadiyaSlot>,
    val nightChoghadiya: List<ChoghadiyaSlot>,
    val festivals: List<VedicFestival>,
    val moonPhaseFraction: Float,
    val horaSlots: List<HoraSlot> = emptyList(),
    val dayGowri: List<GowriSlot> = emptyList(),
    val nightGowri: List<GowriSlot> = emptyList()
)

data class DailyRashifal(
    val date: LocalDate,
    val rashi: Rashi,
    val transitHouse: Int,
    val transitMoonSign: Rashi,
    val score: Int,
    val moodLabel: String,
    val overview: String,
    val career: String,
    val harmony: String,
    val wellness: String,
    val luckyNumber: Int,
    val luckyColor: String,
    val luckyTime: String,
    val mantra: String,
    val favorable: Boolean
)
