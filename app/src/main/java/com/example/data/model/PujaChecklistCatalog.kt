package com.example.data.model

data class PujaChecklistTemplate(
    val id: String,
    val titleEn: String,
    val titleHi: String,
    val deityEn: String,
    val timingHintEn: String,
    val timingHintHi: String,
    val samagri: List<PujaChecklistEntry>,
    val vidhiSteps: List<PujaChecklistEntry>
)

data class PujaChecklistEntry(
    val key: String,
    val labelEn: String,
    val labelHi: String
)

object PujaChecklistCatalog {
    val TEMPLATES: List<PujaChecklistTemplate> = listOf(
        PujaChecklistTemplate(
            id = "ekadashi",
            titleEn = "Ekadashi Vrat Puja",
            titleHi = "एकादशी व्रत पूजा",
            deityEn = "Lord Vishnu & Maa Lakshmi",
            timingHintEn = "Observe morning puja; Parana next day on Dwadashi",
            timingHintHi = "प्रातः श्रीहरि पूजन; अगले दिन द्वादशी में पारण",
            samagri = listOf(
                PujaChecklistEntry("tulsi", "Fresh Tulsi leaves (plucked before Ekadashi)", "ताजे तुलसी दल"),
                PujaChecklistEntry("flowers", "Yellow flowers & marigold garland", "पीले फूल व माला"),
                PujaChecklistEntry("panchamrit", "Panchamrit (milk, curd, honey, ghee, sugar)", "पंचामृत"),
                PujaChecklistEntry("diya", "Cow ghee diya & cotton wicks", "गाय के घी का दीपक व बाती"),
                PujaChecklistEntry("dhoop", "Incense sticks (Dhoop / Agarbatti)", "धूप व अगरबत्ती"),
                PujaChecklistEntry("bhog", "Seasonal fruits & dry-fruit bhog", "फल व सात्विक भोग"),
                PujaChecklistEntry("rolichandan", "Haldi, Chandan & Kumkum", "हल्दी, चंदन व कुमकुम")
            ),
            vidhiSteps = listOf(
                PujaChecklistEntry("s1", "Morning bath and Surya Arghya in copper vessel", "प्रातः स्नान व तांबे के लोटे से सूर्य अर्घ्य"),
                PujaChecklistEntry("s2", "Take calm Sankalpa for mindful fast & truthfulness", "संयम व सत्य के साथ एकादशी व्रत का संकल्प"),
                PujaChecklistEntry("s3", "Abhishek and offering of yellow flowers & Tulsi to Vishnu", "श्रीहरि का अभिषेक व पीले फूल-तुलसी अर्पण"),
                PujaChecklistEntry("s4", "Recite Ekadashi Katha & Vishnu Aarti (Om Jai Jagdish Hare)", "एकादशी कथा व 'ॐ जय जगदीश हरे' आरती"),
                PujaChecklistEntry("s5", "Chant 'Om Namo Bhagavate Vasudevaya' (108 times)", "'ॐ नमो भगवते वासुदेवाय' का जप (108 बार)"),
                PujaChecklistEntry("s6", "Charity (Anna/fruit daan) & timely Dwadashi Parana", "दान एवं शुभ समय में द्वादशी पारण")
            )
        ),
        PujaChecklistTemplate(
            id = "satyanarayan",
            titleEn = "Satyanarayan Puja",
            titleHi = "सत्यनारायण पूजा",
            deityEn = "Lord Satyanarayan (Vishnu)",
            timingHintEn = "Purnima, Ekadashi or auspicious family milestones",
            timingHintHi = "पूर्णिमा, एकादशी अथवा शुभ पारिवारिक अवसर पर",
            samagri = listOf(
                PujaChecklistEntry("kalash", "Brass/copper Kalash & whole coconut", "कलश व नारियल"),
                PujaChecklistEntry("mango", "5 mango leaves (Aam Pallav) & red cloth", "आम के पल्लव व लाल वस्त्र"),
                PujaChecklistEntry("panjiri", "Wheat-flour Panjiri & ripe bananas", "आटे की पंजीरी व पके केले"),
                PujaChecklistEntry("panchamrit", "Panchamrit & Tulsi leaves", "पंचामृत व तुलसी दल"),
                PujaChecklistEntry("betel", "Paan leaves, supari & cloves", "पान के पत्ते, सुपारी व लौंग"),
                PujaChecklistEntry("camphor", "Camphor (Kapoor), ghee diya & bell", "कपूर, घी दीपक व घंटी"),
                PujaChecklistEntry("grains", "Akshat (unbroken rice), Haldi & Kumkum", "अक्षत, हल्दी व रोली"),
                PujaChecklistEntry("shankh", "Shankh & Ganga jal", "शंख व गंगाजल")
            ),
            vidhiSteps = listOf(
                PujaChecklistEntry("s1", "Clean puja area, place yellow/red cloth & draw Swastik", "पूजा स्थल स्वच्छ कर वस्त्र बिछाएँ व स्वस्तिक बनाएँ"),
                PujaChecklistEntry("s2", "Establish Kalash with water, mango leaves & coconut", "जल, आम के पल्लव व नारियल सहित कलश स्थापित करें"),
                PujaChecklistEntry("s3", "Begin with Lord Ganesha invocation & Aarti", "श्री गणेश वंदना एवं आरती से शुभारंभ करें"),
                PujaChecklistEntry("s4", "Offer Panchamrit, flowers, Tulsi & Panjiri bhog", "पंचामृत, फूल, तुलसी व पंजीरी प्रसाद अर्पित करें"),
                PujaChecklistEntry("s5", "Read all 5 chapters of Satyanarayan Katha", "सत्यनारायण कथा के पाँचों अध्यायों का पाठ करें"),
                PujaChecklistEntry("s6", "Perform Kapoor Aarti & share prasad with everyone", "कपूर आरती करें और सभी को प्रसाद वितरित करें")
            )
        ),
        PujaChecklistTemplate(
            id = "pradosh",
            titleEn = "Pradosh Vrat Puja",
            titleHi = "प्रदोष व्रत पूजा",
            deityEn = "Lord Shiva & Maa Parvati",
            timingHintEn = "Trayodashi evening twilight (Godhuli / Pradosh Kaal)",
            timingHintHi = "त्रयोदशी सायं प्रदोष काल (सूर्यास्त के आसपास)",
            samagri = listOf(
                PujaChecklistEntry("belpatra", "Unbroken Belpatra leaves", "अखंडित बेलपत्र"),
                PujaChecklistEntry("milk", "Raw milk, pure water & Ganga jal", "कच्चा दूध, शुद्ध जल व गंगाजल"),
                PujaChecklistEntry("white_flowers", "White flowers, datura or akwan", "सफेद फूल व पुष्प माला"),
                PujaChecklistEntry("chandan", "Bhasma (vibhuti) & white chandan", "भस्म व सफेद चंदन"),
                PujaChecklistEntry("diya", "Ghee diya, dhoop & camphor", "घी दीपक, धूप व कपूर"),
                PujaChecklistEntry("prasad", "Kheer, mishri or white sweets", "खीर, मिश्री या सफेद मिठाई")
            ),
            vidhiSteps = listOf(
                PujaChecklistEntry("s1", "Freshen up before sunset & clean the altar", "सूर्यास्त से पूर्व स्नान कर पूजा स्थान स्वच्छ करें"),
                PujaChecklistEntry("s2", "Perform calm Jal & Dugdha Abhishek of Shivling", "शिवलिंग का जल, दूध व गंगाजल से अभिषेक करें"),
                PujaChecklistEntry("s3", "Apply Chandan/Bhasma & offer Belpatra with devotion", "चंदन/भस्म लगाएँ व बेलपत्र अर्पित करें"),
                PujaChecklistEntry("s4", "Recite Complete Shiv Chalisa & Mahamrityunjaya Mantra", "संपूर्ण शिव चालीसा व महामृत्युंजय मंत्र का पाठ करें"),
                PujaChecklistEntry("s5", "Read Pradosh Katha & perform Om Jai Shiv Omkara Aarti", "प्रदोष कथा पढ़कर शिव आरती करें")
            )
        ),
        PujaChecklistTemplate(
            id = "sankashti",
            titleEn = "Sankashti Chaturthi Puja",
            titleHi = "संकष्टी चतुर्थी पूजा",
            deityEn = "Lord Ganesha",
            timingHintEn = "Krishna Paksha Chaturthi until Moonrise (Chandrodaya)",
            timingHintHi = "कृष्ण पक्ष चतुर्थी — चंद्रोदय दर्शन व अर्घ्य तक",
            samagri = listOf(
                PujaChecklistEntry("durva", "Fresh 21 Durva grass blades", "ताजी 21 दूर्वा घास"),
                PujaChecklistEntry("modak", "Modak or besan/til laddu", "मोदक अथवा लड्डू"),
                PujaChecklistEntry("red_flowers", "Red hibiscus or marigold flowers", "लाल गुड़हल या गेंदे के फूल"),
                PujaChecklistEntry("sindoor", "Sindoor, Haldi & Akshat", "सिंदूर, हल्दी व अक्षत"),
                PujaChecklistEntry("arghya_vessel", "Water vessel with milk & rice for Moon Arghya", "चंद्र अर्घ्य हेतु दूध व अक्षत मिला जल"),
                PujaChecklistEntry("diya", "Oil/ghee diya & incense", "दीपक व धूपबत्ती")
            ),
            vidhiSteps = listOf(
                PujaChecklistEntry("s1", "Morning bath & Ganesha Sankalpa for removing obstacles", "प्रातः स्नान कर विघ्न निवारण का गणेश संकल्प लें"),
                PujaChecklistEntry("s2", "Offer Durva, red flowers, Sindoor & Modak bhog", "दूर्वा, लाल पुष्प, सिंदूर व मोदक अर्पित करें"),
                PujaChecklistEntry("s3", "Chant 'Om Gam Ganapataye Namah' (108 times)", "'ॐ गं गणपतये नमः' का जप (108 बार)"),
                PujaChecklistEntry("s4", "Sing Jai Ganesh Deva Aarti in the evening", "सायंकाल 'जय गणेश देवा' आरती करें"),
                PujaChecklistEntry("s5", "Offer Arghya to the rising moon & break the fast", "चंद्रोदय पर चंद्रमा को अर्घ्य देकर व्रत खोलें")
            )
        )
    )
}
