package com.example.data.model

import androidx.annotation.DrawableRes
import com.example.R

/**
 * Compact specification used to construct 100 authentic sacred temples across India,
 * bringing [TempleCatalog.ALL] to the auspicious total of 108 shrines without bloating APK assets.
 */
private data class TempleSeed(
    val id: String,
    val name: String,
    val deity: String,
    val category: String,
    val city: String,
    val state: String,
    val lat: Double,
    val lon: Double,
    val timings: String = "5:00 AM – 12:30 PM & 4:00 PM – 9:00 PM",
    val bestSeason: String = "October to March",
    val history: String = "",
    val portalUrl: String = "",
    val youtubeUrl: String = "",
    val youtubeChannelId: String = ""
)

@DrawableRes
private fun pickTempleImage(category: String, deity: String): Int = when {
    category.contains("Surya", ignoreCase = true) || deity.contains("Surya", ignoreCase = true) ->
        R.drawable.img_temple_konark
    category.contains("Char Dham", ignoreCase = true) && (deity.contains("Shiva", ignoreCase = true) || deity.contains("Ked", ignoreCase = true)) ->
        R.drawable.img_temple_kedarnath
    category.contains("Jyotirlinga", ignoreCase = true) -> when {
        deity.contains("Mahakal", ignoreCase = true) -> R.drawable.img_temple_mahakaleshwar
        deity.contains("Som", ignoreCase = true) -> R.drawable.img_temple_somnath
        else -> R.drawable.img_temple_kashi
    }
    category.contains("Shakti", ignoreCase = true) || deity.contains("Devi", ignoreCase = true) ||
        deity.contains("Durga", ignoreCase = true) || deity.contains("Kali", ignoreCase = true) ||
        deity.contains("Kamakhya", ignoreCase = true) || deity.contains("Ambaji", ignoreCase = true) ->
        R.drawable.img_temple_meenakshi
    category.contains("Jagannath", ignoreCase = true) -> R.drawable.img_temple_jagannath
    category.contains("Vaishnava", ignoreCase = true) || deity.contains("Vishnu", ignoreCase = true) ||
        deity.contains("Krishna", ignoreCase = true) || deity.contains("Rama", ignoreCase = true) ||
        deity.contains("Venkateswara", ignoreCase = true) || deity.contains("Balaji", ignoreCase = true) ->
        R.drawable.img_temple_tirupati
    category.contains("Ganesha", ignoreCase = true) || category.contains("Ashtavinayak", ignoreCase = true) ->
        R.drawable.img_temple_somnath
    category.contains("Himalaya", ignoreCase = true) -> R.drawable.img_temple_kedarnath
    else -> R.drawable.img_temple_kashi
}

private fun TempleSeed.toSacredTemple(): SacredTemple {
    val cleanHistory = history.ifBlank {
        "$name in $city, $state is a revered $category shrine dedicated to $deity. " +
            "Drawing devotees across generations, its daily rituals, sacred architecture, and annual utsava processions " +
            "preserve living regional temple traditions of $state."
    }
    val transitText = "Nearest major hub: $city city center & regional railway/highway connections in $state."
    val aartiText = "Mangala / Suprabhatam (Dawn) • Madhyahna Bhog (Noon) • Sandhya Deep Aarti (Dusk) • Shayan Aarti (Night)"
    return SacredTemple(
        id = id,
        name = name,
        deity = deity,
        category = category,
        city = city,
        state = state,
        latitude = lat,
        longitude = lon,
        imageRes = pickTempleImage(category, deity),
        visitationTimings = timings,
        aartiSchedule = aartiText,
        bestTimeToVisit = "$bestSeason (festivals and major Ekadashi / Purnima / Shivaratri days draw peak crowds).",
        entryInfo = "Free general darshan; optional Seva or special entry passes at the official temple trust counter.",
        history = cleanHistory,
        architecture = "Traditional regional sacred architecture reflecting the classic heritage craftsmanship of $state.",
        nearestTransit = transitText,
        facts = listOf(
            "Dedicated to $deity and celebrated within the $category pilgrimage tradition.",
            "Located in $city, $state (${String.format(java.util.Locale.US, "%.2f°N, %.2f°E", lat, lon)}).",
            "Best experienced during morning Suprabhatam or evening Sandhya Aarti for serene darshan."
        ),
        instructions = listOf(
            "Dress modestly in clean traditional or respectful attire covering shoulders and knees.",
            "Follow local queue discipline, remove footwear at designated stands, and silence mobile phones.",
            "Verify festival-day schedule updates through the temple trust portal before planning travel."
        ),
        officialPortalUrl = portalUrl,
        youtubeLiveChannelId = youtubeChannelId,
        youtubeLiveUrl = youtubeUrl
    )
}

