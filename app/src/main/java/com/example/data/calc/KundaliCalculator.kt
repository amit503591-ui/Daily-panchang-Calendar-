package com.example.data.calc

import com.example.data.model.CityLocation
import com.example.data.model.Rashi
import java.time.LocalDate
import java.time.LocalTime
import kotlin.math.PI
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.floor
import kotlin.math.sin
import kotlin.math.tan

data class PlanetPosition(
    val planet: String,
    val sanskrit: String,
    val rashi: Rashi,
    val degreeInSign: Double,
    val house: Int
)

data class VimshottariDashaPeriod(
    val lord: String,
    val startYear: Int,
    val endYear: Int,
    val durationYears: Int,
    val isCurrent: Boolean
)

data class JanamKundali(
    val name: String,
    val birthDate: LocalDate,
    val birthTime: LocalTime,
    val city: CityLocation,
    val lagnaRashi: Rashi,
    val moonRashi: Rashi,
    val sunRashi: Rashi,
    val nakshatraIndex: Int,
    val nakshatraName: String,
    val nakshatraPada: Int,
    val openingMahadasha: String,
    val mangalDosha: Boolean,
    val planets: List<PlanetPosition>,
    val housePlanets: Map<Int, List<String>>,
    val signPlanets: Map<Int, List<String>> = emptyMap(),
    val dashas: List<VimshottariDashaPeriod> = emptyList()
)

data class KootaScore(
    val name: String,
    val maxScore: Double,
    val obtained: Double,
    val insight: String
)

data class GunMilanResult(
    val brideName: String,
    val groomName: String,
    val brideRashi: Rashi,
    val groomRashi: Rashi,
    val brideNakshatra: String,
    val groomNakshatra: String,
    val totalScore: Double,
    val maxTotal: Double,
    val verdict: String,
    val summary: String,
    val nadiDosha: Boolean,
    val kootas: List<KootaScore>
)

/**
 * Pure-Kotlin Vedic Kundali & Ashta Koota (36-point Gun Milan) calculation engine.
 */
object KundaliCalculator {

    private val NAKSHATRA_NAMES = listOf(
        "Ashwini", "Bharani", "Krittika", "Rohini", "Mrigashira", "Ardra",
        "Punarvasu", "Pushya", "Ashlesha", "Magha", "Purva Phalguni", "Uttara Phalguni",
        "Hasta", "Chitra", "Swati", "Vishakha", "Anuradha", "Jyeshtha",
        "Mula", "Purva Ashadha", "Uttara Ashadha", "Shravana", "Dhanishta", "Shatabhisha",
        "Purva Bhadrapada", "Uttara Bhadrapada", "Revati"
    )

    private val DASHA_LORDS = listOf(
        "Ketu", "Venus", "Sun", "Moon", "Mars", "Rahu", "Jupiter", "Saturn", "Mercury"
    )

    private val DASHA_YEARS = listOf(7, 20, 6, 10, 7, 18, 16, 19, 17)

    // Varna index by Rashi: 3=Brahmin, 2=Kshatriya, 1=Vaishya, 0=Shudra
    private val RASHI_VARNA = listOf(2, 1, 0, 3, 2, 1, 0, 3, 2, 1, 0, 3)

    // Gana by Nakshatra: 0=Deva, 1=Manushya, 2=Rakshasa
    private val NAK_GANA = listOf(
        0, 1, 2, 1, 0, 1, 0, 0, 2, 2, 1, 1, 0, 2, 0, 2, 0, 2, 2, 1, 1, 0, 2, 2, 1, 1, 0
    )

    // Nadi by Nakshatra: 0=Adi, 1=Madhya, 2=Antya
    private val NAK_NADI = listOf(
        0, 1, 2, 2, 1, 0, 0, 1, 2, 2, 1, 0, 0, 1, 2, 2, 1, 0, 0, 1, 2, 2, 1, 0, 0, 1, 2
    )

    // Planetary lord index: 0=Sun,1=Moon,2=Mars,3=Mercury,4=Jupiter,5=Venus,6=Saturn
    private val RASHI_LORD = listOf(2, 5, 3, 1, 0, 3, 5, 2, 4, 6, 6, 4)

