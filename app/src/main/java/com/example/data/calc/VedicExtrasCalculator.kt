package com.example.data.calc

import com.example.data.model.AppLanguage
import com.example.data.model.ChoghadiyaSlot
import com.example.data.model.CityLocation
import com.example.data.model.DailyPanchang
import com.example.data.model.HoraSlot
import com.example.data.model.Rashi
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.LocalTime
import java.time.format.DateTimeFormatter
import java.util.Locale
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.sin
import kotlin.math.sqrt

data class DishaShoolInfo(
    val direction: String,
    val directionHi: String,
    val remedy: String,
    val remedyHi: String,
    val safeWindows: String
)

data class SpecialYogaAlert(
    val id: String,
    val title: String,
    val titleHi: String,
    val guidance: String,
    val guidanceHi: String,
    val caution: Boolean
)

data class PersonalBala(
    val tarabalaName: String,
    val tarabalaNameHi: String,
    val tarabalaNumber: Int,
    val tarabalaFavorable: Boolean,
    val chandrabalaHouse: Int,
    val chandrabalaFavorable: Boolean,
    val combinedScore: Int
)

data class DayPersonalBala(
    val date: LocalDate,
    val nakshatraName: String,
    val tithiName: String,
    val moonSignName: String,
    val bala: PersonalBala
)

data class TaraAstaWindow(
    val planetEn: String,
    val planetHi: String,
    val startDate: LocalDate,
    val endDate: LocalDate
)

data class ActiveSlotStatus(
    val title: String,
    val timingWindow: String,
    val remainingMinutes: Int,
    val progress: Float,
    val favorable: Boolean,
    val nextFavorableTitle: String?,
    val nextFavorableWindow: String?
)

data class Subhashitam(
    val id: Int,
    val source: String,
    val sanskrit: String,
    val meaningEn: String,
    val meaningHi: String
)

data class VratVidhiGuide(
    val id: String,
    val title: String,
    val titleHi: String,
    val deity: String,
    val paranaTip: String,
    val paranaTipHi: String,
    val steps: List<String>,
    val stepsHi: List<String>,
    val samagri: List<String>,
    val samagriHi: List<String>
)

data class TempleAartiTiming(
    val name: String,
    val nameHi: String,
    val hour: Int,
    val minute: Int,
    val displayTime: String
)

object VedicExtrasCalculator {

    val NAKSHATRA_NAMES = listOf(
        "Ashwini", "Bharani", "Krittika", "Rohini", "Mrigashira", "Ardra",
        "Punarvasu", "Pushya", "Ashlesha", "Magha", "Purva Phalguni", "Uttara Phalguni",
        "Hasta", "Chitra", "Swati", "Vishakha", "Anuradha", "Jyeshtha",
        "Mula", "Purva Ashadha", "Uttara Ashadha", "Shravana", "Dhanishta", "Shatabhisha",
        "Purva Bhadrapada", "Uttara Bhadrapada", "Revati"
    )

    val NAKSHATRA_NAMES_HI = listOf(
        "अश्विनी", "भरणी", "कृत्तिका", "रोहिणी", "मृगशिरा", "आर्द्रा",
        "पुनर्वसु", "पुष्य", "आश्लेषा", "मघा", "पूर्वाफाल्गुनी", "उत्तराफाल्गुनी",
        "हस्त", "चित्रा", "स्वाति", "विशाखा", "अनुराधा", "ज्येष्ठा",
        "मूल", "पूर्वाषाढ़ा", "उत्तराषाढ़ा", "श्रवण", "धनिष्ठा", "शतभिषा",
        "पूर्वभाद्रपद", "उत्तरभाद्रपद", "रेवती"
    )

    private val TARA_INFO = listOf(
        Triple(1, "Janma", "जन्म") to false,
        Triple(2, "Sampat (Wealth)", "सम्पत") to true,
        Triple(3, "Vipat (Caution)", "विपत") to false,
        Triple(4, "Kshema (Well-being)", "क्षेम") to true,
        Triple(5, "Pratyari (Obstacle)", "प्रत्यरि") to false,
        Triple(6, "Sadhaka (Success)", "साधक") to true,
        Triple(7, "Naidhana (Avoid)", "नैधन") to false,
        Triple(8, "Mitra (Friendly)", "मित्र") to true,
        Triple(9, "Param Mitra (Best)", "परम मित्र") to true
    )

