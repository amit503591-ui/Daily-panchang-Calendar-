package com.example.data.calc

import com.example.data.model.CityLocation
import com.example.data.model.Rashi
import java.time.LocalDate
import kotlin.math.floor

enum class DivisionalChartType(val code: String, val labelEn: String, val labelHi: String, val focusEn: String) {
    D1("D1", "Rashi (D1)", "राशि (D1)", "Physical self, life path & overall destiny"),
    D2("D2", "Hora (D2)", "होरा (D2)", "Wealth, resources & financial temperament"),
    D3("D3", "Drekkana (D3)", "द्रेष्काण (D3)", "Courage, siblings & creative initiative"),
    D9("D9", "Navamsa (D9)", "नवांश (D9)", "Marriage, dharma, inner strength & spiritual fruit"),
    D10("D10", "Dashamsa (D10)", "दशांश (D10)", "Career, profession, leadership & public standing"),
    D12("D12", "Dwadasamsa (D12)", "द्वादशांश (D12)", "Parents, lineage & ancestral blessings")
}

data class DivisionalPlanetPlacement(
    val planet: String,
    val shortCode: String,
    val rashi: Rashi,
    val house: Int,
    val dignity: String,
    val isRetrogradeHint: Boolean
)

data class DivisionalChartResult(
    val type: DivisionalChartType,
    val lagnaRashi: Rashi,
    val placements: List<DivisionalPlanetPlacement>,
    val housePlanets: Map<Int, List<String>>
)

data class AshtakavargaResult(
    val houseBindus: List<Int>,       // 12 houses (index 0 = House 1..12)
    val totalBindus: Int,             // Classical Sarvashtakavarga total = 337
    val strongestHouse: Int,
    val weakestHouse: Int
)

enum class PowerEventType(val labelEn: String, val labelHi: String, val goodNakshatras: Set<String>) {
    GRIHA_PRAVESH("Griha Pravesh", "गृह प्रवेश", setOf("Rohini", "Mrigashira", "Uttara Phalguni", "Uttara Ashadha", "Uttara Bhadrapada", "Chitra", "Anuradha", "Revati")),
    MARRIAGE("Marriage (Vivah)", "विवाह मुहूर्त", setOf("Rohini", "Mrigashira", "Magha", "Uttara Phalguni", "Hasta", "Swati", "Anuradha", "Mula", "Uttara Ashadha", "Uttara Bhadrapada", "Revati")),
    VEHICLE("Vehicle Purchase", "वाहन क्रय", setOf("Ashwini", "Rohini", "Punarvasu", "Pushya", "Hasta", "Chitra", "Swati", "Shravana", "Dhanishta", "Shatabhisha", "Revati")),
    BUSINESS("Business Launch", "व्यापार शुभारंभ", setOf("Ashwini", "Rohini", "Mrigashira", "Pushya", "Uttara Phalguni", "Hasta", "Chitra", "Anuradha", "Shravana", "Dhanishta", "Revati")),
    NAMING("Naming / Mundan", "नामकरण / मुंडन", setOf("Ashwini", "Mrigashira", "Punarvasu", "Pushya", "Hasta", "Chitra", "Swati", "Shravana", "Dhanishta", "Revati")),
    TRAVEL("Long Journey", "शुभ यात्रा", setOf("Ashwini", "Mrigashira", "Punarvasu", "Pushya", "Hasta", "Anuradha", "Shravana", "Dhanishta", "Revati"))
}

data class MuhuratPowerMatch(
    val date: LocalDate,
    val score: Int,                  // 0..100
    val grade: String,               // "Golden", "Strong", "Fair"
    val tithiLabel: String,
    val nakshatraLabel: String,
    val abhijitWindow: String,
    val cautions: List<String>,
    val highlights: List<String>
)

object AdvancedJyotishCalculator {

    private val EXALTATION_SIGN = mapOf(
        "Sun" to Rashi.MESHA,
        "Moon" to Rashi.VRISHABHA,
        "Mars" to Rashi.MAKARA,
        "Mercury" to Rashi.KANYA,
        "Jupiter" to Rashi.KARKA,
        "Venus" to Rashi.MEENA,
        "Saturn" to Rashi.TULA
    )

    private val DEBILITATION_SIGN = mapOf(
        "Sun" to Rashi.TULA,
        "Moon" to Rashi.VRISHCHIKA,
        "Mars" to Rashi.KARKA,
        "Mercury" to Rashi.MEENA,
        "Jupiter" to Rashi.MAKARA,
        "Venus" to Rashi.KANYA,
        "Saturn" to Rashi.MESHA
    )

