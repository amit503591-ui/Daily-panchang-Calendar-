package com.example.data.calc

import com.example.data.model.DailyPanchang
import com.example.data.model.GrahanEvent
import com.example.data.model.PlanetaryTransit
import java.time.LocalDate

data class EkadashiParanaInfo(
    val date: LocalDate,
    val title: String,
    val titleHi: String,
    val fastDate: LocalDate,
    val paranaWindow: String,
    val paranaNoteEn: String,
    val paranaNoteHi: String
)

/**
 * Offline reference catalog for upcoming Surya/Chandra Grahan (2025–2028) with Sutak timings,
 * major Gochar/planetary transits, and Ekadashi Parana window calculation.
 */
object GrahanAndTransitData {

    val GRAHAN_EVENTS: List<GrahanEvent> = listOf(
        GrahanEvent(
            LocalDate.of(2026, 2, 17),
            "Annular Surya Grahan (Solar Eclipse)", "वलयाकार सूर्य ग्रहण",
            "Solar Eclipse", "Mostly Antarctica / Southern Ocean (Not visible in India)",
            "भारत में दृश्य नहीं (सूतक मान्य नहीं)",
            "03:26 PM IST", "05:42 PM IST", "07:57 PM IST",
            "No Sutak in India",
            "Regular daily pujas and temple schedules proceed normally in India.",
            "भारत में दृश्य न होने के कारण सूतक काल मान्य नहीं है।"
        ),
        GrahanEvent(
            LocalDate.of(2026, 3, 3),
            "Total Chandra Grahan (Lunar Eclipse)", "खग्रास चंद्र ग्रहण",
            "Lunar Eclipse", "Visible in parts of East & North-East India",
            "पूर्वी एवं पूर्वोत्तर भारत में आंशिक दृश्य",
            "03:20 PM IST", "05:04 PM IST", "06:47 PM IST",
            "Sutak begins ~06:20 AM IST (9 hrs before)",
            "Traditional guidance favors mantra jaap, charity, and bathing after eclipse concludes.",
            "ग्रहण काल में मंत्र जप, ध्यान और समाप्ति के बाद स्नान व दान शुभ माना जाता है।"
        ),
        GrahanEvent(
            LocalDate.of(2026, 8, 12),
            "Total Surya Grahan (Solar Eclipse)", "पूर्ण सूर्य ग्रहण",
            "Solar Eclipse", "Greenland, Iceland, Spain (Not visible in India)",
            "भारत में दृश्य नहीं (सूतक मान्य नहीं)",
            "09:04 PM IST", "11:16 PM IST", "01:28 AM IST",
            "No Sutak in India",
            "Since it occurs after sunset across India, no Sutak restrictions apply locally.",
            "भारत में रात्रि होने से यह दृश्य नहीं होगा और सूतक लागू नहीं होगा।"
        ),
        GrahanEvent(
            LocalDate.of(2026, 8, 28),
            "Partial Chandra Grahan (Lunar Eclipse)", "आंशिक चंद्र ग्रहण",
            "Lunar Eclipse", "Americas, Europe, Africa (Minimal in India)",
            "भारत में सामान्यतः अदृश्य",
            "07:03 AM IST", "09:42 AM IST", "12:22 PM IST",
            "Check local city visibility",
            "Use eclipse hours peacefully for Gayatri or Mahamrityunjaya mantra contemplation.",
            "ध्यान एवं गायत्री/महामृत्युंजय जप के लिए शांत समय।"
        ),
        GrahanEvent(
            LocalDate.of(2027, 2, 6),
            "Annular Surya Grahan (Solar Eclipse)", "वलयाकार सूर्य ग्रहण",
            "Solar Eclipse", "South America & West Africa (Not visible in India)",
            "भारत में दृश्य नहीं",
            "06:16 PM IST", "09:29 PM IST", "12:41 AM IST",
            "No Sutak in India",
            "Observe normal daily Panchang timings in India.",
            "भारत में सामान्य पंचांग नियम लागू रहेंगे।"
        ),
        GrahanEvent(
            LocalDate.of(2027, 8, 2),
            "Total Surya Grahan (Solar Eclipse)", "पूर्ण सूर्य ग्रहण",
            "Solar Eclipse", "North Africa, Middle East & partial western India",
            "पश्चिमी भारत के कुछ क्षेत्रों में आंशिक दृश्य",
            "01:15 PM IST", "03:36 PM IST", "05:56 PM IST",
            "Sutak begins 12 hrs prior where visible",
            "Confirm exact local city contact times; never look directly at the Sun without eclipse glasses.",
            "सूर्य ग्रहण को कभी भी नग्न आँखों से न देखें।"
        ),
        GrahanEvent(
            LocalDate.of(2028, 12, 31),
            "Total Chandra Grahan (Lunar Eclipse)", "खग्रास चंद्र ग्रहण",
            "Lunar Eclipse", "Visible across India, Asia & Europe",
            "संपूर्ण भारत में दृश्य",
            "08:23 PM IST", "10:22 PM IST", "12:20 AM IST",
            "Sutak begins ~11:23 AM IST (9 hrs before)",
            "Highly auspicious night for Vishnu Sahasranama and peaceful meditation.",
            "विष्णु सहस्रनाम और ध्यान साधना के लिए उत्तम समय।"
        )
    )

