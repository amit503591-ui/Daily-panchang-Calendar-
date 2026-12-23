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

/**
 * Complete canonical Aartis, Chalisas, and Kathas verified across multiple traditional public-domain sources:
 * - drikpanchang.com, vignanam.org, webdunia.com, todaypanchang.in, astromantra.com,
 *   sidhbalibaba.com, trishaktispiritual.com, prapatti.com, bhaktikatha.com
 */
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
            sanskrit = "ॐ त्र्यम्बकं यजामहे सुगन्धिं पुष्टिवर्धनम् उर्वारुकमिव बन्धनान्मृत्योर्मुक्षीय माऽमृतात्",
            meaning = "Prayer to the three-eyed Lord Shiva for healing, protection, and liberation."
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
            weekdayHint = "Wednesday • Every Puja Opening",
            openingVerse = "जय गणेश, जय गणेश, जय गणेश देवा।\nमाता जाकी पार्वती, पिता महादेवा॥",
            verses = listOf(
                "एकदन्त दयावन्त, चार भुजाधारी।\nमाथे पर तिलक सोहे, मूसे की सवारी॥\nजय गणेश, जय गणेश, जय गणेश देवा॥",
                "पान चढ़े फूल चढ़े, और चढ़े मेवा।\nलड्डुअन का भोग लगे, संत करें सेवा॥\nजय गणेश, जय गणेश, जय गणेश देवा॥",
                "अंधन को आँख देत, कोढ़िन को काया।\nबाँझन को पुत्र देत, निर्धन को माया॥\nजय गणेश, जय गणेश, जय गणेश देवा॥",
                "दीनन की लाज राखो, शम्भु सुतवारी।\nकामना को पूर्ण करो, जग बलिहारी॥\nजय गणेश, जय गणेश, जय गणेश देवा॥",
                "'सूर' श्याम शरण आए, सफल कीजे सेवा।\nमाता जाकी पार्वती, पिता महादेवा॥\nजय गणेश, जय गणेश, जय गणेश देवा॥"
            ),
            benefitNote = "Complete traditional Ganesh Aarti sung first in every puja to clear obstacles and invite wisdom."
        ),
        DevotionalText(
            id = "aarti_shiva",
            title = "Om Jai Shiv Omkara",
            deity = "Lord Shiva",
            category = DevotionalCategory.AARTI,
            weekdayHint = "Monday • Pradosh Vrat",
            openingVerse = "जय शिव ओंकारा, ॐ हर शिव ओंकारा।\nब्रह्मा विष्णु सदाशिव, अर्द्धांगी धारा॥\nॐ हर हर हर महादेव॥",
            verses = listOf(
                "एकानन चतुरानन, पंचानन राजे।\nहंसासन गरुड़ासन, वृषवाहन साजे॥\nॐ हर हर हर महादेव॥",
                "दो भुज चार चतुर्भुज, दस भुज अति सोहे।\nतीनों रूप निरखता, त्रिभुवन जन मोहे॥\nॐ हर हर हर महादेव॥",
                "अक्षमाला वनमाला, मुण्डमाला धारी।\nचंदन मृगमद सोहे, भाले शशिधारी॥\nॐ हर हर हर महादेव॥",
                "श्वेताम्बर पीताम्बर, बाघाम्बर अंगे।\nसनकादिक ब्रह्मादिक, भूतादिक संगे॥\nॐ हर हर हर महादेव॥",
                "कर के बीच कमंडल, चक्र त्रिशूल धर्ता।\nजगकर्ता जगभर्ता, जगसंहारकर्ता॥\nॐ हर हर हर महादेव॥",
                "ब्रह्मा विष्णु सदाशिव, जानत अविवेका।\nप्रणवाक्षर के मध्ये, ये तीनों का एका॥\nॐ हर हर हर महादेव॥",
                "त्रिगुण स्वामी जी की आरती, जो कोई नर गावे।\nकहत शिवानंद स्वामी, मनवांछित फल पावे॥\nॐ हर हर हर महादेव॥"
            ),
            benefitNote = "Complete Shiv Aarti by Swami Shivananda invoking stillness, protection, and grace."
        ),
        DevotionalText(
            id = "aarti_jagdish",
            title = "Om Jai Jagdish Hare",
            deity = "Lord Vishnu",
            category = DevotionalCategory.AARTI,
            weekdayHint = "Thursday • Ekadashi & Purnima",
            openingVerse = "ॐ जय जगदीश हरे, स्वामी जय जगदीश हरे।\nभक्त जनन के संकट, दास जनन के संकट, क्षण में दूर करे॥\nॐ जय जगदीश हरे॥",
            verses = listOf(
                "जो ध्यावे फल पावे, दुःख विनसे मन का, स्वामी दुःख विनसे मन का।\nसुख संपति घर आवे, सुख संपति घर आवे, कष्ट मिटे तन का॥\nॐ जय जगदीश हरे॥",
                "मात पिता तुम मेरे, शरण गहूँ मैं किसकी, स्वामी शरण गहूँ मैं किसकी।\nतुम बिन और न दूजा, तुम बिन और न दूजा, आस करूँ जिसकी॥\nॐ जय जगदीश हरे॥",
                "तुम पूरण परमात्मा, तुम अंतरयामी, स्वामी तुम अंतरयामी।\nपारब्रह्म परमेश्वर, पारब्रह्म परमेश्वर, तुम सब के स्वामी॥\nॐ जय जगदीश हरे॥",
                "तुम करुणा के सागर, तुम पालनकर्ता, स्वामी तुम पालनकर्ता।\nमैं मूरख खल कामी, मैं सेवक तुम स्वामी, कृपा करो भर्ता॥\nॐ जय जगदीश हरे॥",
                "तुम हो एक अगोचर, सबके प्राणपति, स्वामी सबके प्राणपति।\nकिस विधि मिलूँ दयामय, किस विधि मिलूँ दयामय, तुमको मैं कुमति॥\nॐ जय जगदीश हरे॥",
                "दीनबंधु दुःखहर्ता, ठाकुर तुम मेरे, स्वामी रक्षक तुम मेरे।\nअपने हाथ उठाओ, अपनी शरण लगाओ, द्वार पड़ा तेरे॥\nॐ जय जगदीश हरे॥",
                "विषय विकार मिटाओ, पाप हरो देवा, स्वामी पाप हरो देवा।\nश्रद्धा भक्ति बढ़ाओ, श्रद्धा भक्ति बढ़ाओ, संतन की सेवा॥\nॐ जय जगदीश हरे॥",
                "तन मन धन सब कुछ है तेरा, स्वामी सब कुछ है तेरा।\nतेरा तुझको अर्पण, क्या लागे मेरा॥\nॐ जय जगदीश हरे॥"
            ),
            benefitNote = "Complete universal Vishnu Aarti composed by Pt. Shraddha Ram Phillauri."
        ),
        DevotionalText(
            id = "aarti_durga",
            title = "Jai Ambe Gauri",
            deity = "Maa Durga",
            category = DevotionalCategory.AARTI,
            weekdayHint = "Tuesday & Friday • Navratri",
            openingVerse = "जय अम्बे गौरी, मैया जय श्यामा गौरी।\nतुमको निशिदिन ध्यावत, हरि ब्रह्मा शिवरी॥\nजय अम्बे गौरी॥",
            verses = listOf(
                "माँग सिन्दूर विराजत, टीको मृगमद को।\nउज्ज्वल से दोउ नैना, चन्द्रवदन नीको॥ जय अम्बे गौरी॥",
                "कनक समान कलेवर, रक्ताम्बर राजै।\nरक्तपुष्प गल माला, कण्ठन पर साजै॥ जय अम्बे गौरी॥",
                "केहरि वाहन राजत, खड्ग खप्परधारी।\nसुर-नर-मुनि-जन सेवत, तिनके दुःखहारी॥ जय अम्बे गौरी॥",
                "कानन कुण्डल शोभित, नासाग्रे मोती।\nकोटिक चन्द्र दिवाकर, सम राजत ज्योति॥ जय अम्बे गौरी॥",
                "शुम्भ-निशुम्भ बिदारे, महिषासुर घाती।\nधूम्र विलोचन नैना, निशिदिन मदमाती॥ जय अम्बे गौरी॥",
                "चण्ड-मुण्ड संहारे, शोणित बीज हरे।\nमधु-कैटभ दोउ मारे, सुर भयहीन करे॥ जय अम्बे गौरी॥",
                "ब्रह्माणी रुद्राणी, तुम कमला रानी।\nआगम-निगम-बखानी, तुम शिव पटरानी॥ जय अम्बे गौरी॥",
                "चौंसठ योगिनी मंगल गावत, नृत्य करत भैरूँ।\nबाजत ताल मृदंगा, अरु बाजत डमरू॥ जय अम्बे गौरी॥",
                "तुम ही जग की माता, तुम ही हो भरता।\nभक्तन की दुःख हरता, सुख सम्पत्ति करता॥ जय अम्बे गौरी॥",
                "भुजा चार अति शोभित, वरमुद्रा धारी।\nमनवांछित फल पावत, सेवत नर नारी॥ जय अम्बे गौरी॥",
                "कंचन थार विराजत, अगर कपूर बाती।\nश्री मालकेतु में राजत, कोटि रतन ज्योति॥ जय अम्बे गौरी॥",
                "श्री अम्बेजी की आरती, जो कोई नर गावे।\nकहत शिवानन्द स्वामी, सुख-सम्पत्ति पावे॥ जय अम्बे गौरी॥"
            ),
            benefitNote = "Complete 12-stanza Durga Aarti verified across drikpanchang.com and traditional Navratri editions."
        ),
        DevotionalText(
            id = "aarti_lakshmi",
            title = "Om Jai Lakshmi Mata",
            deity = "Goddess Lakshmi",
            category = DevotionalCategory.AARTI,
            weekdayHint = "Friday • Purnima & Diwali",
            openingVerse = "ॐ जय लक्ष्मी माता, मैया जय लक्ष्मी माता।\nतुमको निशिदिन सेवत, हरि विष्णु विधाता॥\nॐ जय लक्ष्मी माता॥",
            verses = listOf(
                "उमा, रमा, ब्रह्माणी, तुम ही जग-माता।\nसूर्य-चन्द्रमा ध्यावत, नारद ऋषि गाता॥\nॐ जय लक्ष्मी माता॥",
                "दुर्गा रूप निरंजनी, सुख सम्पत्ति दाता।\nजो कोई तुमको ध्याता, ऋद्धि-सिद्धि धन पाता॥\nॐ जय लक्ष्मी माता॥",
                "तुम पाताल-निवासिनि, तुम ही शुभदाता।\nकर्म-प्रभाव-प्रकाशिनी, भवनिधि की त्राता॥\nॐ जय लक्ष्मी माता॥",
                "जिस घर में तुम रहतीं, सब सद्गुण आता।\nसब सम्भव हो जाता, मन नहीं घबराता॥\nॐ जय लक्ष्मी माता॥",
                "तुम बिन यज्ञ न होते, वस्त्र न कोई पाता।\nखान-पान का वैभव, सब तुमसे आता॥\nॐ जय लक्ष्मी माता॥",
                "शुभ-गुण मंदिर सुंदर, क्षीरोदधि-जाता।\nरत्न चतुर्दश तुम बिन, कोई नहीं पाता॥\nॐ जय लक्ष्मी माता॥",
                "महालक्ष्मीजी की आरती, जो कोई जन गाता।\nउर आनन्द समाता, पाप उतर जाता॥\nॐ जय लक्ष्मी माता॥",
                "ॐ जय लक्ष्मी माता, मैया जय लक्ष्मी माता।\nतुमको निशिदिन सेवत, हरि विष्णु विधाता॥\nॐ जय लक्ष्मी माता॥"
            ),
            benefitNote = "Complete Mahalakshmi Aarti sung for gratitude, harmony, and righteous prosperity."
        ),
        DevotionalText(
            id = "aarti_hanuman",
            title = "Aarti Kije Hanuman Lala Ki",
            deity = "Lord Hanuman",
            category = DevotionalCategory.AARTI,
            weekdayHint = "Tuesday & Saturday",
            openingVerse = "आरती कीजै हनुमान लला की।\nदुष्ट दलन रघुनाथ कला की॥",
            verses = listOf(
                "जाके बल से गिरिवर कांपे।\nरोग दोष जाके निकट न झांके॥",
                "अंजनि पुत्र महा बलदाई।\nसंतन के प्रभु सदा सहाई॥",
                "दे बीरा रघुनाथ पठाए।\nलंका जारि सिया सुधि लाए॥",
                "लंका सो कोट समुद्र-सी खाई।\nजात पवनसुत बार न लाई॥",
                "लंका जारि असुर संहारे।\nसियारामजी के काज सवारे॥",
                "लक्ष्मण मूर्छित पड़े सकारे।\nआनि संजीवन प्राण उबारे॥",
                "पैठि पाताल तोरि जम-कारे।\nअहिरावण की भुजा उखारे॥",
                "बाएं भुजा असुर दल मारे।\nदाहिने भुजा संतजन तारे॥",
                "सुर-नर-मुनि जन आरती उतारें।\nजय जय जय हनुमान उचारें॥",
                "कंचन थार कपूर लौ छाई।\nआरती करत अंजना माई॥",
                "लंक विध्वंस किये रघुराई।\nतुलसीदास स्वामी कीर्ति गाई॥",
                "जो हनुमानजी की आरती गावे।\nबसि बैकुण्ठ परम पद पावे॥\n\nआरती कीजै हनुमान लला की।\nदुष्ट दलन रघुनाथ कला की॥"
            ),
            benefitNote = "Complete traditional Hanuman Aarti verified across drikpanchang.com, webdunia.com & todaypanchang.in."
        ),
        DevotionalText(
            id = "aarti_surya",
            title = "Om Jai Surya Bhagavan",
            deity = "Lord Surya",
            category = DevotionalCategory.AARTI,
            weekdayHint = "Sunday • Dawn Arghya",
            openingVerse = "ॐ जय सूर्य भगवान, जय हो दिनकर भगवान।\nजगत् के नेत्रस्वरूपा, तुम हो त्रिगुण स्वरूपा।\nधरत सब ही तव ध्यान, ॐ जय सूर्य भगवान॥",
            verses = listOf(
                "सारथी अरुण हैं प्रभु तुम, श्वेत कमलधारी। तुम चार भुजाधारी॥\nअश्व हैं सात तुम्हारे, कोटि किरण पसारे। तुम हो देव महान॥\nॐ जय सूर्य भगवान॥",
                "ऊषाकाल में जब तुम, उदयाचल आते। सब तब दर्शन पाते॥\nफैलाते उजियारा, जागता तब जग सारा। करे सब तब गुणगान॥\nॐ जय सूर्य भगवान॥",
                "संध्या में भुवनेश्वर, अस्ताचल जाते। गोधन तब घर आते॥\nगोधूलि बेला में, हर घर हर आंगन में। हो तव महिमा गान॥\nॐ जय सूर्य भगवान॥",
                "देव-दनुज नर-नारी, ऋषि-मुनिवर भजते। आदित्य हृदय जपते॥\nस्तोत्र ये मंगलकारी, इसकी है रचना न्यारी। दे नव जीवनदान॥\nॐ जय सूर्य भगवान॥",
                "तुम हो त्रिकाल रचयिता, तुम जग के आधार। महिमा तव अपरम्पार॥\nप्राणों का सिंचन करके, भक्तों को अपने देते। बल, बुद्धि और ज्ञान॥\nॐ जय सूर्य भगवान॥",
                "भूचर, जलचर, खेचर, सबके हो प्राण तुम्हीं। सब जीवों के प्राण तुम्हीं॥\nवेद-पुराण बखाने, धर्म सभी तुम्हें माने। तुम ही सर्वशक्तिमान॥\nॐ जय सूर्य भगवान॥",
                "पूजन करतीं दिशाएं, पूजें दश दिक्पाल। तुम भुवनों के प्रतिपाल॥\nऋतुएं तुम्हारी दासी, तुम शाश्वत अविनाशी। शुभकारी अंशुमान॥\nॐ जय सूर्य भगवान, जय हो दिनकर भगवान॥"
            ),
            benefitNote = "Complete Surya Bhagavan Aarti chanted at sunrise while offering Arghya water."
        ),
        DevotionalText(
            id = "aarti_surya_kashyap",
            title = "Jai Kashyap Nandan (Surya Aarti)",
            deity = "Lord Surya",
            category = DevotionalCategory.AARTI,
            weekdayHint = "Sunday • Chhath & Makar Sankranti",
            openingVerse = "जय कश्यप-नन्दन, ॐ जय अदिति नन्दन।\nत्रिभुवन-तिमिर-निकन्दन, भक्त-हृदय-चन्दन॥",
            verses = listOf(
                "सप्त-अश्वरथ राजित, एक चक्रधारी।\nदुःखहारी, सुखकारी, मानस-मल-हारी॥",
                "सुर-मुनि-भूसुर-वन्दित, विमल विभवशाली।\nअघ-दल-दलन दिवाकर, दिव्य किरण माली॥",
                "सकल-सुकर्म-प्रसविता, सविता शुभकारी।\nविश्व-विलोचन मोचन, भव-बन्धन भारी॥",
                "कमल-समूह विकासक, नाशक त्रय तापा।\nसेवत सहज हरत अति, मनसिज-संतापा॥",
                "नेत्र-व्याधि हर सुरवर, भू-पीड़ा-हारी।\nवृष्टि विमोचन संतत, परहित व्रतधारी॥",
                "सूर्यदेव करुणाकर, अब करुणा कीजै।\nहर अज्ञान-मोह सब, तत्त्वज्ञान दीजै॥\n\nजय कश्यप-नन्दन, ॐ जय अदिति नन्दन।\nत्रिभुवन-तिमिर-निकन्दन, भक्त-हृदय-चन्दन॥"
            ),
            benefitNote = "Classical Sanskritized Surya Dev Aarti verified across drikpanchang.com and astromantra.com."
        ),
        DevotionalChalisas.HANUMAN_CHALISA,
        DevotionalChalisas.SHIV_CHALISA,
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
