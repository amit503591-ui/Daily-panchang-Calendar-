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
import androidx.compose.material.icons.rounded.AutoStories
import androidx.compose.material.icons.rounded.Brightness3
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.ChildCare
import androidx.compose.material.icons.rounded.EventAvailable
import androidx.compose.material.icons.rounded.Explore
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.LiveTv
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.SelfImprovement
import androidx.compose.material.icons.rounded.Share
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
    SEARCH,
    GRAHAN,
    COMPASS,
    NAAMKARAN,
    FAMILY_PROFILES,
    MUHURAT_FINDER,
    REMINDERS,
    CALENDAR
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
                subtitle = if (isHi) "12 प्रसंग • 1 / 7 / 9 / 30 दिन की क्रमबद्ध पाठ योजना" else "12 verses divided cleanly into 1, 7, 9, or 30 day plans",
                tag = "explore_sunderkand",
                onClick = { onNavigate(ExploreDestination.SUNDERKAND) }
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