    val PLANETARY_TRANSITS: List<PlanetaryTransit> = listOf(
        PlanetaryTransit(
            LocalDate.of(2026, 1, 14), "Sun (Surya)", "सूर्य (मकर संक्रांति)",
            "Dhanu", "Makara", "Makar Sankranti • Uttarayan begins", "मकर संक्रांति • उत्तरायण प्रारंभ"
        ),
        PlanetaryTransit(
            LocalDate.of(2026, 4, 14), "Sun (Surya)", "सूर्य (मेष संक्रांति)",
            "Meena", "Mesha", "Mesha Sankranti • Solar New Year", "मेष संक्रांति • सौर नववर्ष"
        ),
        PlanetaryTransit(
            LocalDate.of(2026, 6, 2), "Jupiter (Guru)", "बृहस्पति (गुरु गोचर)",
            "Mithuna", "Karka", "Jupiter exalted in Cancer • auspicious for learning", "गुरु कर्क राशि में उच्च • शिक्षा व शुभ कार्य अनुकूल"
        ),
        PlanetaryTransit(
            LocalDate.of(2026, 10, 31), "Jupiter (Guru)", "बृहस्पति (सिंह प्रवेश)",
            "Karka", "Simha", "Guru moves into Leo for growth & leadership", "गुरु सिंह राशि में प्रवेश • नेतृत्व व प्रगति"
        ),
        PlanetaryTransit(
            LocalDate.of(2026, 12, 5), "Rahu / Ketu", "राहु / केतु गोचर",
            "Kumbha / Simha", "Makara / Karka", "Major karmic axis shift every 18 months", "18 माह बाद राहु-केतु का प्रमुख राशि परिवर्तन"
        ),
        PlanetaryTransit(
            LocalDate.of(2027, 1, 14), "Sun (Surya)", "सूर्य (मकर संक्रांति)",
            "Dhanu", "Makara", "Makar Sankranti • Uttarayan", "मकर संक्रांति • उत्तरायण"
        ),
        PlanetaryTransit(
            LocalDate.of(2027, 6, 3), "Saturn (Shani)", "शनि (मेष गोचर)",
            "Meena", "Mesha", "Saturn enters Aries • patience & discipline", "शनि मेष राशि में प्रवेश • धैर्य व अनुशासन"
        )
    )

    fun nextEkadashiParanaFrom(panchang: DailyPanchang): EkadashiParanaInfo {
        val tithi = panchang.tithiNumber
        // Estimate days until next Ekadashi (11 or 26)
        val daysToNext = when {
            tithi == 11 || tithi == 26 -> 0
            tithi < 11 -> 11 - tithi
            tithi < 26 -> 26 - tithi
            else -> (30 - tithi) + 11
        }
        val ekadashiDate = panchang.date.plusDays(daysToNext.toLong())
        val paranaDate = ekadashiDate.plusDays(1)
        return EkadashiParanaInfo(
            date = paranaDate,
            title = if (tithi == 11 || tithi == 26) "Today is Ekadashi Vrat!" else "Upcoming Ekadashi Parana",
            titleHi = if (tithi == 11 || tithi == 26) "आज एकादशी व्रत है!" else "आगामी एकादशी पारण",
            fastDate = ekadashiDate,
            paranaWindow = "${panchang.sunriseTime} – ~08:45 AM",
            paranaNoteEn = "Break the fast during Dwadashi morning after sunrise and Hari Vasara, offering Tulsi water first.",
            paranaNoteHi = "द्वादशी की प्रातः सूर्योदय व हरिवासर के बाद तुलसी-जल लेकर सात्विक भोजन से पारण करें।"
        )
    }
}
