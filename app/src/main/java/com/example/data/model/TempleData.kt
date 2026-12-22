package com.example.data.model

import androidx.annotation.DrawableRes
import com.example.R

data class SacredTemple(
    val id: String,
    val name: String,
    val deity: String,
    val category: String,
    val city: String,
    val state: String,
    val latitude: Double,
    val longitude: Double,
    @DrawableRes val imageRes: Int,
    val visitationTimings: String,
    val aartiSchedule: String,
    val bestTimeToVisit: String,
    val entryInfo: String,
    val history: String,
    val architecture: String,
    val nearestTransit: String,
    val facts: List<String>,
    val instructions: List<String>,
    val officialPortalUrl: String = "",
    val youtubeLiveChannelId: String = "",
    val youtubeLiveUrl: String = ""
)

object TempleCatalog {
    val ALL: List<SacredTemple> = listOf(
        SacredTemple(
            id = "kashi_vishwanath",
            name = "Kashi Vishwanath Temple",
            deity = "Lord Shiva (Vishweshwara)",
            category = "Jyotirlinga",
            city = "Varanasi",
            state = "Uttar Pradesh",
            latitude = 25.3109,
            longitude = 83.0107,
            imageRes = R.drawable.img_temple_kashi,
            visitationTimings = "3:00 AM – 11:00 PM (Daily; breaks during major Aartis)",
            aartiSchedule = "Mangala: 3:00 AM • Bhog: 11:15 AM • Sandhya: 7:00 PM • Shringar: 9:00 PM • Shayan: 10:30 PM",
            bestTimeToVisit = "October to March (pleasant mornings); Dev Deepawali & Maha Shivaratri for grand festivities.",
            entryInfo = "Free general darshan; optional Sugam Darshan & Aarti booking via official Kashi Vishwanath Trust portal.",
            history = "One of the twelve sacred Jyotirlingas standing on the western bank of the Ganga, Kashi has been revered for millennia as the city of liberation (Moksha). The present structure was rebuilt in 1780 CE by Maharani Ahilyabai Holkar of Indore, and the famous gold plating on the spires was donated by Maharaja Ranjit Singh in 1835. The Kashi Vishwanath Dham corridor now connects the sanctum directly to Lalita Ghat.",
            architecture = "Nagara-style sandstone sanctum crowned by three gilded domes containing roughly 800 kg of gold plating, framed by carved colonnades along the riverfront corridor.",
            nearestTransit = "Airport: Lal Bahadur Shastri (25 km) • Rail: Varanasi Junction (4 km)",
            facts = listOf(
                "Regarded as the supreme center of Shaivism; tradition holds Shiva himself resides here permanently.",
                "The temple's golden spire was plated using gold donated by Maharaja Ranjit Singh in 1835.",
                "The 2021 Dham corridor restored over 40 ancient shrines and opened direct Ganga-to-Garbhagriha access.",
                "Legend says the nearby Jnanavapi ('Well of Wisdom') protected the sacred Jyotirlinga during historical invasions."
            ),
            instructions = listOf(
                "Mobile phones, smartwatches, cameras, and leather items are strictly prohibited; use official lockers before Gate 4.",
                "Dress modestly in traditional or respectful attire; traditional dhoti/saree is preferred for Sparsh Darshan and Aarti.",
                "Carry a valid government photo ID if booking Sugam Darshan or Mangala Aarti online.",
                "Arrive 45–60 minutes early for Aarti slots and avoid carrying large backpacks."
            ),
            officialPortalUrl = "https://www.shrikashivishwanath.org/",
            youtubeLiveUrl = "https://www.youtube.com/@ShreeKashiVishwanathMandir/live"
        ),
        SacredTemple(
            id = "kedarnath",
            name = "Kedarnath Temple",
            deity = "Lord Shiva (Kedareshwara)",
            category = "Char Dham • Jyotirlinga",
            city = "Rudraprayag",
            state = "Uttarakhand",
            latitude = 30.7352,
            longitude = 79.0669,
            imageRes = R.drawable.img_temple_kedarnath,
            visitationTimings = "4:00 AM – 9:00 PM (Midday break 3:00 PM – 5:00 PM; open late April/May to Bhai Dooj)",
            aartiSchedule = "Maha Abhishek: 4:00 AM • Rudrabhishek: 5:30 AM • Evening Shringar & Aarti: 6:00 PM – 8:30 PM",
            bestTimeToVisit = "May to June and September to October. Closed in winter (Nov–Apr) due to heavy snow; deity moves to Ukhimath.",
            entryInfo = "Free darshan; mandatory Uttarakhand Char Dham Yatra registration prior to trek.",
            history = "Perched at 3,583 meters (11,755 ft) near the Mandakini River in the Garhwal Himalayas, Kedarnath is both one of the twelve Jyotirlingas and the highest of the Char Dham shrines. Tradition attributes its original construction to the Pandavas seeking Lord Shiva's forgiveness after the Kurukshetra war, and its revival in the 8th century CE to Adi Shankaracharya.",
            architecture = "Massive interlocking grey granite slabs assembled without mortar on a steep stone platform, engineered to survive centuries of earthquakes, snow, and alpine floods.",
            nearestTransit = "Airport: Jolly Grant, Dehradun (238 km) • Rail: Rishikesh (216 km) • Trek: 16 km from Gaurikund",
            facts = listOf(
                "During the 2013 flash floods, a giant boulder named 'Bheem Shila' lodged behind the sanctum and diverted raging waters around the shrine.",
                "The Jyotirlinga inside is a natural triangular rock formation worshipped with ghee and Bilva leaves.",
                "Closed for six months every winter while an Akhand Jyoti (eternal flame) burns untouched inside the sanctum.",
                "Adi Shankaracharya's Samadhi sits directly behind the main temple structure."
            ),
            instructions = listOf(
                "Complete mandatory Char Dham biometric/online registration before reaching Sonprayag or Gaurikund.",
                "Acclimatize properly; carry warm layered clothing, rain gear, sturdy trekking shoes, and basic altitude medicines.",
                "Start the 16 km trek from Gaurikund at dawn to avoid afternoon mist and weather drops.",
                "No photography inside the inner sanctum; follow queue discipline and dispose of waste responsibly in the fragile valley."
            ),
            officialPortalUrl = "https://badrinath-kedarnath.gov.in/"
        ),
        SacredTemple(
            id = "tirupati",
            name = "Tirumala Venkateswara Temple",
            deity = "Lord Vishnu (Sri Venkateswara)",
            category = "Vaishnava",
            city = "Tirupati",
            state = "Andhra Pradesh",
            latitude = 13.6833,
            longitude = 79.3474,
            imageRes = R.drawable.img_temple_tirupati,
            visitationTimings = "3:00 AM – 11:30 PM (Varies slightly by daily Seva & peak festival days)",
            aartiSchedule = "Suprabhatam: 3:00 AM • Thomala & Archana: 3:30 AM • Kalyanotsavam: 12:00 PM • Ekantha Seva: 1:00 AM",
            bestTimeToVisit = "September to February for cool weather; Brahmotsavam (Sep/Oct) is the grandest annual celebration.",
            entryInfo = "Free Sarva Darshan; Rs. 300 Special Entry Darshan (SED) & Sevas booked weeks in advance on TTD portal.",
            history = "Situated atop the seventh peak (Venkatadri) of the Seshachalam Hills, Tirumala is among the most visited pilgrimage centers in the world. Patronized by Pallavas (9th century), Cholas, Pandyas, and especially the Vijayanagara emperor Sri Krishnadevaraya, it is revered as Bhuloka Vaikuntha—Lord Vishnu's earthly abode in the Kali Yuga.",
            architecture = "Classic Dravidian temple enclosed by three grand prakaras and crowned by the Ananda Nilayam vimana, completely gilded in gold plates.",
            nearestTransit = "Airport: Tirupati (40 km via hill ghat) • Rail: Tirupati Main (22 km)",
            facts = listOf(
                "Welcomes 50,000 to 100,000 pilgrims daily and receives the sacred Tirupati Laddu offering with GI tag protection.",
                "Pilgrims traditionally offer hair (Mundan/Tonsure) as an act of humility and surrender of ego.",
                "The deity's hair is believed to be silky natural locks, and the sanctum lamp has burned for centuries.",
                "All flowers, milk, and ghee for daily rituals come from the nearby sacred village of Palamaner/Pachai farms."
            ),
            instructions = listOf(
                "Strict traditional dress code applies for Special Entry & Sevas: Dhoti/Pyjama-Kurta for men; Saree/Salwar-Dupatta for women.",
                "Deposit phones, cameras, and electronic gadgets at the free Vaikuntam queue counters before entry.",
                "Bring the exact original government photo ID used during online TTD ticket booking.",
                "Allow 3–6 hours inside the complex even with timed tickets; follow TTD official websites only to avoid touts."
            ),
            officialPortalUrl = "https://ttdevasthanams.ap.gov.in/",
            youtubeLiveChannelId = "UCS2Y83GD-fc7qqgNW5uj41g",
            youtubeLiveUrl = "https://www.youtube.com/@svbcttd/live"
        ),
        SacredTemple(
            id = "meenakshi",
            name = "Meenakshi Amman Temple",
            deity = "Goddess Meenakshi & Lord Sundareswarar",
            category = "Shakti • Shaiva",
            city = "Madurai",
            state = "Tamil Nadu",
            latitude = 9.9195,
            longitude = 78.1193,
            imageRes = R.drawable.img_temple_meenakshi,
            visitationTimings = "5:00 AM – 12:30 PM & 4:00 PM – 9:30 PM (Daily)",
            aartiSchedule = "Thiruvanandal: 5:15 AM • Uchikalam: 10:30 AM • Sayarakshai: 5:15 PM • Palliarai Procession: 9:15 PM",
            bestTimeToVisit = "October to March; Chithirai Thiruvizha (April/May) reenacts the celestial wedding of Meenakshi and Sundareswarar.",
            entryInfo = "Free general entry; nominal ticket available for quick darshan and the Thousand Pillar Hall museum.",
            history = "Located on the southern bank of the Vaigai River, Madurai's historic heart has been celebrated in Tamil Sangam literature for over 2,000 years. Rebuilt and expanded magnificently during the Nayak dynasty (16th–17th century CE) under King Thirumalai Nayak, the twin temple honors Goddess Parvati as Meenakshi and Lord Shiva as Sundareswarar.",
            architecture = "Spans 14 acres with 14 soaring polychrome gopurams (the South Tower rises 52 meters), housing ~33,000 sculptures and the famed Hall of Thousand Pillars with musical columns.",
            nearestTransit = "Airport: Madurai (12 km) • Rail: Madurai Junction (1.5 km)",
            facts = listOf(
                "The Golden Lotus Tank (Porthamarai Kulam) was historically said to judge the merit of Tamil literary manuscripts.",
                "Features exactly 985 intricately carved pillars in the Thousand Pillar Hall—each uniquely detailed.",
                "Musical granite pillars near the entrance produce distinct Carnatic notes when gently tapped.",
                "Every night at 9:15 PM, a ceremonial palanquin procession carries Lord Sundareswarar's image to Meenakshi's chamber."
            ),
            instructions = listOf(
                "Smartphones, cameras, and bags are prohibited inside; store safely at the South or East tower cloakrooms.",
                "Wear modest clothing covering shoulders and knees; remove footwear at the outside stands.",
                "Keep voices soft around the Porthamarai Kulam and inner mandapams during chanting.",
                "Entry into the innermost Garbhagriha of Meenakshi and Shiva is traditionally reserved for Hindu devotees."
            ),
            officialPortalUrl = "https://maduraimeenakshi.hrce.tn.gov.in/"
        ),
        SacredTemple(
            id = "somnath",
            name = "Somnath Temple",
            deity = "Lord Shiva (Someshwara)",
            category = "Jyotirlinga",
            city = "Veraval (Prabhas Patan)",
            state = "Gujarat",
            latitude = 20.8880,
            longitude = 70.4012,
            imageRes = R.drawable.img_temple_somnath,
            visitationTimings = "6:00 AM – 10:00 PM (Daily)",
            aartiSchedule = "Morning Aarti: 7:00 AM • Noon Aarti: 12:00 PM • Evening Aarti: 7:00 PM • Light & Sound Show: 8:00 PM",
            bestTimeToVisit = "October to March; Kartik Purnima fair and Maha Shivaratri bring seafront illuminations and cultural recitals.",
            entryInfo = "Free darshan; nominal ticket for the evening Jay Somnath Light & Sound Show.",
            history = "Honored as the very first (Adi) of the twelve Jyotirlingas, Somnath stands where the Arabian Sea meets Prabhas Patan. According to the Puranas, Chandra (the Moon God) built the original golden shrine to thank Lord Shiva for lifting a curse. Rebuilt repeatedly across centuries, the modern sandstone edifice was completed in 1951 in the classic Chalukya style.",
            architecture = "Chalukya (Māru-Gurjara) sandstone architecture rising 155 feet along the coastline, crowned by a 10-ton Kalasha and an uninterrupted sea horizon.",
            nearestTransit = "Airport: Diu (85 km) / Keshod (55 km) • Rail: Veraval Junction (6 km)",
            facts = listOf(
                "The 'Baan Stambh' pillar carries a Sanskrit inscription noting zero landmass lies southward between Somnath and the South Pole.",
                "Legend says the original temple was built in gold by Soma, silver by Ravana, wood by Krishna, and stone by Bhimdev.",
                "Positioned directly at the intersection of coastal sea breezes and sacred Triveni Sangam nearby.",
                "A nightly 3D light-and-sound show narrates the shrine's timeless resilience against the backdrop of ocean waves."
            ),
            instructions = listOf(
                "Mobile phones, cameras, smartwatches, and leather belts must be deposited at the free security cloakroom.",
                "Carry a lightweight jacket for the breezy evening Aarti and Light & Sound Show.",
                "Follow marked seafront promenade barriers; swimming is not permitted along the temple rocks.",
                "Visit nearby Bhalka Tirth and Triveni Sangam in the same half-day itinerary."
            ),
            officialPortalUrl = "https://somnath.org/",
            youtubeLiveUrl = "https://www.youtube.com/@SomnathTempleOfficialChannel/live"
        ),
        SacredTemple(
            id = "konark",
            name = "Konark Sun Temple",
            deity = "Lord Surya (Sun God)",
            category = "Surya Temple • UNESCO",
            city = "Konark",
            state = "Odisha",
            latitude = 19.8876,
            longitude = 86.0945,
            imageRes = R.drawable.img_temple_konark,
            visitationTimings = "6:00 AM – 8:00 PM (Daily; evening light show around 6:30 PM)",
            aartiSchedule = "Architectural heritage monument; sunrise viewing is most sacred & serene at 6:00 AM.",
            bestTimeToVisit = "October to February; Konark Dance Festival (December) and Magha Saptami sunrise dip at Chandrabhaga Beach.",
            entryInfo = "Ticketed ASI monument (book online via ASI portal for quick entry; nominal fee for Indian nationals).",
            history = "Commissioned around 1250 CE by King Narasimhadeva I of the Eastern Ganga dynasty, Konark ('Corner of the Sun') celebrates Surya Dev—aligning beautifully with Surya Panchang tradition. Designed as a colossal stone chariot pulled by seven spirited horses along 24 intricately carved wheels, it became a UNESCO World Heritage Site in 1984.",
            architecture = "Kalinga-style monumental khondalite stone chariot oriented precisely east so the first rays of dawn strike the main entrance hall.",
            nearestTransit = "Airport: Bhubaneswar (65 km) • Rail: Puri (35 km)",
            facts = listOf(
                "Each of the 24 giant chariot wheels (nearly 10 ft wide) doubles as a working solar sundial accurate to the minute.",
                "The seven carved horses symbolize the seven days of the week and the seven colors of visible sunlight.",
                "European sailors once called Konark the 'Black Pagoda' as a coastal navigation landmark.",
                "The surviving Jagamohana audience hall showcases extraordinary stone relief carvings of celestial dancers and daily life."
            ),
            instructions = listOf(
                "Arrive right at 6:00 AM opening to witness golden dawn light striking the eastern chariot wheels.",
                "Walk with comfortable sandals or walking shoes; the landscaped lawns are expansive and open to the sun.",
                "Hire an ASI-authorized guide or read the wheel sundial markings to understand how shadows measure solar time.",
                "Avoid climbing or touching fragile khondalite carvings; carry a reusable water bottle."
            ),
            officialPortalUrl = "https://asi.payumoney.com/"
        ),
        SacredTemple(
            id = "mahakaleshwar",
            name = "Mahakaleshwar Jyotirlinga",
            deity = "Lord Shiva (Mahakala)",
            category = "Jyotirlinga",
            city = "Ujjain",
            state = "Madhya Pradesh",
            latitude = 23.1828,
            longitude = 75.7682,
            imageRes = R.drawable.img_temple_mahakaleshwar,
            visitationTimings = "4:00 AM – 11:00 PM (Bhasma Aarti entry begins around 2:30 AM – 3:00 AM)",
            aartiSchedule = "Bhasma Aarti: 4:00 AM • Dadyodak: 7:00 AM • Bhog: 10:30 AM • Sandhya: 7:00 PM • Shayan: 10:30 PM",
            bestTimeToVisit = "October to March; Shravana Mondays and Maha Shivaratri draw vast devotee processions along the Shipra River.",
            entryInfo = "Free general darshan; Bhasma Aarti requires advance online pass via Shri Mahakaleshwar Temple Management Committee.",
            history = "Standing beside the sacred Rudra Sagar Lake in ancient Ujjain (Avantika)—the historic prime meridian of Vedic astronomy—Mahakaleshwar is the only south-facing (Dakshinamurti) Jyotirlinga. Immortalized by poet Kalidasa in Meghaduta, the temple has anchored Indian timekeeping and Panchang calculation for over two thousand years.",
            architecture = "Five-tiered sandstone shikhara blending Bhumija, Chalukya, and Maratha craftsmanship, linked to the grand illuminated Shri Mahakal Lok corridor.",
            nearestTransit = "Airport: Indore (55 km) • Rail: Ujjain Junction (2 km)",
            facts = listOf(
                "The only Dakshinamurti (south-facing) Jyotirlinga among the twelve, symbolizing mastery over time (Kala) and death.",
                "Ujjain historically served as the zero meridian for classical Indian astronomical texts like Surya Siddhanta.",
                "Nagachandreshwar shrine on the top floor opens to devotees only once a year—on Nag Panchami.",
                "The newly expanded Mahakal Lok corridor stretches over 900 meters with sculpted Shiv Purana murals."
            ),
            instructions = listOf(
                "Strict traditional attire is required for Bhasma Aarti entry: unstitched dhoti/sola for men and saree for women.",
                "Book Bhasma Aarti tickets online weeks ahead and carry the exact printed pass plus original photo ID.",
                "Deposit phones and smart devices before security checkpoints outside the sanctum zone.",
                "Plan an evening stroll through Mahakal Lok corridor right after twilight lighting."
            ),
            officialPortalUrl = "https://shrimahakaleshwar.com/",
            youtubeLiveUrl = "https://www.youtube.com/@shrimahakaleshwarjyotirlingamm/live"
        ),
        SacredTemple(
            id = "jagannath",
            name = "Shree Jagannath Temple",
            deity = "Lord Jagannath, Balabhadra & Subhadra",
            category = "Char Dham • Vaishnava",
            city = "Puri",
            state = "Odisha",
            latitude = 19.8049,
            longitude = 85.8179,
            imageRes = R.drawable.img_temple_jagannath,
            visitationTimings = "5:00 AM – 11:00 PM (Varies during secret ritual breaks)",
            aartiSchedule = "Mangala Alati: 5:00 AM • Gopal Ballav Bhog: 8:30 AM • Sakala Dhupa: 10:00 AM • Sandhya Alati: 7:00 PM • Bada Singhar: 10:30 PM",
            bestTimeToVisit = "October to February; Rath Yatra (June/July) is one of the world's oldest and grandest chariot festivals.",
            entryInfo = "Free darshan; Mahaprasad is available daily at Ananda Bazaar inside the temple premises.",
            history = "Built in the 12th century CE by King Anantavarman Chodaganga Deva of the Eastern Ganga dynasty, Puri's Jagannath Dham is one of India's four sacred Char Dhams. Worshipping neem-wood deities of Lord Jagannath ('Lord of the Universe'), elder brother Balabhadra, and sister Subhadra, it embodies timeless devotion, equality, and coastal Kalinga heritage.",
            architecture = "Monumental 214-foot Kalinga deula topped by the sacred Nilachakra wheel and Patitapabana flag, enclosed by two fortified walls and four grand directional gates.",
            nearestTransit = "Airport: Bhubaneswar (60 km) • Rail: Puri Station (3 km)",
            facts = listOf(
                "Every evening, temple priests climb the 214-foot spire barefoot to replace the Patitapabana flag—tradition says skipping a day would close the shrine for 18 years.",
                "The temple's sacred flag consistently flutters opposite to the apparent coastal wind direction.",
                "Rosaghara, the temple kitchen, cooks 56 sacred dishes (Chappan Bhog) daily in stacked earthen pots over wood fire.",
                "Entry into the main sanctum is traditionally restricted to practicing Hindus; others can view the spire from the adjacent Raghunandan Library rooftop."
            ),
            instructions = listOf(
                "Electronic items including phones, cameras, smartwatches, and leather belts are strictly forbidden inside.",
                "Dress respectfully in modest traditional attire; keep valuables minimal and use authorized Singhadwara shoe/phone stands.",
                "Enjoy Mahaprasad seated respectfully on the Ananda Bazaar steps—never waste sacred food.",
                "Do not engage unauthorized self-appointed guides or pay arbitrary fees inside the courtyard."
            ),
            officialPortalUrl = "https://shreejagannatha.in/"
        )
    ) + TempleCatalogExtended.TEMPLES

    /** Curated temples with verified official YouTube Live Darshan channels/streams. */
    val LIVE_DARSHAN_TEMPLES: List<SacredTemple> = ALL.filter {
        it.youtubeLiveChannelId.isNotBlank() || it.youtubeLiveUrl.isNotBlank()
    }
}