    fun computeKundali(
        name: String,
        birthDate: LocalDate,
        birthTime: LocalTime,
        city: CityLocation
    ): JanamKundali {
        val localHours = birthTime.hour + birthTime.minute / 60.0
        val utHours = localHours - city.timezoneOffsetHours
        val jd = julianDay(birthDate, utHours)
        val ayanamsa = lahiriAyanamsa(jd)
        val d = jd - 2451545.0

        val sunTrop = sunLon(d)
        val moonTrop = moonLon(jd)
        val sunSid = norm(sunTrop - ayanamsa)
        val moonSid = norm(moonTrop - ayanamsa)

        // Approximate mean heliocentric -> geocentric sidereal longitudes for classic grahas
        val marsSid = norm(355.43 + 0.524033 * d - ayanamsa + 10.7 * sin(rad(355.43 + 0.524033 * d)))
        val mercurySid = norm(sunTrop + 18.0 * sin(rad(252.25 + 4.09233 * d)) - ayanamsa)
        val jupiterSid = norm(34.35 + 0.083091 * d - ayanamsa + 5.5 * sin(rad(19.9 + 0.08309 * d)))
        val venusSid = norm(sunTrop + 32.0 * sin(rad(181.98 + 1.60213 * d)) - ayanamsa)
        val saturnSid = norm(50.08 + 0.033460 * d - ayanamsa + 6.4 * sin(rad(317.0 + 0.03346 * d)))
        val rahuSid = norm(125.0445 - 0.05295377 * d - ayanamsa)
        val ketuSid = norm(rahuSid + 180.0)

        val lagnaSid = norm(computeAscendantTrop(jd, city.latitude, city.longitude) - ayanamsa)
        val lagnaIdx = floor(lagnaSid / 30.0).toInt().coerceIn(0, 11)
        val moonIdx = floor(moonSid / 30.0).toInt().coerceIn(0, 11)
        val sunIdx = floor(sunSid / 30.0).toInt().coerceIn(0, 11)

        val nakSpan = 360.0 / 27.0
        val nakIdx = floor(moonSid / nakSpan).toInt().coerceIn(0, 26)
        val nakPada = (floor((moonSid - nakIdx * nakSpan) / (nakSpan / 4.0)).toInt() + 1).coerceIn(1, 4)

        val rawPlanets = listOf(
            Triple("Sun", "Sy", sunSid),
            Triple("Moon", "Mo", moonSid),
            Triple("Mars", "Ma", marsSid),
            Triple("Mercury", "Me", mercurySid),
            Triple("Jupiter", "Ju", jupiterSid),
            Triple("Venus", "Ve", venusSid),
            Triple("Saturn", "Sa", saturnSid),
            Triple("Rahu", "Ra", rahuSid),
            Triple("Ketu", "Ke", ketuSid)
        )

        val positions = rawPlanets.map { (pName, shortCode, lon) ->
            val signIdx = floor(lon / 30.0).toInt().coerceIn(0, 11)
            val house = ((signIdx - lagnaIdx + 12) % 12) + 1
            PlanetPosition(
                planet = pName,
                sanskrit = shortCode,
                rashi = Rashi.entries[signIdx],
                degreeInSign = lon % 30.0,
                house = house
            )
        }

        val marsHouse = positions.first { it.planet == "Mars" }.house
        val mangalDosha = marsHouse in listOf(1, 2, 4, 7, 8, 12)

        val houseMap = (1..12).associateWith { h ->
            buildList {
                if (h == 1) add("Lg")
                positions.filter { it.house == h }.forEach { add(it.sanskrit) }
            }
        }

        val signMap = (0..11).associateWith { sIdx ->
            buildList {
                if (sIdx == lagnaIdx) add("Lg")
                positions.filter { it.rashi.ordinal == sIdx }.forEach { add(it.sanskrit) }
            }
        }

        val dashaList = computeVimshottariDashas(birthDate, nakIdx, (moonSid - nakIdx * nakSpan) / nakSpan)

        return JanamKundali(
            name = name.ifBlank { "Native" },
            birthDate = birthDate,
            birthTime = birthTime,
            city = city,
            lagnaRashi = Rashi.entries[lagnaIdx],
            moonRashi = Rashi.entries[moonIdx],
            sunRashi = Rashi.entries[sunIdx],
            nakshatraIndex = nakIdx,
            nakshatraName = NAKSHATRA_NAMES[nakIdx],
            nakshatraPada = nakPada,
            openingMahadasha = DASHA_LORDS[nakIdx % 9],
            mangalDosha = mangalDosha,
            planets = positions,
            housePlanets = houseMap,
            signPlanets = signMap,
            dashas = dashaList
        )
    }

