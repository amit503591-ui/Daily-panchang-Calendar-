package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.SystemUpdate
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.model.CityLocation
import com.example.data.repository.UpdateCheckResult
import com.example.ui.theme.BurnishedGold
import com.example.ui.theme.SacredSaffron
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun SectionHeader(
    title: String,
    subtitle: String? = null,
    trailing: (@Composable () -> Unit)? = null
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 12.dp, bottom = 6.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.headlineSmall,
                color = MaterialTheme.colorScheme.onBackground
            )
            if (!subtitle.isNullOrBlank()) {
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
        trailing?.invoke()
    }
}

@Composable
fun OrnateDivider(modifier: Modifier = Modifier) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        HorizontalDivider(
            modifier = Modifier.weight(1f),
            color = MaterialTheme.colorScheme.outlineVariant
        )
        Box(
            modifier = Modifier
                .padding(horizontal = 10.dp)
                .size(6.dp)
                .clip(CircleShape)
                .background(SacredSaffron.copy(alpha = 0.7f))
        )
        HorizontalDivider(
            modifier = Modifier.weight(1f),
            color = MaterialTheme.colorScheme.outlineVariant
        )
    }
}

@Composable
fun StatusPill(
    text: String,
    containerColor: Color,
    contentColor: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(50),
        color = containerColor
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall,
            color = contentColor,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
        )
    }
}

/**
 * Custom Canvas arc visualizing solar progress from sunrise to sunset.
 */
@Composable
fun DaylightArcCanvas(
    progress: Float,
    modifier: Modifier = Modifier
) {
    val trackColor = MaterialTheme.colorScheme.outlineVariant
    val activeColor = SacredSaffron
    val sunColor = BurnishedGold

    Canvas(
        modifier = modifier
            .fillMaxWidth()
            .height(64.dp)
    ) {
        val strokeWidth = 4.dp.toPx()
        val arcHeight = size.height * 1.45f
        val topLeft = Offset(strokeWidth * 2f, size.height - arcHeight / 2f)
        val arcSize = Size(size.width - strokeWidth * 4f, arcHeight)

        drawArc(
            color = trackColor,
            startAngle = 180f,
            sweepAngle = 180f,
            useCenter = false,
            topLeft = topLeft,
            size = arcSize,
            style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
        )

        val clamped = progress.coerceIn(0f, 1f)
        drawArc(
            color = activeColor,
            startAngle = 180f,
            sweepAngle = 180f * clamped,
            useCenter = false,
            topLeft = topLeft,
            size = arcSize,
            style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
        )

        val rx = arcSize.width / 2f
        val ry = arcSize.height / 2f
        val cx = topLeft.x + rx
        val cy = topLeft.y + ry
        val angleRad = PI * (1.0 - clamped)
        val sx = cx + (rx * cos(angleRad)).toFloat()
        val sy = cy - (ry * sin(angleRad)).toFloat()

        drawCircle(color = sunColor.copy(alpha = 0.25f), radius = 12.dp.toPx(), center = Offset(sx, sy))
        drawCircle(color = activeColor, radius = 6.dp.toPx(), center = Offset(sx, sy))
    }
}