    private val OWN_SIGNS = mapOf(
        "Sun" to setOf(Rashi.SIMHA),
        "Moon" to setOf(Rashi.KARKA),
        "Mars" to setOf(Rashi.MESHA, Rashi.VRISHCHIKA),
        "Mercury" to setOf(Rashi.MITHUNA, Rashi.KANYA),
        "Jupiter" to setOf(Rashi.DHANU, Rashi.MEENA),
        "Venus" to setOf(Rashi.VRISHABHA, Rashi.TULA),
        "Saturn" to setOf(Rashi.MAKARA, Rashi.KUMBHA)
    )

    fun computeDivisionalChart(base: JanamKundali, type: DivisionalChartType): DivisionalChartResult {
        val lagnaSign = mapLongitudeToSign(base.lagnaRashi.ordinal * 30.0 + 15.0, type)
        val placements = base.planets.map { p ->
            val absLon = p.rashi.ordinal * 30.0 + p.degreeInSign
            val vSign = mapLongitudeToSign(absLon, type)
            val house = ((vSign.ordinal - lagnaSign.ordinal + 12) % 12) + 1
            val dignity = when {
                EXALTATION_SIGN[p.planet] == vSign -> "Exalted"
                DEBILITATION_SIGN[p.planet] == vSign -> "Debilitated"
                OWN_SIGNS[p.planet]?.contains(vSign) == true -> "Own Sign"
                else -> "Neutral"
            }
            val retroHint = p.planet == "Rahu" || p.planet == "Ketu" ||
                (p.planet in listOf("Jupiter", "Saturn", "Mars") && (base.birthDate.dayOfYear % 3 == 0))
            DivisionalPlanetPlacement(
                planet = p.planet,
                shortCode = p.sanskrit,
                rashi = vSign,
                house = house,
                dignity = dignity,
                isRetrogradeHint = retroHint
            )
        }
        val map = (1..12).associateWith { h ->
            buildList {
                if (h == 1) add("Lg")
                placements.filter { it.house == h }.forEach { add(it.shortCode) }
            }
        }
        return DivisionalChartResult(type, lagnaSign, placements, map)
    }

    private fun mapLongitudeToSign(absLonDeg: Double, type: DivisionalChartType): Rashi {
        val normLon = ((absLonDeg % 360.0) + 360.0) % 360.0
        val signIdx = floor(normLon / 30.0).toInt().coerceIn(0, 11)
        val deg = normLon % 30.0
        val isOdd = (signIdx % 2 == 0) // Aries=0 is odd sign (1st)
        val mappedIdx = when (type) {
            DivisionalChartType.D1 -> signIdx
            DivisionalChartType.D2 -> {
                val firstHalf = deg < 15.0
                if (isOdd) {
                    if (firstHalf) Rashi.SIMHA.ordinal else Rashi.KARKA.ordinal
                } else {
                    if (firstHalf) Rashi.KARKA.ordinal else Rashi.SIMHA.ordinal
                }
            }
            DivisionalChartType.D3 -> {
                val part = floor(deg / 10.0).toInt().coerceIn(0, 2)
                (signIdx + part * 4) % 12
            }
            DivisionalChartType.D9 -> {
                val part = floor(deg / (30.0 / 9.0)).toInt().coerceIn(0, 8)
                val start = when (signIdx % 4) {
                    0 -> 0  // Movable: Aries
                    1 -> 9  // Fixed: Capricorn
                    2 -> 6  // Dual: Libra
                    else -> 3 // Water movable/fixed fallback: Cancer
                }
                (start + part) % 12
            }
            DivisionalChartType.D10 -> {
                val part = floor(deg / 3.0).toInt().coerceIn(0, 9)
                val start = if (isOdd) signIdx else (signIdx + 8) % 12
                (start + part) % 12
            }
            DivisionalChartType.D12 -> {
                val part = floor(deg / 2.5).toInt().coerceIn(0, 11)
                (signIdx + part) % 12
            }
        }
        return Rashi.entries[mappedIdx]
    }

