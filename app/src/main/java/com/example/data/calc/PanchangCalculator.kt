package com.example.data.calc

import com.example.data.model.CalendarSystem
import com.example.data.model.ChoghadiyaQuality
import com.example.data.model.ChoghadiyaSlot
import com.example.data.model.CityLocation
import com.example.data.model.DailyPanchang
import com.example.data.model.GowriSlot
import com.example.data.model.HoraSlot
import com.example.data.model.MuhuratCategory
import com.example.data.model.MuhuratWindow
import com.example.data.model.Rashi
import com.example.data.model.VedicFestival
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.LocalTime
import java.time.format.DateTimeFormatter
import java.util.Locale
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.acos
import kotlin.math.cos
import kotlin.math.floor
import kotlin.math.sin
import kotlin.math.tan

/**
 * Pure-Kotlin astronomical Hindu Panchang calculation engine using Meeus solar/lunar
 * longitude approximations and Lahiri (Chitra Paksha) Ayanamsa.
 */
object PanchangCalculator {

    private val TITHI_NAMES = listOf(
        "Pratipada", "Dwitiya", "Tritiya", "Chaturthi", "Panchami",
        "Shashthi", "Saptami", "Ashtami", "Navami", "Dashami",
        "Ekadashi", "Dwadashi", "Trayodashi", "Chaturdashi"
    )

    private val NAKSHATRA_NAMES = listOf(
        "Ashwini", "Bharani", "Krittika", "Rohini", "Mrigashira", "Ardra",
        "Punarvasu", "Pushya", "Ashlesha", "Magha", "Purva Phalguni", "Uttara Phalguni",
        "Hasta", "Chitra", "Swati", "Vishakha", "Anuradha", "Jyeshtha",
        "Mula", "Purva Ashadha", "Uttara Ashadha", "Shravana", "Dhanishta", "Shatabhisha",
        "Purva Bhadrapada", "Uttara Bhadrapada", "Revati"
    )

    private val YOGA_NAMES = listOf(
        "Vishkambha", "Priti", "Ayushman", "Saubhagya", "Shobhana", "Atiganda",
        "Sukarma", "Dhriti", "Shula", "Ganda", "Vriddhi", "Dhruva",
        "Vyaghata", "Harshana", "Vajra", "Siddhi", "Vyatipata", "Variyan",
        "Parigha", "Shiva", "Siddha", "Sadhya", "Shubha", "Shukla",
        "Brahma", "Indra", "Vaidhriti"
    )

    private val MOVABLE_KARANAS = listOf(
        "Bava", "Balava", "Kaulava", "Taitila", "Garaja", "Vanija", "Vishti (Bhadra)"
    )

    private val LUNAR_MONTHS = listOf(
        "Chaitra", "Vaishakha", "Jyeshtha", "Ashadha", "Shravana", "Bhadrapada",
        "Ashwin", "Kartika", "Margashirsha", "Pausha", "Magha", "Phalguna"
    )

    private val RITU_NAMES = listOf(
        "Vasanta (Spring)", "Grishma (Summer)", "Varsha (Monsoon)",
        "Sharad (Autumn)", "Hemanta (Pre-Winter)", "Shishira (Winter)"
    )

    private val DAY_CHOGHADIYA_ORDER = mapOf(
        DayOfWeek.SUNDAY to listOf("Udveg", "Char", "Labh", "Amrit", "Kaal", "Shubh", "Rog", "Udveg"),
        DayOfWeek.MONDAY to listOf("Amrit", "Kaal", "Shubh", "Rog", "Udveg", "Char", "Labh", "Amrit"),
        DayOfWeek.TUESDAY to listOf("Rog", "Udveg", "Char", "Labh", "Amrit", "Kaal", "Shubh", "Rog"),
        DayOfWeek.WEDNESDAY to listOf("Labh", "Amrit", "Kaal", "Shubh", "Rog", "Udveg", "Char", "Labh"),
        DayOfWeek.THURSDAY to listOf("Shubh", "Rog", "Udveg", "Char", "Labh", "Amrit", "Kaal", "Shubh"),
        DayOfWeek.FRIDAY to listOf("Char", "Labh", "Amrit", "Kaal", "Shubh", "Rog", "Udveg", "Char"),
        DayOfWeek.SATURDAY to listOf("Kaal", "Shubh", "Rog", "Udveg", "Char", "Labh", "Amrit", "Kaal")
    )

