package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Cookie
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.Gavel
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.OpenInNew
import androidx.compose.material.icons.rounded.PrivacyTip
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.model.AppLanguage
import com.example.data.repository.ReleaseHistoryItem
import com.example.ui.i18n.LocalAppStrings

enum class LegalDocType {
    PRIVACY_POLICY,
    TERMS_OF_SERVICE,
    OPEN_SOURCE_TERMS
}

@Composable
fun LegalDocumentDialog(
    docType: LegalDocType,
    onDismiss: () -> Unit
) {
    val s = LocalAppStrings.current
    val isHi = s.language == AppLanguage.HINDI || s.language == AppLanguage.SANSKRIT || s.language == AppLanguage.MARATHI

    val (title, icon, sections) = when (docType) {
        LegalDocType.PRIVACY_POLICY -> Triple(
            s.privacyPolicyLabel,
            Icons.Rounded.PrivacyTip,
            if (isHi) PRIVACY_SECTIONS_HI else PRIVACY_SECTIONS_EN
        )
        LegalDocType.TERMS_OF_SERVICE -> Triple(
            s.termsOfServiceLabel,
            Icons.Rounded.Gavel,
            if (isHi) TERMS_SECTIONS_HI else TERMS_SECTIONS_EN
        )
        LegalDocType.OPEN_SOURCE_TERMS -> Triple(
            s.openSourceTermsLabel,
            Icons.Rounded.Description,
            if (isHi) OSS_SECTIONS_HI else OSS_SECTIONS_EN
        )
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        icon = { Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary) },
        title = { Text(title, style = MaterialTheme.typography.headlineSmall) },
        text = {
            LazyColumn(
                modifier = Modifier.heightIn(max = 360.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(sections) { (heading, body) ->
                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(heading, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                        Text(body, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
        },
        confirmButton = {
            Button(onClick = onDismiss, modifier = Modifier.testTag("legal_dialog_close")) {
                Text(s.close)
            }
        }
    )
}

@Composable
fun GdprConsentDialog(
    onAcceptAll: () -> Unit,
    onEssentialOnly: () -> Unit,
    onOpenPrivacyPolicy: () -> Unit,
    dismissible: Boolean = false,
    onDismiss: () -> Unit = {}
) {
    val s = LocalAppStrings.current
    AlertDialog(
        onDismissRequest = { if (dismissible) onDismiss() },
        icon = { Icon(Icons.Rounded.Cookie, contentDescription = null, tint = MaterialTheme.colorScheme.primary) },
        title = { Text(s.consentTitle, style = MaterialTheme.typography.headlineSmall) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = s.consentBody,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text("• Essential local storage (DataStore): Always active", style = MaterialTheme.typography.labelSmall)
                        Text("• Analytics / tracking pixels: None used", style = MaterialTheme.typography.labelSmall)
                        Text("• Third-party ad banners (Adsterra): Optional", style = MaterialTheme.typography.labelSmall)
                    }
                }
                TextButton(onClick = onOpenPrivacyPolicy) {
                    Text(s.privacyPolicyLabel)
                }
            }
        },
        confirmButton = {
            Button(
                onClick = onAcceptAll,
                modifier = Modifier.testTag("gdpr_accept_all_button")
            ) {
                Text(s.acceptAll)
            }
        },
        dismissButton = {
            OutlinedButton(
                onClick = onEssentialOnly,
                modifier = Modifier.testTag("gdpr_essential_only_button")
            ) {
                Text(s.essentialOnly)
            }
        }
    )
}

@Composable
fun WhatsNewChangelogDialog(
    releases: List<ReleaseHistoryItem>,
    loading: Boolean,
    onOpenUrl: (String) -> Unit,
    onDismiss: () -> Unit
) {
    val s = LocalAppStrings.current
    AlertDialog(
        onDismissRequest = onDismiss,
        icon = { Icon(Icons.Rounded.History, contentDescription = null, tint = MaterialTheme.colorScheme.primary) },
        title = { Text(s.whatsNew, style = MaterialTheme.typography.headlineSmall) },
        text = {
            if (loading) {
                Text("Loading GitHub release history…", style = MaterialTheme.typography.bodyMedium)
            } else if (releases.isEmpty()) {
                Text(
                    "No release history loaded right now. Check your internet connection or visit GitHub Releases.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            } else {
                LazyColumn(
                    modifier = Modifier.heightIn(max = 360.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(releases, key = { it.tag }) { item ->
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(item.title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                                    Text(item.publishedDate, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                                }
                                Text(item.notes, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                TextButton(onClick = { onOpenUrl(item.url) }) {
                                    Icon(Icons.Rounded.OpenInNew, contentDescription = null)
                                    Text(" GitHub")
                                }
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(onClick = onDismiss) { Text(s.close) }
        }
    )
}

private val PRIVACY_SECTIONS_EN = listOf(
    "1. Information We Store" to "Surya Panchang stores your city, language, theme, Rashi, birth Nakshatra, bookmarked muhurats, vrat diary, jaap count, and reminder preferences locally on your device using Android DataStore.",
    "2. Optional Cloud Sync" to "Signing in with Google is entirely optional. If enabled, your preferences and saved bookmarks are stored privately inside your per-user Firebase Firestore profile. No contacts, SMS, call logs, or media files are ever accessed.",
    "3. Location & Notifications" to "Coarse location (ACCESS_COARSE_LOCATION) is requested only when you tap GPS Detect to pick the nearest Vedic city for sunrise/sunset math. Precise background location is never used. Notifications require explicit Android 13+ permission.",
    "4. Sponsored Banners & Consent (GDPR / CCPA)" to "When ads are enabled and consented, clearly labeled 320×50 HTTPS banners are served via Adsterra inside a sandboxed WebView without JavaScript bridges or local file access. You may withdraw consent or disable all ads anytime in Settings → Ads & Consent.",
    "5. External Links & Video Streams" to "Official temple YouTube Live Darshan embeds use privacy-enhanced youtube-nocookie.com URLs loaded only after you tap Play. Release updates open GitHub over HTTPS in your system browser (no REQUEST_INSTALL_PACKAGES).",
    "6. Data Retention & Deletion" to "You can delete all synced cloud records and sign out anytime from Settings → Delete Account & Synced Data, or clear local data via Android app settings. Effective date: 2026."
)

private val PRIVACY_SECTIONS_HI = listOf(
    "1. एकत्र की जाने वाली जानकारी" to "सूर्य पंचांग आपका शहर, भाषा, थीम, राशि, जन्म नक्षत्र, सहेजे गए मुहूर्त, व्रत डायरी, जप गणना और रिमाइंडर सेटिंग्स स्थानीय रूप से आपके डिवाइस में (Android DataStore) सहेजता है।",
    "2. वैकल्पिक क्लाउड सिंक" to "Google साइन-इन पूरी तरह वैकल्पिक है। साइन-इन करने पर आपका डेटा निजी Firebase Firestore प्रोफ़ाइल में सुरक्षित रहता है। हम संपर्क, SMS या फ़ोटो कभी नहीं पढ़ते।",
    "3. स्थान एवं सूचनाएं" to "सामान्य स्थान (Coarse Location) केवल आपके द्वारा GPS बटन दबाने पर सूर्योदय/सूर्यास्त गणना हेतु मांगा जाता है। बैकग्राउंड या सटीक GPS उपयोग नहीं होता।",
    "4. विज्ञापन एवं GDPR/कुकी सहमति" to "आपकी सहमति पर Adsterra के सुरक्षित 320×50 बैनर सैंडबॉक्स्ड HTTPS WebView में दिखाए जाते हैं। आप सेटिंग्स → विज्ञापन एवं सहमति में किसी भी समय विज्ञापन बंद कर सकते हैं।",
    "5. बाहरी लिंक एवं YouTube लाइव" to "लाइव दर्शन केवल आपके क्लिक करने पर youtube-nocookie.com से लोड होता है। ऐप अपडेट ब्राउज़र में GitHub से खुलते हैं।",
    "6. डेटा हटाना" to "आप सेटिंग्स से कभी भी अपना संपूर्ण क्लाउड डेटा और खाता स्थायी रूप से हटा सकते हैं।"
)

private val TERMS_SECTIONS_EN = listOf(
    "1. Acceptance of Terms" to "By installing or using Surya Panchang, you agree to these Terms of Service and our Privacy Policy.",
    "2. Panchang & Astrological Disclaimer" to "Daily Tithi, Nakshatra, Muhurat, Kundali, Gun Milan, and Rashifal values are calculated astronomically for cultural, educational, and devotional guidance. For major life decisions or rituals, consult a qualified Acharya/pandit.",
    "3. External Services & Content" to "Live temple broadcasts, GitHub Releases, and optional sponsored ads are provided by independent third parties. Surya Panchang is not affiliated with any temple trust, YouTube channel, or advertiser.",
    "4. Acceptable Use" to "Do not reverse-engineer, redistribute modified malware copies, or abuse third-party APIs or ad services accessed through the app.",
    "5. Limitation of Liability" to "The app is provided \"as is\" without warranties of uninterrupted availability. The developers are not liable for decisions made solely on astrological interpretations."
)

private val TERMS_SECTIONS_HI = listOf(
    "1. शर्तों की स्वीकृति" to "सूर्य पंचांग का उपयोग करके आप इन सेवा शर्तों और गोपनीयता नीति से सहमत होते हैं।",
    "2. पंचांग एवं ज्योतिष अस्वीकरण" to "तिथि, नक्षत्र, मुहूर्त, कुंडली, गुण मिलान और राशिफल खगोलीय गणनाओं पर आधारित सांस्कृतिक व धार्मिक मार्गदर्शन हेतु हैं। महत्वपूर्ण कार्यों हेतु योग्य पंडित/आचार्य से परामर्श लें।",
    "3. तृतीय-पक्ष सेवाएं" to "लाइव दर्शन, GitHub रिलीज़ और प्रायोजित बैनर बाहरी प्रदाताओं द्वारा संचालित हैं।",
    "4. दायित्व सीमा" to "यह ऐप 'जैसा है' के आधार पर प्रदान किया जाता है।"
)

private val OSS_SECTIONS_EN = listOf(
    "App Source & Distribution" to "Surya Panchang releases are built transparently via GitHub Actions from repository: amit503591-ui/Daily-panchang-Calendar. Signed APKs and Play App Bundles are published directly to GitHub Releases.",
    "AndroidX & Jetpack Compose (Apache 2.0)" to "Copyright © Google LLC. Core UI toolkit, Material 3 components, DataStore, Lifecycle, and AppCompat libraries licensed under the Apache License, Version 2.0.",
    "Kotlin & kotlinx.coroutines (Apache 2.0)" to "Copyright © JetBrains s.r.o. Programming language runtime and asynchronous coroutine libraries licensed under Apache 2.0.",
    "OkHttp (Apache 2.0)" to "Copyright © Square, Inc. HTTPS client used exclusively for GitHub Releases update and changelog checks.",
    "Firebase Android SDK & Play Services" to "Copyright © Google LLC. Optional Google Sign-In via Credential Manager and per-user Cloud Firestore sync.",
    "Open Source License Notice" to "Full Apache 2.0 license text is available at https://www.apache.org/licenses/LICENSE-2.0. Temple descriptions are original summaries compiled for pilgrim reference."
)

private val OSS_SECTIONS_HI = listOf(
    "ऐप स्रोत एवं वितरण" to "सूर्य पंचांग की रिलीज़ GitHub Actions द्वारा amit503591-ui/Daily-panchang-Calendar से तैयार की जाती हैं।",
    "AndroidX एवं Jetpack Compose (Apache 2.0)" to "Copyright © Google LLC — UI, Material 3, DataStore एवं Lifecycle पुस्तकालय Apache 2.0 लाइसेंस के अंतर्गत।",
    "Kotlin एवं Coroutines (Apache 2.0)" to "Copyright © JetBrains s.r.o. — Apache 2.0 लाइसेंस।",
    "OkHttp (Apache 2.0)" to "Copyright © Square, Inc. — सुरक्षित HTTPS अपडेट जांच हेतु।",
    "Firebase Android SDK" to "वैकल्पिक Google साइन-इन और निजी Firestore सिंक हेतु।",
    "लाइसेंस सूचना" to "पूर्ण Apache 2.0 लाइसेंस https://www.apache.org/licenses/LICENSE-2.0 पर उपलब्ध है।"
)
