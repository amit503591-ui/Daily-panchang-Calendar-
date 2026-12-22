package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.LiveTv
import androidx.compose.material.icons.rounded.PlayCircle
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.model.SacredTemple
import com.example.data.model.TempleCatalog
import com.example.ui.components.AdsterraBanner
import com.example.ui.components.SectionHeader
import com.example.ui.components.YouTubeLiveDarshanPlayer
import com.example.ui.components.extractYouTubeVideoId

@Composable
fun LiveDarshanScreen(
    onOpenTempleDetail: (SacredTemple) -> Unit = {}
) {
    val liveTemples = remember { TempleCatalog.LIVE_DARSHAN_TEMPLES }
    var selectedTemple by remember {
        mutableStateOf(
            liveTemples.firstOrNull { it.youtubeLiveChannelId.isNotBlank() } ?: liveTemples.first()
        )
    }
    var customUrlInput by remember { mutableStateOf("") }
    var customVideoId by remember { mutableStateOf<String?>(null) }
    var customError by remember { mutableStateOf<String?>(null) }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            SectionHeader(
                title = "Live Temple Darshan",
                subtitle = "Stream official temple YouTube broadcasts directly inside the app"
            )
        }

        // Active Embedded Player
        item {
            if (customVideoId != null) {
                YouTubeLiveDarshanPlayer(
                    title = "Custom Live Darshan Stream",
                    subtitle = "Embedded YouTube broadcast",
                    videoId = customVideoId,
                    autoStart = true
                )
            } else {
                YouTubeLiveDarshanPlayer(
                    title = selectedTemple.name,
                    subtitle = "${selectedTemple.city}, ${selectedTemple.state} • ${selectedTemple.deity}",
                    channelId = selectedTemple.youtubeLiveChannelId.ifBlank { null },
                    fallbackYouTubeUrl = selectedTemple.youtubeLiveUrl,
                    autoStart = false
                )
            }
        }

        // Paste any YouTube Live URL / Video ID
        item {
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "Play Any Temple YouTube Live Link",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.SemiBold
                    )
                    Text(
                        text = "Paste a YouTube Live URL (youtube.com/watch?v=... or youtu.be/...) or 11-character video ID to watch it embedded above.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        OutlinedTextField(
                            value = customUrlInput,
                            onValueChange = {
                                customUrlInput = it
                                customError = null
                            },
                            placeholder = { Text("https://youtube.com/watch?v=…") },
                            singleLine = true,
                            isError = customError != null,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("live_darshan_url_input")
                        )
                        Button(
                            onClick = {
                                val parsed = extractYouTubeVideoId(customUrlInput)
                                if (parsed != null) {
                                    customVideoId = parsed
                                    customError = null
                                } else {
                                    customError = "Enter a valid YouTube URL or 11-char video ID"
                                }
                            },
                            modifier = Modifier.testTag("live_darshan_load_button")
                        ) {
                            Text("Play")
                        }
                    }
                    if (customError != null) {
                        Text(
                            text = customError.orEmpty(),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.error
                        )
                    }
                }
            }
        }

        item { AdsterraBanner(placementTag = "live_darshan_mid") }

        item {
            SectionHeader(
                title = "Official Live Darshan Channels",
                subtitle = "Tap any shrine to switch the player"
            )
        }

        items(liveTemples, key = { it.id }) { temple ->
            val isSelected = customVideoId == null && selectedTemple.id == temple.id
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = if (isSelected) MaterialTheme.colorScheme.primaryContainer
                else MaterialTheme.colorScheme.surface,
                border = BorderStroke(
                    width = if (isSelected) 1.5.dp else 1.dp,
                    color = if (isSelected) MaterialTheme.colorScheme.primary
                    else MaterialTheme.colorScheme.outlineVariant
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable {
                        customVideoId = null
                        selectedTemple = temple
                    }
                    .testTag("live_channel_${temple.id}")
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Icon(
                        imageVector = if (isSelected) Icons.Rounded.PlayCircle else Icons.Rounded.LiveTv,
                        contentDescription = null,
                        tint = if (isSelected) MaterialTheme.colorScheme.primary
                        else MaterialTheme.colorScheme.secondary,
                        modifier = Modifier.size(28.dp)
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = temple.name,
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.SemiBold
                        )
                        Text(
                            text = buildString {
                                append("${temple.city}, ${temple.state}")
                                if (temple.youtubeLiveChannelId.isNotBlank()) append(" • In-app Embed")
                                else append(" • Official Live Channel")
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    androidx.compose.material3.TextButton(
                        onClick = { onOpenTempleDetail(temple) },
                        modifier = Modifier.testTag("live_channel_info_${temple.id}")
                    ) {
                        Text(
                            text = "Info",
                            style = MaterialTheme.typography.labelLarge
                        )
                    }
                }
            }
        }

        item { Spacer(Modifier.height(14.dp)) }
    }
}