    private val NIGHT_CHOGHADIYA_ORDER = mapOf(
        DayOfWeek.SUNDAY to listOf("Shubh", "Amrit", "Char", "Rog", "Kaal", "Labh", "Udveg", "Shubh"),
        DayOfWeek.MONDAY to listOf("Char", "Rog", "Kaal", "Labh", "Udveg", "Shubh", "Amrit", "Char"),
        DayOfWeek.TUESDAY to listOf("Kaal", "Labh", "Udveg", "Shubh", "Amrit", "Char", "Rog", "Kaal"),
        DayOfWeek.WEDNESDAY to listOf("Udveg", "Shubh", "Amrit", "Char", "Rog", "Kaal", "Labh", "Udveg"),
        DayOfWeek.THURSDAY to listOf("Amrit", "Char", "Rog", "Kaal", "Labh", "Udveg", "Shubh", "Amrit"),
        DayOfWeek.FRIDAY to listOf("Rog", "Kaal", "Labh", "Udveg", "Shubh", "Amrit", "Char", "Rog"),
        DayOfWeek.SATURDAY to listOf("Labh", "Udveg", "Shubh", "Amrit", "Char", "Rog", "Kaal", "Labh")
    )

    private val RAHU_PART = mapOf(
        DayOfWeek.SUNDAY to 8, DayOfWeek.MONDAY to 2, DayOfWeek.TUESDAY to 7,
        DayOfWeek.WEDNESDAY to 5, DayOfWeek.THURSDAY to 6, DayOfWeek.FRIDAY to 4, DayOfWeek.SATURDAY to 3
    )
    private val YAMA_PART = mapOf(
        DayOfWeek.SUNDAY to 5, DayOfWeek.MONDAY to 4, DayOfWeek.TUESDAY to 3,
        DayOfWeek.WEDNESDAY to 2, DayOfWeek.THURSDAY to 1, DayOfWeek.FRIDAY to 7, DayOfWeek.SATURDAY to 6
    )
    private val GULIKA_PART = mapOf(
        DayOfWeek.SUNDAY to 7, DayOfWeek.MONDAY to 6, DayOfWeek.TUESDAY to 5,
        DayOfWeek.WEDNESDAY to 4, DayOfWeek.THURSDAY to 3, DayOfWeek.FRIDAY to 2, DayOfWeek.SATURDAY to 1
    )

    // Chaldean order for planetary Hora
    private val HORA_ORDER = listOf(
        Triple("Sun", "Surya", "Authority, health, government work"),
        Triple("Venus", "Shukra", "Relationships, arts, beauty, purchases"),
        Triple("Mercury", "Budha", "Learning, writing, trade, communication"),
        Triple("Moon", "Chandra", "Home, travel, nurturing, emotions"),
        Triple("Saturn", "Shani", "Discipline, patience, routine work"),
        Triple("Jupiter", "Guru", "Wisdom, auspicious rituals, growth, wealth"),
        Triple("Mars", "Mangala", "Courage, sports, technical work; avoid quarrels")
    )

    private val DAY_LORD_HORA_INDEX = mapOf(
        DayOfWeek.SUNDAY to 0,
        DayOfWeek.MONDAY to 3,
        DayOfWeek.TUESDAY to 6,
        DayOfWeek.WEDNESDAY to 2,
        DayOfWeek.THURSDAY to 5,
        DayOfWeek.FRIDAY to 1,
        DayOfWeek.SATURDAY to 4
    )

    private val DAY_GOWRI_ORDER = mapOf(
        DayOfWeek.SUNDAY to listOf("Uthi", "Amirtham", "Rogam", "Labham", "Dhanam", "Sugam", "Soram", "Visham"),
        DayOfWeek.MONDAY to listOf("Amirtham", "Rogam", "Labham", "Dhanam", "Sugam", "Soram", "Visham", "Uthi"),
        DayOfWeek.TUESDAY to listOf("Rogam", "Labham", "Dhanam", "Sugam", "Soram", "Visham", "Uthi", "Amirtham"),
        DayOfWeek.WEDNESDAY to listOf("Labham", "Dhanam", "Sugam", "Soram", "Visham", "Uthi", "Amirtham", "Rogam"),
        DayOfWeek.THURSDAY to listOf("Dhanam", "Sugam", "Soram", "Visham", "Uthi", "Amirtham", "Rogam", "Labham"),
        DayOfWeek.FRIDAY to listOf("Sugam", "Soram", "Visham", "Uthi", "Amirtham", "Rogam", "Labham", "Dhanam"),
        DayOfWeek.SATURDAY to listOf("Soram", "Visham", "Uthi", "Amirtham", "Rogam", "Labham", "Dhanam", "Sugam")
    )

