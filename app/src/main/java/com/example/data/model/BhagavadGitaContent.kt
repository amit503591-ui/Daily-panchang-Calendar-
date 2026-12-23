package com.example.data.model

import java.time.LocalDate

data class GitaChapter(
    val number: Int,
    val titleSanskrit: String,
    val titleEn: String,
    val titleHi: String,
    val totalVerses: Int,
    val summaryEn: String,
    val summaryHi: String,
    val keyVerseRef: String,
    val shloka: String,
    val transliteration: String,
    val meaningEn: String,
    val meaningHi: String
)

object BhagavadGitaLibrary {

    val CHAPTERS: List<GitaChapter> = listOf(
        GitaChapter(
            1, "अर्जुनविषादयोग", "Arjuna's Dilemma", "अर्जुन विषाद योग", 47,
            "On the battlefield of Kurukshetra, Arjuna pauses in compassion and moral conflict, opening the sacred dialogue with Shri Krishna.",
            "कुरुक्षेत्र के मैदान में अर्जुन करुणा और कर्तव्य के द्वंद्व में पड़कर श्रीकृष्ण से मार्गदर्शन माँगते हैं।",
            "1.1",
            "धर्मक्षेत्रे कुरुक्षेत्रे समवेता युयुत्सवः। मामकाः पाण्डवाश्चैव किमकुर्वत सञ्जय॥",
            "Dharmakshetre kurukshetre samaveta yuyutsavah; Mamakah pandavaschaiva kim akurvata sanjaya.",
            "Sanjaya, tell me what my sons and the Pandavas did when gathered upon the sacred field of dharma, Kurukshetra.",
            "हे संजय! धर्मभूमि कुरुक्षेत्र में एकत्र हुए मेरे पुत्रों और पाण्डवों ने क्या किया?"
        ),
        GitaChapter(
            2, "साङ्ख्ययोग", "Path of Wisdom & Action", "सांख्य योग", 72,
            "Krishna reveals the eternal nature of the Self (Atman), equanimity (Samatva), and selfless duty without clinging to results.",
            "श्रीकृष्ण आत्मा की अमरता, समत्व भाव और फल की चिंता किए बिना निष्काम कर्म करने का उपदेश देते हैं।",
            "2.47",
            "कर्मण्येवाधिकारस्ते मा फलेषु कदाचन। मा कर्मफलहेतुर्भूर्मा ते सङ्गोऽस्त्वकर्मणि॥",
            "Karmanye vadhikaraste ma phaleshu kadachana; Ma karma-phala-hetur bhur ma te sango'stvakarmani.",
            "You have a right to sincere action alone, never to its fruits. Let not the reward be your motive, nor drift into inaction.",
            "तुम्हारा अधिकार केवल कर्म करने में है, उसके फलों में कभी नहीं। फल की आसक्ति छोड़कर अपने कर्तव्य का पालन करो।"
        ),
        GitaChapter(
            3, "कर्मयोग", "Yoga of Selfless Action", "कर्म योग", 43,
            "Action performed as humble offering purifies the heart and sets a noble example (Lokasangraha) for society.",
            "निःस्वार्थ भाव से किया गया कर्तव्य कर्म मन को शुद्ध करता है और समाज के लिए आदर्श प्रस्तुत करता है।",
            "3.21",
            "यद्यदाचरति श्रेष्ठस्तत्तदेवेतरो जनः। स यत्प्रमाणं कुरुते लोकस्तदनुवर्तते॥",
            "Yad yad acharati shreshthas tat tad evetaro janah; Sa yat pramanam kurute lokas tad anuvartate.",
            "Whatever a noble person does, others follow; the standard they set becomes the guide for the world.",
            "श्रेष्ठ मनुष्य जैसा आचरण करते हैं, अन्य लोग भी उसी का अनुसरण करते हैं; वे जो आदर्श स्थापित करते हैं, संसार उसी पर चलता है।"
        ),
        GitaChapter(
            4, "ज्ञानकर्मसन्न्यासयोग", "Wisdom in Action", "ज्ञान कर्म संन्यास योग", 42,
            "Whenever dharma declines, the Divine manifests to restore balance. Clear wisdom burns away doubt and delusion.",
            "जब-जब धर्म की हानि होती है, ईश्वर संतुलन स्थापित करने प्रकट होते हैं। सच्चा ज्ञान समस्त संशयों को नष्ट करता है।",
            "4.7–8",
            "यदा यदा हि धर्मस्य ग्लानिर्भवति भारत। अभ्युत्थानमधर्मस्य तदात्मानं सृजाम्यहम्॥",
            "Yada yada hi dharmasya glanir bhavati bharata; Abhyutthanam adharmasya tadatmanam srijamyaham.",
            "Whenever righteousness declines and unrighteousness rises, O Arjuna, I manifest Myself to restore dharma.",
            "हे भारत! जब-जब धर्म की हानि और अधर्म की वृद्धि होती है, तब-तब मैं धर्म की रक्षा हेतु प्रकट होता हूँ।"
        ),
        GitaChapter(
            5, "कर्मसन्न्यासयोग", "Renunciation of Attachment", "कर्म संन्यास योग", 29,
            "Outer renunciation and inner Karma Yoga lead to the same peace when actions are offered with an untainted mind.",
            "कर्मों के प्रति आसक्ति त्यागकर समभाव से कार्य करने वाला व्यक्ति सांसारिक जीवन में रहकर भी परम शांति पाता है।",
            "5.10",
            "ब्रह्मण्याधाय कर्माणि सङ्गं त्यक्त्वा करोति यः। लिप्यते न स पापेन पद्मपत्रमिवाम्भसा॥",
            "Brahmanyadhaya karmani sangam tyaktva karoti yah; Lipyate na sa papena padma-patram ivambhasa.",
            "One who offers all actions to the Divine without attachment remains untouched by sorrow, like a lotus leaf on water.",
            "जो व्यक्ति आसक्ति त्यागकर सब कर्म ईश्वर को अर्पित करता है, वह कमल के पत्ते की भाँति सांसारिक मल से अलिप्त रहता है।"
        ),
        GitaChapter(
            6, "ध्यानयोग", "Yoga of Meditation", "ध्यान योग", 47,
            "Mastering the restless mind through steady practice (Abhyasa) and detachment (Vairagya) transforms it into our truest friend.",
            "अभ्यास और वैराग्य द्वारा चंचल मन को साधने से वही मन मनुष्य का सबसे बड़ा मित्र और मार्गदर्शक बन जाता है।",
            "6.5",
            "उद्धरेदात्मनात्मानं नात्मानमवसादयेत्। आत्मैव ह्यात्मनो बन्धुरात्मैव रिपुरात्मनः॥",
            "Uddhared atmanatmanam natmanam avasadayet; Atmaiva hyatmano bandhur atmaiva ripur atmanah.",
            "Lift yourself by your own steady mind; never weaken yourself. The mind alone is your closest friend, and your greatest obstacle.",
            "अपने मन से स्वयं का उद्धार करो, स्वयं को निराश मत होने दो; क्योंकि मन ही स्वयं का सच्चा मित्र और शत्रु है।"
        ),
        GitaChapter(
            7, "ज्ञानविज्ञानयोग", "Knowledge & Realization", "ज्ञान विज्ञान योग", 30,
            "The Divine is the subtle essence threading every element of nature—taste in water, light in the sun and moon.",
            "समस्त प्रकृति, जल का स्वाद, सूर्य का प्रकाश और प्राणी मात्र का सार एक ही दिव्य चेतना से पिरोया हुआ है।",
            "7.7",
            "मत्तः परतरं नान्यत्किञ्चिदस्ति धनञ्जय। मयि सर्वमिदं प्रोतं सूत्रे मणिगणा इव॥",
            "Mattah parataram nanyat kinchid asti dhananjaya; Mayi sarvam idam protam sutre mani-gana iva.",
            "There is nothing higher than the Divine; the entire cosmos is strung upon Me like pearls upon a single thread.",
            "हे धनंजय! मुझसे श्रेष्ठ कुछ भी नहीं; यह संपूर्ण जगत सूत्र में पिरोए मोतियों की भाँति मुझमें ही गुंथा हुआ है।"
        ),
        GitaChapter(
            8, "अक्षरब्रह्मयोग", "Imperishable Eternal", "अक्षर ब्रह्म योग", 28,
            "What we steadily remember through daily life shapes our final awareness and guides our spiritual journey.",
            "जीवन भर जिस शुभ भाव का हम स्मरण करते हैं, वही हमारी चेतना को दिशा देता है और शाश्वत शांति प्रदान करता है।",
            "8.7",
            "तस्मात्सर्वेषु कालेषु मामनुस्मर युध्य च। मय्यर्पितमनोबुद्धिर्मामेवैष्यस्यसंशयः॥",
            "Tasmat sarveshu kaleshu mam anusmara yudhya cha; Mayyarpita-mano-buddhir mam evaishyasyasamshayah.",
            "Therefore, remember the Divine at all times while doing your duty. With mind and intellect offered in love, you reach peace without doubt.",
            "इसलिए हर समय मेरा स्मरण करते हुए अपना कर्तव्य करो; मन-बुद्धि अर्पित करने पर निश्चय ही तुम परम शांति को प्राप्त करोगे।"
        ),
        GitaChapter(
            9, "राजविद्याराजगुह्ययोग", "Royal Secret of Devotion", "राजविद्या राजगुह्य योग", 34,
            "The simplest sincere offering—a leaf, flower, fruit, or drop of water given with pure love—is joyfully received.",
            "सच्चे प्रेम और सरल भाव से अर्पित किया गया एक पत्ता, फूल, फल या जल भी ईश्वर सहर्ष स्वीकार करते हैं।",
            "9.26",
            "पत्रं पुष्पं फलं तोयं यो मे भक्त्या प्रयच्छति। तदहं भक्त्युपहृतमश्नामि प्रयतात्मनः॥",
            "Patram pushpam phalam toyam yo me bhaktya prayachchhati; Tad aham bhakty-upahritam ashnami prayatatmanah.",
            "Whoever offers Me with devotion a leaf, a flower, a fruit, or water—I joyfully accept that offering of a pure heart.",
            "जो भक्त प्रेम और भक्ति से मुझे एक पत्ता, फूल, फल या जल अर्पित करता है, उस शुद्ध हृदय के भेंट को मैं स्वीकार करता हूँ।"
        ),
        GitaChapter(
            10, "विभूतियोग", "Divine Glories", "विभूति योग", 42,
            "Recognizing brilliance, beauty, compassion, and strength anywhere in the world as sparks of divine splendor.",
            "संसार में जहाँ कहीं भी तेज, सौंदर्य, करुणा और श्रेष्ठता है, वह सब उसी परमात्मा की दिव्य विभूति का अंश है।",
            "10.20",
            "अहमात्मा गुडाकेश सर्वभूताशयस्थितः। अहमादिश्च मध्यं च भूतानामन्त एव च॥",
            "Aham atma gudakesha sarva-bhutashaya-sthitah; Aham adish cha madhyam cha bhutanam anta eva cha.",
            "I am the inner Self dwelling in the hearts of all beings; I am the beginning, middle, and end of creation.",
            "हे गुडाकेश! मैं समस्त प्राणियों के हृदय में स्थित आत्मा हूँ; मैं ही सबका आदि, मध्य और अंत हूँ।"
        ),
        GitaChapter(
            11, "विश्वरूपदर्शनयोग", "Vision of the Universal Form", "विश्वरूप दर्शन योग", 55,
            "Arjuna witnesses the boundless cosmic form uniting all time and space, deepening his humility and reverence.",
            "अर्जुन श्रीकृष्ण के अनंत विराट विश्वरूप के दर्शन कर विनम्रता और अनन्य भक्ति से भर उठते हैं।",
            "11.55",
            "मत्कर्मकृन्मत्परमो मद्भक्तः सङ्गवर्जितः। निर्वैरः सर्वभूतेषु यः स मामेति पाण्डव॥",
            "Mat-karma-krin mat-paramo mad-bhaktah sanga-varjitah; Nirvairah sarva-bhuteshu yah sa mam eti pandava.",
            "One who acts with dedication, holds no malice toward any being, and lives with humble love naturally attains the Divine.",
            "जो मेरे लिए कर्म करता है, आसक्तिरहित है और समस्त प्राणियों के प्रति वैरभाव नहीं रखता, वही मुझे प्राप्त करता है।"
        ),
        GitaChapter(
            12, "भक्तियोग", "Path of Love & Devotion", "भक्ति योग", 20,
            "True devotion shines through gentleness, friendliness, compassion, patience, and freedom from ego or envy.",
            "सच्ची भक्ति सरलता, मैत्री, करुणा, क्षमा, धैर्य और अहंकारहीनता में झलकती है।",
            "12.13–14",
            "अद्वेष्टा सर्वभूतानां मैत्रः करुण एव च। निर्ममो निरहङ्कारः समदुःखसुखः क्षमी॥",
            "Adveshta sarva-bhutanam maitrah karuna eva cha; Nirmamo nirahankarah sama-duhkha-sukhah kshami.",
            "Dear to Me is the one who bears ill-will toward none, is friendly and compassionate, free of ego, forgiving, and balanced in joy and sorrow.",
            "जो किसी से द्वेष नहीं करता, सबका मित्र और करुणामय है, अहंकाररहित, क्षमाशील तथा सुख-दुःख में समान है, वही मुझे अत्यंत प्रिय है।"
        ),
        GitaChapter(
            13, "क्षेत्रक्षेत्रज्ञविभागयोग", "Field & Knower of the Field", "क्षेत्र क्षेत्रज्ञ विभाग योग", 35,
            "Distinguishing the changing body-mind (Kshetra) from the serene witnessing consciousness within (Kshetrajna).",
            "परिवर्तनशील शरीर और मन (क्षेत्र) से परे भीतर स्थित शांत साक्षी चेतना (क्षेत्रज्ञ) का विवेक।",
            "13.28",
            "समं पश्यन्हि सर्वत्र समवस्थितमीश्वरम्। न हिनस्त्यात्मनात्मानं ततो याति परां गतिम्॥",
            "Samam pashyan hi sarvatra samavasthitam ishvaram; Na hinastyatmanatmanam tato yati param gatim.",
            "Seeing the same Divine presence equally everywhere, one harms neither oneself nor others and walks toward the highest peace.",
            "सभी जगह समान रूप से स्थित ईश्वर को देखने वाला मनुष्य किसी को आहत नहीं करता और परम गति प्राप्त करता है।"
        ),
        GitaChapter(
            14, "गुणत्रयविभागयोग", "Three Gunas of Nature", "गुणत्रय विभाग योग", 27,
            "Understanding Sattva (clarity), Rajas (restless drive), and Tamas (inertia) helps us cultivate calm balance.",
            "सत्व (प्रकाश), रज (चंचलता) और तम (आलस्य) को समझकर जीवन में सात्विक संतुलन बढ़ाया जा सकता है।",
            "14.6",
            "तत्र सत्त्वं निर्मलत्वात्प्रकाशकमनामयम्। सुखसङ्गेन बध्नाति ज्ञानसङ्गेन चानघ॥",
            "Tatra sattvam nirmalatvat prakashakam anamayam; Sukha-sangena badhnati jnana-sangena chanagha.",
            "Among the qualities, Sattva is pure, luminous, and healthy, filling the heart with serene clarity and harmony.",
            "सत्वगुण निर्मल, प्रकाशक और दोषरहित होता है; यह मन में शांति, स्पष्टता और सद्ज्ञान का संचार करता है।"
        ),
        GitaChapter(
            15, "पुरुषोत्तमयोग", "The Supreme Spirit", "पुरुषोत्तम योग", 20,
            "Like a sacred inverted banyan tree, worldly distraction is cut through steady clarity to discover the eternal Sun within.",
            "असंसक्त विवेक से संसार के बंधनों को समझकर भीतर की अविनाशी दिव्य ज्योति का अनुभव किया जाता है।",
            "15.15",
            "सर्वस्य चाहं हृदि सन्निविष्टो मत्तः स्मृतिर्ज्ञानमपोहनं च।",
            "Sarvasya chaham hridi sannivishto mattah smritir jnanam apohanam cha.",
            "I reside within the heart of every being; from Me arise remembrance, clear wisdom, and the quiet release of doubt.",
            "मैं समस्त प्राणियों के हृदय में निवास करता हूँ; मुझसे ही स्मृति, ज्ञान और संशयों का निवारण होता है।"
        ),
        GitaChapter(
            16, "दैवासुरसम्पद्विभागयोग", "Noble & Destructive Traits", "दैवासुर सम्पद् विभाग योग", 24,
            "Cultivating fearlessness, truthfulness, kindness, humility, and restraint protects our inner sanctuary.",
            "अभय, सत्य, दया, विनम्रता, अहिंसा और संयम जैसे दैवीय गुण जीवन को सुखद और उन्नत बनाते हैं।",
            "16.1–2",
            "अभयं सत्त्वसंशुद्धिर्ज्ञानयोगव्यवस्थितिः। दानं दमश्च यज्ञश्च स्वाध्यायस्तप आर्जवम्॥",
            "Abhayam sattva-samshuddhir jnana-yoga-vyavasthitih; Danam damash cha yajnash cha svadhyayas tapa arjavam.",
            "Fearlessness, purity of heart, steadiness in wisdom, generosity, self-control, prayer, study, and honesty are the divine virtues.",
            "अभय, अंतःकरण की शुद्धि, दान, संयम, स्वाध्याय, तप और सरलता — ये दैवीय सद्गुण हैं।"
        ),
        GitaChapter(
            17, "श्रद्धात्रयविभागयोग", "Three Kinds of Faith", "श्रद्धात्रय विभाग योग", 28,
            "Our daily food, speech, generosity, and intentions reflect the quality of our faith—nurtured by truth and gentleness.",
            "हमारा आहार, वाणी, दान और संकल्प हमारी श्रद्धा के स्वरूप को दर्शाते हैं; मधुर और सत्य वचन श्रेष्ठ तप है।",
            "17.15",
            "अनुद्वेगकरं वाक्यं सत्यं प्रियहितं च यत्। स्वाध्यायाभ्यसनं चैव वाङ्मयं तप उच्यते॥",
            "Anudvega-karam vakyam satyam priya-hitam cha yat; Svadhyayabhyasanam chaiva van-mayam tapa uchyate.",
            "Speech that causes no distress, and is truthful, pleasant, and beneficial—along with daily sacred study—is the discipline of speech.",
            "जो वचन उद्वेग न करे, सत्य हो, प्रिय और हितकारी हो, तथा स्वाध्याय का अभ्यास ही वाणी का श्रेष्ठ तप है।"
        ),
        GitaChapter(
            18, "मोक्षसन्न्यासयोग", "Liberation & Surrender", "मोक्ष संन्यास योग", 78,
            "Uniting all teachings: act with sincerity, drop anxious pride, trust the Divine with steady courage, and walk in peace.",
            "संपूर्ण गीता का सार: निष्काम कर्म, विनम्र समर्पण और निश्चिंत विश्वास के साथ धर्म के मार्ग पर चलना।",
            "18.66",
            "सर्वधर्मान्परित्यज्य मामेकं शरणं व्रज। अहं त्वा सर्वपापेभ्यो मोक्षयिष्यामि मा शुचः॥",
            "Sarva-dharman parityajya mam ekam sharanam vraja; Aham tva sarva-papebhyo mokshayishyami ma shuchah.",
            "Release anxious striving and take serene refuge in Me alone. I shall free you from all sorrow—do not grieve.",
            "समस्त चिंताओं को त्यागकर अनन्य भाव से मेरी शरण में आ जाओ; मैं तुम्हें सभी कष्टों से मुक्त कर दूँगा, शोक मत करो।"
        )
    )