    private val GAND_MOOL_INDICES = setOf(0, 8, 9, 17, 18, 26)
    private val PANCHAK_INDICES = setOf(22, 23, 24, 25, 26)

    private val TIME_FMT = DateTimeFormatter.ofPattern("hh:mm a", Locale.US)

    fun dishaShoolFor(day: DayOfWeek): DishaShoolInfo = when (day) {
        DayOfWeek.SUNDAY -> DishaShoolInfo(
            direction = "West",
            directionHi = "पश्चिम",
            remedy = "Have a small piece of ghee or paan before departing.",
            remedyHi = "प्रस्थान से पूर्व घी या पान ग्रहण करें।",
            safeWindows = "East, North, South"
        )
        DayOfWeek.MONDAY -> DishaShoolInfo(
            direction = "East",
            directionHi = "पूर्व",
            remedy = "Look in a mirror and sip water or milk before starting.",
            remedyHi = "प्रस्थान से पूर्व दर्पण देखें और दूध/जल पिएं।",
            safeWindows = "West, North, South"
        )
        DayOfWeek.TUESDAY -> DishaShoolInfo(
            direction = "North",
            directionHi = "उत्तर",
            remedy = "Take a small piece of jaggery (gud) with water.",
            remedyHi = "प्रस्थान से पूर्व गुड़ ग्रहण करें।",
            safeWindows = "East, West, South"
        )
        DayOfWeek.WEDNESDAY -> DishaShoolInfo(
            direction = "North",
            directionHi = "उत्तर",
            remedy = "Have a few coriander seeds (dhaniya) or sesame (til).",
            remedyHi = "प्रस्थान से पूर्व धनिया या तिल ग्रहण करें।",
            safeWindows = "East, West, South"
        )
        DayOfWeek.THURSDAY -> DishaShoolInfo(
            direction = "South",
            directionHi = "दक्षिण",
            remedy = "Take a spoonful of curd (dahi) or cumin seeds.",
            remedyHi = "प्रस्थान से पूर्व दही या जीरा ग्रहण करें।",
            safeWindows = "East, West, North"
        )
        DayOfWeek.FRIDAY -> DishaShoolInfo(
            direction = "West",
            directionHi = "पश्चिम",
            remedy = "Consume a bit of barley (jau) or sweet curd.",
            remedyHi = "प्रस्थान से पूर्व जौ या दही ग्रहण करें।",
            safeWindows = "East, North, South"
        )
        DayOfWeek.SATURDAY -> DishaShoolInfo(
            direction = "East",
            directionHi = "पूर्व",
            remedy = "Have ginger (adrak) or urad before travel.",
            remedyHi = "प्रस्थान से पूर्व अदरक या उड़द ग्रहण करें।",
            safeWindows = "West, North, South"
        )
    }