    private val NIGHT_GOWRI_ORDER = mapOf(
        DayOfWeek.SUNDAY to listOf("Labham", "Dhanam", "Sugam", "Soram", "Visham", "Uthi", "Amirtham", "Rogam"),
        DayOfWeek.MONDAY to listOf("Dhanam", "Sugam", "Soram", "Visham", "Uthi", "Amirtham", "Rogam", "Labham"),
        DayOfWeek.TUESDAY to listOf("Sugam", "Soram", "Visham", "Uthi", "Amirtham", "Rogam", "Labham", "Dhanam"),
        DayOfWeek.WEDNESDAY to listOf("Soram", "Visham", "Uthi", "Amirtham", "Rogam", "Labham", "Dhanam", "Sugam"),
        DayOfWeek.THURSDAY to listOf("Visham", "Uthi", "Amirtham", "Rogam", "Labham", "Dhanam", "Sugam", "Soram"),
        DayOfWeek.FRIDAY to listOf("Uthi", "Amirtham", "Rogam", "Labham", "Dhanam", "Sugam", "Soram", "Visham"),
        DayOfWeek.SATURDAY to listOf("Amirtham", "Rogam", "Labham", "Dhanam", "Sugam", "Soram", "Visham", "Uthi")
    )

    private val TIME_FMT = DateTimeFormatter.ofPattern("hh:mm a", Locale.US)

    private data class DailyCacheKey(
        val date: LocalDate,
        val cityName: String,
        val latBits: Long,
        val lonBits: Long,
        val tzBits: Long,
        val system: CalendarSystem
    )

    private data class MonthCacheKey(
        val year: Int,
        val month: Int,
        val cityName: String,
        val latBits: Long,
        val lonBits: Long,
        val tzBits: Long,
        val system: CalendarSystem
    )

    private data class CachedDay(
        val panchang: DailyPanchang,
        val sunriseMin: Double,
        val dayLen: Double
    )

    private const val MAX_DAILY_CACHE_SIZE = 180
    private const val MAX_MONTH_CACHE_SIZE = 36

    private val cacheLock = Any()

    private val dailyCache = object : LinkedHashMap<DailyCacheKey, CachedDay>(64, 0.75f, true) {
        override fun removeEldestEntry(eldest: MutableMap.MutableEntry<DailyCacheKey, CachedDay>?): Boolean =
            size > MAX_DAILY_CACHE_SIZE
    }

    private val monthFestivalCache = object : LinkedHashMap<MonthCacheKey, List<VedicFestival>>(16, 0.75f, true) {
        override fun removeEldestEntry(eldest: MutableMap.MutableEntry<MonthCacheKey, List<VedicFestival>>?): Boolean =
            size > MAX_MONTH_CACHE_SIZE
    }

    fun clearCache() {
        synchronized(cacheLock) {
            dailyCache.clear()
            monthFestivalCache.clear()
        }
    }

    private fun currentDaylightProgress(sunriseMin: Double, dayLen: Double): Float {
        if (dayLen <= 0.0) return 0f
        val nowMin = LocalTime.now().let { it.hour * 60.0 + it.minute }
        return ((nowMin - sunriseMin) / dayLen).toFloat().coerceIn(0f, 1f)
    }

