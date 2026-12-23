package com.example.data.calc

import com.example.data.model.CityLocation
import com.example.data.model.DailyPanchang
import com.example.data.model.Rashi
import java.time.LocalDate
import java.time.LocalTime
import java.time.format.DateTimeFormatter

data class AntardashaPeriod(
    val mahadashaLord: String,
    val antardashaLord: String,
    val startYearMonth: String,
    val endYearMonth: String,
    val months: Int,
    val isCurrent: Boolean
)

data class SadeSatiStatus(
    val saturnRashi: Rashi,
    val moonRashi: Rashi,
    val phaseTitleEn: String,
    val phaseTitleHi: String,
    val severity: String, // "None", "Dhaiya", "Rising", "Peak", "Setting"
    val guidanceEn: String,
    val guidanceHi: String
)

data class RegionalFestivalItem(
    val nameEn: String,
    val nameHi: String,
    val region: String,
    val monthHint: String,
    val date: LocalDate
)

data class SankalpInput(
    val devoteeName: String,
    val gotra: String,
    val purposeEn: String,
    val purposeHi: String,
    val panchang: DailyPanchang
)

object AstrologyExtendedCalculator {

    private val DASHA_LORDS = listOf(
        "Ketu", "Venus", "Sun", "Moon", "Mars", "Rahu", "Jupiter", "Saturn", "Mercury"
    )
    private val DASHA_YEARS = listOf(7, 20, 6, 10, 7, 18, 16, 19, 17)

    /**
     * Approximate sidereal Saturn (Shani) transit sign by year for Sade Sati / Dhaiya phase checks.
     * Shani entered Meena on 29 March 2025, moves briefly into Mesha on 3 June 2027, returns Oct 2027,
     * and stays in Mesha through 2029.
     */
    fun approxSaturnRashi(date: LocalDate): Rashi = when {
        date.isBefore(LocalDate.of(2025, 3, 29)) -> Rashi.KUMBHA
        date.isBefore(LocalDate.of(2027, 6, 3)) -> Rashi.MEENA
        date.isBefore(LocalDate.of(2027, 10, 20)) -> Rashi.MESHA
        date.isBefore(LocalDate.of(2028, 2, 23)) -> Rashi.MEENA
        date.isBefore(LocalDate.of(2029, 8, 8)) -> Rashi.MESHA
        else -> Rashi.VRISHABHA
    }