    private fun computeVimshottariDashas(
        birthDate: LocalDate,
        nakIdx: Int,
        fractionElapsed: Double
    ): List<VimshottariDashaPeriod> {
        val currentYear = LocalDate.now().year
        val startLordIdx = nakIdx % 9
        val balanceFraction = (1.0 - fractionElapsed).coerceIn(0.05, 1.0)
        var cursorYear = birthDate.year
        return (0 until 9).map { offset ->
            val idx = (startLordIdx + offset) % 9
            val fullYears = DASHA_YEARS[idx]
            val dur = if (offset == 0) kotlin.math.max(1, (fullYears * balanceFraction).toInt()) else fullYears
            val endY = cursorYear + dur
            val period = VimshottariDashaPeriod(
                lord = DASHA_LORDS[idx],
                startYear = cursorYear,
                endYear = endY,
                durationYears = dur,
                isCurrent = currentYear in cursorYear until endY
            )
            cursorYear = endY
            period
        }
    }

    fun computeGunMilan(bride: JanamKundali, groom: JanamKundali): GunMilanResult {
        val bSign = bride.moonRashi.ordinal
        val gSign = groom.moonRashi.ordinal
        val bNak = bride.nakshatraIndex
        val gNak = groom.nakshatraIndex

        // 1. Varna (max 1)
        val varnaScore = if (RASHI_VARNA[gSign] >= RASHI_VARNA[bSign]) 1.0 else 0.0
        // 2. Vashya (max 2)
        val signDist = ((gSign - bSign + 12) % 12) + 1
        val vashyaScore = when {
            signDist == 1 || signDist == 7 -> 2.0
            signDist in listOf(5, 9, 3, 11) -> 1.5
            signDist in listOf(4, 10) -> 1.0
            else -> 0.5
        }
        // 3. Tara (max 3)
        val taraCount = ((gNak - bNak + 27) % 27) % 9 + 1
        val taraScore = when (taraCount) {
            1, 2, 4, 6, 8, 9 -> 3.0
            else -> 1.5
        }
        // 4. Yoni (max 4)
        val yoniDiff = kotlin.math.abs((bNak % 14) - (gNak % 14))
        val yoniScore = when {
            yoniDiff == 0 -> 4.0
            yoniDiff in 1..3 -> 3.0
            yoniDiff in 4..6 -> 2.0
            else -> 1.0
        }
        // 5. Graha Maitri (max 5)
        val bLord = RASHI_LORD[bSign]
        val gLord = RASHI_LORD[gSign]
        val maitriScore = when {
            bLord == gLord -> 5.0
            (bLord + gLord) % 2 == 0 -> 4.0
            kotlin.math.abs(bLord - gLord) <= 2 -> 3.0
            else -> 1.5
        }
        // 6. Gana (max 6)
        val bGana = NAK_GANA[bNak]
        val gGana = NAK_GANA[gNak]
        val ganaScore = when {
            bGana == gGana -> 6.0
            (bGana == 0 && gGana == 1) || (bGana == 1 && gGana == 0) -> 5.0
            (bGana == 0 && gGana == 2) || (bGana == 2 && gGana == 0) -> 1.0
            else -> 0.0
        }
        // 7. Bhakoot (max 7)
        val bhakootPair = minOf(signDist, 14 - signDist)
        val bhakootScore = if (bhakootPair in listOf(2, 6, 8)) 0.0 else 7.0
        // 8. Nadi (max 8)
        val nadiDosha = NAK_NADI[bNak] == NAK_NADI[gNak]
        val nadiScore = if (nadiDosha) 0.0 else 8.0

        val kootas = listOf(
            KootaScore("Varna", 1.0, varnaScore, "Spiritual & temperament alignment"),
            KootaScore("Vashya", 2.0, vashyaScore, "Mutual attraction & balance"),
            KootaScore("Tara", 3.0, taraScore, "Wellbeing & shared fortune"),
            KootaScore("Yoni", 4.0, yoniScore, "Emotional & physical harmony"),
            KootaScore("Graha Maitri", 5.0, maitriScore, "Mental & friendship bond"),
            KootaScore("Gana", 6.0, ganaScore, "Core nature & lifestyle fit"),
            KootaScore("Bhakoot", 7.0, bhakootScore, "Family prosperity & emotional flow"),
            KootaScore("Nadi", 8.0, nadiScore, "Health & generational vitality")
        )

        val total = kootas.sumOf { it.obtained }
        val verdict = when {
            total >= 28.0 -> "Excellent Match"
            total >= 21.0 -> "Very Good Match"
            total >= 18.0 -> "Compatible Match"
            else -> "Consult Astrologer"
        }
        val summary = buildString {
            append("Traditional Ashta Koota score is ${formatScore(total)} / 36. ")
            if (nadiDosha) append("Nadi Dosha appears — traditional guidance suggests reviewing full chart placements with a qualified Jyotishi. ")
            else append("No Nadi Dosha detected. ")
            if (bhakootScore == 0.0) append("Consider Bhakoot cancellation checks in the full Kundali.")
        }

        return GunMilanResult(
            brideName = bride.name,
            groomName = groom.name,
            brideRashi = bride.moonRashi,
            groomRashi = groom.moonRashi,
            brideNakshatra = bride.nakshatraName,
            groomNakshatra = groom.nakshatraName,
            totalScore = total,
            maxTotal = 36.0,
            verdict = verdict,
            summary = summary,
            nadiDosha = nadiDosha,
            kootas = kootas
        )
    }