    fun calculate(
        date: LocalDate,
        city: CityLocation = CityLocation.DEFAULT,
        calendarSystem: CalendarSystem = CalendarSystem.PURNIMANTA
    ): DailyPanchang {
        val key = DailyCacheKey(
            date = date,
            cityName = city.name,
            latBits = city.latitude.toRawBits(),
            lonBits = city.longitude.toRawBits(),
            tzBits = city.timezoneOffsetHours.toRawBits(),
            system = calendarSystem
        )
        synchronized(cacheLock) {
            dailyCache[key]?.let { cached ->
                return cached.panchang.copy(
                    daylightProgress = currentDaylightProgress(cached.sunriseMin, cached.dayLen)
                )
            }
        }

        val (sunriseMin, sunsetMin) = computeSunriseSunsetMinutes(date, city)
        val jdSunrise = julianDay(date, (sunriseMin / 60.0) - city.timezoneOffsetHours)

        val sunTrop = sunLongitudeTropical(jdSunrise)
        val moonTrop = moonLongitudeTropical(jdSunrise)
        val ayanamsa = lahiriAyanamsa(jdSunrise)

        val sunSid = normalizeDeg(sunTrop - ayanamsa)
        val moonSid = normalizeDeg(moonTrop - ayanamsa)

        val elongation = normalizeDeg(moonTrop - sunTrop)
        val tithiIndex = floor(elongation / 12.0).toInt().coerceIn(0, 29)
        val paksha = if (tithiIndex < 15) "Shukla Paksha" else "Krishna Paksha"
        val tithiNumberInPaksha = (tithiIndex % 15) + 1
        val tithiName = when (tithiIndex) {
            14 -> "Purnima"
            29 -> "Amavasya"
            else -> TITHI_NAMES[tithiNumberInPaksha - 1]
        }

        val tithiEndMin = findBoundaryMinutes(jdSunrise, sunriseMin, city.timezoneOffsetHours) { jd ->
            floor(normalizeDeg(moonLongitudeTropical(jd) - sunLongitudeTropical(jd)) / 12.0).toInt()
        }

        val nakSpan = 360.0 / 27.0
        val nakIndex = floor(moonSid / nakSpan).toInt().coerceIn(0, 26)
        val nakOffset = moonSid - nakIndex * nakSpan
        val nakPada = (floor(nakOffset / (nakSpan / 4.0)).toInt() + 1).coerceIn(1, 4)
        val nakEndMin = findBoundaryMinutes(jdSunrise, sunriseMin, city.timezoneOffsetHours) { jd ->
            val sid = normalizeDeg(moonLongitudeTropical(jd) - lahiriAyanamsa(jd))
            floor(sid / nakSpan).toInt()
        }

        val yogaIndex = floor(normalizeDeg(sunSid + moonSid) / nakSpan).toInt().coerceIn(0, 26)
        val karanaIndex = floor(elongation / 6.0).toInt().coerceIn(0, 59)
        val karanaName = when (karanaIndex) {
            0 -> "Kimstughna"
            57 -> "Shakuni"
            58 -> "Chatushpada"
            59 -> "Naga"
            else -> MOVABLE_KARANAS[(karanaIndex - 1) % 7]
        }

        val sunSignIndex = floor(sunSid / 30.0).toInt().coerceIn(0, 11)
        val moonSignIndex = floor(moonSid / 30.0).toInt().coerceIn(0, 11)

        // Approximate Amanta / Purnimanta lunar month from sidereal sun sign
        val baseMonthIdx = (sunSignIndex + 1) % 12
        val lunarMonthIdx = if (calendarSystem == CalendarSystem.PURNIMANTA && tithiIndex >= 15) {
            (baseMonthIdx + 1) % 12
        } else {
            baseMonthIdx
        }
        val lunarMonthName = LUNAR_MONTHS[lunarMonthIdx]
        val rituName = RITU_NAMES[lunarMonthIdx / 2]
        val ayana = if (sunSignIndex in 9..11 || sunSignIndex in 0..2) "Uttarayana" else "Dakshinayana"

        val vikramOffset = if (date.monthValue > 3 || (date.monthValue == 3 && date.dayOfMonth >= 21)) 57 else 56
        val vikramSamvat = date.year + vikramOffset
        val shakaSamvat = vikramSamvat - 135

        val dayLen = sunsetMin - sunriseMin
        val partLen = dayLen / 8.0
        val nightLen = 1440.0 - dayLen
        val nightPartLen = nightLen / 8.0

        val rahuSlot = RAHU_PART[date.dayOfWeek] ?: 2
        val yamaSlot = YAMA_PART[date.dayOfWeek] ?: 4
        val gulikaSlot = GULIKA_PART[date.dayOfWeek] ?: 6

        val rahuWindow = MuhuratWindow(
            title = "Rahu Kaal",
            category = MuhuratCategory.CUSTOM,
            timingWindow = formatRange(sunriseMin + (rahuSlot - 1) * partLen, sunriseMin + rahuSlot * partLen),
            description = "Avoid starting new auspicious ventures or long journeys.",
            auspicious = false
        )
        val yamaWindow = MuhuratWindow(
            title = "Yamaganda",
            category = MuhuratCategory.CUSTOM,
            timingWindow = formatRange(sunriseMin + (yamaSlot - 1) * partLen, sunriseMin + yamaSlot * partLen),
            description = "Unfavorable window traditionally avoided for major beginnings.",
            auspicious = false
        )
        val gulikaWindow = MuhuratWindow(
            title = "Gulika Kaal",
            category = MuhuratCategory.CUSTOM,
            timingWindow = formatRange(sunriseMin + (gulikaSlot - 1) * partLen, sunriseMin + gulikaSlot * partLen),
            description = "Planetary period considered cautious for ceremonies.",
            auspicious = false
        )

        val solarNoon = (sunriseMin + sunsetMin) / 2.0
        val abhijitHalf = dayLen / 30.0
        val abhijit = MuhuratWindow(
            title = "Abhijit Muhurat",
            category = MuhuratCategory.ABHIJIT,
            timingWindow = formatRange(solarNoon - abhijitHalf, solarNoon + abhijitHalf),
            description = "Supreme midday window ideal for initiating important work.",
            auspicious = true
        )
        val brahma = MuhuratWindow(
            title = "Brahma Muhurat",
            category = MuhuratCategory.BRAHMA,
            timingWindow = formatRange(sunriseMin - 96.0, sunriseMin - 48.0),
            description = "Pre-dawn hour sacred for meditation, japa, and study.",
            auspicious = true
        )
        val amritStart = sunriseMin + ((tithiIndex * 3 + nakIndex) % 10 + 1) * (dayLen / 13.0)
        val amrit = MuhuratWindow(
            title = "Amrit Kaal",
            category = MuhuratCategory.AMRIT,
            timingWindow = formatRange(amritStart, amritStart + 92.0),
            description = "Highly auspicious nectar window for prayers and purchases.",
            auspicious = true
        )
        val vijaya = MuhuratWindow(
            title = "Vijaya Muhurat",
            category = MuhuratCategory.VIJAYA,
            timingWindow = formatRange(solarNoon + dayLen * 0.14, solarNoon + dayLen * 0.21),
            description = "Afternoon window favoring success, launches, and contracts.",
            auspicious = true
        )
        val godhuli = MuhuratWindow(
            title = "Godhuli Muhurat",
            category = MuhuratCategory.GODHULI,
            timingWindow = formatRange(sunsetMin - 12.0, sunsetMin + 12.0),
            description = "Sacred twilight moment well-suited for evening aarti & diya.",
            auspicious = true
        )

        val durStart = sunriseMin + ((date.dayOfWeek.value * 2 + 1) % 12) * (dayLen / 15.0)
        val durMuhurtam = MuhuratWindow(
            title = "Dur Muhurtam",
            category = MuhuratCategory.CUSTOM,
            timingWindow = formatRange(durStart, durStart + (dayLen / 15.0)),
            description = "Brief inauspicious interval during the daytime cycle.",
            auspicious = false
        )

        val dayChoghadiya = (DAY_CHOGHADIYA_ORDER[date.dayOfWeek] ?: emptyList()).mapIndexed { idx, label ->
            val q = choghadiyaQuality(label)
            ChoghadiyaSlot(
                name = label,
                timingWindow = formatRange(sunriseMin + idx * partLen, sunriseMin + (idx + 1) * partLen),
                quality = q,
                guidance = choghadiyaGuidance(label),
                daySlot = true
            )
        }
        val nightChoghadiya = (NIGHT_CHOGHADIYA_ORDER[date.dayOfWeek] ?: emptyList()).mapIndexed { idx, label ->
            val q = choghadiyaQuality(label)
            ChoghadiyaSlot(
                name = label,
                timingWindow = formatRange(sunsetMin + idx * nightPartLen, sunsetMin + (idx + 1) * nightPartLen),
                quality = q,
                guidance = choghadiyaGuidance(label),
                daySlot = false
            )
        }

        // Planetary Hora (12 daytime + 12 nighttime unequal hours from sunrise)
        val dayLordIdx = DAY_LORD_HORA_INDEX[date.dayOfWeek] ?: 0
        val dayHoraLen = dayLen / 12.0
        val nightHoraLen = nightLen / 12.0
        val horaSlots = buildList {
            for (i in 0 until 24) {
                val (eng, sans, tip) = HORA_ORDER[(dayLordIdx + i) % 7]
                val isDay = i < 12
                val startM = if (isDay) sunriseMin + i * dayHoraLen else sunsetMin + (i - 12) * nightHoraLen
                val endM = if (isDay) sunriseMin + (i + 1) * dayHoraLen else sunsetMin + (i - 11) * nightHoraLen
                val fav = eng in listOf("Jupiter", "Venus", "Mercury", "Moon")
                add(
                    HoraSlot(
                        hourIndex = i + 1,
                        planetName = eng,
                        sanskritPlanet = sans,
                        timingWindow = formatRange(startM, endM),
                        qualityLabel = when (eng) {
                            "Jupiter", "Venus" -> "Shubh"
                            "Mercury", "Moon" -> "Favorable"
                            "Sun" -> "Moderate"
                            else -> "Caution"
                        },
                        favorable = fav,
                        isDaytime = isDay,
                        guidance = tip
                    )
                )
            }
        }

        // South Indian Gowri Panchangam
        val dayGowri = (DAY_GOWRI_ORDER[date.dayOfWeek] ?: emptyList()).mapIndexed { idx, name ->
            buildGowriSlot(name, sunriseMin + idx * partLen, sunriseMin + (idx + 1) * partLen, true)
        }
        val nightGowri = (NIGHT_GOWRI_ORDER[date.dayOfWeek] ?: emptyList()).mapIndexed { idx, name ->
            buildGowriSlot(name, sunsetMin + idx * nightPartLen, sunsetMin + (idx + 1) * nightPartLen, false)
        }

        val moonriseMin = normalizeMinutes(sunriseMin + (tithiIndex * 48.0) + 12.0)
        val nowMin = LocalTime.now().let { it.hour * 60.0 + it.minute }
        val progress = ((nowMin - sunriseMin) / dayLen).toFloat().coerceIn(0f, 1f)
        val moonPhaseFraction = (elongation / 360.0).toFloat()

        val (varaSanskrit, varaEnglish, dishaShool) = when (date.dayOfWeek) {
            DayOfWeek.SUNDAY -> Triple("Ravivara", "Sunday", "West")
            DayOfWeek.MONDAY -> Triple("Somavara", "Monday", "East")
            DayOfWeek.TUESDAY -> Triple("Mangalavara", "Tuesday", "North")
            DayOfWeek.WEDNESDAY -> Triple("Budhavara", "Wednesday", "North")
            DayOfWeek.THURSDAY -> Triple("Guruvara", "Thursday", "South")
            DayOfWeek.FRIDAY -> Triple("Shukravara", "Friday", "West")
            DayOfWeek.SATURDAY -> Triple("Shanivara", "Saturday", "East")
        }

        val festivals = detectFestivals(date, tithiIndex, paksha, lunarMonthName)

        val result = DailyPanchang(
            date = date,
            city = city,
            calendarSystem = calendarSystem,
            varaSanskrit = varaSanskrit,
            varaEnglish = varaEnglish,
            paksha = paksha,
            tithiNumber = tithiNumberInPaksha,
            tithiName = tithiName,
            tithiEndTime = formatMinutes(tithiEndMin),
            nakshatraIndex = nakIndex,
            nakshatraName = NAKSHATRA_NAMES[nakIndex],
            nakshatraPada = nakPada,
            nakshatraEndTime = formatMinutes(nakEndMin),
            yogaName = YOGA_NAMES[yogaIndex],
            karanaName = karanaName,
            lunarMonthName = lunarMonthName,
            vikramSamvat = vikramSamvat,
            shakaSamvat = shakaSamvat,
            rituName = rituName,
            ayana = ayana,
            sunSign = Rashi.entries[sunSignIndex],
            moonSign = Rashi.entries[moonSignIndex],
            moonSignIndex = moonSignIndex,
            sunriseTime = formatMinutes(sunriseMin),
            sunsetTime = formatMinutes(sunsetMin),
            moonriseTime = formatMinutes(moonriseMin),
            daylightProgress = progress,
            dishaShool = dishaShool,
            rahuKaal = rahuWindow,
            yamaganda = yamaWindow,
            gulikaKaal = gulikaWindow,
            auspiciousMuhurats = listOf(brahma, abhijit, amrit, vijaya, godhuli),
            inauspiciousMuhurats = listOf(rahuWindow, yamaWindow, gulikaWindow, durMuhurtam),
            dayChoghadiya = dayChoghadiya,
            nightChoghadiya = nightChoghadiya,
            festivals = festivals,
            moonPhaseFraction = moonPhaseFraction,
            horaSlots = horaSlots,
            dayGowri = dayGowri,
            nightGowri = nightGowri
        )
        synchronized(cacheLock) {
            dailyCache[key] = CachedDay(result, sunriseMin, dayLen)
        }
        return result
    }

