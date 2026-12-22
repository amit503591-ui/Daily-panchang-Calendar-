# Surya Panchang

An offline-first Hindu Panchang and devotional Android app built with **Kotlin**, **Jetpack Compose**, and **Material 3**.

No sign-in or cloud account is required — all preferences, saved muhurats, family profiles, temple visit logs, jaap progress, and scripture reading plans stay privately on your device.

---

## Features

### Daily Panchang & Calendar
- **Five Panchang Limbs**: Tithi, Nakshatra (with Pada), Yoga, Karana, and Vara with Sunrise, Sunset, Moonrise, Vikram/Shaka Samvat, Ritu, and Ayana.
- **Customizable Today Screen**: Reorder key Today cards up or down from Settings and switch between standard and **Devanagari numerals (`१२३`)**.
- **Live Choghadiya, Hora & Gowri**: Real-time active slot countdowns, full 24-hour planetary Hora, and South Indian Gowri Panchangam.
- **Disha Shool & Special Alerts**: Travel direction guidance, remedies, Panchak/Bhadra/Gand Mool/Siddha Yoga alerts, daily Gita/Subhashitam quote with audio playback, and personalized **Tarabala & Chandrabala**.
- **Monthly Hindu Calendar**: Full month Tithi grid, festival list, Vrat Vidhi & Puja Samagri details, and **`.ics` yearly festival export** for your phone calendar.
- **Shareable Panchang Card**: Generate and share a daily summary card directly to WhatsApp and family groups.

### Scriptures & Devotion
- **Ramayan Reading Plan**: All 7 Kandas (30 structured sections) divided cleanly into **1, 7, 9, or 30 day** reading schedules with progress tracking, mark-as-read toggles, adjustable font size, Focus Mode (hides banners), TTS listening, and bell/shankh chimes.
- **Sunderkand Reading Plan**: 12 curated sections divisible into **1, 7, 9, or 30 day** reading plans with the same distraction-free reader.
- **Devotional Library & Jaap Mala**: Aarti, Chalisa, and Kathas with a 108-bead haptic counter, Sankalpa goal targets, daily streak tracking, and auto-shankh chime on completing a mala.

### Jyotish & Utilities
- **Daily Rashifal**: Lunar transit predictions for all 12 Vedic signs with daily notification support.
- **Janam Kundali & Gun Milan**: Both **North Indian diamond** and **South Indian 4×4 fixed-sign** charts, **Vimshottari Mahadasha timeline**, Mangal Dosha note, family-profile quick fill, and 36-point Ashta Koota matching.
- **Grahan, Sutak & Planetary Transits**: Upcoming 2026–2028 Solar/Lunar eclipses with Sutak timings, Ekadashi Parana windows, and major planetary Gochar events.
- **Vastu & Temple Compass**: Live sensor-based magnetometer dial highlighting North, East, Ishan cone, today's Disha Shool direction, and bearing to major shrines.
- **Baby Naming (Naamkaran)**: Calculates Janma Nakshatra, Pada, auspicious syllable (Akshara), and suggested boy/girl names from birth details.
- **Family Profiles**: Save multiple local birth profiles to switch Rashi, Tarabala, and Kundali in one tap.

### Temples & Global Search
- **121 Sacred Temples Directory**: Search, sort by distance, filter by category/favorites/visited, view on an interactive India map, check daily Aarti timings, copy darshan etiquette checklists, and manage trip packing lists.
- **Pilgrimage Visit Journal**: Log darshan dates, prasadam/prayer notes, and attach photos privately via the zero-permission Android Photo Picker, with an overall visited progress badge.
- **Live Temple Darshan**: On-demand embedded YouTube live streams from official temple channels plus direct external fallback links.
- **Global Search**: Instant search across temples, Ramayan, Sunderkand, Aarti/Chalisa/Kathas, and monthly festivals.

### Home-Screen Widgets & Smart Reminders
- **4 Home-Screen Widgets**:
  - Daily Panchang (Tithi, Nakshatra, Abhijit Muhurat, Rahu Kaal)
  - Active Choghadiya/Hora slot countdown
  - Upcoming Festival Countdown
  - Quick-tap `+1` Jaap Mala counter
- **Smart Alerts & Notifications**: Daily morning Tithi/Rashifal notifications plus toggles for Ekadashi, Pradosh, Purnima, Amavasya, Rahu Kaal (10 min prior), Abhijit Muhurat start, Ekadashi Parana, Sankashti Moonrise, and custom local reminders.

