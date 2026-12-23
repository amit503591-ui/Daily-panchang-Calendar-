package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.AutoGraph
import androidx.compose.material.icons.rounded.AutoStories
import androidx.compose.material.icons.rounded.Brightness3
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.CardGiftcard
import androidx.compose.material.icons.rounded.Checklist
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.ChildCare
import androidx.compose.material.icons.rounded.EventAvailable
import androidx.compose.material.icons.rounded.EventRepeat
import androidx.compose.material.icons.rounded.Explore
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.LiveTv
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.PictureAsPdf
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.RecordVoiceOver
import androidx.compose.material.icons.rounded.Route
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.SelfImprovement
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.StarRate
import androidx.compose.material.icons.rounded.Style
import androidx.compose.material.icons.rounded.Timeline
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.model.AppLanguage
import com.example.ui.components.AdsterraBanner
import com.example.ui.components.SectionHeader
import com.example.ui.i18n.LocalAppStrings

enum class ExploreDestination {
    LIVE_DARSHAN,
    RASHIFAL,
    KUNDALI,
    DEVOTIONAL,
    RAMAYAN,
    SUNDERKAND,
    GITA,
    SADHANA_STREAK,
    PUJA_CHECKLIST,
    TITHI_FINDER,
    TARABALA_PLANNER,
    GREETING_CARDS,
    YATRA_PLANNER,
    KUNDALI_MILAN,
    DASHA_SADE_SATI,
    MOON_PHASE,
    STOTRA_LIBRARY,
    PITRU_PAKSHA,
    DUAL_CITY,
    DAILY_SANKALP,
    JAAP_CAMPAIGNS,
    NITYA_KARMA,
    SEARCH,
    GRAHAN,
    COMPASS,
    NAAMKARAN,
    FAMILY_PROFILES,
    MUHURAT_FINDER,
    REMINDERS,
    CALENDAR,
    ADVANCED_JYOTISH,
    MUHURAT_POWER,
    GLOBAL_CITIES,
    AMBIENT_AUDIO,
    FLASHCARDS,
    SCRIPTURE_SEARCH,
    BACKUP_ALERTS
}

