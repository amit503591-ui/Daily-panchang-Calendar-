package com.example.data.model

data class PitruTithiEntry(
    val id: String,
    val ancestorName: String,
    val relation: String,
    val lunarMonth: String,
    val paksha: String,       // "Shukla" or "Krishna"
    val tithiNumber: Int,     // 1..15
    val note: String = ""
)

data class JaapCampaign(
    val id: String,
    val title: String,
    val mantraText: String,
    val totalGoal: Int,
    val completedCount: Int,
    val dailyTarget: Int,
    val startDateIso: String
) {
    val remainingCount: Int get() = (totalGoal - completedCount).coerceAtLeast(0)
    val daysRemaining: Int get() = if (dailyTarget <= 0) 0 else ((remainingCount + dailyTarget - 1) / dailyTarget)
    val progressFraction: Float get() = if (totalGoal <= 0) 0f else (completedCount.toFloat() / totalGoal.toFloat()).coerceIn(0f, 1f)
}

data class NityaKarmaStep(
    val id: String,
    val slotKey: String, // "brahma", "pratah", "madhyahna", "sayam"
    val titleEn: String,
    val titleHi: String,
    val descEn: String,
    val descHi: String
)

object NityaKarmaCatalog {
    val STEPS = listOf(
        NityaKarmaStep("nk_wake", "brahma", "Wake & Karagre Vasate", "जागरण एवं करदर्शन", "Remember the Divine upon waking before touching the floor.", "प्रातः उठकर हथेलियों का दर्शन व धरती माता को प्रणाम करें।"),
        NityaKarmaStep("nk_meditate", "brahma", "5-Min Silence / Pranayama", "ध्यान व प्राणायाम", "Quiet breathing or Anulom-Vilom in Brahma Muhurta.", "ब्रह्म मुहूर्त में शांत चित्त से श्वास साधना व स्मरण।"),
        NityaKarmaStep("nk_bath", "pratah", "Snan & Tilak", "स्नान व तिलक", "Purify body and wear sandalwood, kumkum, or bhasma tilak.", "स्नान उपरांत चंदन/कुमकुम तिलक धारण करें।"),
        NityaKarmaStep("nk_arghya", "pratah", "Surya Arghya & Pratah Sandhya", "सूर्य अर्घ्य व प्रातः संध्या", "Offer water with Gayatri Mantra facing the rising Sun.", "उगते सूर्य को जल अर्पित कर गायत्री मंत्र का स्मरण करें।"),
        NityaKarmaStep("nk_paath", "pratah", "Daily Aarti / Chalisa / Gita", "दैनिक आरती / चालीसा / गीता", "Recite one hymn or chapter for morning grace.", "नित्य पाठ, आरती अथवा गीता के एक श्लोक का अध्ययन।"),
        NityaKarmaStep("nk_naivedya", "madhyahna", "Midday Naivedya & Gratitude", "मध्याह्न नैवेद्य व भोजन मंत्र", "Offer a grateful pause before midday meal.", "भोजन से पूर्व अन्नपूर्णा व ईश्वर को धन्यवाद अर्पित करें।"),
        NityaKarmaStep("nk_seva", "madhyahna", "Small Act of Seva / Charity", "दान अथवा सेवा कार्य", "Feed birds/cow or speak kindly to someone in need.", "पशु-पक्षी को अन्न-जल दें अथवा किसी की सहायता करें।"),
        NityaKarmaStep("nk_diya", "sayam", "Evening Deepdaan & Aarti", "सायं दीपदान व संध्या आरती", "Light a ghee or oil lamp at home altar & Tulsi.", "संध्या समय तुलसी व देव स्थान पर दीपक प्रज्वलित करें।"),
        NityaKarmaStep("nk_reflect", "sayam", "Night Gratitude & Forgiveness", "क्षमा प्रार्थना व विश्राम", "Offer the day's work to God and rest peacefully.", "दिनभर के कर्म प्रभु को अर्पित कर शांत मन से विश्राम करें।")
    )
}
