package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccountBalance
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Fill
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.SacredTemple

/**
 * Interactive stylized pilgrimage map of India plotting sacred temple coordinates
 * with tappable pins and an instant preview card.
 */
@Composable
fun TempleMapCard(
    temples: List<SacredTemple>,
    favoriteIds: Set<String>,
    onOpenTemple: (SacredTemple) -> Unit
) {
    var focused by remember(temples) { mutableStateOf(temples.firstOrNull()) }
    val landFill = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.55f)
    val landStroke = MaterialTheme.colorScheme.primary.copy(alpha = 0.45f)
    val gridColor = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f)

    // India bounding box for lat/lon projection
    val minLat = 7.5
    val maxLat = 34.5
    val minLon = 67.5
    val maxLon = 92.5

    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Surface(
            shape = RoundedCornerShape(20.dp),
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
            modifier = Modifier.fillMaxWidth()
        ) {
            BoxWithConstraints(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(320.dp)
                    .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f))
            ) {
                val mapW = maxWidth
                val mapH = maxHeight

                Canvas(modifier = Modifier.fillMaxSize()) {
                    val w = size.width
                    val h = size.height
                    // Subtle latitude/longitude grid lines
                    for (i in 1..4) {
                        drawLine(gridColor, Offset(0f, h * i / 5f), Offset(w, h * i / 5f), 1.5f)
                        drawLine(gridColor, Offset(w * i / 5f, 0f), Offset(w * i / 5f, h), 1.5f)
                    }
                    // Stylized India silhouette polygon
                    fun px(lat: Double, lon: Double): Offset {
                        val x = ((lon - minLon) / (maxLon - minLon)).toFloat().coerceIn(0.05f, 0.95f) * w
                        val y = (1f - ((lat - minLat) / (maxLat - minLat)).toFloat().coerceIn(0.05f, 0.95f)) * h
                        return Offset(x, y)
                    }
                    val silhouette = listOf(
                        33.2 to 74.5, 31.8 to 78.2, 29.0 to 80.5, 27.2 to 85.0, 26.8 to 89.0,
                        22.8 to 88.8, 19.6 to 86.2, 16.0 to 81.2, 13.0 to 80.4, 8.2 to 77.6,
                        10.2 to 76.2, 14.5 to 74.2, 19.1 to 72.8, 20.6 to 70.0, 23.0 to 69.2,
                        26.5 to 70.2, 30.2 to 73.6
                    )
                    val path = Path().apply {
                        silhouette.forEachIndexed { idx, (lat, lon) ->
                            val pt = px(lat, lon)
                            if (idx == 0) moveTo(pt.x, pt.y) else lineTo(pt.x, pt.y)
                        }
                        close()
                    }
                    drawPath(path, landFill, style = Fill)
                    drawPath(path, landStroke, style = Stroke(width = 3f))
                }

                // Tappable temple pins
                temples.forEach { temple ->
                    val xFrac = ((temple.longitude - minLon) / (maxLon - minLon)).toFloat().coerceIn(0.08f, 0.92f)
                    val yFrac = (1f - ((temple.latitude - minLat) / (maxLat - minLat)).toFloat().coerceIn(0.08f, 0.92f))
                    val isSelected = focused?.id == temple.id
                    val isFav = temple.id in favoriteIds

                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier
                            .offset(
                                x = (mapW * xFrac) - 24.dp,
                                y = (mapH * yFrac) - 24.dp
                            )
                            .clickable { focused = temple }
                    ) {
                        Box(
                            modifier = Modifier
                                .size(if (isSelected) 34.dp else 26.dp)
                                .clip(CircleShape)
                                .background(
                                    when {
                                        isSelected -> MaterialTheme.colorScheme.primary
                                        isFav -> Color(0xFFD94A5A)
                                        else -> MaterialTheme.colorScheme.secondary
                                    }
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = if (isFav) Icons.Rounded.Favorite else Icons.Rounded.AccountBalance,
                                contentDescription = temple.name,
                                tint = Color.White,
                                modifier = Modifier.size(if (isSelected) 18.dp else 14.dp)
                            )
                        }
                        if (isSelected) {
                            Surface(
                                shape = RoundedCornerShape(6.dp),
                                color = MaterialTheme.colorScheme.surface.copy(alpha = 0.92f),
                                border = BorderStroke(0.5.dp, MaterialTheme.colorScheme.outlineVariant)
                            ) {
                                Text(
                                    text = temple.city.substringBefore(" "),
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 4.dp, vertical = 1.dp)
                                )
                            }
                        }
                    }
                }
            }
        }

        focused?.let { temple ->
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.4f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onOpenTemple(temple) }
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(temple.name, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                        Text("${temple.city}, ${temple.state} • ${temple.category}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    Text("Details →", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.SemiBold)
                }
            }
        }
    }
}
