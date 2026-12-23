package com.example.ui.screens

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Event
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.NotificationsPaused
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import com.example.data.calc.VedicExtrasCalculator
import com.example.data.model.AppLanguage
import com.example.data.model.CityLocation
import com.example.ui.components.SectionHeader
import com.example.ui.i18n.LocalAppStrings
import com.example.ui.share.NativeCalendarHelper
import java.time.LocalDate

@Composable
fun BackupAndAlertsScreen(
    city: CityLocation,
    quietHoursEnabled: Boolean,
    quietStartHour: Int,
    quietEndHour: Int,
    eveAlertEnabled: Boolean,
    paranaAlertEnabled: Boolean,
    onUpdateSmartAlerts: (quietEnabled: Boolean, startHr: Int, endHr: Int, eve: Boolean, parana: Boolean) -> Unit,
    onExportEncrypted: (Uri, String) -> Unit,
    onImportEncrypted: (Uri, String) -> Unit
) {
    val context = LocalContext.current
    val s = LocalAppStrings.current
    val isHi = s.language == AppLanguage.HINDI || s.language == AppLanguage.SANSKRIT || s.language == AppLanguage.MARATHI

    var password by remember { mutableStateOf("") }
    var pwdError by remember { mutableStateOf<String?>(null) }

    val exportLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/json")
    ) { uri ->
        if (uri != null) {
            onExportEncrypted(uri, password)
            password = ""
        }
    }

    val importLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            onImportEncrypted(uri, password)
            password = ""
        }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            SectionHeader(
                title = if (isHi) "एन्क्रिप्टेड बैकअप व स्मार्ट व्रत अलर्ट" else "Encrypted Backup & Smart Alerts",
                subtitle = if (isHi) "AES-GCM पासवर्ड सुरक्षा, शांत समय व पारण स्मरण-पत्र" else "AES-GCM password backup, quiet hours & Ekadashi Parana alerts"
            )
        }

        item {
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(Icons.Rounded.Security, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                        Text(if (isHi) "AES-GCM एन्क्रिप्टेड बैकअप" else "AES-GCM Encrypted Backup", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    }
                    Text(
                        if (isHi) "परिवार की जन्म तिथि, पितृ तिथि व साधना लॉग सुरक्षित रखने के लिए पासवर्ड सेट करें। पासवर्ड कहीं भी सहेजा नहीं जाता।"
                        else "Protect family birth charts, Pitru dates & Sadhana logs with a password before saving to Drive or email. Your password is never stored.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    OutlinedTextField(
                        value = password,
                        onValueChange = {
                            password = it
                            pwdError = null
                        },
                        label = { Text(if (isHi) "बैकअप पासवर्ड (न्यूनतम 6 अक्षर)" else "Backup Password (min 6 chars)") },
                        visualTransformation = PasswordVisualTransformation(),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth().testTag("enc_backup_password")
                    )
                    pwdError?.let { Text(it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall) }

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                        Button(
                            onClick = {
                                if (password.length < 6) {
                                    pwdError = if (isHi) "कम से कम 6 अक्षरों का पासवर्ड लिखें।" else "Enter at least 6 characters."
                                } else {
                                    exportLauncher.launch("surya_panchang_encrypted_${LocalDate.now()}.suryaenc.json")
                                }
                            },
                            modifier = Modifier.weight(1f).testTag("enc_export_btn")
                        ) {
                            Icon(Icons.Rounded.Lock, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text(if (isHi) "एन्क्रिप्ट करें" else "Export")
                        }
                        OutlinedButton(
                            onClick = {
                                if (password.isEmpty()) {
                                    pwdError = if (isHi) "डिक्रिप्ट करने हेतु पासवर्ड लिखें।" else "Enter the password used during export."
                                } else {
                                    importLauncher.launch(arrayOf("application/json", "*/*"))
                                }
                            },
                            modifier = Modifier.weight(1f).testTag("enc_import_btn")
                        ) {
                            Text(if (isHi) "पुनर्स्थापित करें" else "Decrypt & Restore")
                        }
                    }
                }
            }
        }

        item {
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(Icons.Rounded.NotificationsPaused, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                        Text(if (isHi) "स्मार्ट व्रत व शांत समय (Quiet Hours)" else "Smart Vrat & Quiet Hours", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(if (isHi) "शांत समय (रात्रि सूचना रोकें)" else "Quiet Hours", style = MaterialTheme.typography.titleSmall)
                            Text("${"%02d:00".format(quietStartHour)} – ${"%02d:00".format(quietEndHour)}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        Switch(
                            checked = quietHoursEnabled,
                            onCheckedChange = { onUpdateSmartAlerts(it, quietStartHour, quietEndHour, eveAlertEnabled, paranaAlertEnabled) }
                        )
                    }
                    if (quietHoursEnabled) {
                        Text(if (isHi) "प्रारंभ घंटा: $quietStartHour:00" else "Start hour: $quietStartHour:00", style = MaterialTheme.typography.labelSmall)
                        Slider(
                            value = quietStartHour.toFloat(),
                            onValueChange = { onUpdateSmartAlerts(true, it.toInt(), quietEndHour, eveAlertEnabled, paranaAlertEnabled) },
                            valueRange = 18f..23f,
                            steps = 4
                        )
                        Text(if (isHi) "समाप्ति घंटा: $quietEndHour:00" else "End hour: $quietEndHour:00", style = MaterialTheme.typography.labelSmall)
                        Slider(
                            value = quietEndHour.toFloat(),
                            onValueChange = { onUpdateSmartAlerts(true, quietStartHour, it.toInt(), eveAlertEnabled, paranaAlertEnabled) },
                            valueRange = 4f..9f,
                            steps = 4
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(if (isHi) "पूर्व संध्या अलर्ट (एकादशी/प्रदोष)" else "Evening-Before Vrat Alert", style = MaterialTheme.typography.titleSmall)
                            Text(if (isHi) "व्रत से एक शाम पूर्व तैयारी हेतु सूचना" else "Gentle reminder the evening before Ekadashi or Pradosh", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        Switch(
                            checked = eveAlertEnabled,
                            onCheckedChange = { onUpdateSmartAlerts(quietHoursEnabled, quietStartHour, quietEndHour, it, paranaAlertEnabled) }
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(if (isHi) "पारण (व्रत खोलने) समय सूचना" else "Parana Fast-Breaking Alert", style = MaterialTheme.typography.titleSmall)
                            Text(if (isHi) "द्वादशी प्रातः शुभ पारण अवधि में स्मरण" else "Morning reminder during auspicious Dwadashi Parana window", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        Switch(
                            checked = paranaAlertEnabled,
                            onCheckedChange = { onUpdateSmartAlerts(quietHoursEnabled, quietStartHour, quietEndHour, eveAlertEnabled, it) }
                        )
                    }

                    OutlinedButton(
                        onClick = {
                            val nextEk = VedicExtrasCalculator.findNextDateForTithi("Shukla", 11, null, LocalDate.now(), city).firstOrNull()
                            if (nextEk != null) {
                                NativeCalendarHelper.openInsertEvent(
                                    context = context,
                                    date = nextEk.date,
                                    title = "Shukla Ekadashi Vrat (${nextEk.lunarMonthName})",
                                    description = "Fasting & Hari Smaran • Sunrise ${nextEk.sunriseTime} • Nakshatra ${nextEk.nakshatraName}",
                                    location = city.name
                                )
                            }
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Rounded.Event, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(if (isHi) "अगली एकादशी डिवाइस कैलेंडर में जोड़ें" else "Add Next Ekadashi to Phone Calendar")
                    }
                }
            }
        }

        item { Spacer(Modifier.height(14.dp)) }
    }
}
