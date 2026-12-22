package com.example.ui.screens

import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.calc.VedicExtrasCalculator
import com.example.data.model.AppLanguage
import com.example.data.model.CityLocation
import com.example.data.model.DailyPanchang
import com.example.data.model.TempleCatalog
import com.example.ui.components.AdsterraBanner
import com.example.ui.components.SectionHeader
import com.example.ui.i18n.LocalAppStrings
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun CompassScreen(
    panchang: DailyPanchang,
    userCity: CityLocation
) {
    val context = LocalContext.current
    val s = LocalAppStrings.current
    val isHi = s.language == AppLanguage.HINDI || s.language == AppLanguage.SANSKRIT || s.language == AppLanguage.MARATHI

    var azimuthDeg by remember { mutableFloatStateOf(0f) }
    var hasSensor by remember { mutableStateOf(true) }
    val featuredTemples = remember { TempleCatalog.ALL.take(10) }
    var targetTemple by remember { mutableStateOf(featuredTemples.first()) }

    DisposableEffect(context) {
        val sm = context.getSystemService(Context.SENSOR_SERVICE) as SensorManager
        val accel = sm.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)
        val mag = sm.getDefaultSensor(Sensor.TYPE_MAGNETIC_FIELD)
        if (accel == null || mag == null) {
            hasSensor = false
            return@DisposableEffect onDispose {}
        }
        val gravity = FloatArray(3)
        val geomagnetic = FloatArray(3)
        var hasG = false
        var hasM = false
        val rMat = FloatArray(9)
        val orientation = FloatArray(3)

        val listener = object : SensorEventListener {
            override fun onSensorChanged(event: SensorEvent) {
                when (event.sensor.type) {
                    Sensor.TYPE_ACCELEROMETER -> {
                        System.arraycopy(event.values, 0, gravity, 0, 3)
                        hasG = true
                    }
                    Sensor.TYPE_MAGNETIC_FIELD -> {
                        System.arraycopy(event.values, 0, geomagnetic, 0, 3)
                        hasM = true
                    }
                }
                if (hasG && hasM && SensorManager.getRotationMatrix(rMat, null, gravity, geomagnetic)) {
                    SensorManager.getOrientation(rMat, orientation)
                    val deg = ((Math.toDegrees(orientation[0].toDouble()) + 360.0) % 360.0).toFloat()
                    azimuthDeg = azimuthDeg * 0.8f + deg * 0.2f
                }
            }
            override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) = Unit
        }
        sm.registerListener(listener, accel, SensorManager.SENSOR_DELAY_UI)
        sm.registerListener(listener, mag, SensorManager.SENSOR_DELAY_UI)
        onDispose { sm.unregisterListener(listener) }
    }

    val shool = remember(panchang.date) { VedicExtrasCalculator.dishaShoolFor(panchang.date.dayOfWeek) }
    val templeBearing = remember(userCity, targetTemple) {
        bearingDegrees(userCity.latitude, userCity.longitude, targetTemple.latitude, targetTemple.longitude)
    }
    val cardinalLabel = when (((azimuthDeg + 22.5f) % 360f).toInt() / 45) {
        0 -> if (isHi) "उत्तर (N)" else "North (N)"
        1 -> if (isHi) "ईशान (NE)" else "Ishan (NE)"
        2 -> if (isHi) "पूर्व (E)" else "East (E)"
        3 -> if (isHi) "अग्नि (SE)" else "Agni (SE)"
        4 -> if (isHi) "दक्षिण (S)" else "South (S)"
        5 -> if (isHi) "नैऋत्य (SW)" else "Nairutya (SW)"
        6 -> if (isHi) "पश्चिम (W)" else "West (W)"
        else -> if (isHi) "वायव्य (NW)" else "Vayavya (NW)"
    }

    val primaryColor = MaterialTheme.colorScheme.primary
    val secondaryColor = MaterialTheme.colorScheme.secondary
    val tertiaryColor = MaterialTheme.colorScheme.tertiary
    val outlineColor = MaterialTheme.colorScheme.outlineVariant

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            SectionHeader(
                title = if (isHi) "वास्तु एवं दिशाशूल कम्पास" else "Vastu & Disha Shool Compass",
                subtitle = if (hasSensor) {
                    if (isHi) "फ़ोन को समतल रखकर दिशा देखें" else "Hold your device flat to align with magnetic North"
                } else {
                    if (isHi) "इस डिवाइस में मैग्नेटोमीटर सेंसर नहीं मिला" else "No magnetometer sensor detected — showing bearing angles"
                }
            )
            Surface(
                shape = RoundedCornerShape(22.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = "${azimuthDeg.toInt()}° • $cardinalLabel",
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )

                    Box(
                        modifier = Modifier
                            .fillMaxWidth(0.76f)
                            .aspectRatio(1f),
                        contentAlignment = Alignment.Center
                    ) {
                        Canvas(modifier = Modifier.fillMaxSize()) {
                            val r = size.minDimension / 2f - 8.dp.toPx()
                            val c = Offset(size.width / 2f, size.height / 2f)
                            drawCircle(color = outlineColor, radius = r, center = c, style = Stroke(3.dp.toPx()))
                            drawCircle(color = outlineColor.copy(alpha = 0.4f), radius = r * 0.72f, center = c, style = Stroke(1.5.dp.toPx()))

                            rotate(degrees = -azimuthDeg, pivot = c) {
                                // North pointer
                                drawLine(
                                    color = primaryColor,
                                    start = c,
                                    end = Offset(c.x, c.y - r * 0.85f),
                                    strokeWidth = 6.dp.toPx(),
                                    cap = StrokeCap.Round
                                )
                                // South tail
                                drawLine(
                                    color = outlineColor,
                                    start = c,
                                    end = Offset(c.x, c.y + r * 0.70f),
                                    strokeWidth = 4.dp.toPx(),
                                    cap = StrokeCap.Round
                                )
                                // East (Puja / Sunrise) indicator
                                drawCircle(color = secondaryColor, radius = 7.dp.toPx(), center = Offset(c.x + r * 0.90f, c.y))
                                // Ishan (NE) auspicious prayer corner
                                val ishan = r * 0.64f
                                drawCircle(color = tertiaryColor, radius = 7.dp.toPx(), center = Offset(c.x + ishan, c.y - ishan))
                            }

                            // Target temple direction indicator
                            rotate(degrees = (templeBearing - azimuthDeg).toFloat(), pivot = c) {
                                drawLine(
                                    color = tertiaryColor,
                                    start = c,
                                    end = Offset(c.x, c.y - r * 0.65f),
                                    strokeWidth = 3.dp.toPx(),
                                    cap = StrokeCap.Round
                                )
                            }
                            drawCircle(color = primaryColor, radius = 6.dp.toPx(), center = c)
                        }
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        Text("● North", style = MaterialTheme.typography.labelSmall, color = primaryColor)
                        Text("● East (Surya)", style = MaterialTheme.typography.labelSmall, color = secondaryColor)
                        Text("● Temple / Ishan", style = MaterialTheme.typography.labelSmall, color = tertiaryColor)
                    }
                }
            }
        }

        item {
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.55f),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = if (isHi) "आज का दिशाशूल: ${shool.directionHi}" else "Today's Disha Shool: ${shool.direction}",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = if (isHi) "उपाय: ${shool.remedyHi}" else "Remedy: ${shool.remedy}",
                        style = MaterialTheme.typography.bodySmall
                    )
                    Text(
                        text = if (isHi) "शुभ दिशाएँ: ${shool.safeWindows}" else "Favorable directions: ${shool.safeWindows}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }
        }

        item {
            SectionHeader(
                title = if (isHi) "पावन मंदिर दिशा (${userCity.name} से)" else "Bearing to Sacred Temple (from ${userCity.name})",
                subtitle = "${targetTemple.name}: ${templeBearing.toInt()}°"
            )
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(featuredTemples, key = { it.id }) { t ->
                    FilterChip(
                        selected = t.id == targetTemple.id,
                        onClick = { targetTemple = t },
                        label = { Text(t.name) }
                    )
                }
            }
        }

        item { AdsterraBanner(placementTag = "compass_bottom") }
        item { Spacer(Modifier.height(14.dp)) }
    }
}

private fun bearingDegrees(lat1: Double, lon1: Double, lat2: Double, lon2: Double): Double {
    val phi1 = Math.toRadians(lat1)
    val phi2 = Math.toRadians(lat2)
    val dLon = Math.toRadians(lon2 - lon1)
    val y = sin(dLon) * cos(phi2)
    val x = cos(phi1) * sin(phi2) - sin(phi1) * cos(phi2) * cos(dLon)
    return (Math.toDegrees(atan2(y, x)) + 360.0) % 360.0
}