    fun getFestivalsForMonth(
        year: Int,
        month: Int,
        city: CityLocation = CityLocation.DEFAULT,
        calendarSystem: CalendarSystem = CalendarSystem.PURNIMANTA
    ): List<VedicFestival> {
        val key = MonthCacheKey(
            year = year,
            month = month,
            cityName = city.name,
            latBits = city.latitude.toRawBits(),
            lonBits = city.longitude.toRawBits(),
            tzBits = city.timezoneOffsetHours.toRawBits(),
            system = calendarSystem
        )
        synchronized(cacheLock) {
            monthFestivalCache[key]?.let { return it }
        }
        val first = LocalDate.of(year, month, 1)
        val out = ArrayList<VedicFestival>(first.lengthOfMonth())
        for (d in 1..first.lengthOfMonth()) {
            val date = LocalDate.of(year, month, d)
            out += calculate(date, city, calendarSystem).festivals
        }
        val snapshot = out.toList()
        synchronized(cacheLock) {
            monthFestivalCache[key] = snapshot
        }
        return snapshot
    }

    private fun detectFestivals(
        date: LocalDate,
        tithiIndex: Int,
        paksha: String,
        monthName: String
    ): List<VedicFestival> {
        val list = mutableListOf<VedicFestival>()
        when (tithiIndex) {
            10 -> list += VedicFestival(date, "Shukla Ekadashi Vrat", "$monthName • Sacred to Lord Vishnu", true)
            25 -> list += VedicFestival(date, "Krishna Ekadashi Vrat", "$monthName • Fasting & Hari Smaran", true)
            14 -> list += VedicFestival(date, "$monthName Purnima", "Full moon • Satyanarayan Puja & Charity", true)
            29 -> list += VedicFestival(date, "$monthName Amavasya", "New moon • Tarpan & Ancestral Prayers", true)
            12, 27 -> list += VedicFestival(date, "Pradosh Vrat", "Twilight worship of Lord Shiva", false)
            13, 28 -> list += VedicFestival(date, "Masik Shivaratri Vrat", "Monthly night vigil & Shiva abhishek", false)
            7 -> list += VedicFestival(date, "Masik Durgashtami Vrat", "Worship of Maa Durga & Shakti", false)
            22 -> list += VedicFestival(date, "Kalashtami Vrat", "Sacred to Lord Kal Bhairav", false)
            5 -> list += VedicFestival(date, "Skanda Shashti Vrat", "Shukla Shashti • Lord Murugan worship", false)
            18 -> list += VedicFestival(date, "Sankashti Chaturthi", "Moonrise puja to Lord Ganesha", false)
            3 -> list += VedicFestival(date, "Vinayaka Chaturthi", "Shukla Chaturthi Ganesha worship", false)
        }
        // Key fixed solar observances
        when (date.monthValue to date.dayOfMonth) {
            1 to 14 -> list += VedicFestival(date, "Makar Sankranti", "Sun enters Makara • Uttarayana begins", true)
            12 to 21 -> list += VedicFestival(date, "Dakshinayana Solstice", "Winter Solstice • Solar transit observance", false)
            4 to 14 -> list += VedicFestival(date, "Mesha Sankranti", "Solar New Year across regional traditions", true)
            6 to 21 -> list += VedicFestival(date, "International Yoga Day", "Summer Solstice • Surya Namaskar observance", false)
        }
        return list
    }