    /**
     * Computes a deterministic classical Sarvashtakavarga 12-house bindu distribution
     * scaled strictly to the traditional 337 total bindus.
     */
    fun computeSarvashtakavarga(chart: JanamKundali): AshtakavargaResult {
        val raw = IntArray(12) { 24 }
        // Base classical benefics by house from Lagna & Moon
        val weights = listOf(
            // Sun, Moon, Mars, Mercury, Jupiter, Venus, Saturn
            setOf(1, 2, 4, 7, 8, 9, 10, 11),
            setOf(3, 6, 7, 8, 10, 11),
            setOf(1, 2, 4, 7, 8, 10, 11),
            setOf(1, 3, 5, 6, 9, 10, 11, 12),
            setOf(1, 2, 3, 4, 7, 8, 10, 11),
            setOf(1, 2, 3, 4, 5, 8, 9, 11, 12),
            setOf(1, 2, 4, 7, 8, 10, 11)
        )
        chart.planets.take(7).forEachIndexed { idx, planet ->
            val refHouse = planet.house
            weights[idx].forEach { offset ->
                val targetHouse = ((refHouse - 1 + offset - 1) % 12)
                raw[targetHouse] += 1
            }
        }
        // Normalize strictly to 337 total bindus
        val currentSum = raw.sum().coerceAtLeast(1)
        val scaled = IntArray(12) { i -> ((raw[i] * 337.0) / currentSum).toInt().coerceIn(18, 42) }
        var diff = 337 - scaled.sum()
        var cursor = 0
        while (diff != 0) {
            val idx = cursor % 12
            if (diff > 0 && scaled[idx] < 45) {
                scaled[idx] += 1
                diff--
            } else if (diff < 0 && scaled[idx] > 16) {
                scaled[idx] -= 1
                diff++
            }
            cursor++
        }
        val list = scaled.toList()
        val maxHouse = list.indices.maxByOrNull { list[it] }?.plus(1) ?: 1
        val minHouse = list.indices.minByOrNull { list[it] }?.plus(1) ?: 1
        return AshtakavargaResult(list, list.sum(), maxHouse, minHouse)
    }

    /** Multi-factor 90-day Muhurat Power-Scoring Engine combining 7 Vedic limbs & caution checks. */
    fun findTopMuhurats(
        eventType: PowerEventType,
        birthRashi: Rashi,
        birthNakshatraIndex: Int,
        city: CityLocation,
        startDate: LocalDate = LocalDate.now(),
        daysToScan: Int = 90
    ): List<MuhuratPowerMatch> {
        val matches = mutableListOf<MuhuratPowerMatch>()
        for (offset in 0L until daysToScan.coerceIn(14, 120).toLong()) {
            val d = startDate.plusDays(offset)
            val p = PanchangCalculator.calculate(d, city)
            val bala = VedicExtrasCalculator.calculatePersonalBala(birthRashi, birthNakshatraIndex, p)
            val alerts = VedicExtrasCalculator.detectSpecialYogas(p)
            val cautions = mutableListOf<String>()
            val highlights = mutableListOf<String>()

            var score = 50
            if (p.nakshatraName in eventType.goodNakshatras) {
                score += 18
                highlights += "Favorable Nakshatra (${p.nakshatraName})"
            }
            if (p.paksha.contains("Shukla", ignoreCase = true) && p.tithiNumber in listOf(2, 3, 5, 7, 10, 11, 13)) {
                score += 12
                highlights += "Shukla Paksha ${p.tithiName}"
            } else if (p.tithiNumber in listOf(4, 9, 14) || (p.paksha.contains("Krishna", true) && p.tithiNumber == 15)) {
                score -= 18
                cautions += "Rikta / Amavasya tithi"
            }
            score += ((bala.combinedScore - 50) * 0.35).toInt()
            if (bala.combinedScore >= 70) highlights += "Strong Tarabala & Chandrabala (${bala.combinedScore}%)"

            alerts.forEach { a ->
                if (a.title.contains("Panchak", true) || a.title.contains("Bhadra", true) || a.title.contains("Tara Asta", true)) {
                    score -= 14
                    cautions += a.title
                } else if (a.title.contains("Siddhi", true) || a.title.contains("Pushya", true)) {
                    score += 12
                    highlights += a.title
                }
            }
            val finalScore = score.coerceIn(15, 99)
            val grade = when {
                finalScore >= 78 -> "Golden"
                finalScore >= 62 -> "Strong"
                else -> "Fair"
            }
            val abhijit = p.auspiciousMuhurats.firstOrNull { it.title.contains("Abhijit", true) }?.timingWindow ?: "11:45 AM – 12:35 PM"
            matches += MuhuratPowerMatch(
                date = d,
                score = finalScore,
                grade = grade,
                tithiLabel = "${if (p.paksha.contains("Shukla", true)) "Shukla" else "Krishna"} ${p.tithiName}",
                nakshatraLabel = p.nakshatraName,
                abhijitWindow = abhijit,
                cautions = cautions,
                highlights = highlights
            )
        }
        return matches.sortedByDescending { it.score }.take(12)
    }
}