@Composable
fun ExploreHubScreen(
    onNavigate: (ExploreDestination) -> Unit,
    onShareDailyCard: () -> Unit,
    onExportCalendarIcs: () -> Unit = {}
) {
    val s = LocalAppStrings.current
    val isHi = s.language == AppLanguage.HINDI || s.language == AppLanguage.SANSKRIT || s.language == AppLanguage.MARATHI
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            SectionHeader(
                title = s.exploreTitle,
                subtitle = s.exploreSubtitle
            )
        }

        item {
            HubCard(
                icon = Icons.Rounded.Search,
                title = if (isHi) "त्वरित खोज (मंदिर, पाठ व पर्व)" else "Global Search",
                subtitle = if (isHi) "121 मंदिर, रामायण, सुंदरकांड, आरती और व्रत एक साथ खोजें" else "Search 121 temples, Ramayan, Sunderkand, Aarti & festivals",
                tag = "explore_global_search",
                onClick = { onNavigate(ExploreDestination.SEARCH) }
            )
        }
        item {
            HubCard(
                icon = Icons.Rounded.AutoStories,
                title = if (isHi) "श्री रामचरितमानस (रामायण)" else "Ramayan Reading Plan",
                subtitle = if (isHi) "7 कांड • 1 / 7 / 9 / 30 दिन का पारायण विभाजन व ऑडियो" else "7 Kandas divided into 1, 7, 9, or 30 day reading plans",
                tag = "explore_ramayan",
                onClick = { onNavigate(ExploreDestination.RAMAYAN) }
            )
        }
        item {
            HubCard(
                icon = Icons.Rounded.AutoStories,
                title = if (isHi) "श्री सुंदरकांड पाठ" else "Sunderkand Reading Plan",
                subtitle = if (isHi) "12 प्रसंग • 1 / 7 / 9 / 30 दिन की क्रमबद्ध पाठ योजना" else "12 verified sections divided into 1, 7, 9, or 30 day plans",
                tag = "explore_sunderkand",
                onClick = { onNavigate(ExploreDestination.SUNDERKAND) }
            )
        }
        item {
            HubCard(
                icon = Icons.Rounded.AutoStories,
                title = if (isHi) "श्रीमद्भगवद्गीता (18 अध्याय)" else "Bhagavad Gita Reader",
                subtitle = if (isHi) "संस्कृत श्लोक, हिंदी-अंग्रेजी अर्थ, बुकमार्क व दैनिक श्लोक" else "18 chapters with shlokas, meanings, bookmarks & daily verse",
                tag = "explore_gita",
                onClick = { onNavigate(ExploreDestination.GITA) }
            )
        }
        item {
            HubCard(
                icon = Icons.Rounded.LocalFireDepartment,
                title = if (isHi) "साधना स्ट्रीक कैलेंडर" else "Sadhana Streak Calendar",
                subtitle = if (isHi) "जप माला, ग्रंथ पाठ और व्रत की मासिक निरंतरता" else "Monthly heatmap of Jaap, reading days & vrat check-ins",
                tag = "explore_sadhana_streak",
                onClick = { onNavigate(ExploreDestination.SADHANA_STREAK) }
            )
        }
        item {
            HubCard(
                icon = Icons.Rounded.Checklist,
                title = if (isHi) "पूजा सामग्री एवं विधि चेकलिस्ट" else "Puja Samagri & Vidhi",
                subtitle = if (isHi) "एकादशी, सत्यनारायण, प्रदोष और संकष्टी की इंटरैक्टिव सूची" else "Checkable lists for Ekadashi, Satyanarayan, Pradosh & Sankashti",
                tag = "explore_puja_checklist",
                onClick = { onNavigate(ExploreDestination.PUJA_CHECKLIST) }
            )
        }
        item {
            HubCard(
                icon = Icons.Rounded.EventRepeat,
                title = if (isHi) "तिथि ↔ अंग्रेजी तारीख खोजक" else "Reverse Date ↔ Tithi Finder",
                subtitle = if (isHi) "तिथि जन्मदिन, वर्षगाँठ और श्राद्ध की अगली तारीख खोजें" else "Convert dates & find annual Tithi birthdays or Shraddha",
                tag = "explore_tithi_finder",
                onClick = { onNavigate(ExploreDestination.TITHI_FINDER) }
            )
        }
        item {
            HubCard(
                icon = Icons.Rounded.StarRate,
                title = if (isHi) "7-दिवसीय ताराबल एवं चंद्रबल" else "7-Day Tarabala Planner",
                subtitle = if (isHi) "जन्म नक्षत्र व राशि के अनुसार साप्ताहिक शुभता स्कोर" else "Color-coded weekly grid for you & family profiles",
                tag = "explore_tarabala_planner",
                onClick = { onNavigate(ExploreDestination.TARABALA_PLANNER) }
            )
        }
        item {
            HubCard(
                icon = Icons.Rounded.CardGiftcard,
                title = if (isHi) "शुभकामना कार्ड निर्माता" else "Greeting Card Maker",
                subtitle = if (isHi) "पर्व व सुप्रभात हेतु WhatsApp PNG कार्ड बनाएँ" else "Create & share themed Suprabhat and festival PNG cards",
                tag = "explore_greeting_cards",
                onClick = { onNavigate(ExploreDestination.GREETING_CARDS) }
            )
        }
        item {
            HubCard(
                icon = Icons.Rounded.Route,
                title = if (isHi) "तीर्थ यात्रा सर्किट योजनाकार" else "Tirth Yatra Planner",
                subtitle = if (isHi) "12 ज्योतिर्लिंग, चार धाम, शक्तिपीठ व पैकिंग सूची" else "Pilgrimage circuits, distance estimate & packing checklist",
                tag = "explore_yatra_planner",
                onClick = { onNavigate(ExploreDestination.YATRA_PLANNER) }
            )
        }
        item {
            HubCard(
                icon = Icons.Rounded.Favorite,
                title = if (isHi) "कुंडली मिलान (36 गुण)" else "Kundali Milan (36-Guna)",
                subtitle = if (isHi) "अष्टकूट गुण मिलान, नाड़ी व मांगलिक दोष जांच" else "Full Ashtakoot score, Nadi & Mangal Dosha summary",
                tag = "explore_kundali_milan",
                onClick = { onNavigate(ExploreDestination.KUNDALI_MILAN) }
            )
        }
        item {
            HubCard(
                icon = Icons.Rounded.Timeline,
                title = if (isHi) "विंशोत्तरी दशा एवं साढ़ेसाती" else "Dasha & Sade Sati Tracker",
                subtitle = if (isHi) "महादशा-अंतरदशा समयरेखा व शनि ढैय्या चरण" else "120-year Mahadasha, Antardasha & active Shani phase",
                tag = "explore_dasha_sade_sati",
                onClick = { onNavigate(ExploreDestination.DASHA_SADE_SATI) }
            )
        }
        item {
            HubCard(
                icon = Icons.Rounded.Brightness3,
                title = if (isHi) "चंद्र दर्शन एवं चंद्र कला" else "Moon Phase & Chandra Darshan",
                subtitle = if (isHi) "दैनिक चंद्र प्रकाश %, चंद्रोदय व अगली पूर्णिमा/संकष्टी" else "Illumination disc, moonrise & upcoming Purnima/Amavasya",
                tag = "explore_moon_phase",
                onClick = { onNavigate(ExploreDestination.MOON_PHASE) }
            )
        }
        item {
            HubCard(
                icon = Icons.Rounded.AutoStories,
                title = if (isHi) "स्तोत्र एवं कवच संग्रह" else "Stotra & Kavach Library",
                subtitle = if (isHi) "शिव ताण्डव, आदित्यहृदय, रामरक्षा व कनकधारा स्तोत्र" else "Complete verified Sanskrit hymns with TTS & sepia mode",
                tag = "explore_stotra_library",
                onClick = { onNavigate(ExploreDestination.STOTRA_LIBRARY) }
            )
        }
        item {
            HubCard(
                icon = Icons.Rounded.RecordVoiceOver,
                title = if (isHi) "दैनिक पूजा संकल्प निर्माता" else "Daily Sankalp Generator",
                subtitle = if (isHi) "नाम, गोत्र, तिथि व नगर सहित पाठ करने योग्य संकल्प" else "Auto-filled Sanskrit/Hindi & English puja Sankalp + TTS",
                tag = "explore_daily_sankalp",
                onClick = { onNavigate(ExploreDestination.DAILY_SANKALP) }
            )
        }
        item {
            HubCard(
                icon = Icons.Rounded.EventRepeat,
                title = if (isHi) "पितृ पक्ष एवं पुण्यतिथि" else "Pitru & Punyatithi Tracker",
                subtitle = if (isHi) "पूर्वजों की वार्षिक तिथि खोजें व स्मरण-पत्र सेट करें" else "Save ancestral lunar tithis for automatic yearly dates",
                tag = "explore_pitru_paksha",
                onClick = { onNavigate(ExploreDestination.PITRU_PAKSHA) }
            )
        }
        item {
            HubCard(
                icon = Icons.Rounded.Public,
                title = if (isHi) "दो शहर (NRI) व क्षेत्रीय पर्व" else "Dual-City NRI & Regional Festivals",
                subtitle = if (isHi) "विदेश व भारत के शहर की साथ-साथ तुलना + पोंगल, छठ, ओणम" else "Compare two time zones side by side + regional calendar",
                tag = "explore_dual_city",
                onClick = { onNavigate(ExploreDestination.DUAL_CITY) }
            )
        }
        item {
            HubCard(
                icon = Icons.Rounded.SelfImprovement,
                title = if (isHi) "मंत्र जप संकल्प अभियान" else "Japa Sankalp Campaigns",
                subtitle = if (isHi) "1.25 लाख गायत्री, महामृत्युंजय व 40-दिन चालीसा ट्रैकर" else "Multi-day vow counters with finish date projection",
                tag = "explore_jaap_campaigns",
                onClick = { onNavigate(ExploreDestination.JAAP_CAMPAIGNS) }
            )
        }
        item {
            HubCard(
                icon = Icons.Rounded.PictureAsPdf,
                title = if (isHi) "नित्य कर्म एवं PDF पंचांग" else "Nitya Karma & Panchang PDF",
                subtitle = if (isHi) "ब्रह्म मुहूर्त से संध्या दिनचर्या + मासिक/वार्षिक A4 PDF" else "Time-synced daily rituals + printable month/year PDF",
                tag = "explore_nitya_karma",
                onClick = { onNavigate(ExploreDestination.NITYA_KARMA) }
            )
        }
        item {
            HubCard(
                icon = Icons.Rounded.AutoGraph,
                title = if (isHi) "वर्ग कुंडली, अष्टकवर्ग व ग्रह चक्र" else "Divisional Charts, SAV & Sky Wheel",
                subtitle = if (isHi) "D1–D12 (नवांश/दशांश), 337 बिंदु अष्टकवर्ग व सूर्य चाप" else "D1–D12 charts, 337-bindu Sarvashtakavarga & solar arc",
                tag = "explore_advanced_jyotish",
                onClick = { onNavigate(ExploreDestination.ADVANCED_JYOTISH) }
            )
        }
        item {
            HubCard(
                icon = Icons.Rounded.EventAvailable,
                title = if (isHi) "90-दिन श्रेष्ठ मुहूर्त स्कोरर" else "90-Day Power Muhurat Finder",
                subtitle = if (isHi) "ताराबल व पंचांग आधारित रैंकिंग + कैलेंडर में जोड़ें" else "Multi-factor ranked auspicious dates & calendar sync",
                tag = "explore_muhurat_power",
                onClick = { onNavigate(ExploreDestination.MUHURAT_POWER) }
            )
        }
        item {
            HubCard(
                icon = Icons.Rounded.Public,
                title = if (isHi) "विश्व शहर (DST) एवं कस्टम GPS" else "Global Cities (DST) & Custom GPS",
                subtitle = if (isHi) "46 शहर (स्वतः DST) या अपना अक्षांश/देशांतर चुनें" else "46 auto-DST world cities or custom lat/lon coordinates",
                tag = "explore_global_cities",
                onClick = { onNavigate(ExploreDestination.GLOBAL_CITIES) }
            )
        }
        item {
            HubCard(
                icon = Icons.Rounded.GraphicEq,
                title = if (isHi) "तानपुरा / ॐ ध्वनि व पूजा कतार" else "Om / Tanpura Drone & Puja Queue",
                subtitle = if (isHi) "निरंतर ध्यान नाद संश्लेषक व प्रातः पाठ TTS क्रम" else "Live synthesized harmonic drone & morning chanting queue",
                tag = "explore_ambient_audio",
                onClick = { onNavigate(ExploreDestination.AMBIENT_AUDIO) }
            )
        }
        item {
            HubCard(
                icon = Icons.Rounded.Style,
                title = if (isHi) "संस्कृत व गीता फ्लैशकार्ड" else "Sanskrit & Vedic Flashcards",
                subtitle = if (isHi) "स्मृति-आधारित अभ्यास कार्ड एवं निपुणता प्रगति" else "Flip-card spaced repetition deck with mastery tracking",
                tag = "explore_flashcards",
                onClick = { onNavigate(ExploreDestination.FLASHCARDS) }
            )
        }
        item {
            HubCard(
                icon = Icons.Rounded.MenuBook,
                title = if (isHi) "पूर्ण ग्रंथ खोज व स्वाध्याय नोट्स" else "Scripture Search & Study Notes",
                subtitle = if (isHi) "गीता, रामायण, सुंदरकांड व स्तोत्र में खोजें व नोट्स लिखें" else "Full-text offline verse search with personal reflections",
                tag = "explore_scripture_search",
                onClick = { onNavigate(ExploreDestination.SCRIPTURE_SEARCH) }
            )
        }
        item {
            HubCard(
                icon = Icons.Rounded.Lock,
                title = if (isHi) "सुरक्षित बैकअप व स्मार्ट व्रत अलर्ट" else "Encrypted Backup & Smart Alerts",
                subtitle = if (isHi) "पासवर्ड-सुरक्षित बैकअप, शांत समय व पारण सूचनाएँ" else "Password-locked backup, quiet hours & Parana alerts",
                tag = "explore_backup_alerts",
                onClick = { onNavigate(ExploreDestination.BACKUP_ALERTS) }
            )
        }
        item {
            HubCard(
                icon = Icons.Rounded.LiveTv,
                title = s.exploreLiveDarshanTitle,
                subtitle = s.exploreLiveDarshanSub,
                tag = "explore_live_darshan",
                onClick = { onNavigate(ExploreDestination.LIVE_DARSHAN) }
            )
        }
        item {
            HubCard(
                icon = Icons.Rounded.AutoAwesome,
                title = s.exploreRashifalTitle,
                subtitle = s.exploreRashifalSub,
                tag = "explore_rashifal",
                onClick = { onNavigate(ExploreDestination.RASHIFAL) }
            )
        }
        item {
            HubCard(
                icon = Icons.Rounded.Favorite,
                title = s.exploreKundaliTitle,
                subtitle = s.exploreKundaliSub,
                tag = "explore_kundali",
                onClick = { onNavigate(ExploreDestination.KUNDALI) }
            )
        }
        item {
            HubCard(
                icon = Icons.Rounded.SelfImprovement,
                title = s.exploreDevotionalTitle,
                subtitle = s.exploreDevotionalSub,
                tag = "explore_devotional",
                onClick = { onNavigate(ExploreDestination.DEVOTIONAL) }
            )
        }

        item { AdsterraBanner(placementTag = "explore_mid") }

        item {
            HubCard(
                icon = Icons.Rounded.Brightness3,
                title = if (isHi) "ग्रहण, सूतक एवं ग्रह गोचर" else "Grahan, Sutak & Transits",
                subtitle = if (isHi) "एकादशी पारण, सूर्य/चंद्र ग्रहण और प्रमुख राशि परिवर्तन" else "Ekadashi Parana, 2026–28 eclipses & planetary Gochar",
                tag = "explore_grahan",
                onClick = { onNavigate(ExploreDestination.GRAHAN) }
            )
        }
        item {
            HubCard(
                icon = Icons.Rounded.Explore,
                title = if (isHi) "वास्तु कम्पास एवं दिशा शूल" else "Vastu & Temple Compass",
                subtitle = if (isHi) "लाइव सेंसर दिशा सूचक, ईशान कोण और मंदिर की दिशा" else "Live magnetometer dial, Disha Shool & shrine bearing",
                tag = "explore_compass",
                onClick = { onNavigate(ExploreDestination.COMPASS) }
            )
        }
        item {
            HubCard(
                icon = Icons.Rounded.ChildCare,
                title = if (isHi) "नामकरण (नक्षत्र एवं अक्षर)" else "Baby Naming (Naamkaran)",
                subtitle = if (isHi) "जन्म तिथि से नक्षत्र, पाद, शुभ अक्षर और नाम सुझाव" else "Find Janma Nakshatra, Pada syllable & Vedic baby names",
                tag = "explore_naamkaran",
                onClick = { onNavigate(ExploreDestination.NAAMKARAN) }
            )
        }
        item {
            HubCard(
                icon = Icons.Rounded.Groups,
                title = if (isHi) "परिवार जन्म प्रोफ़ाइल" else "Family Profiles",
                subtitle = if (isHi) "सदस्यों की जन्म तिथि सहेजें — तुरंत राशि व कुंडली बदलें" else "Switch Rashi, Tarabala & Kundali across saved members",
                tag = "explore_family_profiles",
                onClick = { onNavigate(ExploreDestination.FAMILY_PROFILES) }
            )
        }
        item {
            HubCard(
                icon = Icons.Rounded.EventAvailable,
                title = s.exploreMuhuratFinderTitle,
                subtitle = s.exploreMuhuratFinderSub,
                tag = "explore_muhurat_finder",
                onClick = { onNavigate(ExploreDestination.MUHURAT_FINDER) }
            )
        }
        item {
            HubCard(
                icon = Icons.Rounded.NotificationsActive,
                title = s.exploreRemindersTitle,
                subtitle = s.exploreRemindersSub,
                tag = "explore_reminders",
                onClick = { onNavigate(ExploreDestination.REMINDERS) }
            )
        }
        item {
            HubCard(
                icon = Icons.Rounded.CalendarMonth,
                title = s.exploreCalendarTitle,
                subtitle = s.exploreCalendarSub,
                tag = "explore_calendar",
                onClick = { onNavigate(ExploreDestination.CALENDAR) }
            )
        }
        item {
            HubCard(
                icon = Icons.Rounded.Share,
                title = s.exploreShareTitle,
                subtitle = s.exploreShareSub,
                tag = "explore_share_card",
                onClick = onShareDailyCard
            )
        }
        item {
            HubCard(
                icon = Icons.Rounded.CalendarMonth,
                title = s.exploreExportIcsTitle,
                subtitle = s.exploreExportIcsSub,
                tag = "explore_export_ics",
                onClick = onExportCalendarIcs
            )
        }

        item { Spacer(Modifier.height(14.dp)) }
    }
}

@Composable
private fun HubCard(
    icon: ImageVector,
    title: String,
    subtitle: String,
    tag: String,
    onClick: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .clickable(onClick = onClick)
            .testTag(tag)
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.primaryContainer,
                modifier = Modifier.size(48.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(24.dp)
                    )
                }
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Icon(Icons.Rounded.ChevronRight, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}