    private fun choghadiyaQuality(name: String): ChoghadiyaQuality = when (name) {
        "Amrit" -> ChoghadiyaQuality.AMRIT
        "Shubh" -> ChoghadiyaQuality.SHUBH
        "Labh" -> ChoghadiyaQuality.LABH
        "Char" -> ChoghadiyaQuality.CHAR
        "Udveg" -> ChoghadiyaQuality.UDVEG
        "Rog" -> ChoghadiyaQuality.ROGA
        else -> ChoghadiyaQuality.KAAL
    }

    private fun choghadiyaGuidance(name: String): String = when (name) {
        "Amrit" -> "All auspicious work, rituals, education"
        "Shubh" -> "Ceremonies, blessings, important talks"
        "Labh" -> "Business, learning, financial planning"
        "Char" -> "Travel, errands, flexible tasks"
        "Udveg" -> "Routine duties; pause major decisions"
        "Rog" -> "Rest and health care; avoid new starts"
        else -> "Avoid auspicious beginnings and signing"
    }

    private fun buildGowriSlot(name: String, startMin: Double, endMin: Double, daySlot: Boolean): GowriSlot {
        val (quality, favorable, tip) = when (name) {
            "Amirtham" -> Triple("Best", true, "Ideal for sacred vows, travel & beginnings")
            "Sugam" -> Triple("Very Good", true, "Auspicious for family harmony & ceremonies")
            "Labham" -> Triple("Gain", true, "Great for trade, studies & agreements")
            "Dhanam" -> Triple("Wealth", true, "Favorable for finance & purchases")
            "Uthi" -> Triple("Growth", true, "Steady progress & creative efforts")
            "Rogam" -> Triple("Avoid", false, "Pause major launches; focus on rest")
            "Soram" -> Triple("Caution", false, "Protect valuables & avoid haste")
            else -> Triple("Avoid", false, "Traditionally avoided for auspicious work")
        }
        return GowriSlot(
            name = name,
            timingWindow = formatRange(startMin, endMin),
            qualityLabel = quality,
            favorable = favorable,
            daySlot = daySlot,
            guidance = tip
        )
    }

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

