package com.example.data.model

data class DevotionalText(
    val id: String,
    val title: String,
    val deity: String,
    val category: DevotionalCategory,
    val weekdayHint: String,
    val openingVerse: String,
    val verses: List<String>,
    val benefitNote: String
)

enum class DevotionalCategory(val label: String) {
    AARTI("Aarti"),
    CHALISA("Chalisa"),
    KATHA("Katha")
}

data class JaapMantra(
    val id: String,
    val title: String,
    val sanskrit: String,
    val meaning: String,
    val countGoal: Int = 108
)

object DevotionalLibrary {
    val MANTRAS: List<JaapMantra> = listOf(
        JaapMantra(
            id = "om_namah_shivaya",
            title = "Panchakshara Mantra",
            sanskrit = "ॐ नमः शिवाय",
            meaning = "I bow with devotion to Lord Shiva, the auspicious inner Self."
        ),
        JaapMantra(
            id = "gayatri",
            title = "Gayatri Mantra",
            sanskrit = "ॐ भूर्भुवः स्वः तत्सवितुर्वरेण्यं भर्गो देवस्य धीमहि धियो यो नः प्रचोदयात्",
            meaning = "We meditate on the radiant glory of Lord Surya; may He illuminate our intellect."
        ),
        JaapMantra(
            id = "surya",
            title = "Surya Beej Mantra",
            sanskrit = "ॐ सूर्याय नमः",
            meaning = "Salutations to Lord Surya, giver of vitality, clarity, and dharma."
        ),
        JaapMantra(
            id = "ganesh",
            title = "Ganesh Mantra",
            sanskrit = "ॐ गं गणपतये नमः",
            meaning = "I invoke Lord Ganesha to remove obstacles and bless new beginnings."
        ),
        JaapMantra(
            id = "mahamrityunjaya",
            title = "Mahamrityunjaya Mantra",
            sanskrit = "ॐ त्र्यम्बकं यजामहे सुगन्धिं पुष्टिवर्धनम्",
            meaning = "Prayer to the three-eyed Lord Shiva for healing, protection, and serenity."
        ),
        JaapMantra(
            id = "hare_krishna",
            title = "Maha Mantra",
            sanskrit = "हरे कृष्ण हरे कृष्ण कृष्ण कृष्ण हरे हरे • हरे राम हरे राम राम राम हरे हरे",
            meaning = "Devotional chant invoking divine love, peace, and joyful remembrance."
        )
    )