internal object TempleCatalogExtended {
    // 100 authentic real temples across India (8 flagship + 100 = 108 sacred temples)
    private val SEEDS: List<TempleSeed> = listOf(
        // Remaining 9 Jyotirlingas (Kashi, Kedarnath, Somnath, Mahakaleshwar are in flagship 8)
        TempleSeed("mallikarjuna", "Mallikarjuna Jyotirlinga", "Lord Shiva & Goddess Bhramaramba", "Jyotirlinga • Shakti", "Srisailam", "Andhra Pradesh", 16.0735, 78.8687, "4:30 AM – 10:00 PM", "October to February", "One of the rare shrines honoring both a Jyotirlinga and a Shakti Peetha atop the Nallamala Hills beside the Krishna River.", "https://www.srisailadevasthanam.org/"),
        TempleSeed("omkareshwar", "Omkareshwar Jyotirlinga", "Lord Shiva (Omkareshwara)", "Jyotirlinga", "Khandwa", "Madhya Pradesh", 22.2456, 76.1510, "5:00 AM – 9:30 PM", "October to March", "Set on the naturally 'Om'-shaped Mandhata Island in the sacred Narmada River, linked closely with the Mamleshwar shrine.", "https://shriomkareshwar.org/"),
        TempleSeed("bhimashankar", "Bhimashankar Jyotirlinga", "Lord Shiva (Bhimashankara)", "Jyotirlinga", "Pune", "Maharashtra", 19.0720, 73.5356, "4:30 AM – 9:30 PM", "October to February", "Nestled in the Sahyadri hills amidst lush wildlife sanctuary forests; source of the Bhima River."),
        TempleSeed("trimbakeshwar", "Trimbakeshwar Jyotirlinga", "Lord Shiva (Trimbakeshwar)", "Jyotirlinga", "Nashik", "Maharashtra", 19.9323, 73.5305, "5:30 AM – 9:00 PM", "October to March", "Unique three-faced lingam representing Brahma, Vishnu, and Shiva, located near Brahmagiri hill—origin of the Godavari River.", "https://www.trimbakeshwartrust.com/"),
        TempleSeed("baidyanath", "Baba Baidyanath Dham", "Lord Shiva (Vaidyanatha)", "Jyotirlinga • Shakti", "Deoghar", "Jharkhand", 24.4925, 86.7000, "4:00 AM – 9:00 PM", "October to March (Shravan Mela Jul–Aug)", "Major Jyotirlinga and Shakti Peetha where millions of Kanwariyas carry sacred Ganga water from Sultanganj every Shravan."),
        TempleSeed("nageshwar", "Nageshwar Jyotirlinga", "Lord Shiva (Nageshwara)", "Jyotirlinga", "Dwarka", "Gujarat", 22.3358, 68.9675, "6:00 AM – 9:30 PM", "October to March", "Located near Dwarka, celebrated for its towering 82-foot seated statue of Lord Shiva facing devotees across the Saurashtra plains."),
        TempleSeed("ramanathaswamy", "Ramanathaswamy Temple", "Lord Shiva (Rameshwaram)", "Char Dham • Jyotirlinga", "Rameswaram", "Tamil Nadu", 9.2881, 79.3174, "5:00 AM – 1:00 PM & 3:00 PM – 9:00 PM", "October to April", "Southernmost Char Dham & Jyotirlinga famed for its world's longest sculpted pillared corridor and 22 sacred Theertham wells.", "https://rameswaramramanathar.hrce.tn.gov.in/"),
        TempleSeed("grishneshwar", "Grishneshwar Jyotirlinga", "Lord Shiva (Grishneshwara)", "Jyotirlinga", "Chhatrapati Sambhajinagar", "Maharashtra", 20.0250, 75.1695, "5:30 AM – 9:30 PM", "October to March", "The twelfth and final Jyotirlinga, built in warm red volcanic rock near the UNESCO Ellora Caves and rebuilt by Ahilyabai Holkar."),

        // Remaining Char Dham & Chota Char Dham
        TempleSeed("badrinath", "Badrinath Temple", "Lord Vishnu (Badri Narayan)", "Char Dham • Vaishnava", "Chamoli", "Uttarakhand", 30.7433, 79.4938, "4:30 AM – 9:00 PM (May–Nov)", "May to June & Sep to Oct", "Snow-cradled Char Dham along the Alaknanda River; Adi Shankaracharya established the black Shaligram deity here.", "https://badrinath-kedarnath.gov.in/"),
        TempleSeed("dwarkadhish", "Dwarkadhish Temple", "Lord Krishna (Dwarkadhish)", "Char Dham • Vaishnava", "Dwarka", "Gujarat", 22.2376, 68.9674, "6:30 AM – 9:30 PM", "October to March", "Five-story limestone Jagat Mandir rising above the Gomti River, one of the four Char Dhams and seven Sapta Puris.", "https://dwarkadhish.org/"),
        TempleSeed("gangotri", "Gangotri Temple", "Goddess Ganga", "Chota Char Dham", "Uttarkashi", "Uttarakhand", 30.9949, 78.9398, "6:15 AM – 9:30 PM (May–Nov)", "May to June & Sep to Oct", "White granite shrine at 3,100 m marking the spiritual origin of the sacred Bhagirathi/Ganga River.", "https://badrinath-kedarnath.gov.in/"),
        TempleSeed("yamunotri", "Yamunotri Temple", "Goddess Yamuna", "Chota Char Dham", "Uttarkashi", "Uttarakhand", 31.0140, 78.4600, "6:00 AM – 8:00 PM (May–Nov)", "May to June & Sep to Oct", "Westernmost Chota Char Dham surrounded by hot thermal springs (Surya Kund) in the Garhwal Himalayas."),

        // Pancha Bhoota Stalam (South India - 5 elements of Shiva)
        TempleSeed("ekambareswarar", "Ekambareswarar Temple", "Lord Shiva (Earth Element)", "Pancha Bhoota • Shaiva", "Kanchipuram", "Tamil Nadu", 12.8473, 79.6997, "6:00 AM – 12:30 PM & 4:00 PM – 8:30 PM", "October to March", "Represents Prithvi (Earth); famous for its 3,500-year-old sacred mango tree bearing four different tastes of fruit."),
        TempleSeed("jambukeswarar", "Jambukeswarar Temple", "Lord Shiva (Water Element)", "Pancha Bhoota • Shaiva", "Tiruchirappalli", "Tamil Nadu", 10.8535, 78.7055, "6:00 AM – 1:00 PM & 4:00 PM – 8:30 PM", "October to March", "Represents Appu (Water); an underground spring continuously keeps the sanctum floor moist beneath the lingam."),
        TempleSeed("arunachaleswarar", "Arunachaleswarar Temple", "Lord Shiva (Fire Element)", "Pancha Bhoota • Shaiva", "Tiruvannamalai", "Tamil Nadu", 12.2319, 79.0677, "5:30 AM – 12:30 PM & 3:30 PM – 9:30 PM", "November to February (Karthigai Deepam)", "Represents Agni (Fire) at the foot of sacred Arunachala Hill, circled by pilgrims during full-moon Girivalam."),
        TempleSeed("srikalahasti", "Srikalahasti Temple", "Lord Shiva (Air Element)", "Pancha Bhoota • Shaiva", "Srikalahasti", "Andhra Pradesh", 13.7498, 79.6980, "6:00 AM – 9:00 PM", "October to March", "Represents Vayu (Wind); the inner sanctum lamp flickers gently even without any apparent draft."),
        TempleSeed("chidambaram", "Chidambaram Nataraja Temple", "Lord Shiva (Nataraja – Space)", "Pancha Bhoota • Shaiva", "Chidambaram", "Tamil Nadu", 11.3992, 79.6935, "6:00 AM – 12:00 PM & 5:00 PM – 10:00 PM", "October to March", "Represents Akasha (Ether/Space), celebrating Shiva's cosmic Ananda Tandava dance beneath a gold-roofed hall."),

        // Major Vaishnava, Rama & Krishna Shrines
        TempleSeed("ram_janmabhoomi", "Shri Ram Janmabhoomi Mandir", "Lord Shri Ram (Ram Lalla)", "Vaishnava • Sapta Puri", "Ayodhya", "Uttar Pradesh", 26.7956, 82.1943, "6:30 AM – 9:30 PM", "October to March (Ram Navami)", "Grand Nagara-style pink Bansi Paharpur sandstone temple built without iron, marking Lord Rama's sacred birthplace.", "https://srjbtkshetra.org/"),
        TempleSeed("banke_bihari", "Banke Bihari Temple", "Lord Krishna (Banke Bihari)", "Vaishnava", "Vrindavan", "Uttar Pradesh", 27.5806, 77.6909, "7:45 AM – 12:00 PM & 5:30 PM – 9:30 PM", "October to March (Holi & Janmashtami)", "Founded in the lineage of Swami Haridas; priests draw a curtain every few moments so devotees absorb the Lord's gaze gently."),
        TempleSeed("iskcon_vrindavan", "ISKCON Krishna Balaram Mandir", "Sri Sri Krishna Balaram", "Vaishnava", "Vrindavan", "Uttar Pradesh", 27.5724, 77.6776, "4:30 AM – 1:00 PM & 4:15 PM – 8:30 PM", "October to March", "Serene white marble shrine in Raman Reti known worldwide for continuous Hare Krishna kirtan and live darshan.", "https://iskconvrindavan.com/", "https://www.youtube.com/@ISKCONVrndavan/live"),
        TempleSeed("iskcon_mayapur", "ISKCON Mayapur (Chandrodaya)", "Sri Sri Radha Madhava", "Vaishnava", "Mayapur", "West Bengal", 23.4232, 88.3900, "4:30 AM – 1:00 PM & 4:00 PM – 8:30 PM", "October to March (Gaura Purnima)", "Global spiritual headquarters of ISKCON along the Ganga-Jalangi confluence featuring the Temple of the Vedic Planetarium.", "https://www.mayapur.com/", "https://www.youtube.com/@MayapurTVOfficial/live"),
        TempleSeed("krishna_janmabhoomi", "Shri Krishna Janmasthan", "Lord Krishna", "Vaishnava • Sapta Puri", "Mathura", "Uttar Pradesh", 27.5046, 77.6699, "5:30 AM – 12:00 PM & 3:00 PM – 9:30 PM", "October to March (Janmashtami)", "Sacred birthplace of Lord Krishna in ancient Mathura, centerpiece of the Braj 84-Kos pilgrimage circuit."),
        TempleSeed("prem_mandir", "Prem Mandir Vrindavan", "Radha Krishna & Sita Ram", "Vaishnava", "Vrindavan", "Uttar Pradesh", 27.5720, 77.6716, "5:30 AM – 12:00 PM & 4:30 PM – 8:30 PM", "October to March", "Intricately carved Italian white marble temple illuminated every evening in shifting pastel colors."),
        TempleSeed("radha_raman", "Radha Raman Temple", "Lord Krishna (Radha Raman)", "Vaishnava", "Vrindavan", "Uttar Pradesh", 27.5819, 77.7023, "8:00 AM – 12:30 PM & 6:00 PM – 8:30 PM", "October to March", "Historic 1542 CE shrine housing a self-manifested Shaligram deity where the original sacred kitchen fire still burns."),
        TempleSeed("radha_rani_barsana", "Shri Radha Rani (Ladli Ji)", "Goddess Radha & Krishna", "Vaishnava", "Barsana", "Uttar Pradesh", 27.6487, 77.3746, "5:00 AM – 2:00 PM & 5:00 PM – 9:00 PM", "October to March (Lathmar Holi)", "Hilltop Braj temple celebrating the eternal devotion of Sri Radha Rani."),
        TempleSeed("govind_dev_jaipur", "Govind Dev Ji Temple", "Lord Krishna (Govind Dev)", "Vaishnava", "Jaipur", "Rajasthan", 26.9288, 75.8240, "4:30 AM – 12:00 PM & 5:45 PM – 9:30 PM", "October to March", "Situated in Jaipur's City Palace complex; hosts seven daily Jhanki darshans attended by thousands."),
        TempleSeed("srirangam", "Sri Ranganathaswamy Temple", "Lord Vishnu (Ranganatha)", "Vaishnava", "Srirangam", "Tamil Nadu", 10.8625, 78.6897, "6:00 AM – 9:00 PM", "October to March (Vaikunta Ekadashi)", "Foremost of the 108 Divya Desams and the largest functioning Hindu temple complex in the world (156 acres).", "https://srirangam.org/"),
        TempleSeed("padmanabhaswamy", "Padmanabhaswamy Temple", "Lord Vishnu (Anantha Padmanabha)", "Vaishnava", "Thiruvananthapuram", "Kerala", 8.4828, 76.9436, "3:30 AM – 12:00 PM & 5:00 PM – 8:30 PM", "October to February", "Iconic Dravidian-Kerala shrine where Lord Vishnu reclines eternally on Adi Shesha.", "https://spst.in/"),
        TempleSeed("guruvayur", "Guruvayur Sri Krishna Temple", "Lord Krishna (Guruvayurappan)", "Vaishnava", "Guruvayur", "Kerala", 10.5944, 76.0391, "3:00 AM – 1:30 PM & 4:30 PM – 9:15 PM", "October to March", "Revered as 'Bhuloka Vaikuntha' of Kerala, celebrated for its Narayaneeyam tradition and early morning Nirmalyam darshan."),
        TempleSeed("udupi_krishna", "Udupi Sri Krishna Matha", "Lord Krishna (Bala Krishna)", "Vaishnava", "Udupi", "Karnataka", 13.3409, 74.7495, "5:30 AM – 9:00 PM", "October to February", "Founded by Sri Madhvacharya; devotees behold Lord Krishna through the famous nine-holed silver window (Kanakana Kindi)."),
        TempleSeed("vitthal_pandharpur", "Vitthal Rukmini Temple", "Lord Vitthal & Rukmini", "Vaishnava", "Pandharpur", "Maharashtra", 17.6749, 75.3318, "4:00 AM – 11:00 PM", "Ashadhi & Kartiki Ekadashi", "Spiritual heart of the Warkari Bhakti movement walked to by millions of pilgrims every Ashadhi Ekadashi.", "https://www.vitthalrukminimandir.org/"),
        TempleSeed("shrinathji", "Shrinathji Temple", "Lord Krishna (7-year-old form)", "Vaishnava", "Nathdwara", "Rajasthan", 24.9277, 73.8168, "5:30 AM – 7:00 PM (Jhanki slots)", "October to March", "Principal seat of the Pushtimarg tradition featuring eight artistic daily darshan slots.", "https://www.nathdwaratemple.org/"),
        TempleSeed("ranchhodrai_dakor", "Ranchhodrai Ji Temple", "Lord Krishna (Ranchhodrai)", "Vaishnava", "Dakor", "Gujarat", 22.7484, 73.1462, "6:45 AM – 12:00 PM & 4:00 PM – 7:30 PM", "October to March (Sharad Purnima)", "Major pilgrimage shrine in Gujarat honoring Lord Krishna's compassionate journey from Dwarka for devotee Bodana."),
        TempleSeed("simhachalam", "Simhachalam Narasimha Temple", "Lord Varaha Lakshmi Narasimha", "Vaishnava", "Visakhapatnam", "Andhra Pradesh", 17.7664, 83.2505, "7:00 AM – 4:00 PM & 6:00 PM – 9:00 PM", "October to March (Akshaya Tritiya)", "Hilltop temple where the deity remains covered in fragrant sandalwood paste all year except Akshaya Tritiya (Nijaroopa darshan)."),
        TempleSeed("yadadri", "Yadadri Lakshmi Narasimha", "Lord Lakshmi Narasimha", "Vaishnava", "Yadagirigutta", "Telangana", 17.5880, 78.9437, "4:00 AM – 9:45 PM", "October to March", "Magnificently renovated black-granite Dravidian hilltop temple overlooking Telangana."),
        TempleSeed("ahobilam", "Ahobilam Narasimha Temple", "Nava Narasimha", "Vaishnava", "Kurnool", "Andhra Pradesh", 15.1342, 78.7113, "6:00 AM – 1:00 PM & 3:00 PM – 8:00 PM", "October to February", "Sacred forest hills housing nine distinct Narasimha shrines honoring Prahlada's devotion."),
        TempleSeed("khatu_shyam", "Khatu Shyam Ji Temple", "Barbarika (Shyam Baba)", "Vaishnava", "Sikar", "Rajasthan", 27.3679, 75.4050, "4:30 AM – 12:30 PM & 4:00 PM – 10:00 PM", "October to March (Phalgun Mela)", "Devotees honor Shyam Baba as 'Haare Ka Sahara', drawing enormous crowds on Shukla Ekadashi and Phalgun Mela."),
        TempleSeed("salasar_balaji", "Salasar Balaji Temple", "Lord Hanuman (Salasar Balaji)", "Hanuman • Vaishnava", "Churu", "Rajasthan", 27.7219, 74.7235, "4:00 AM – 10:00 PM", "October to March", "Celebrated shrine of a bearded Hanuman ji in Rajasthan visited by millions seeking courage and protection."),
        TempleSeed("hanuman_garhi", "Hanuman Garhi", "Lord Hanuman", "Hanuman • Sapta Puri", "Ayodhya", "Uttar Pradesh", 26.7959, 82.2013, "5:00 AM – 10:00 PM", "October to March", "Fort-style hilltop temple of Bal Hanuman visited traditionally before seeking Lord Rama's darshan in Ayodhya."),
        TempleSeed("sankat_mochan", "Sankat Mochan Hanuman Temple", "Lord Hanuman", "Hanuman", "Varanasi", "Uttar Pradesh", 25.2820, 82.9999, "4:30 AM – 12:00 PM & 3:00 PM – 10:30 PM", "October to March", "Established by Goswami Tulsidas along the Assi River; famous for Hanuman Chalisa recitation and besan laddus."),
        TempleSeed("mehandipur_balaji", "Mehandipur Balaji Temple", "Lord Hanuman", "Hanuman", "Dausa", "Rajasthan", 26.9571, 76.8147, "6:00 AM – 9:00 PM", "October to March", "Historic Rajasthan temple known for continuous community kirtan and devotion."),
        TempleSeed("bhadrachalam", "Bhadrachalam Sita Ramachandra", "Lord Rama, Sita & Lakshmana", "Vaishnava", "Bhadrachalam", "Telangana", 17.6688, 80.8936, "4:30 AM – 1:00 PM & 3:00 PM – 9:00 PM", "October to March (Sri Rama Navami)", "Godavari-bank shrine deeply linked with saint-composer Bhakta Ramadasu."),
        TempleSeed("chitrakoot_ram", "Kamadgiri & Ramghat Temple", "Lord Rama & Kamtanath", "Vaishnava", "Chitrakoot", "Madhya Pradesh", 25.1710, 80.8380, "5:00 AM – 9:30 PM", "October to March", "Sacred hill of Lord Rama's forest exile circled barefoot along a 5 km parikrama path."),
        TempleSeed("iskcon_bangalore", "ISKCON Bangalore (Rajajinagar)", "Sri Radha Krishna-Chandra", "Vaishnava", "Bengaluru", "Karnataka", 13.0098, 77.5511, "4:15 AM – 5:00 AM & 7:15 AM – 8:30 PM", "Year-round", "Modern architectural blend of glass and Dravidian vimanas perched atop Hare Krishna Hill."),
        TempleSeed("kanchipuram_varadaraja", "Varadaraja Perumal Temple", "Lord Vishnu (Varadaraja)", "Vaishnava • Sapta Puri", "Kanchipuram", "Tamil Nadu", 12.8191, 79.7248, "6:00 AM – 12:30 PM & 4:00 PM – 8:30 PM", "October to March", "One of the grandest Divya Desams famous for its chain carved from a single stone and golden lizard relief."),
        TempleSeed("melukote", "Cheluvanarayana Swamy Temple", "Lord Vishnu (Cheluvanarayana)", "Vaishnava", "Melukote", "Karnataka", 12.6584, 76.6476, "7:30 AM – 1:00 PM & 4:00 PM – 8:00 PM", "October to March (Vairamudi Utsav)", "Scenic hilltop shrine revitalized by Sri Ramanujacharya in the 12th century."),
        TempleSeed("belur_chennakeshava", "Chennakeshava Temple", "Lord Vishnu (Chennakeshava)", "Vaishnava • UNESCO", "Belur", "Karnataka", 13.1623, 75.8606, "7:30 AM – 7:30 PM", "October to March", "Hoysala soapstone masterpiece begun in 1117 CE, renowned for delicate madanika bracket sculptures."),
        TempleSeed("halebidu_hoysaleswara", "Hoysaleswara Temple", "Lord Shiva", "Shaiva • UNESCO", "Halebidu", "Karnataka", 13.2131, 75.9942, "6:30 AM – 6:30 PM", "October to March", "Twin-shrined 12th-century Hoysala marvel wrapped in intricate bands of epics, dancers, and mythic beasts."),
        TempleSeed("hampi_virupaksha", "Virupaksha Temple", "Lord Shiva (Virupaksha)", "Shaiva • UNESCO", "Hampi", "Karnataka", 15.3350, 76.4600, "6:00 AM – 1:00 PM & 5:00 PM – 9:00 PM", "October to February", "Uninterrupted living shrine dating back to the 7th century beside the Tungabhadra River in Vijayanagara."),
        TempleSeed("badami_banashankari", "Banashankari Amma Temple", "Goddess Shakambhari", "Shakti", "Badami", "Karnataka", 15.8842, 75.7024, "6:00 AM – 9:00 PM", "October to February", "Unique Dravidian shrine surrounded by a large stepped Haridra Tirtha water tank."),

        // Shakti Peethas & Famous Devi Shrines
        TempleSeed("vaishno_devi", "Vaishno Devi Bhawan", "Mata Vaishno Devi", "Shakti", "Katra", "Jammu & Kashmir", 33.0308, 74.9490, "Open 24 Hours (Aarti 6:20 AM & 7:20 PM)", "March to October", "Cave shrine at 5,200 ft in the Trikuta Mountains worshipping three natural rock pindis of Maha Kali, Maha Lakshmi, and Maha Saraswati.", "https://www.maavaishnodevi.org/"),
        TempleSeed("kamakhya", "Kamakhya Devi Temple", "Goddess Kamakhya", "Shakti", "Guwahati", "Assam", 26.1664, 91.7055, "5:30 AM – 1:00 PM & 2:30 PM – 5:30 PM", "October to April (Ambubachi Mela in June)", "Foremost Tantric Shakti Peetha atop Nilachal Hill overlooking the mighty Brahmaputra River.", "https://www.mkdtrust.org/"),
        TempleSeed("kalighat", "Kalighat Kali Temple", "Goddess Dakshina Kali", "Shakti", "Kolkata", "West Bengal", 22.5194, 88.3426, "5:00 AM – 2:00 PM & 5:00 PM – 10:30 PM", "October to February (Kali Puja)", "One of the revered 51 Shakti Peethas standing beside the historic Adi Ganga canal in southern Kolkata."),
        TempleSeed("dakshineswar", "Dakshineswar Kali Temple", "Goddess Bhavatarini Kali", "Shakti", "Kolkata", "West Bengal", 22.6548, 88.3575, "6:00 AM – 12:30 PM & 3:00 PM – 8:30 PM", "October to February", "Founded by Rani Rashmoni in 1855 along the Hooghly River; spiritual home of Sri Ramakrishna Paramahamsa."),
        TempleSeed("jwala_ji", "Jwala Ji Shakti Peetha", "Goddess Jwalamukhi", "Shakti", "Kangra", "Himachal Pradesh", 31.8740, 76.3193, "5:00 AM – 10:00 PM", "March to November (Navaratri)", "Eternal natural blue flames emerge directly from fissures in the Himalayan rock without fuel."),
        TempleSeed("chintpurni", "Chintpurni Devi Temple", "Goddess Chhinnamastika", "Shakti", "Una", "Himachal Pradesh", 31.8115, 76.1268, "4:00 AM – 11:00 PM", "March to November", "One of Himachal's revered Navadurga/Shakti shrines believed to dissolve devotees' deepest worries."),
        TempleSeed("naina_devi", "Naina Devi Temple", "Goddess Naina Devi", "Shakti", "Bilaspur", "Himachal Pradesh", 31.3075, 76.5356, "4:00 AM – 10:00 PM", "March to November", "Hilltop Shakti Peetha offering sweeping views of Gobind Sagar Lake and the Shivalik ranges."),
        TempleSeed("mansa_devi_haridwar", "Mansa Devi Temple", "Goddess Mansa Devi", "Shakti", "Haridwar", "Uttarakhand", 29.9577, 78.1656, "5:00 AM – 9:00 PM", "October to April", "Perched on Bilwa Parvat above Haridwar, accessible by scenic ropeway or hilltop trail."),
        TempleSeed("ambaji", "Ambaji Shakti Peetha", "Goddess Amba (Sri Yantra)", "Shakti", "Banaskantha", "Gujarat", 24.3318, 72.8511, "7:00 AM – 11:30 AM, 12:30–4:30 & 6:30–9:00 PM", "October to March (Bhadarvi Poonam)", "Unique Shakti Peetha where devotees worship the sacred gold-plated Vishwa Yantra rather than an idol.", "https://ambajitemple.in/"),
        TempleSeed("chamundeshwari", "Chamundeshwari Temple", "Goddess Chamundi", "Shakti", "Mysuru", "Karnataka", 12.2725, 76.6708, "7:30 AM – 2:00 PM, 3:30–6:00 & 7:30–9:00 PM", "October to March (Mysuru Dasara)", "Hilltop guardian deity temple rising 1,000 feet over Mysuru city beside a giant monolithic Nandi."),
        TempleSeed("kanaka_durga", "Kanaka Durga Temple", "Goddess Kanaka Durga", "Shakti", "Vijayawada", "Andhra Pradesh", 16.5151, 80.6061, "4:00 AM – 9:00 PM", "October to February (Dasara)", "Resplendent gold-hued temple atop Indrakeeladri Hill beside the Krishna River."),
        TempleSeed("karni_mata", "Karni Mata Temple", "Goddess Karni Mata", "Shakti", "Deshnoke (Bikaner)", "Rajasthan", 27.7911, 73.3413, "4:30 AM – 10:00 PM", "October to March", "Renowned for its carved marble facade and sacred sanctuary of revered 'Kabbas' (rodents)."),
        TempleSeed("mahalakshmi_kolhapur", "Mahalakshmi (Ambabai) Temple", "Goddess Mahalakshmi", "Shakti", "Kolhapur", "Maharashtra", 16.6946, 74.2229, "4:30 AM – 10:30 PM", "October to March (Kirnotsav)", "One of Maharashtra's three-and-a-half Shakti Peethas where sunset rays kiss the deity during Kirnotsav."),
        TempleSeed("tulja_bhavani", "Tulja Bhavani Temple", "Goddess Bhavani", "Shakti", "Osmanabad", "Maharashtra", 18.0099, 76.1260, "4:00 AM – 10:00 PM", "October to March (Navaratri)", "Kuldevi of Chhatrapati Shivaji Maharaj and a supreme Shakti seat on the Balaghat plateau."),
        TempleSeed("kanyakumari_devi", "Bhagavathy Amman Temple", "Goddess Devi Kanyakumari", "Shakti", "Kanyakumari", "Tamil Nadu", 8.0785, 77.5515, "4:30 AM – 12:30 PM & 4:00 PM – 8:00 PM", "October to March", "Stands right at India's southernmost tip where the Arabian Sea, Indian Ocean, and Bay of Bengal converge."),
        TempleSeed("mookambika", "Kollur Mookambika Temple", "Goddess Mookambika", "Shakti", "Kollur", "Karnataka", 13.8639, 74.8147, "5:00 AM – 1:30 PM & 3:00 PM – 9:00 PM", "October to March", "Kodachadri foothill shrine uniting Shiva and Shakti as a Swayambhu lingam bisected by a golden line."),
        TempleSeed("vindhyavasini", "Vindhyavasini Devi Temple", "Goddess Vindhyavasini", "Shakti", "Mirzapur", "Uttar Pradesh", 25.1656, 82.5023, "5:00 AM – 12:00 PM & 1:30 PM – 10:00 PM", "October to March (Navaratri)", "Ganga-bank Shakti shrine linked with the classical Devi Mahatmya tradition."),
        TempleSeed("tarapith", "Tarapith Kali Temple", "Goddess Tara", "Shakti", "Birbhum", "West Bengal", 24.1130, 87.7985, "5:30 AM – 12:30 PM & 4:00 PM – 9:30 PM", "October to February", "Revered Tantric shrine associated with saint Bamakhepa beside the Dwarka River."),
        TempleSeed("kalika_pavagadh", "Kalika Mata Temple", "Goddess Mahakali", "Shakti • UNESCO", "Pavagadh", "Gujarat", 22.4609, 73.5356, "5:00 AM – 7:00 PM", "October to March", "Summit Shakti Peetha rising 800 m above Champaner-Pavagadh Archaeological Park."),
        TempleSeed("chottanikkara", "Chottanikkara Bhagavathy", "Goddess Rajarajeshwari", "Shakti", "Ernakulam", "Kerala", 9.9329, 76.3907, "4:00 AM – 12:00 PM & 4:00 PM – 8:45 PM", "October to March", "Celebrated across Kerala for healing prayers; worshipped in three forms—Saraswati, Lakshmi, and Durga."),
        TempleSeed("attukal_bhagavathy", "Attukal Bhagavathy Temple", "Goddess Attukalamma", "Shakti", "Thiruvananthapuram", "Kerala", 8.4694, 76.9562, "4:30 AM – 12:30 PM & 5:00 PM – 8:30 PM", "February/March (Pongala)", "Hosts the world-record Attukal Pongala gathering of millions of women devotees."),

        // Ashtavinayak & Famous Ganesha Shrines
        TempleSeed("siddhivinayak", "Shree Siddhivinayak Temple", "Lord Ganesha", "Ganesha", "Mumbai", "Maharashtra", 19.0170, 72.8304, "5:30 AM – 10:00 PM", "Year-round (Ganesh Chaturthi)", "Mumbai's most beloved Ganesh shrine in Prabhadevi, known for its right-trunked Siddhi-Vinayak murti and live darshan.", "https://www.siddhivinayak.org/", "https://www.youtube.com/@ShreeSiddhivinayakTemple/live"),
        TempleSeed("dagdusheth", "Dagdusheth Halwai Ganpati", "Lord Ganesha", "Ganesha", "Pune", "Maharashtra", 18.5164, 73.8561, "5:30 AM – 11:00 PM", "August/September (Ganeshotsav)", "Iconic gilded Ganesha idol in Pune celebrated worldwide for philanthropy and vibrant Ganeshotsav processions.", "https://www.dagdushethganpati.com/"),
        TempleSeed("morgaon_mayureshwar", "Mayureshwar (Morgaon)", "Lord Ganesha", "Ashtavinayak • Ganesha", "Pune", "Maharashtra", 18.2797, 74.3247, "5:00 AM – 10:00 PM", "October to March", "Starting and concluding shrine of the traditional Ashtavinayak pilgrimage in Maharashtra."),
        TempleSeed("siddhatek", "Siddhivinayak (Siddhatek)", "Lord Ganesha", "Ashtavinayak • Ganesha", "Ahmednagar", "Maharashtra", 18.4979, 74.7366, "5:00 AM – 10:00 PM", "October to March", "The only Ashtavinayak temple with a right-curving trunk (Siddhi-giving) perched above the Bhima River."),
        TempleSeed("pali_ballaleshwar", "Ballaleshwar (Pali)", "Lord Ganesha", "Ashtavinayak • Ganesha", "Raigad", "Maharashtra", 18.5326, 73.2266, "5:30 AM – 10:00 PM", "October to March", "The sole Ashtavinayak shrine named after a young devotee—Ballala."),
        TempleSeed("mahad_varadavinayak", "Varadavinayak (Mahad)", "Lord Ganesha", "Ashtavinayak • Ganesha", "Raigad", "Maharashtra", 18.8091, 73.2855, "5:30 AM – 9:30 PM", "October to March", "Unique lamp inside the sanctum (Nandadeep) has burned continuously since 1892."),
        TempleSeed("theur_chintamani", "Chintamani (Theur)", "Lord Ganesha", "Ashtavinayak • Ganesha", "Pune", "Maharashtra", 18.5236, 74.0345, "5:00 AM – 10:00 PM", "October to March", "Beloved retreat of Peshwa Madhavrao I, worshipped as the remover of anxious thoughts."),
        TempleSeed("lenyadri", "Girijatmaj (Lenyadri)", "Lord Ganesha", "Ashtavinayak • Ganesha", "Pune", "Maharashtra", 19.2427, 73.8878, "6:00 AM – 6:30 PM", "October to March", "Cave temple carved high into a sandstone cliffside amid Buddhist rock-cut caves."),
        TempleSeed("ozar_vighneshwar", "Vighneshwar (Ozar)", "Lord Ganesha", "Ashtavinayak • Ganesha", "Pune", "Maharashtra", 19.1887, 73.9565, "5:00 AM – 10:00 PM", "October to March", "Golden-domed temple beside the Kukadi River celebrating victory over obstacles."),
        TempleSeed("ranjangaon_mahaganpati", "Mahaganpati (Ranjangaon)", "Lord Ganesha", "Ashtavinayak • Ganesha", "Pune", "Maharashtra", 18.7538, 74.2449, "5:00 AM – 10:00 PM", "October to March", "Worshipped before Lord Shiva set forth to vanquish Tripurasura."),
        TempleSeed("kanipakam", "Kanipakam Vinayaka Temple", "Lord Ganesha (Swayambhu)", "Ganesha", "Chittoor", "Andhra Pradesh", 13.2836, 79.0419, "4:00 AM – 9:30 PM", "September to March", "Self-manifested deity standing in a natural water well, revered across Andhra Pradesh & Tamil Nadu."),
        TempleSeed("ranthambore_ganesh", "Trinetra Ganesh Temple", "Lord Ganesha (3-Eyed)", "Ganesha", "Sawai Madhopur", "Rajasthan", 26.0173, 76.4470, "6:00 AM – 8:00 PM", "October to March", "Located inside historic Ranthambore Fort; receives thousands of mailed wedding invitations daily."),

        // Famous Shiva, Murugan, Surya, Shani, Sai & Regional Heritage Shrines
        TempleSeed("shirdi_sai", "Shirdi Sai Baba Samadhi Mandir", "Sri Sai Baba", "Saint Shrine", "Shirdi", "Maharashtra", 19.7667, 74.4770, "4:00 AM – 11:15 PM", "Year-round (Ram Navami, Guru Purnima, Vijayadashami)", "One of India's most visited spiritual sanctuaries dedicated to Shraddha (faith) and Saburi (patience).", "https://sai.org.in/"),
        TempleSeed("shani_shingnapur", "Shani Shingnapur Temple", "Lord Shani Dev", "Navagraha", "Ahmednagar", "Maharashtra", 19.4063, 74.8559, "Open 24 Hours", "October to March (Shani Amavasya)", "Open-air Swayambhu black stone platform famous across India for its doorless village symbolizing trust."),
        TempleSeed("brihadeeswarar", "Brihadeeswarar (Big Temple)", "Lord Shiva (Brihadeeswara)", "Shaiva • UNESCO", "Thanjavur", "Tamil Nadu", 10.7828, 79.1318, "6:00 AM – 12:30 PM & 4:00 PM – 8:30 PM", "October to March", "Chola architectural titan completed by Raja Raja Chola I in 1010 CE with an 80-ton granite capstone."),
        TempleSeed("palani_murugan", "Palani Dhandayuthapani", "Lord Murugan", "Murugan • Shaiva", "Palani", "Tamil Nadu", 10.4391, 77.5205, "6:00 AM – 8:00 PM", "October to March (Thai Poosam)", "Third of the six Arupadaiveedu abodes of Lord Murugan atop Sivagiri Hill."),
        TempleSeed("tiruchendur_murugan", "Tiruchendur Murugan Temple", "Lord Murugan", "Murugan • Shaiva", "Thoothukudi", "Tamil Nadu", 8.4961, 78.1292, "5:00 AM – 9:00 PM", "October to March (Skanda Sashti)", "The only Arupadaiveedu Murugan shrine standing directly along the Bay of Bengal shoreline."),
        TempleSeed("kapaleeshwarar", "Kapaleeshwarar Temple", "Lord Shiva & Karpagambal", "Shaiva", "Chennai", "Tamil Nadu", 13.0339, 80.2699, "5:30 AM – 12:30 PM & 4:00 PM – 9:30 PM", "November to February (Panguni Peruvizha)", "Classic 7th-century Pallava-lineage Dravidian shrine anchoring the heart of Mylapore."),
        TempleSeed("modhera_sun", "Modhera Sun Temple", "Lord Surya (Sun God)", "Surya Temple", "Mehsana", "Gujarat", 23.5835, 72.1331, "7:00 AM – 6:00 PM", "October to March (Uttarardh Festival)", "1026 CE Chaulukya sandstone temple with a geometric stepped Surya Kund reflecting dawn sunlight."),
        TempleSeed("martand_sun", "Martand Sun Temple", "Lord Surya (Sun God)", "Surya Temple", "Anantnag", "Jammu & Kashmir", 33.7457, 75.2036, "Sunrise to Sunset", "April to October", "8th-century Kashmiri stone monument commissioned by King Lalitaditya on an elevated plateau."),
        TempleSeed("amarnath", "Amarnath Cave Shrine", "Lord Shiva (Ice Lingam)", "Himalaya • Shaiva", "Anantnag", "Jammu & Kashmir", 34.2156, 75.5042, "Seasonal (Shravan Yatra Jun–Aug)", "July to August (with Yatra permit)", "High-altitude Himalayan cavern at 3,888 m where a natural ice stalagmite forms each summer."),
        TempleSeed("tungnath", "Tungnath Temple", "Lord Shiva (Panch Kedar)", "Himalaya • Shaiva", "Rudraprayag", "Uttarakhand", 30.4888, 79.2170, "6:00 AM – 7:00 PM (May–Nov)", "May to June & Sep to Nov", "World's highest Shiva temple at 3,680 m, accessible via a scenic 3.5 km meadow trek from Chopta."),
        TempleSeed("neelkanth_mahadev", "Neelkanth Mahadev Temple", "Lord Shiva", "Himalaya • Shaiva", "Pauri Garhwal", "Uttarakhand", 30.0757, 78.3822, "5:00 AM – 9:00 PM", "September to April", "Forested ridge shrine near Rishikesh honoring where Shiva swallowed the Halahala poison."),
        TempleSeed("har_ki_pauri", "Har Ki Pauri & Ganga Aarti", "Mother Ganga", "Sapta Puri", "Haridwar", "Uttarakhand", 29.9567, 78.1710, "Open 24 Hours (Aarti at dusk)", "October to April", "One of the seven Sapta Puri sites; thousands of glowing leaf-lamps float down the Ganga each twilight."),
        TempleSeed("lingaraja", "Lingaraja Temple", "Lord Shiva (Harihara)", "Shaiva", "Bhubaneswar", "Odisha", 20.2383, 85.8338, "6:00 AM – 9:00 PM", "October to March", "Towering 11th-century Kalinga sandstone masterpiece worshipping Shiva and Vishnu together as Harihara."),
        TempleSeed("akshardham_delhi", "Swaminarayan Akshardham", "Bhagwan Swaminarayan", "Heritage • Vaishnava", "New Delhi", "Delhi", 28.6127, 77.2773, "10:00 AM – 6:30 PM (Closed Mondays)", "October to March", "Expansive carved pink-sandstone and marble complex showcasing Indian heritage, musical fountain, and serene mandir.", "https://akshardham.com/"),
        TempleSeed("brahma_pushkar", "Jagatpita Brahma Temple", "Lord Brahma", "Heritage", "Pushkar", "Rajasthan", 26.4899, 74.5511, "5:30 AM – 1:30 PM & 3:00 PM – 9:00 PM", "October to March (Kartik Purnima Fair)", "One of the very few ancient temples in the world dedicated to Lord Brahma, beside holy Pushkar Lake."),
        TempleSeed("eklingji", "Eklingji Temple", "Lord Shiva (Eklingji)", "Shaiva", "Udaipur", "Rajasthan", 24.7484, 73.7209, "4:15–6:45 AM, 10:30 AM–1:30 PM & 5:15–7:45 PM", "October to March", "Four-faced black marble Shiva shrine revered as the eternal sovereign of Mewar."),
        TempleSeed("kandariya_khajuraho", "Kandariya Mahadeva Temple", "Lord Shiva", "Shaiva • UNESCO", "Khajuraho", "Madhya Pradesh", 24.8530, 79.9195, "6:00 AM – 6:00 PM", "October to March", "Pinnacle of Chandela Nagara temple architecture with soaring spire clusters and sculptural artistry."),
        TempleSeed("murudeshwar", "Murudeshwar Shiva Temple", "Lord Shiva", "Shaiva", "Uttara Kannada", "Karnataka", 14.0942, 74.4846, "3:00 AM – 1:00 PM & 3:00 PM – 8:00 PM", "October to March", "Dramatically framed on three sides by the Arabian Sea beneath a 123-foot statue of Lord Shiva."),
        TempleSeed("gokarna_mahabaleshwar", "Mahabaleshwar Temple Gokarna", "Lord Shiva (Atmalinga)", "Shaiva", "Gokarna", "Karnataka", 14.5446, 74.3186, "6:00 AM – 12:30 PM & 5:00 PM – 8:00 PM", "October to March", "Coastal Karnataka shrine housing the revered Atmalinga beside the Arabian Sea."),
        TempleSeed("sabarimala", "Sabarimala Ayyappa Temple", "Lord Ayyappa", "Shaiva • Vaishnava", "Pathanamthitta", "Kerala", 9.4366, 77.0819, "Seasonal (Mandala-Makaravilakku)", "November to January", "Forested Western Ghats pilgrimage site reached after 41 days of disciplined Vrat and climbing the 18 sacred golden steps.", "https://sabarimalaonline.org/"),
        TempleSeed("kanchipuram_kamakshi", "Kamakshi Amman Temple", "Goddess Kamakshi", "Shakti • Sapta Puri", "Kanchipuram", "Tamil Nadu", 12.8407, 79.7032, "5:30 AM – 12:15 PM & 4:00 PM – 8:30 PM", "October to March", "Principal Shakti shrine of Kanchipuram associated with Adi Shankaracharya's Sri Chakra installation."),
        TempleSeed("suryanar_koil", "Suryanar Koil Temple", "Lord Surya & Navagrahas", "Surya Temple • Navagraha", "Kumbakonam", "Tamil Nadu", 10.9772, 79.4795, "6:00 AM – 12:30 PM & 4:00 PM – 8:00 PM", "October to March", "Rare ancient Dravidian shrine housing Surya Dev and all nine planetary deities (Navagrahas) together."),
        TempleSeed("tirunallar_shani", "Thirunallar Darbaranyeswarar", "Lord Shiva & Lord Shani", "Navagraha", "Karaikal", "Puducherry", 10.9242, 79.7929, "5:00 AM – 12:30 PM & 4:00 PM – 9:00 PM", "October to March (Shani Peyarchi)", "Celebrated Navagraha shrine dedicated to Lord Shani Dev beside the sacred Nala Theertham tank."),
        TempleSeed("champakulam_etc_dattatreya", "Dattatreya Temple (Ganagapur)", "Lord Dattatreya", "Guru • Heritage", "Kalaburagi", "Karnataka", 17.1670, 76.5194, "4:00 AM – 9:00 PM", "October to March (Datta Jayanti)", "Most revered seat of the Guru-Parampara of Sri Narasimha Saraswati beside the Bhima-Amarja Sangam."),
        TempleSeed("lepaksi_veerabhadra", "Veerabhadra Temple Lepakshi", "Lord Veerabhadra (Shiva)", "Shaiva", "Anantapur", "Andhra Pradesh", 13.8039, 77.6094, "6:00 AM – 6:00 PM", "October to February", "16th-century Vijayanagara gem famous for its mysterious 'hanging pillar' and giant monolithic Nandi."),
        TempleSeed("kashi_vishalakshi", "Vishalakshi Devi Temple", "Goddess Vishalakshi", "Shakti", "Varanasi", "Uttar Pradesh", 25.3091, 83.0124, "4:30 AM – 11:00 AM & 5:00 PM – 9:00 PM", "October to March", "Sacred Shakti Peetha tucked steps away from Kashi Vishwanath Dham at Mir Ghat."),
        TempleSeed("gaya_vishnupad", "Vishnupad Temple Gaya", "Lord Vishnu", "Vaishnava • Heritage", "Gaya", "Bihar", 24.7779, 85.0085, "6:00 AM – 8:00 PM", "September to March (Pitru Paksha)", "Octagonal basalt temple enshrining a 40-cm footprint of Lord Vishnu beside the Phalgu River."),
        TempleSeed("ujjain_kal_bhairav", "Kal Bhairav Temple", "Lord Kal Bhairav", "Shaiva • Sapta Puri", "Ujjain", "Madhya Pradesh", 23.2248, 75.7740, "5:00 AM – 10:00 PM", "October to March", "Guardian deity of ancient Avantika (Ujjain) standing beside the Shipra River."),
        TempleSeed("mangalnath_ujjain", "Mangalnath Temple", "Lord Shiva & Mangal (Mars)", "Navagraha", "Ujjain", "Madhya Pradesh", 23.2082, 75.7736, "6:00 AM – 9:00 PM", "October to March", "Historically regarded in Vedic astronomy as the birthplace of Mars, where devotees perform Mangal Bhat Puja."),
        TempleSeed("harsiddhi_ujjain", "Harsiddhi Mata Temple", "Goddess Harsiddhi", "Shakti", "Ujjain", "Madhya Pradesh", 23.1806, 75.7647, "5:00 AM – 9:30 PM", "October to March (Navaratri)", "Shakti Peetha framed by twin tall oil-lamp towers (Deepstambh) lit dramatically during Navaratri.")
    )

    val TEMPLES: List<SacredTemple> = SEEDS.map { it.toSacredTemple() }
}
