package com.example.data.model

enum class AppLanguage(
    val code: String,
    val nativeLabel: String,
    val englishLabel: String
) {
    ENGLISH("en", "English", "English"),
    HINDI("hi", "हिन्दी", "Hindi"),
    SANSKRIT("sa", "संस्कृतम्", "Sanskrit"),
    MARATHI("mr", "मराठी", "Marathi"),
    GUJARATI("gu", "ગુજરાતી", "Gujarati"),
    TAMIL("ta", "தமிழ்", "Tamil"),
    TELUGU("te", "తెలుగు", "Telugu"),
    BENGALI("bn", "বাংলা", "Bengali");

    companion object {
        fun fromCode(raw: String?): AppLanguage =
            entries.firstOrNull { it.code.equals(raw, ignoreCase = true) || it.name.equals(raw, ignoreCase = true) }
                ?: ENGLISH
    }
}

/**
 * Lightweight, zero-overhead localized strings for core Panchang labels,
 * greetings, and tab headings across 8 Indian & Sanskrit modes.
 */
data class LocalizedCopy(
    val greeting: String,
    val tithiLabel: String,
    val nakshatraLabel: String,
    val yogaLabel: String,
    val karanaLabel: String,
    val sunriseLabel: String,
    val sunsetLabel: String,
    val abhijitLabel: String,
    val rahuKaalLabel: String,
    val tabToday: String,
    val tabTemples: String,
    val tabMuhurat: String,
    val tabTools: String,
    val tabSettings: String,
    val shareCardLabel: String,
    val gpsDetectLabel: String
)