### Localization, Themes & Privacy
- **8 Languages**: English, Hindi (`हिन्दी`), Sanskrit (`संस्कृतम्`), Marathi (`मराठी`), Gujarati (`ગુજરાતી`), Tamil (`தமிழ்`), Telugu (`తెలుగు`), and Bengali (`বাংলা`).
- **Themes**: Light mode default with Light/Dark/System modes and 6 curated color palettes.
- **Privacy & Ad Controls**:
  - Offline local storage via Android **DataStore** (no account, no cloud sync).
  - **Local JSON Backup & Restore** using zero-permission Android Storage Access Framework (SAF).
  - In-app **Privacy Policy**, **Terms of Service**, **Open Source Terms**, **GDPR/Cookie Consent** dialog, and a one-tap **Ads toggle** in Settings to disable sponsored banners anytime.
  - Strictly HTTPS-only networking and zero broad storage permissions.

---

## Tech Stack

- **Language**: Kotlin
- **UI**: Jetpack Compose + Material Design 3 (edge-to-edge)
- **Architecture**: MVVM (`ViewModel` + `StateFlow` + `collectAsStateWithLifecycle`)
- **Storage**: AndroidX DataStore Preferences (local JSON serialization)
- **Widgets & Alerts**: `AppWidgetProvider`, `AlarmManager` / `BroadcastReceiver`, Notification Channels
- **Media & Sensors**: `SensorManager` (magnetometer + accelerometer), `TextToSpeech`, `AudioTrack` synthesized temple bell & shankh, Android Photo Picker (`PickVisualMedia`)
- **Tests**: Local JVM + Robolectric (`:app:testDebugUnitTest`)
- **SDK**: `minSdk 24` · `compileSdk 37` · `targetSdk 37` · Java 11 bytecode (JDK 21 toolchain)

---

## Project Structure

```text
app/src/main/java/com/example/
├── MainActivity.kt               # Navigation shell, edge-to-edge Scaffold & consent gate
├── data/
│   ├── calc/                     # Panchang, Rashifal, Kundali, Grahan, Naamkaran & extras engines
│   ├── location/                 # Offline Indian city catalog & coarse GPS resolver
│   ├── model/                    # Domain models, Ramayan/Sunderkand, Devotional & Temple catalogs
│   └── repository/               # DataStore persistence, JSON backup/restore & GitHub update checker
├── notifications/                # Daily Rashifal, custom reminder & boot reschedule receivers
├── ui/
│   ├── audio/                    # Temple bell, shankh chime & TTS chanting helper
│   ├── components/               # Sandboxed Adsterra banner, YouTube player, maps, charts & dialogs
│   ├── i18n/                     # 8-language strings, term localizer & Devanagari numeral formatter
│   ├── screens/                  # All feature screens (Today, Temples, Muhurat, Explore, Ramayan, etc.)
│   ├── share/                    # Shareable Panchang image card & .ics calendar exporter
│   ├── theme/                    # Light/Dark themes & 6 sacred color palettes
│   └── viewmodel/                # PanchangViewModel state management
└── widget/                       # 4 home-screen AppWidgetProviders
```

---

## Building & Testing Locally

**Prerequisites**: JDK 21 and Android SDK (API 37).

```bash
# Run local JVM & Robolectric unit tests
./gradlew :app:testDebugUnitTest

# Build a debug APK
./gradlew :app:assembleDebug
```

---

## Automated Signed Releases (GitHub Actions)

Two workflows are included under `.github/workflows/`:

1. **`release.yml` (`Build & Publish Signed APK Release`)**
   - Triggers on pushes to `main`/`master`, `v*` tags, or manual dispatch.
   - Reuses persistent signing secrets (`KEYSTORE_BASE64`, `STORE_PASSWORD`, `KEY_PASSWORD`) if present.
   - If secrets are missing, automatically generates a 2048-bit RSA PKCS12 keystore (`alias=upload`, valid 10,000 days). When `SECRETS_PAT` is configured, it saves the generated secrets back to the repository automatically so future releases upgrade seamlessly; otherwise it signs with the ephemeral key and warns in the logs.
   - Publishes the signed APK as a workflow artifact and GitHub Release.
2. **`setup-signing-key.yml` (`Generate & Store APK Signing Keys`)**
   - Manual workflow to generate and store persistent keystore secrets (or rotate them when `force_rotate=true`).

### Required Secret for Auto-Saving Signing Keys
- `SECRETS_PAT`: A fine-grained GitHub Personal Access Token with **Secrets: Read and write** permission on this repository.

> **Note**: Keep your signing keystore secrets backed up and unchanged between releases so users can install newer APKs directly over older versions. Never commit `.jks`, `.keystore`, `.p12`, `.pfx`, or `keystore.properties` files (already ignored in `.gitignore`).

---

## In-App Update Checks

Surya Panchang checks the configured GitHub Releases repository (`amit503591-ui/Daily-panchang-Calendar-` by default, editable in **Settings → GitHub Release Updates**) over HTTPS and opens release downloads safely in your browser without requiring `REQUEST_INSTALL_PACKAGES`.

---

## Disclaimer

Astrological calculations, Muhurat windows, Kundali charts, eclipse timings, and compatibility scores are provided for cultural, informational, and devotional purposes. Temple schedules may vary during eclipses and major festivals; please verify official temple portals before traveling.