    fun detectSpecialYogas(panchang: DailyPanchang): List<SpecialYogaAlert> {
        val alerts = mutableListOf<SpecialYogaAlert>()
        if (panchang.nakshatraIndex in PANCHAK_INDICES) {
            val isSevere = panchang.date.dayOfWeek == DayOfWeek.SUNDAY || panchang.date.dayOfWeek == DayOfWeek.TUESDAY
            alerts += SpecialYogaAlert(
                id = "panchak",
                title = if (isSevere) "Panchak Active (Caution)" else "Panchak Active",
                titleHi = if (isSevere) "पंचक सक्रिय (सावधानी)" else "पंचक सक्रिय",
                guidance = "Moon transits ${panchang.nakshatraName}. Avoid south-bound travel, roof construction & fuel storage.",
                guidanceHi = "चंद्रमा ${NAKSHATRA_NAMES_HI.getOrElse(panchang.nakshatraIndex) { panchang.nakshatraName }} नक्षत्र में है। दक्षिण यात्रा, छत ढलाई और ईंधन संग्रह से बचें।",
                caution = true
            )
        }
        if (panchang.karanaName.contains("Vishti", ignoreCase = true) ||
            panchang.karanaName.contains("Bhadra", ignoreCase = true)
        ) {
            alerts += SpecialYogaAlert(
                id = "bhadra",
                title = "Bhadra (Vishti Karana)",
                titleHi = "भद्रा (विष्टि करण)",
                guidance = "Avoid auspicious launches, weddings, and Raksha Bandhan rituals during Bhadra.",
                guidanceHi = "भद्रा के दौरान शुभ कार्य, विवाह और नए आरंभ से बचें।",
                caution = true
            )
        }
        if (panchang.nakshatraIndex in GAND_MOOL_INDICES) {
            alerts += SpecialYogaAlert(
                id = "gand_mool",
                title = "Gand Mool Nakshatra (${panchang.nakshatraName})",
                titleHi = "गण्डमूल नक्षत्र (${NAKSHATRA_NAMES_HI.getOrElse(panchang.nakshatraIndex) { panchang.nakshatraName }})",
                guidance = "Traditional nakshatra junction. Consult a priest for Mool Shanti if a child is born today.",
                guidanceHi = "यह संधि नक्षत्र है। आज जन्म लेने वाले शिशु हेतु मूल शांति परामर्श लें।",
                caution = true
            )
        }
        if (panchang.date.dayOfWeek == DayOfWeek.SUNDAY && panchang.nakshatraIndex == 12 ||
            panchang.date.dayOfWeek == DayOfWeek.THURSDAY && panchang.nakshatraIndex == 7
        ) {
            alerts += SpecialYogaAlert(
                id = "amrit_siddhi",
                title = "Auspicious Siddha Yoga",
                titleHi = "शुभ सिद्ध योग",
                guidance = "Rare high-merit alignment favorable for learning, charity, and new ventures.",
                guidanceHi = "अध्ययन, दान और शुभ प्रारंभ के लिए अत्यंत फलदायी योग।",
                caution = false
            )
        }
        activeTaraAstaOn(panchang.date).forEach { w ->
            alerts += SpecialYogaAlert(
                id = "tara_asta_${w.planetEn.lowercase()}",
                title = "${w.planetEn} Tara Asta (Combust)",
                titleHi = "${w.planetHi} तारा अस्त",
                guidance = "Traditional window (${w.startDate} – ${w.endDate}) to avoid marriages & Griha Pravesh.",
                guidanceHi = "पारंपरिक रूप से (${w.startDate} – ${w.endDate}) विवाह एवं गृह प्रवेश हेतु वर्जित अवधि।",
                caution = true
            )
        }
        return alerts
    }

    /** Representative Guru (Jupiter) & Shukra (Venus) Tara Asta combustion windows for 2026–2028. */
    val TARA_ASTA_PERIODS: List<TaraAstaWindow> = listOf(
        TaraAstaWindow("Shukra (Venus)", "शुक्र", LocalDate.of(2025, 12, 11), LocalDate.of(2026, 2, 1)),
        TaraAstaWindow("Guru (Jupiter)", "गुरु", LocalDate.of(2026, 7, 14), LocalDate.of(2026, 8, 12)),
        TaraAstaWindow("Shukra (Venus)", "शुक्र", LocalDate.of(2026, 10, 14), LocalDate.of(2026, 11, 2)),
        TaraAstaWindow("Guru (Jupiter)", "गुरु", LocalDate.of(2027, 8, 19), LocalDate.of(2027, 9, 17)),
        TaraAstaWindow("Shukra (Venus)", "शुक्र", LocalDate.of(2028, 5, 22), LocalDate.of(2028, 6, 10)),
        TaraAstaWindow("Guru (Jupiter)", "गुरु", LocalDate.of(2028, 9, 25), LocalDate.of(2028, 10, 24))
    )

    fun activeTaraAstaOn(date: LocalDate): List<TaraAstaWindow> =
        TARA_ASTA_PERIODS.filter { !date.isBefore(it.startDate) && !date.isAfter(it.endDate) }