    private fun sunLongitudeTropical(jd: Double): Double {
        val d = jd - 2451545.0
        val g = normalizeDeg(357.529 + 0.98560028 * d)
        val q = normalizeDeg(280.459 + 0.98564736 * d)
        val gRad = g * PI / 180.0
        return normalizeDeg(q + 1.915 * sin(gRad) + 0.020 * sin(2 * gRad))
    }

    private fun moonLongitudeTropical(jd: Double): Double {
        val t = (jd - 2451545.0) / 36525.0
        val l0 = normalizeDeg(218.3164477 + 481267.88123421 * t)
        val d = normalizeDeg(297.8501921 + 445267.1114034 * t) * PI / 180.0
        val m = normalizeDeg(357.5291092 + 35999.0502909 * t) * PI / 180.0
        val mp = normalizeDeg(134.9633964 + 477198.8675055 * t) * PI / 180.0
        val f = normalizeDeg(93.2720950 + 483202.0175233 * t) * PI / 180.0
        val lon = l0 +
            6.289 * sin(mp) +
            1.274 * sin(2 * d - mp) +
            0.658 * sin(2 * d) +
            0.214 * sin(2 * mp) -
            0.186 * sin(m) -
            0.114 * sin(2 * f)
        return normalizeDeg(lon)
    }