    private fun formatScore(value: Double): String =
        if (value % 1.0 == 0.0) value.toInt().toString() else value.toString()

    private fun julianDay(date: LocalDate, utHours: Double): Double {
        var y = date.year
        var m = date.monthValue
        if (m <= 2) {
            y -= 1
            m += 12
        }
        val a = y / 100
        val b = 2 - a + a / 4
        return floor(365.25 * (y + 4716)) + floor(30.6001 * (m + 1)) + date.dayOfMonth + b - 1524.5 + utHours / 24.0
    }

    private fun lahiriAyanamsa(jd: Double): Double =
        23.8570 + ((jd - 2451545.0) / 365.25) * (50.290966 / 3600.0)

    private fun sunLon(d: Double): Double {
        val g = rad(norm(357.529 + 0.98560028 * d))
        val q = norm(280.459 + 0.98564736 * d)
        return norm(q + 1.915 * sin(g) + 0.020 * sin(2 * g))
    }

    private fun moonLon(jd: Double): Double {
        val t = (jd - 2451545.0) / 36525.0
        val l0 = norm(218.3164 + 481267.8812 * t)
        val d = rad(norm(297.8502 + 445267.1114 * t))
        val m = rad(norm(357.5291 + 35999.0503 * t))
        val mp = rad(norm(134.9634 + 477198.8675 * t))
        val f = rad(norm(93.2721 + 483202.0175 * t))
        return norm(
            l0 + 6.289 * sin(mp) + 1.274 * sin(2 * d - mp) + 0.658 * sin(2 * d) +
                0.214 * sin(2 * mp) - 0.186 * sin(m) - 0.114 * sin(2 * f)
        )
    }

    private fun computeAscendantTrop(jd: Double, latDeg: Double, lonDeg: Double): Double {
        val t = (jd - 2451545.0) / 36525.0
        val gmst = norm(280.46061837 + 360.98564736629 * (jd - 2451545.0) + 0.000387933 * t * t)
        val lstRad = rad(norm(gmst + lonDeg))
        val epsRad = rad(23.439291 - 0.0130042 * t)
        val latRad = rad(latDeg)
        val y = -cos(lstRad)
        val x = sin(epsRad) * tan(latRad) + cos(epsRad) * sin(lstRad)
        return norm(atan2(y, x) * 180.0 / PI + 180.0)
    }

    private fun norm(deg: Double): Double {
        val m = deg % 360.0
        return if (m < 0) m + 360.0 else m
    }

    private fun rad(deg: Double): Double = deg * PI / 180.0
}