    fun computeSadeSati(moonRashi: Rashi, onDate: LocalDate = LocalDate.now()): SadeSatiStatus {
        val saturn = approxSaturnRashi(onDate)
        val houseFromMoon = ((saturn.ordinal - moonRashi.ordinal + 12) % 12) + 1
        return when (houseFromMoon) {
            12 -> SadeSatiStatus(
                saturnRashi = saturn,
                moonRashi = moonRashi,
                phaseTitleEn = "Sade Sati • Rising Phase (1st Charan)",
                phaseTitleHi = "साढ़ेसाती • प्रथम चरण (उदय)",
                severity = "Rising",
                guidanceEn = "Saturn transits 12th from Moon. Favor patience, disciplined sleep, Saturday charity, and Hanuman Chalisa.",
                guidanceHi = "शनि चंद्र से द्वादश भाव में हैं। धैर्य रखें, शनिवार को दीपदान और हनुमान चालीसा पाठ करें।"
            )
            1 -> SadeSatiStatus(
                saturnRashi = saturn,
                moonRashi = moonRashi,
                phaseTitleEn = "Sade Sati • Peak Phase (2nd Charan)",
                phaseTitleHi = "साढ़ेसाती • द्वितीय चरण (शिखर)",
                severity = "Peak",
                guidanceEn = "Saturn transits over natal Moon. Focus on honest effort, humility, calm speech, and steady spiritual routine.",
                guidanceHi = "शनि जन्म चंद्र पर गोचर कर रहे हैं। विनम्रता, परिश्रम व नियमित साधना बनाए रखें।"
            )
            2 -> SadeSatiStatus(
                saturnRashi = saturn,
                moonRashi = moonRashi,
                phaseTitleEn = "Sade Sati • Setting Phase (3rd Charan)",
                phaseTitleHi = "साढ़ेसाती • तृतीय चरण (अस्त)",
                severity = "Setting",
                guidanceEn = "Final easing phase of Sade Sati. Steady family budgeting, gratitude, and consistent karma bring long-term relief.",
                guidanceHi = "साढ़ेसाती का अंतिम चरण। मितव्ययिता, कृतज्ञता व सत्कर्म से शांति एवं स्थिरता मिलेगी।"
            )
            4 -> SadeSatiStatus(
                saturnRashi = saturn,
                moonRashi = moonRashi,
                phaseTitleEn = "Shani Dhaiya • Kantaka Shani (4th)",
                phaseTitleHi = "शनि ढैय्या (चतुर्थ भाव)",
                severity = "Dhaiya",
                guidanceEn = "Saturn is 4th from Moon (~2.5 yrs). Tend to domestic harmony, elders' health, and steady work cadence.",
                guidanceHi = "शनि चतुर्थ भाव में हैं। गृह-शांति, बड़ों की सेवा और धैर्यपूर्वक निर्णय लाभदायक रहेंगे।"
            )
            8 -> SadeSatiStatus(
                saturnRashi = saturn,
                moonRashi = moonRashi,
                phaseTitleEn = "Shani Dhaiya • Ashtama Shani (8th)",
                phaseTitleHi = "शनि ढैय्या (अष्टम भाव)",
                severity = "Dhaiya",
                guidanceEn = "Saturn is 8th from Moon (~2.5 yrs). Avoid hasty risks; prioritize wellbeing, Mahamrityunjaya mantra, and charity.",
                guidanceHi = "शनि अष्टम भाव में हैं। जल्दबाजी से बचें, स्वास्थ्य का ध्यान रखें व महामृत्युंजय जप करें।"
            )
            else -> SadeSatiStatus(
                saturnRashi = saturn,
                moonRashi = moonRashi,
                phaseTitleEn = "No Active Sade Sati or Dhaiya",
                phaseTitleHi = "साढ़ेसाती / ढैय्या सक्रिय नहीं है",
                severity = "None",
                guidanceEn = "Saturn is currently in house $houseFromMoon from your Moon sign — a balanced period for long-term plans.",
                guidanceHi = "शनि वर्तमान में आपके चंद्र से भाव $houseFromMoon में हैं — दीर्घकालिक कार्यों हेतु अनुकूल समय।"
            )
        }
    }

    /** Computes the 9 Antardashas (Bhuktis) inside a given Mahadasha period. */
    fun computeAntardashas(period: VimshottariDashaPeriod): List<AntardashaPeriod> {
        val mahaIdx = DASHA_LORDS.indexOf(period.lord).takeIf { it >= 0 } ?: 0
        val startDate = LocalDate.of(period.startYear, 1, 1)
        val totalMonths = (period.durationYears.coerceAtLeast(1) * 12.0)
        var cursorMonths = 0.0
        val today = LocalDate.now()
        val fmt = DateTimeFormatter.ofPattern("MMM yyyy")

        return (0 until 9).map { offset ->
            val subIdx = (mahaIdx + offset) % 9
            val shareMonths = (totalMonths * (DASHA_YEARS[subIdx] / 120.0)).coerceAtLeast(1.0)
            val segStart = startDate.plusMonths(cursorMonths.toLong())
            cursorMonths += shareMonths
            val segEnd = startDate.plusMonths(cursorMonths.toLong())
            AntardashaPeriod(
                mahadashaLord = period.lord,
                antardashaLord = DASHA_LORDS[subIdx],
                startYearMonth = segStart.format(fmt),
                endYearMonth = segEnd.format(fmt),
                months = shareMonths.toInt().coerceAtLeast(1),
                isCurrent = !today.isBefore(segStart) && today.isBefore(segEnd)
            )
        }
    }