    fun shlokaFor(date: LocalDate): GitaChapter {
        val idx = ((date.dayOfYear - 1) % CHAPTERS.size + CHAPTERS.size) % CHAPTERS.size
        return CHAPTERS[idx]
    }

    /** Cleanly divides the 18 chapters across 1, 7, 18, or 30 day plans. */
    fun divideIntoDays(planDays: Int): List<Pair<Int, List<GitaChapter>>> {
        val safeDays = if (planDays in listOf(1, 7, 18, 30)) planDays else 18
        if (safeDays == 1) return listOf(1 to CHAPTERS)
        if (safeDays == 18) return CHAPTERS.map { it.number to listOf(it) }
        if (safeDays == 30) {
            return (1..30).map { day ->
                val idx = (((day - 1) * CHAPTERS.size) / 30).coerceIn(0, CHAPTERS.lastIndex)
                day to listOf(CHAPTERS[idx])
            }
        }
        // 7-day balanced distribution (18 -> 3,3,3,3,2,2,2)
        val base = CHAPTERS.size / safeDays
        val extra = CHAPTERS.size % safeDays
        var cursor = 0
        return (1..safeDays).map { day ->
            val count = base + if (day <= extra) 1 else 0
            val slice = CHAPTERS.subList(cursor, (cursor + count).coerceAtMost(CHAPTERS.size))
            cursor += count
            day to slice
        }
    }
}