    fun calculate7DayPersonalBala(
        birthRashi: Rashi,
        birthNakshatraIndex: Int,
        startDate: LocalDate,
        city: CityLocation
    ): List<DayPersonalBala> = (0L..6L).map { offset ->
        val date = startDate.plusDays(offset)
        val p = PanchangCalculator.calculate(date, city)
        val rashi = Rashi.entries.getOrElse(p.moonSignIndex) { Rashi.MESHA }
        DayPersonalBala(
            date = date,
            nakshatraName = p.nakshatraName,
            tithiName = p.tithiName,
            moonSignName = rashi.englishName,
            bala = calculatePersonalBala(birthRashi, birthNakshatraIndex, p)
        )
    }

    /**
     * Reverse Tithi Finder: scans forward from [fromDate] up to 410 days to locate the next
     * Gregorian date matching the target Paksha + Tithi number (1..15) and optional lunar month keyword.
     */
    fun findNextDateForTithi(
        targetPaksha: String,
        targetTithiNumber: Int,
        targetMonthKeyword: String? = null,
        fromDate: LocalDate,
        city: CityLocation
    ): List<DailyPanchang> {
        val safeNum = targetTithiNumber.coerceIn(1, 15)
        val matches = mutableListOf<DailyPanchang>()
        val normalizedMonth = targetMonthKeyword?.trim()?.takeIf { it.isNotBlank() && !it.equals("Any", ignoreCase = true) }
        val targetPakshaKey = if (targetPaksha.contains("Krishna", ignoreCase = true)) "krishna" else "shukla"
        for (dayOffset in 0L..420L) {
            val d = fromDate.plusDays(dayOffset)
            val p = PanchangCalculator.calculate(d, city)
            val pakshaMatch = p.paksha.contains(targetPakshaKey, ignoreCase = true)
            val numMatch = p.tithiNumber == safeNum
            val monthMatch = normalizedMonth == null || p.lunarMonthName.contains(normalizedMonth, ignoreCase = true)
            if (pakshaMatch && numMatch && monthMatch) {
                matches += p
                if (matches.size >= 3) break
            }
        }
        return matches
    }

    fun calculatePersonalBala(
        birthRashi: Rashi,
        birthNakshatraIndex: Int,
        panchang: DailyPanchang
    ): PersonalBala {
        val safeBirthNak = birthNakshatraIndex.coerceIn(0, 26)
        val deltaNak = ((panchang.nakshatraIndex - safeBirthNak + 27) % 27)
        val taraIdx = deltaNak % 9
        val (taraNames, taraGood) = TARA_INFO[taraIdx]

        val birthHouse = Rashi.entries.indexOf(birthRashi).coerceAtLeast(0)
        val houseFromBirth = ((panchang.moonSignIndex - birthHouse + 12) % 12) + 1
        val chandraGood = houseFromBirth in setOf(1, 3, 6, 7, 10, 11)

        val score = (if (taraGood) 50 else 24) + (if (chandraGood) 45 else 20)
        return PersonalBala(
            tarabalaName = taraNames.second,
            tarabalaNameHi = taraNames.third,
            tarabalaNumber = taraNames.first,
            tarabalaFavorable = taraGood,
            chandrabalaHouse = houseFromBirth,
            chandrabalaFavorable = chandraGood,
            combinedScore = score.coerceIn(0, 100)
        )
    }

    fun findActiveChoghadiya(
        slots: List<ChoghadiyaSlot>,
        now: LocalTime = LocalTime.now()
    ): ActiveSlotStatus? {
        val nowMin = now.hour * 60 + now.minute
        slots.forEachIndexed { idx, slot ->
            val range = parseRangeMinutes(slot.timingWindow) ?: return@forEachIndexed
            if (isMinuteInside(nowMin, range.first, range.second)) {
                val (total, elapsed, remaining) = progressMinutes(nowMin, range.first, range.second)
                val nextFav = slots.drop(idx + 1).firstOrNull { it.quality.isFavorable }
                return ActiveSlotStatus(
                    title = "${slot.name} (${slot.quality.label})",
                    timingWindow = slot.timingWindow,
                    remainingMinutes = remaining,
                    progress = if (total > 0) (elapsed.toFloat() / total).coerceIn(0f, 1f) else 0f,
                    favorable = slot.quality.isFavorable,
                    nextFavorableTitle = nextFav?.name,
                    nextFavorableWindow = nextFav?.timingWindow
                )
            }
        }
        return null
    }

