package com.example.ui.i18n

import com.example.data.model.AppLanguage

/**
 * Translates computed Vedic Panchang terminology (Tithi, Nakshatra, Paksha, Vara,
 * Lunar Month, Ritu, Ayana, Rashi, and common Choghadiya/Muhurat titles) into
 * Devanagari for Hindi/Sanskrit/Marathi users so the entire app reads naturally.
 */
object PanchangTermLocalizer {

    private val TITHI_HI = mapOf(
        "Pratipada" to "प्रतिपदा",
        "Dwitiya" to "द्वितीया",
        "Tritiya" to "तृतीया",
        "Chaturthi" to "चतुर्थी",
        "Panchami" to "पंचमी",
        "Shashthi" to "षष्ठी",
        "Saptami" to "सप्तमी",
        "Ashtami" to "अष्टमी",
        "Navami" to "नवमी",
        "Dashami" to "दशमी",
        "Ekadashi" to "एकादशी",
        "Dwadashi" to "द्वादशी",
        "Trayodashi" to "त्रयोदशी",
        "Chaturdashi" to "चतुर्दशी",
        "Purnima" to "पूर्णिमा",
        "Amavasya" to "अमावस्या"
    )

    private val NAKSHATRA_HI = mapOf(
        "Ashwini" to "अश्विनी", "Bharani" to "भरणी", "Krittika" to "कृत्तिका",
        "Rohini" to "रोहिणी", "Mrigashira" to "मृगशिरा", "Ardra" to "आर्द्रा",
        "Punarvasu" to "पुनर्वसु", "Pushya" to "पुष्य", "Ashlesha" to "आश्लेषा",
        "Magha" to "मघा", "Purva Phalguni" to "पूर्वाफाल्गुनी", "Uttara Phalguni" to "उत्तराफाल्गुनी",
        "Hasta" to "हस्त", "Chitra" to "चित्रा", "Swati" to "स्वाति",
        "Vishakha" to "विशाखा", "Anuradha" to "अनुराधा", "Jyeshtha" to "ज्येष्ठा",
        "Mula" to "मूल", "Purva Ashadha" to "पूर्वाषाढ़ा", "Uttara Ashadha" to "उत्तराषाढ़ा",
        "Shravana" to "श्रवण", "Dhanishta" to "धनिष्ठा", "Shatabhisha" to "शतभिषा",
        "Purva Bhadrapada" to "पूर्वभाद्रपद", "Uttara Bhadrapada" to "उत्तरभाद्रपद", "Revati" to "रेवती"
    )

    private val MONTH_HI = mapOf(
        "Chaitra" to "चैत्र", "Vaishakha" to "वैशाख", "Jyeshtha" to "ज्येष्ठ",
        "Ashadha" to "आषाढ़", "Shravana" to "श्रावण", "Bhadrapada" to "भाद्रपद",
        "Ashwin" to "आश्विन", "Kartika" to "कार्तिक", "Margashirsha" to "मार्गशीर्ष",
        "Pausha" to "पौष", "Magha" to "माघ", "Phalguna" to "फाल्गुन"
    )

    private val VARA_HI = mapOf(
        "Sunday" to "रविवार", "Monday" to "सोमवार", "Tuesday" to "मंगलवार",
        "Wednesday" to "बुधवार", "Thursday" to "गुरुवार", "Friday" to "शुक्रवार", "Saturday" to "शनिवार",
        "Ravivara" to "रविवार", "Somavara" to "सोमवार", "Mangalavara" to "मंगलवार",
        "Budhavara" to "बुधवार", "Guruvara" to "गुरुवार", "Shukravara" to "शुक्रवार", "Shanivara" to "शनिवार"
    )

    private val RASHI_HI = mapOf(
        "Mesha" to "मेष", "Vrishabha" to "वृषभ", "Mithuna" to "मिथुन", "Karka" to "कर्क",
        "Simha" to "सिंह", "Kanya" to "कन्या", "Tula" to "तुला", "Vrishchika" to "वृश्चिक",
        "Dhanu" to "धनु", "Makara" to "मकर", "Kumbha" to "कुंभ", "Meena" to "मीन"
    )

    private val CHOGHADIYA_HI = mapOf(
        "Amrit" to "अमृत", "Shubh" to "शुभ", "Labh" to "लाभ", "Char" to "चर",
        "Udveg" to "उद्वेग", "Rog" to "रोग", "Kaal" to "काल"
    )