    /** Curated regional festivals across North, South, East & West India (2026–2027). */
    val REGIONAL_FESTIVALS_2026_2027: List<RegionalFestivalItem> = listOf(
        RegionalFestivalItem("Makar Sankranti / Pongal", "मकर संक्रांति / पोंगल", "Pan-India / Tamil Nadu", "Pausha", LocalDate.of(2026, 1, 14)),
        RegionalFestivalItem("Ugadi / Gudi Padwa", "उगादि / गुड़ी पड़वा", "Karnataka / AP / Maharashtra", "Chaitra", LocalDate.of(2026, 3, 19)),
        RegionalFestivalItem("Baisakhi / Vishu / Puthandu", "बैसाखी / विषु / पुथांडु", "Punjab / Kerala / Tamil Nadu", "Chaitra", LocalDate.of(2026, 4, 14)),
        RegionalFestivalItem("Onam (Thiruvonam)", "ओणम (थिरुवोणम)", "Kerala", "Shravana / Bhadrapada", LocalDate.of(2026, 8, 26)),
        RegionalFestivalItem("Ganesh Chaturthi", "गणेश चतुर्थी", "Maharashtra / Pan-India", "Bhadrapada", LocalDate.of(2026, 9, 14)),
        RegionalFestivalItem("Sharad Durga Puja (Maha Ashtami)", "दुर्गा पूजा (महा अष्टमी)", "Bengal / Assam / Odisha", "Ashwin", LocalDate.of(2026, 10, 19)),
        RegionalFestivalItem("Chhath Puja (Sandhya Arghya)", "छठ पूजा (संध्या अर्घ्य)", "Bihar / UP / Jharkhand", "Kartika", LocalDate.of(2026, 11, 15)),
        RegionalFestivalItem("Makar Sankranti / Pongal", "मकर संक्रांति / पोंगल", "Pan-India / Tamil Nadu", "Pausha", LocalDate.of(2027, 1, 15)),
        RegionalFestivalItem("Ugadi / Gudi Padwa", "उगादि / गुड़ी पड़वा", "Karnataka / AP / Maharashtra", "Chaitra", LocalDate.of(2027, 4, 7)),
        RegionalFestivalItem("Baisakhi / Vishu / Puthandu", "बैसाखी / विषु / पुथांडु", "Punjab / Kerala / Tamil Nadu", "Chaitra", LocalDate.of(2027, 4, 14)),
        RegionalFestivalItem("Onam (Thiruvonam)", "ओणम (थिरुवोणम)", "Kerala", "Bhadrapada", LocalDate.of(2027, 9, 12)),
        RegionalFestivalItem("Chhath Puja (Sandhya Arghya)", "छठ पूजा (संध्या अर्घ्य)", "Bihar / UP / Jharkhand", "Kartika", LocalDate.of(2027, 11, 4))
    )

    fun buildSankalpHindi(input: SankalpInput): String {
        val p = input.panchang
        val name = input.devoteeName.trim().ifBlank { "भक्त (अमुक नाम)" }
        val gotra = input.gotra.trim().ifBlank { "कश्यप" }
        val purpose = input.purposeHi.trim().ifBlank { "सकल मनोरथ सिद्धि एवं परिवार के कल्याण" }
        return buildString {
            appendLine("ॐ विष्णुर्विष्णुर्विष्णुः। श्रीमद्भगवतो महापुरुषस्य विष्णोराज्ञया प्रवर्तमानस्य अद्य ब्रह्मणोऽह्नि द्वितीयपरार्धे श्रीश्वेतवाराहकल्पे वैवस्वतमन्वन्तरे अष्टाविंशतितमे कलियुगे कलिप्रथमचरणे जम्बूद्वीपे भारतवर्षे भरतखण्डे आर्यावर्तान्तर्गत ")
            appendLine("${p.city.name} नगरे, विक्रम संवत् ${p.vikramSamvat}, शक संवत् ${p.shakaSamvat}, ${p.ayana}, ${p.rituName} ऋतु, ${p.lunarMonthName} मास, ${p.paksha}, ${p.tithiName} तिथि, ${p.varaSanskrit} वासरे, ${p.nakshatraName} नक्षत्रे, ${p.yogaName} योगे, ${p.karanaName} करणे, ")
            appendLine("${p.moonSign.sanskritName} राशिस्थिते चन्द्रे, ${p.sunSign.sanskritName} राशिस्थिते सूर्ये,")
            appendLine("अहं $gotra गोत्रोत्पन्नः/गोत्रोत्पन्ना $name सपरिवारः/सपरिवारा $purpose निमित्तं श्रद्धाभक्तिपूर्वकं पूजनं/पाठं करिष्ये।")
            append("ॐ तत् सत् श्री परब्रह्मार्पणमस्तु।")
        }
    }