    fun findActiveHora(
        horas: List<HoraSlot>,
        now: LocalTime = LocalTime.now()
    ): ActiveSlotStatus? {
        val nowMin = now.hour * 60 + now.minute
        horas.forEachIndexed { idx, hora ->
            val range = parseRangeMinutes(hora.timingWindow) ?: return@forEachIndexed
            if (isMinuteInside(nowMin, range.first, range.second)) {
                val (total, elapsed, remaining) = progressMinutes(nowMin, range.first, range.second)
                val nextFav = horas.drop(idx + 1).firstOrNull { it.favorable }
                return ActiveSlotStatus(
                    title = "${hora.sanskritPlanet} (${hora.planetName}) Hora",
                    timingWindow = hora.timingWindow,
                    remainingMinutes = remaining,
                    progress = if (total > 0) (elapsed.toFloat() / total).coerceIn(0f, 1f) else 0f,
                    favorable = hora.favorable,
                    nextFavorableTitle = nextFav?.let { "${it.sanskritPlanet} Hora" },
                    nextFavorableWindow = nextFav?.timingWindow
                )
            }
        }
        return null
    }

    private fun parseRangeMinutes(range: String): Pair<Int, Int>? {
        val parts = range.split("-").map { it.trim() }
        if (parts.size != 2) return null
        return runCatching {
            val s = LocalTime.parse(parts[0], TIME_FMT)
            val e = LocalTime.parse(parts[1], TIME_FMT)
            (s.hour * 60 + s.minute) to (e.hour * 60 + e.minute)
        }.getOrNull()
    }

    private fun isMinuteInside(nowMin: Int, startMin: Int, endMin: Int): Boolean {
        return if (startMin <= endMin) {
            nowMin in startMin until endMin
        } else {
            nowMin >= startMin || nowMin < endMin
        }
    }

    private fun progressMinutes(nowMin: Int, startMin: Int, endMin: Int): Triple<Int, Int, Int> {
        val total = if (startMin <= endMin) endMin - startMin else (1440 - startMin) + endMin
        val elapsed = if (startMin <= endMin) nowMin - startMin else if (nowMin >= startMin) nowMin - startMin else (1440 - startMin) + nowMin
        val remaining = (total - elapsed).coerceAtLeast(0)
        return Triple(total, elapsed.coerceAtLeast(0), remaining)
    }

    fun haversineKm(lat1: Double, lon1: Double, lat2: Double, lon2: Double): Int {
        val r = 6371.0
        val dLat = Math.toRadians(lat2 - lat1)
        val dLon = Math.toRadians(lon2 - lon1)
        val a = sin(dLat / 2) * sin(dLat / 2) +
            cos(Math.toRadians(lat1)) * cos(Math.toRadians(lat2)) *
            sin(dLon / 2) * sin(dLon / 2)
        val c = 2 * atan2(sqrt(a), sqrt(1 - a))
        return (r * c).toInt()
    }

    fun standardAartiTimings(): List<TempleAartiTiming> = listOf(
        TempleAartiTiming("Mangala Aarti", "मंगला आरती", 5, 0, "05:00 AM"),
        TempleAartiTiming("Shringar Aarti", "श्रृंगार आरती", 7, 30, "07:30 AM"),
        TempleAartiTiming("Rajbhog / Madhyahna Aarti", "राजभोग आरती", 12, 0, "12:00 PM"),
        TempleAartiTiming("Sandhya Aarti", "संध्या आरती", 18, 30, "06:30 PM"),
        TempleAartiTiming("Shayan Aarti", "शयन आरती", 21, 30, "09:30 PM")
    )