@Composable
fun CityPickerDialog(
    currentCity: CityLocation,
    onSelect: (CityLocation) -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Choose Panchang City", style = MaterialTheme.typography.headlineSmall) },
        text = {
            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(340.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                items(CityLocation.ALL) { city ->
                    val selected = city.name == currentCity.name
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .clickable {
                                onSelect(city)
                                onDismiss()
                            }
                            .testTag("city_option_${city.name.lowercase().replace(" ", "_")}"),
                        color = if (selected) MaterialTheme.colorScheme.secondaryContainer
                        else Color.Transparent
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.LocationOn,
                                contentDescription = null,
                                tint = if (selected) MaterialTheme.colorScheme.secondary
                                else MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(Modifier.width(10.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = city.name,
                                    style = MaterialTheme.typography.titleSmall,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = city.region,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            if (selected) {
                                Icon(
                                    imageVector = Icons.Rounded.Check,
                                    contentDescription = "Selected",
                                    tint = MaterialTheme.colorScheme.secondary
                                )
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) { Text("Close") }
        }
    )
}

@Composable
fun PrivacyPolicyDialog(onDismiss: () -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        icon = {
            Icon(
                imageVector = Icons.Rounded.VerifiedUser,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.tertiary
            )
        },
        title = { Text(stringResource(R.string.privacy_policy_title), style = MaterialTheme.typography.headlineSmall) },
        text = {
            Text(
                text = stringResource(R.string.privacy_policy_body),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        },
        confirmButton = {
            Button(onClick = onDismiss) { Text("Understood") }
        }
    )
}

@Composable
fun UpdateResultDialog(
    state: UpdateCheckResult,
    onDownloadApk: (UpdateCheckResult.UpdateAvailable) -> Unit,
    onInstallApk: (java.io.File) -> Unit,
    onOpenRelease: (String) -> Unit,
    onDismiss: () -> Unit
) {
    if (state is UpdateCheckResult.Idle) return

    AlertDialog(
        onDismissRequest = {
            if (state !is UpdateCheckResult.Downloading) onDismiss()
        },
        icon = {
            if (state is UpdateCheckResult.Checking || state is UpdateCheckResult.Downloading) {
                CircularProgressIndicator(modifier = Modifier.size(24.dp), strokeWidth = 2.5.dp)
            } else {
                Icon(
                    imageVector = Icons.Rounded.SystemUpdate,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary
                )
            }
        },
        title = {
            val title = when (state) {
                UpdateCheckResult.Checking -> "Checking GitHub Releases"
                is UpdateCheckResult.UpdateAvailable -> "Update v${state.latestVersion} Available"
                is UpdateCheckResult.Downloading -> "Downloading v${state.latestVersion}"
                is UpdateCheckResult.ReadyToInstall -> "Ready to Install v${state.latestVersion}"
                is UpdateCheckResult.UpToDate -> "You're Up to Date"
                is UpdateCheckResult.NotConfigured -> "Connect GitHub Releases"
                is UpdateCheckResult.Error -> "Update Notice"
                UpdateCheckResult.Idle -> ""
            }
            Text(title, style = MaterialTheme.typography.headlineSmall)
        },
        text = {
            when (state) {
                UpdateCheckResult.Checking -> Text("Querying GitHub Releases securely over HTTPS…")
                is UpdateCheckResult.UpdateAvailable -> Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "Installed: v${state.currentVersion}  →  Latest: v${state.latestVersion}",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.primary
                    )
                    if (state.apkSizeBytes != null && state.apkSizeBytes > 0L) {
                        val mb = state.apkSizeBytes / (1024f * 1024f)
                        Text(
                            text = "Signed APK: %.1f MB".format(mb),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Text(state.releaseNotes, style = MaterialTheme.typography.bodySmall)
                }
                is UpdateCheckResult.Downloading -> Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    val pct = (state.progress * 100).toInt().coerceIn(0, 100)
                    androidx.compose.material3.LinearProgressIndicator(
                        progress = { state.progress.coerceIn(0f, 1f) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(8.dp)
                            .clip(RoundedCornerShape(50))
                    )
                    Text(
                        text = "$pct% downloaded • Verifying package integrity automatically…",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                is UpdateCheckResult.ReadyToInstall -> Text(
                    "Package verified against your app ID and version. Tap Install Update to upgrade cleanly over your installed version (requires matching signing key)."
                )
                is UpdateCheckResult.UpToDate -> Text(state.checkedAtLabel)
                is UpdateCheckResult.NotConfigured -> Text(state.message)
                is UpdateCheckResult.Error -> Text(state.message)
                UpdateCheckResult.Idle -> Unit
            }
        },
        confirmButton = {
            when (state) {
                is UpdateCheckResult.UpdateAvailable -> {
                    if (state.apkDownloadUrl != null) {
                        Button(
                            onClick = { onDownloadApk(state) },
                            modifier = Modifier.testTag("download_install_apk_button")
                        ) {
                            Text("Download & Install")
                        }
                    } else {
                        Button(
                            onClick = {
                                onOpenRelease(state.releaseUrl)
                                onDismiss()
                            },
                            modifier = Modifier.testTag("open_release_button")
                        ) {
                            Text("View Release")
                        }
                    }
                }
                is UpdateCheckResult.ReadyToInstall -> {
                    Button(
                        onClick = { onInstallApk(state.apkFile) },
                        modifier = Modifier.testTag("install_apk_now_button")
                    ) {
                        Text("Install Update")
                    }
                }
                is UpdateCheckResult.Downloading -> Unit
                else -> TextButton(onClick = onDismiss) { Text("OK") }
            }
        },
        dismissButton = {
            when (state) {
                is UpdateCheckResult.UpdateAvailable -> {
                    TextButton(onClick = {
                        onOpenRelease(state.releaseUrl)
                    }) {
                        Text("GitHub Page")
                    }
                }
                is UpdateCheckResult.ReadyToInstall -> {
                    TextButton(onClick = onDismiss) { Text("Later") }
                }
                else -> Unit
            }
        }
    )
}