    fun buildSankalpEnglish(input: SankalpInput): String {
        val p = input.panchang
        val name = input.devoteeName.trim().ifBlank { "[Your Name]" }
        val gotra = input.gotra.trim().ifBlank { "Kashyapa" }
        val purpose = input.purposeEn.trim().ifBlank { "peace, wellbeing, and spiritual grace for my family" }
        return buildString {
            appendLine("Om Vishnuh Vishnuh Vishnuh. Today in the sacred land of Bharata, at ${p.city.name},")
            appendLine("during Vikram Samvat ${p.vikramSamvat} (Shaka ${p.shakaSamvat}), ${p.ayana}, ${p.rituName} season,")
            appendLine("${p.lunarMonthName} month, ${p.paksha}, ${p.tithiName} tithi, on ${p.varaEnglish} (${p.varaSanskrit}),")
            appendLine("under ${p.nakshatraName} nakshatra, ${p.yogaName} yoga, ${p.karanaName} karana,")
            appendLine("with Moon in ${p.moonSign.sanskritName} and Sun in ${p.sunSign.sanskritName},")
            appendLine("I, $name of $gotra Gotra, along with my family, humbly offer this prayer and sankalp for $purpose.")
            append("Om Tat Sat — offered unto the Supreme Divine.")
        }
    }

    /** Formats a daily time window relative to sunrise/sunset string ("06:15 AM"). */
    fun computeSandhyaTimes(sunriseStr: String, sunsetStr: String): List<Triple<String, String, String>> {
        val fmt12 = DateTimeFormatter.ofPattern("hh:mm a")
        val sunrise = runCatching { LocalTime.parse(sunriseStr.trim().uppercase(), fmt12) }.getOrDefault(LocalTime.of(6, 15))
        val sunset = runCatching { LocalTime.parse(sunsetStr.trim().uppercase(), fmt12) }.getOrDefault(LocalTime.of(18, 0))
        val brahmaStart = sunrise.minusMinutes(96)
        val brahmaEnd = sunrise.minusMinutes(48)
        val noonStart = LocalTime.of(11, 45)
        val noonEnd = LocalTime.of(12, 35)
        val sayamStart = sunset.minusMinutes(20)
        val sayamEnd = sunset.plusMinutes(30)

        fun range(a: LocalTime, b: LocalTime) = "${a.format(fmt12)} – ${b.format(fmt12)}"

        return listOf(
            Triple("brahma", "Brahma Muhurta", range(brahmaStart, brahmaEnd)),
            Triple("pratah", "Pratah Sandhya & Surya Arghya", range(sunrise.minusMinutes(24), sunrise.plusMinutes(30))),
            Triple("madhyahna", "Madhyahna Sandhya & Naivedya", range(noonStart, noonEnd)),
            Triple("sayam", "Sayam Sandhya & Deepdaan", range(sayamStart, sayamEnd))
        )
    }

    /** Resolves upcoming Gregorian date(s) for a family ancestral tithi (Pitru / Punyatithi). */
    fun resolveAnnualTithiDate(
        monthKeyword: String,
        paksha: String,
        tithiNumber: Int,
        city: CityLocation,
        fromDate: LocalDate = LocalDate.now()
    ): LocalDate? = VedicExtrasCalculator.findNextDateForTithi(
        targetPaksha = paksha,
        targetTithiNumber = tithiNumber,
        targetMonthKeyword = monthKeyword,
        fromDate = fromDate,
        city = city
    ).firstOrNull()?.date
}
