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
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.EventAvailable
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.LiveTv
import androidx.compose.material.icons.rounded.NotificationsActive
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
import com.example.ui.components.AdsterraBanner
import com.example.ui.components.SectionHeader
import com.example.ui.i18n.LocalAppStrings

enum class ExploreDestination {
    LIVE_DARSHAN,
    RASHIFAL,
    KUNDALI,
    DEVOTIONAL,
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