    val SUBHASHITAMS: List<Subhashitam> = listOf(
        Subhashitam(1, "Bhagavad Gita 2.47", "कर्मण्येवाधिकारस्ते मा फलेषु कदाचन।", "You have a right to sincere action alone, never to anxiety over its fruits.", "तुम्हारा अधिकार केवल कर्म करने में है, उसके फलों में कभी नहीं।"),
        Subhashitam(2, "Bhagavad Gita 6.5", "उद्धरेदात्मनात्मानं नात्मानमवसादयेत्।", "Lift yourself by your own steady mind; never weaken yourself.", "अपने मन से स्वयं का उद्धार करो, स्वयं को निराश मत होने दो।"),
        Subhashitam(3, "Rigveda 1.1.1", "अग्निमीळे पुरोहितं यज्ञस्य देवमृत्विजम्।", "We honor the sacred inner flame that illuminates every noble endeavor.", "हम उस पवित्र अग्नि का वंदन करते हैं जो हर शुभ कार्य को प्रकाशित करती है।"),
        Subhashitam(4, "Upanishad", "असतो मा सद्गमय। तमसो मा ज्योतिर्गमय।", "Lead us from untruth to truth, from darkness to luminous clarity.", "हमें असत्य से सत्य की ओर और अंधकार से प्रकाश की ओर ले चलो।"),
        Subhashitam(5, "Hitopadesha", "विद्या ददाति विनयं विनयाद्याति पात्रताम्।", "True knowledge brings humility, and humility earns worthiness.", "विद्या विनय देती है, और विनय से योग्यता प्राप्त होती है।"),
        Subhashitam(6, "Chanakya Niti", "सत्येन धार्यते पृथ्वी सत्येन तपते रविः।", "The earth rests on truth, and the Sun radiates by cosmic law.", "सत्य से ही पृथ्वी टिकी है और सत्य से ही सूर्य तपता है।"),
        Subhashitam(7, "Bhagavad Gita 12.15", "यस्मान्नोद्विजते लोको लोकान्नोद्विजते च यः।", "Dear to the Divine is one who brings peace to others and remains undisturbed.", "जो किसी को कष्ट नहीं देता और स्वयं भी शांत रहता है, वही प्रिय है।"),
        Subhashitam(8, "Subhashitam", "परोपकाराय फलन्ति वृक्षाः परोपकाराय वहन्ति नद्यः।", "Trees bear fruit and rivers flow solely for the welfare of others.", "वृक्ष परोपकार के लिए फलते हैं और नदियाँ दूसरों के हित के लिए बहती हैं।"),
        Subhashitam(9, "Isha Upanishad", "ईशावास्यमिदं सर्वं यत्किञ्च जगत्यां जगत्।", "The entire changing universe is pervaded by serene divine presence.", "इस जगत में जो कुछ भी है, वह सब ईश्वर से व्याप्त है।"),
        Subhashitam(10, "Bhagavad Gita 4.38", "न हि ज्ञानेन सदृशं पवित्रमिह विद्यते।", "In this world, nothing purifies like clear, lived wisdom.", "इस संसार में ज्ञान के समान पवित्र करने वाला और कुछ नहीं है।")
    )

    fun subhashitamFor(date: LocalDate): Subhashitam {
        val idx = ((date.dayOfYear - 1) % SUBHASHITAMS.size + SUBHASHITAMS.size) % SUBHASHITAMS.size
        return SUBHASHITAMS[idx]
    }