fun AppLanguage.copy(): LocalizedCopy = when (this) {
    AppLanguage.ENGLISH -> LocalizedCopy(
        greeting = "Namaste",
        tithiLabel = "Tithi",
        nakshatraLabel = "Nakshatra",
        yogaLabel = "Yoga",
        karanaLabel = "Karana",
        sunriseLabel = "Sunrise",
        sunsetLabel = "Sunset",
        abhijitLabel = "Abhijit Muhurat",
        rahuKaalLabel = "Rahu Kaal",
        tabToday = "Today",
        tabTemples = "Temples",
        tabMuhurat = "Muhurat",
        tabTools = "Explore",
        tabSettings = "Settings",
        shareCardLabel = "Share Card",
        gpsDetectLabel = "Use GPS"
    )
    AppLanguage.HINDI -> LocalizedCopy(
        greeting = "नमस्ते • शुभ दिन",
        tithiLabel = "तिथि",
        nakshatraLabel = "नक्षत्र",
        yogaLabel = "योग",
        karanaLabel = "करण",
        sunriseLabel = "सूर्योदय",
        sunsetLabel = "सूर्यास्त",
        abhijitLabel = "अभिजित मुहूर्त",
        rahuKaalLabel = "राहु काल",
        tabToday = "पंचांग",
        tabTemples = "मंदिर",
        tabMuhurat = "मुहूर्त",
        tabTools = "खोजें",
        tabSettings = "सेटिंग्स",
        shareCardLabel = "कार्ड शेयर करें",
        gpsDetectLabel = "GPS स्थान"
    )
    AppLanguage.SANSKRIT -> LocalizedCopy(
        greeting = "नमो नमः • शुभं भवतु",
        tithiLabel = "तिथिः",
        nakshatraLabel = "नक्षत्रम्",
        yogaLabel = "योगः",
        karanaLabel = "करणम्",
        sunriseLabel = "सूर्योदयः",
        sunsetLabel = "सूर्यास्तः",
        abhijitLabel = "अभिजित् मुहूर्तः",
        rahuKaalLabel = "राहुकालः",
        tabToday = "पञ्चाङ्गम्",
        tabTemples = "मन्दिराणि",
        tabMuhurat = "मुहूर्तः",
        tabTools = "ज्ञानम्",
        tabSettings = "विन्यासः",
        shareCardLabel = "पत्रं साझीकुरु",
        gpsDetectLabel = "स्थानम्"
    )
    AppLanguage.MARATHI -> LocalizedCopy(
        greeting = "नमस्कार • शुभ दिवस",
        tithiLabel = "तिथी",
        nakshatraLabel = "नक्षत्र",
        yogaLabel = "योग",
        karanaLabel = "करण",
        sunriseLabel = "सूर्योदय",
        sunsetLabel = "सूर्यास्त",
        abhijitLabel = "अभिजित मुहूर्त",
        rahuKaalLabel = "राहुकाळ",
        tabToday = "पंचांग",
        tabTemples = "मंदिरे",
        tabMuhurat = "मुहूर्त",
        tabTools = "अधिक",
        tabSettings = "सेटिंग्ज",
        shareCardLabel = "शेअर करा",
        gpsDetectLabel = "GPS स्थान"
    )
    AppLanguage.GUJARATI -> LocalizedCopy(
        greeting = "નમસ્તે • શુભ દિન",
        tithiLabel = "તિથિ",
        nakshatraLabel = "નક્ષત્ર",
        yogaLabel = "યોગ",
        karanaLabel = "કરણ",
        sunriseLabel = "સૂર્યોદય",
        sunsetLabel = "સૂર્યાસ્ત",
        abhijitLabel = "અભિજિત મુહૂર્ત",
        rahuKaalLabel = "રાહુકાળ",
        tabToday = "પંચાંગ",
        tabTemples = "મંદિરો",
        tabMuhurat = "મુહૂર્ત",
        tabTools = "વધુ",
        tabSettings = "સેટિંગ્સ",
        shareCardLabel = "શેર કરો",
        gpsDetectLabel = "GPS સ્થાન"
    )
    AppLanguage.TAMIL -> LocalizedCopy(
        greeting = "வணக்கம் • சுப தினம்",
        tithiLabel = "திதி",
        nakshatraLabel = "நட்சத்திரம்",
        yogaLabel = "யோகம்",
        karanaLabel = "கரணம்",
        sunriseLabel = "சூரிய உதயம்",
        sunsetLabel = "சூரிய அஸ்தமனம்",
        abhijitLabel = "அபிஜித் முகூர்த்தம்",
        rahuKaalLabel = "ராகு காலம்",
        tabToday = "பஞ்சாங்கம்",
        tabTemples = "கோவில்கள்",
        tabMuhurat = "முகூர்த்தம்",
        tabTools = "கூடுதல்",
        tabSettings = "அமைப்பு",
        shareCardLabel = "பகிர்க",
        gpsDetectLabel = "GPS இடம்"
    )
    AppLanguage.TELUGU -> LocalizedCopy(
        greeting = "నమస్కారం • శుభ దినం",
        tithiLabel = "తిథి",
        nakshatraLabel = "నక్షత్రం",
        yogaLabel = "యోగం",
        karanaLabel = "కరణం",
        sunriseLabel = "సూర్యోదయం",
        sunsetLabel = "సూర్యాస్తమయం",
        abhijitLabel = "అభిజిత్ ముహూర్తం",
        rahuKaalLabel = "రాహు కాలం",
        tabToday = "పంచాంగం",
        tabTemples = "దేవాలయాలు",
        tabMuhurat = "ముహూర్తం",
        tabTools = "అన్వేషించు",
        tabSettings = "సెట్టింగ్‌లు",
        shareCardLabel = "షేర్ చేయి",
        gpsDetectLabel = "GPS స్థానం"
    )
    AppLanguage.BENGALI -> LocalizedCopy(
        greeting = "নমস্কার • শুভ দিন",
        tithiLabel = "তিথি",
        nakshatraLabel = "নক্ষত্র",
        yogaLabel = "যোগ",
        karanaLabel = "করণ",
        sunriseLabel = "সূর্যোদয়",
        sunsetLabel = "সূর্যাস্ত",
        abhijitLabel = "অভিজিৎ মুহূর্ত",
        rahuKaalLabel = "রাহুকাল",
        tabToday = "পঞ্জিকা",
        tabTemples = "মন্দির",
        tabMuhurat = "মুহূর্ত",
        tabTools = "আরও",
        tabSettings = "সেটিংস",
        shareCardLabel = "শেয়ার করুন",
        gpsDetectLabel = "GPS স্থান"
    )
}