    private val MUHURAT_HI = mapOf(
        "Abhijit Muhurat" to "अभिजित मुहूर्त",
        "Brahma Muhurat" to "ब्रह्म मुहूर्त",
        "Amrit Kaal" to "अमृत काल",
        "Vijaya Muhurat" to "विजय मुहूर्त",
        "Godhuli Muhurat" to "गोधूलि मुहूर्त",
        "Rahu Kaal" to "राहु काल",
        "Yamaganda" to "यमगण्ड",
        "Gulika Kaal" to "गुलिक काल",
        "Dur Muhurtam" to "दुर्मुहूर्त"
    )

    private val RITU_HI = mapOf(
        "Vasanta (Spring)" to "वसंत ऋतु",
        "Grishma (Summer)" to "ग्रीष्म ऋतु",
        "Varsha (Monsoon)" to "वर्षा ऋतु",
        "Sharad (Autumn)" to "शरद ऋतु",
        "Hemanta (Pre-Winter)" to "हेमंत ऋतु",
        "Shishira (Winter)" to "शिशिर ऋतु"
    )

    private val YOGA_HI = mapOf(
        "Vishkambha" to "विष्कंभ", "Priti" to "प्रीति", "Ayushman" to "आयुष्मान", "Saubhagya" to "सौभाग्य",
        "Shobhana" to "शोभन", "Atiganda" to "अतिगण्ड", "Sukarma" to "सुकर्मा", "Dhriti" to "धृति",
        "Shula" to "शूल", "Ganda" to "गण्ड", "Vriddhi" to "वृद्धि", "Dhruva" to "ध्रुव",
        "Vyaghata" to "व्याघात", "Harshana" to "हर्षण", "Vajra" to "वज्र", "Siddhi" to "सिद्धि",
        "Vyatipata" to "व्यतिपात", "Variyan" to "वरीयान", "Parigha" to "परिघ", "Shiva" to "शिव",
        "Siddha" to "सिद्ध", "Sadhya" to "साध्य", "Shubha" to "शुभ", "Shukla" to "शुक्ल",
        "Brahma" to "ब्रह्म", "Indra" to "इन्द्र", "Vaidhriti" to "वैधृति"
    )

    private val KARANA_HI = mapOf(
        "Bava" to "बव", "Balava" to "बालव", "Kaulava" to "कौलव", "Taitila" to "तैतिल",
        "Garaja" to "गर", "Vanija" to "वणिज", "Vishti (Bhadra)" to "विष्टि (भद्रा)",
        "Kimstughna" to "किंस्तुघ्न", "Shakuni" to "शकुनि", "Chatushpada" to "चतुष्पद", "Naga" to "नाग"
    )

    private fun usesDevanagari(lang: AppLanguage): Boolean =
        lang == AppLanguage.HINDI || lang == AppLanguage.SANSKRIT || lang == AppLanguage.MARATHI

    fun tithi(raw: String, lang: AppLanguage): String = if (usesDevanagari(lang)) TITHI_HI[raw] ?: raw else raw
    fun nakshatra(raw: String, lang: AppLanguage): String = if (usesDevanagari(lang)) NAKSHATRA_HI[raw] ?: raw else raw
    fun yoga(raw: String, lang: AppLanguage): String = if (usesDevanagari(lang)) YOGA_HI[raw] ?: raw else raw
    fun karana(raw: String, lang: AppLanguage): String = if (usesDevanagari(lang)) KARANA_HI[raw] ?: raw else raw
    fun month(raw: String, lang: AppLanguage): String = if (usesDevanagari(lang)) MONTH_HI[raw] ?: raw else raw
    fun vara(raw: String, lang: AppLanguage): String = if (usesDevanagari(lang)) VARA_HI[raw] ?: raw else raw
    fun rashi(raw: String, lang: AppLanguage): String = if (usesDevanagari(lang)) RASHI_HI[raw] ?: raw else raw
    fun choghadiya(raw: String, lang: AppLanguage): String = if (usesDevanagari(lang)) CHOGHADIYA_HI[raw] ?: raw else raw
    fun muhurat(raw: String, lang: AppLanguage): String = if (usesDevanagari(lang)) MUHURAT_HI[raw] ?: raw else raw
    fun ritu(raw: String, lang: AppLanguage): String = if (usesDevanagari(lang)) RITU_HI[raw] ?: raw else raw

    fun paksha(raw: String, lang: AppLanguage): String {
        if (!usesDevanagari(lang)) return raw
        return when {
            raw.contains("Shukla", ignoreCase = true) -> "शुक्ल पक्ष"
            raw.contains("Krishna", ignoreCase = true) -> "कृष्ण पक्ष"
            else -> raw
        }
    }

    fun ayana(raw: String, lang: AppLanguage): String {
        if (!usesDevanagari(lang)) return raw
        return when {
            raw.contains("Uttara", ignoreCase = true) -> "उत्तरायण"
            raw.contains("Dakshin", ignoreCase = true) -> "दक्षिणायन"
            else -> raw
        }
    }
}