    private fun lahiriAyanamsa(jd: Double): Double {
        val yearsFrom2000 = (jd - 2451545.0) / 365.25
        return 23.8570 + yearsFrom2000 * (50.290966 / 3600.0)
    }

    private fun computeSunriseSunsetMinutes(date: LocalDate, city: CityLocation): Pair<Double, Double> {
        val n = date.dayOfYear.toDouble()
        val gamma = 2.0 * PI / 365.0 * (n - 1.0)
        val eqTime = 229.18 * (
            0.000075 + 0.001868 * cos(gamma) - 0.032077 * sin(gamma) -
                0.014615 * cos(2 * gamma) - 0.040849 * sin(2 * gamma)
            )
        val decl = 0.006918 - 0.399912 * cos(gamma) + 0.070257 * sin(gamma) -
            0.006758 * cos(2 * gamma) + 0.000907 * sin(2 * gamma) -
            0.002697 * cos(3 * gamma) + 0.00148 * sin(3 * gamma)
        val latRad = city.latitude * PI / 180.0
        val cosHa = (cos(90.833 * PI / 180.0) / (cos(latRad) * cos(decl)) - tan(latRad) * tan(decl))
            .coerceIn(-0.999, 0.999)
        val haDeg = acos(cosHa) * 180.0 / PI
        val tzMin = city.timezoneOffsetHours * 60.0
        val sunrise = 720.0 - 4.0 * (city.longitude + haDeg) - eqTime + tzMin
        val sunset = 720.0 - 4.0 * (city.longitude - haDeg) - eqTime + tzMin
        return normalizeMinutes(sunrise) to normalizeMinutes(sunset)
    }

    private fun findBoundaryMinutes(
        jdStart: Double,
        startLocalMin: Double,
        tzOffsetHours: Double,
        bucketFn: (Double) -> Int
    ): Double {
        val initial = bucketFn(jdStart)
        var step = 0.0
        while (step < 32.0) {
            step += 0.25
            val jd = jdStart + step / 24.0
            if (bucketFn(jd) != initial) {
                return normalizeMinutes(startLocalMin + step * 60.0)
            }
        }
        return normalizeMinutes(startLocalMin + 24.0 * 60.0)
    }

    private fun normalizeDeg(deg: Double): Double {
        val mod = deg % 360.0
        return if (mod < 0) mod + 360.0 else mod
    }

    private fun normalizeMinutes(min: Double): Double {
        val mod = min % 1440.0
        return if (mod < 0) mod + 1440.0 else mod
    }

    private fun formatMinutes(minutes: Double): String {
        val total = normalizeMinutes(minutes).toInt()
        val h = (total / 60) % 24
        val m = total % 60
        return LocalTime.of(h, m).format(TIME_FMT)
    }

    private fun formatRange(startMin: Double, endMin: Double): String =
        "${formatMinutes(startMin)} - ${formatMinutes(endMin)}"
}