    val TEXTS: List<DevotionalText> = listOf(
        DevotionalText(
            id = "aarti_ganesh",
            title = "Jai Ganesh Deva Aarti",
            deity = "Lord Ganesha",
            category = DevotionalCategory.AARTI,
            weekdayHint = "Wednesday • New Beginnings",
            openingVerse = "जय गणेश जय गणेश जय गणेश देवा । माता जाकी पार्वती पिता महादेवा ॥",
            verses = listOf(
                "एकदंत दयावंत चार भुजाधारी । माथे पर तिलक सोहे मूसे की सवारी ॥",
                "पान चढ़े फूल चढ़े और चढ़े मेवा । लड्डुअन का भोग लगे संत करें सेवा ॥",
                "अंधन को आंख देत कोढ़िन को काया । बांझन को पुत्र देत निर्धन को माया ॥",
                "दीनन की लाज राखो शंभु सुत वारी । कामना को पूर्ण करो जाऊं बलिहारी ॥"
            ),
            benefitNote = "Traditionally sung first in every puja to clear obstacles and invite wisdom."
        ),
        DevotionalText(
            id = "aarti_shiva",
            title = "Om Jai Shiv Omkara",
            deity = "Lord Shiva",
            category = DevotionalCategory.AARTI,
            weekdayHint = "Monday • Pradosh Vrat",
            openingVerse = "ॐ जय शिव ओंकारा स्वामी जय शिव ओंकारा । ब्रह्मा विष्णु सदाशिव अर्द्धांगी धारा ॥",
            verses = listOf(
                "एकानन चतुरानन पंचानन राजे । हंसासन गरुड़ासन वृषवाहन साजे ॥",
                "दो भुज चार चतुर्भुज दसभुज अति सोहे । तीनों रूप निरखता त्रिभुवन जन मोहे ॥",
                "अक्षमाला वनमाला मुंडमाला धारी । त्रिपुरारी कंसारी करमाला धारी ॥",
                "काशी में विश्वनाथ विराजे नंदी ब्रह्मचारी । नित उठ दर्शन पावत महिमा अति भारी ॥"
            ),
            benefitNote = "Invokes calm awareness, inner strength, and grace during Sandhya worship."
        ),
        DevotionalText(
            id = "aarti_surya",
            title = "Om Jai Surya Bhagavan",
            deity = "Lord Surya",
            category = DevotionalCategory.AARTI,
            weekdayHint = "Sunday • Dawn Arghya",
            openingVerse = "ॐ जय सूर्य भगवान, जय हो दिनकर भगवान । जगत के नेत्र रूपा, तुम हो त्रिगुण स्वरूप ॥",
            verses = listOf(
                "किरणें तेरी उजियारी, हरें सकल अंधियारा । सात अश्वों के रथ पर, सजे दिवस तुम्हारा ॥",
                "स्वास्थ्य, तेज और ओज तुम्ही से पावें प्राणी । वेद पुराण बखानें, सूर्य देव की वाणी ॥",
                "प्रातः अर्घ्य जल अर्पण से मन निर्मल हो जाए । बुद्धि प्रखर हो जन की, जीवन सफल कहाए ॥"
            ),
            benefitNote = "Chanted at sunrise while offering Arghya water for energy and clarity."
        ),
        DevotionalText(
            id = "aarti_lakshmi",
            title = "Om Jai Lakshmi Mata",
            deity = "Goddess Lakshmi",
            category = DevotionalCategory.AARTI,
            weekdayHint = "Friday • Purnima",
            openingVerse = "ॐ जय लक्ष्मी माता, मैया जय लक्ष्मी माता । तुमको निशदिन सेवत, हर विष्णु विधाता ॥",
            verses = listOf(
                "उमा रमा ब्रह्माणी, तुम ही जग माता । सूर्य चंद्रमा ध्यावत, नारद ऋषि गाता ॥",
                "दुर्गा रूप निरंजनि, सुख संपत्ति दाता । जो कोई तुमको ध्यावत, ऋद्धि-सिद्धि धन पाता ॥",
                "शुभ गुण मंदिर सुंदर, क्षीरोदधि जाता । रत्न चतुर्दश तुम बिन कोई नहीं पाता ॥"
            ),
            benefitNote = "Sung in the evening for gratitude, harmony, and righteous prosperity."
        ),
        DevotionalText(
            id = "chalisa_hanuman",
            title = "Hanuman Chalisa (Key Verses)",
            deity = "Lord Hanuman",
            category = DevotionalCategory.CHALISA,
            weekdayHint = "Tuesday & Saturday",
            openingVerse = "श्रीगुरु चरन सरोज रज, निज मनु मुकुरु सुधारि । बरनऊं रघुबर बिमल जसु, जो दायकु फल चारि ॥",
            verses = listOf(
                "जय हनुमान ज्ञान गुन सागर । जय कपीस तिहुं लोक उजागर ॥",
                "राम दूत अतुलित बल धामा । अंजनि-पुत्र पवनसुत नामा ॥",
                "महाबीर बिक्रम बजरंगी । कुमति निवार सुमति के संगी ॥",
                "विद्यावान गुनी अति चातुर । राम काज करिबे को आतुर ॥",
                "नासै रोग हरै सब पीरा । जपत निरंतर हनुमत बीरा ॥",
                "संकट तें हनुमान छुड़ावै । मन क्रम बचन ध्यान जो लावै ॥",
                "सब सुख लहै तुम्हारी सरना । तुम रच्छक काहू को डर ना ॥"
            ),
            benefitNote = "Classic 40-verse hymn of courage, devotion, and steadiness by Goswami Tulsidas."
        ),
        DevotionalText(
            id = "chalisa_shiv",
            title = "Shiv Chalisa (Key Verses)",
            deity = "Lord Shiva",
            category = DevotionalCategory.CHALISA,
            weekdayHint = "Monday • Maha Shivaratri",
            openingVerse = "जय गणेश गिरिजा सुवन, मंगल मूल सुजान । कहत अयोध्यादास तुम, देहु अभय वरदान ॥",
            verses = listOf(
                "जय गिरिजा पति दीन दयाला । सदा करत सन्तन प्रतिपाला ॥",
                "भाल चन्द्रमा सोहत नीके । कानन कुण्डल नागफनी के ॥",
                "अंग गौर शिर गंग बहाये । मुण्डमाल तन छार लगाये ॥",
                "जपहिं नाम शम्भु अविनाशी । सुख सम्पत्ति पावें सब वासी ॥"
            ),
            benefitNote = "Peaceful recitation celebrating Lord Shiva's compassion and stillness."
        ),
        DevotionalText(
            id = "katha_ekadashi",
            title = "Ekadashi Vrat Katha",
            deity = "Lord Vishnu",
            category = DevotionalCategory.KATHA,
            weekdayHint = "Ekadashi • Bi-monthly",
            openingVerse = "The sacred tale of discipline, clarity, and devotion.",
            verses = listOf(
                "According to the Padma Purana, when the demon Mura threatened the cosmic order, a luminous feminine energy emerged from Lord Vishnu's yogic slumber on the eleventh lunar day (Ekadashi).",
                "She restored balance with serene focus and unwavering resolve. Pleased, Lord Vishnu named her Ekadashi Devi and blessed that those who observe the eleventh day with mindful restraint, kindness, and remembrance of the Divine attain peace of mind.",
                "Modern takeaway: Ekadashi is a bi-monthly reset—simplify meals, reduce noise, practice charity, and turn attention inward."
            ),
            benefitNote = "Reflection: Practice lightness in food, speech, and thought."
        ),
        DevotionalText(
            id = "katha_pradosh",
            title = "Pradosh Vrat Katha",
            deity = "Lord Shiva & Devi Parvati",
            category = DevotionalCategory.KATHA,
            weekdayHint = "Trayodashi Twilight",
            openingVerse = "When twilight bridges day and night.",
            verses = listOf(
                "During the churning of the cosmic ocean (Samudra Manthan), Lord Shiva drank the fiery Halahala poison to protect all beings. On Trayodashi evening, the Devas praised Shiva in gratitude during the sacred Pradosha twilight.",
                "It is believed Shiva performs the gentle Ananda Tandava at dusk on Pradosh, dispelling inner heaviness and illuminating the path toward gratitude.",
                "Simple observance: Light a diya at Godhuli sunset, offer water or flowers, and sit quietly for five minutes."
            ),
            benefitNote = "Reflection: Pause at sunset to release the day's worries."
        ),
        DevotionalText(
            id = "katha_surya",
            title = "Sunday Surya Dev Katha",
            deity = "Lord Surya",
            category = DevotionalCategory.KATHA,
            weekdayHint = "Sunday • Ravivara",
            openingVerse = "Steady light nourishes patience and vitality.",
            verses = listOf(
                "An old story tells of a humble potter's family who offered simple water to the rising Sun every Sunday before beginning work. Even through dry seasons, their honesty, early discipline, and gratitude kept their spirit resilient.",
                "When hardships passed, villagers noticed the family's strength came not from magic, but from rising with the sun, speaking truthfully, and sharing generously.",
                "Simple observance: Greet the morning light, offer water in a copper vessel if available, and set one clear intention for the week."
            ),
            benefitNote = "Reflection: Begin each Sunday with sunlight, gratitude, and clarity."
        )
    )
}