    val VRAT_VIDHI_GUIDES: List<VratVidhiGuide> = listOf(
        VratVidhiGuide(
            id = "ekadashi",
            title = "Ekadashi Vrat Vidhi",
            titleHi = "एकादशी व्रत विधि",
            deity = "Lord Vishnu",
            paranaTip = "Break the fast (Parana) next morning after sunrise during Dwadashi before Hari Vasara ends.",
            paranaTipHi = "अगले दिन द्वादशी को सूर्योदय के बाद और हरिवासर समाप्त होने पर पारण करें।",
            steps = listOf(
                "Take a morning bath and offer water (Arghya) to Surya Dev.",
                "Take Sankalpa for mindful restraint, truthfulness, and Vishnu remembrance.",
                "Offer yellow flowers, Tulsi leaves, and sattvik bhog to Lord Vishnu.",
                "Chant 'Om Namo Bhagavate Vasudevaya' or read Ekadashi Katha.",
                "Keep the meal sattvik (fruits/milk) and practice charity on Dwadashi."
            ),
            stepsHi = listOf(
                "प्रातः स्नान कर सूर्य देव को जल अर्पित करें।",
                "संयम, सत्य और श्रीहरि स्मरण का संकल्प लें।",
                "भगवान विष्णु को पीले फूल, तुलसी दल और सात्विक भोग अर्पित करें।",
                "'ॐ नमो भगवते वासुदेवाय' का जप और एकादशी कथा का पाठ करें।",
                "फलाहार/सात्विक आहार रखें और द्वादशी को दान करें।"
            ),
            samagri = listOf("Tulsi leaves", "Yellow flowers", "Panchamrit", "Diya & ghee", "Incense (Dhoop)", "Fruits"),
            samagriHi = listOf("तुलसी दल", "पीले फूल", "पंचामृत", "घी का दीपक", "धूपबत्ती", "फल")
        ),
        VratVidhiGuide(
            id = "pradosh",
            title = "Pradosh Vrat Vidhi",
            titleHi = "प्रदोष व्रत विधि",
            deity = "Lord Shiva & Devi Parvati",
            paranaTip = "Complete evening twilight puja during Godhuli before taking simple sattvik meal.",
            paranaTipHi = "संध्या प्रदोष काल में शिव पूजन के पश्चात सात्विक भोजन ग्रहण करें।",
            steps = listOf(
                "Bathe and keep a calm fast during the daytime.",
                "Clean the altar before sunset and prepare for Sandhya worship.",
                "Perform Abhishek of Shivling with water, milk, honey, and belpatra.",
                "Light a diya, recite Shiv Chalisa or Maha Mrityunjaya Mantra.",
                "Read Pradosh Vrat Katha and perform Om Jai Shiv Omkara Aarti."
            ),
            stepsHi = listOf(
                "प्रातः स्नान कर दिन में शांत उपवास रखें।",
                "सूर्यास्त से पूर्व पूजा स्थान स्वच्छ करें।",
                "शिवलिंग का जल, दूध, शहद और बेलपत्र से अभिषेक करें।",
                "दीपक जलाकर शिव चालीसा या महामृत्युंजय मंत्र का जप करें।",
                "प्रदोष व्रत कथा पढ़कर शिव आरती करें।"
            ),
            samagri = listOf("Belpatra", "Raw milk & water", "White flowers", "Chandan", "Dhoop & diya", "Kheer/fruits"),
            samagriHi = listOf("बेलपत्र", "कच्चा दूध व जल", "सफेद फूल", "चंदन", "धूप व दीपक", "खीर/फल")
        ),
        VratVidhiGuide(
            id = "purnima",
            title = "Satyanarayan / Purnima Vidhi",
            titleHi = "पूर्णिमा व सत्यनारायण व्रत विधि",
            deity = "Lord Vishnu & Maa Lakshmi",
            paranaTip = "Offer Arghya to the rising full moon and share prasad with family & neighbors.",
            paranaTipHi = "चंद्रोदय पर चंद्रमा को अर्घ्य देकर परिवार में प्रसाद वितरित करें।",
            steps = listOf(
                "Clean the home and place a kalash with mango leaves and coconut.",
                "Prepare wheat-flour panjiri, panchamrit, and banana prasad.",
                "Recite the Satyanarayan Katha chapters with gratitude.",
                "Perform evening Aarti to Lord Vishnu & Maa Lakshmi.",
                "Donate food, grains, or lamps according to capacity."
            ),
            stepsHi = listOf(
                "घर स्वच्छ कर आम के पल्लव और नारियल सहित कलश स्थापित करें।",
                "आटे की पंजीरी, पंचामृत और केले का प्रसाद बनाएं।",
                "सत्यनारायण कथा का श्रद्धा पूर्वक पाठ करें।",
                "श्री विष्णु एवं माँ लक्ष्मी की संध्या आरती करें।",
                "क्षमतानुसार अन्न, वस्त्र या दीप दान करें।"
            ),
            samagri = listOf("Kalash & coconut", "Mango leaves", "Panjiri prasad", "Tulsi", "Flowers", "Camphor (Kapoor)"),
            samagriHi = listOf("कलश व नारियल", "आम के पत्ते", "पंजीरी प्रसाद", "तुलसी", "फूल", "कपूर")
        )
    )

    fun isIndic(lang: AppLanguage): Boolean = lang != AppLanguage.ENGLISH
}
