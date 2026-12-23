package com.example.data.calc

import com.example.data.model.CityLocation
import java.time.LocalDate
import kotlin.math.PI
import kotlin.math.cos

data class MoonPhaseInfo(
    val date: LocalDate,
    val phaseFraction: Float,        // 0.0 = New Moon, 0.5 = Full Moon, 1.0 = Next New Moon
    val illuminationPercent: Int,    // 0..100
    val isWaxing: Boolean,
    val phaseNameEn: String,
    val phaseNameHi: String,
    val moonriseTime: String,
    val tithiName: String,
    val paksha: String,
    val isChandraDarshan: Boolean,
    val isSankashti: Boolean,
    val isPurnima: Boolean,
    val isAmavasya: Boolean
)

data class UpcomingMoonEvents(
    val nextPurnima: LocalDate?,
    val nextAmavasya: LocalDate?,
    val nextSankashti: LocalDate?,
    val nextChandraDarshan: LocalDate?
)

object MoonPhaseCalculator {

    fun calculate(date: LocalDate, city: CityLocation): MoonPhaseInfo {
        val p = PanchangCalculator.calculate(date, city)
        val frac = p.moonPhaseFraction.coerceIn(0f, 1f)
        // Illumination follows (1 - cos(2*pi*f)) / 2
        val illum = (((1.0 - cos(2.0 * PI * frac.toDouble())) / 2.0) * 100.0)
            .toInt()
            .coerceIn(0, 100)
        val isWaxing = frac <= 0.5f

        val (nameEn, nameHi) = when {
            frac < 0.04f || frac > 0.96f -> "New Moon (Amavasya)" to "अमावस्या"
            frac < 0.22f -> "Waxing Crescent" to "शुक्ल बालचंद्र"
            frac < 0.28f -> "First Quarter (Ashtami)" to "शुक्ल अष्टमी अर्धचंद्र"
            frac < 0.46f -> "Waxing Gibbous" to "शुक्ल पक्ष वर्धमान चंद्र"
            frac <= 0.54f -> "Full Moon (Purnima)" to "पूर्णिमा"
            frac < 0.72f -> "Waning Gibbous" to "कृष्ण पक्ष क्षीयमाण चंद्र"
            frac < 0.78f -> "Last Quarter (Ashtami)" to "कृष्ण अष्टमी अर्धचंद्र"
            else -> "Waning Crescent" to "कृष्ण पक्ष चंद्र"
        }

        val isShukla = p.paksha.contains("Shukla", ignoreCase = true)
        val isKrishna = p.paksha.contains("Krishna", ignoreCase = true)
        val isChandraDarshan = isShukla && p.tithiNumber in 1..2
        val isSankashti = isKrishna && p.tithiNumber == 4
        val isPurnima = isShukla && p.tithiNumber == 15
        val isAmavasya = isKrishna && p.tithiNumber == 15

        return MoonPhaseInfo(
            date = date,
            phaseFraction = frac,
            illuminationPercent = illum,
            isWaxing = isWaxing,
            phaseNameEn = nameEn,
            phaseNameHi = nameHi,
            moonriseTime = p.moonriseTime,
            tithiName = p.tithiName,
            paksha = p.paksha,
            isChandraDarshan = isChandraDarshan,
            isSankashti = isSankashti,
            isPurnima = isPurnima,
            isAmavasya = isAmavasya
        )
    }

    fun upcomingEvents(fromDate: LocalDate, city: CityLocation): UpcomingMoonEvents {
        var nextPurnima: LocalDate? = null
        var nextAmavasya: LocalDate? = null
        var nextSankashti: LocalDate? = null
        var nextChandraDarshan: LocalDate? = null

        for (offset in 0L..45L) {
            val d = fromDate.plusDays(offset)
            val info = calculate(d, city)
            if (nextPurnima == null && info.isPurnima) nextPurnima = d
            if (nextAmavasya == null && info.isAmavasya) nextAmavasya = d
            if (nextSankashti == null && info.isSankashti) nextSankashti = d
            if (nextChandraDarshan == null && info.isChandraDarshan && offset >= 0) nextChandraDarshan = d
            if (nextPurnima != null && nextAmavasya != null && nextSankashti != null && nextChandraDarshan != null) {
                break
            }
        }
        return UpcomingMoonEvents(
            nextPurnima = nextPurnima,
            nextAmavasya = nextAmavasya,
            nextSankashti = nextSankashti,
            nextChandraDarshan = nextChandraDarshan
        )
    }

    fun nextDaysCycle(startDate: LocalDate, count: Int, city: CityLocation): List<MoonPhaseInfo> =
        (0L until count.coerceIn(7, 35).toLong()).map { offset ->
            calculate(startDate.plusDays(offset), city)
        }
}
