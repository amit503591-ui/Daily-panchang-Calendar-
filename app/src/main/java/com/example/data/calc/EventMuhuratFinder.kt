package com.example.data.calc

import com.example.data.model.CityLocation
import com.example.data.model.MuhuratCategory
import java.time.LocalDate

enum class EventMuhuratType(
    val title: String,
    val subtitle: String,
    val goodNakshatras: Set<String>,
    val goodTithis: Set<Int>,
    val goodWeekdays: Set<String>
) {
    VIVAH(
        title = "Vivah (Marriage)",
        subtitle = "Sacred wedding & engagement dates",
        goodNakshatras = setOf("Rohini", "Mrigashira", "Magha", "Uttara Phalguni", "Hasta", "Swati", "Anuradha", "Mula", "Uttara Ashadha", "Uttara Bhadrapada", "Revati"),
        goodTithis = setOf(2, 3, 5, 7, 10, 11, 13),
        goodWeekdays = setOf("Monday", "Wednesday", "Thursday", "Friday")
    ),
    GRIHA_PRAVESH(
        title = "Griha Pravesh",
        subtitle = "Housewarming & new home entry",
        goodNakshatras = setOf("Rohini", "Mrigashira", "Uttara Phalguni", "Chitra", "Anuradha", "Uttara Ashadha", "Uttara Bhadrapada", "Revati"),
        goodTithis = setOf(2, 3, 5, 7, 10, 11, 13),
        goodWeekdays = setOf("Monday", "Wednesday", "Thursday", "Friday")
    ),
    VEHICLE(
        title = "Vehicle Purchase",
        subtitle = "Buying a car, bike, or transport",
        goodNakshatras = setOf("Ashwini", "Punarvasu", "Pushya", "Hasta", "Chitra", "Swati", "Shravana", "Dhanishta", "Revati"),
        goodTithis = setOf(1, 2, 3, 5, 6, 7, 10, 11, 13),
        goodWeekdays = setOf("Monday", "Wednesday", "Thursday", "Friday", "Sunday")
    ),
    NAMING(
        title = "Namakaran",
        subtitle = "Baby naming ceremony",
        goodNakshatras = setOf("Ashwini", "Rohini", "Mrigashira", "Punarvasu", "Pushya", "Uttara Phalguni", "Hasta", "Swati", "Anuradha", "Shravana", "Dhanishta", "Revati"),
        goodTithis = setOf(2, 3, 5, 7, 10, 11, 12, 13),
        goodWeekdays = setOf("Monday", "Wednesday", "Thursday", "Friday")
    ),
    BUSINESS(
        title = "Business Launch",
        subtitle = "Shop opening, contracts & ventures",
        goodNakshatras = setOf("Ashwini", "Rohini", "Punarvasu", "Pushya", "Hasta", "Chitra", "Swati", "Anuradha", "Shravana", "Revati"),
        goodTithis = setOf(2, 3, 5, 6, 7, 10, 11, 13),
        goodWeekdays = setOf("Wednesday", "Thursday", "Friday", "Sunday")
    ),
    PROPERTY(
        title = "Property / Land",
        subtitle = "Registration & Bhoomi Puja",
        goodNakshatras = setOf("Rohini", "Mrigashira", "Punarvasu", "Pushya", "Uttara Phalguni", "Hasta", "Anuradha", "Shravana", "Revati"),
        goodTithis = setOf(2, 3, 5, 7, 10, 11, 12, 13),
        goodWeekdays = setOf("Tuesday", "Thursday", "Friday", "Monday")
    )
}

data class FoundMuhuratDate(
    val date: LocalDate,
    val eventType: EventMuhuratType,
    val rating: String,
    val timingWindow: String,
    val tithiLabel: String,
    val nakshatraLabel: String,
    val varaEnglish: String,
    val reason: String,
    val category: MuhuratCategory = MuhuratCategory.SHUBH
)

object EventMuhuratFinder {
    fun findUpcoming(
        eventType: EventMuhuratType,
        city: CityLocation,
        startDate: LocalDate = LocalDate.now(),
        daysToScan: Int = 90
    ): List<FoundMuhuratDate> {
        val results = mutableListOf<FoundMuhuratDate>()
        for (offset in 0..daysToScan) {
            val d = startDate.plusDays(offset.toLong())
            val p = PanchangCalculator.calculate(d, city)
            val isGoodNak = p.nakshatraName in eventType.goodNakshatras
            val isGoodTithi = p.tithiNumber in eventType.goodTithis && p.tithiName != "Amavasya"
            val isGoodDay = p.varaEnglish in eventType.goodWeekdays

            val score = (if (isGoodNak) 2 else 0) + (if (isGoodTithi) 1 else 0) + (if (isGoodDay) 1 else 0)
            if (score >= 3) {
                val window = p.auspiciousMuhurats.firstOrNull { it.title == "Abhijit Muhurat" }?.timingWindow
                    ?: p.auspiciousMuhurats.firstOrNull()?.timingWindow
                    ?: "Morning"
                val rating = if (score == 4) "Uttam (Best)" else "Shubh (Good)"
                val reasons = buildList {
                    if (isGoodNak) add("${p.nakshatraName} nakshatra")
                    if (isGoodTithi) add("${p.paksha} ${p.tithiName}")
                    if (isGoodDay) add("${p.varaEnglish} alignment")
                }.joinToString(" • ")

                results += FoundMuhuratDate(
                    date = d,
                    eventType = eventType,
                    rating = rating,
                    timingWindow = window,
                    tithiLabel = "${p.paksha} ${p.tithiName}",
                    nakshatraLabel = "${p.nakshatraName} (Pada ${p.nakshatraPada})",
                    varaEnglish = p.varaEnglish,
                    reason = reasons
                )
            }
        }
        return results.take(24)
    }
}
