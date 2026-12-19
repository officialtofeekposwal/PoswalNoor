<p align="center">
  <img src="brandkit/logo/app_icon_tile_rounded.svg" alt="PoswalNoor app icon" width="96" height="96" />
</p>

<h1 align="center">PoswalNoor</h1>

<p align="center">
  A free, open-source Android app for prayer times and reading the Quran — no ads, no analytics, no account.
</p>

<p align="center">
  <img src="https://img.shields.io/badge/status-v1.0%20under%20development-amber" alt="Status: v1.0 under development" />
  <img src="https://img.shields.io/badge/platform-Android%207.0%2B%20(API%2024)-3DDC84" alt="Platform: Android API 24+" />
  <img src="https://img.shields.io/badge/license-owner%20to%20decide-lightgrey" alt="License: owner to decide" />
</p>

> **Status:** **v1.0 under development** (not yet released). Core prayer times and Quran features are implemented and tested on the Android API 34 emulator. Real-device testing, release benchmarks, and external content-source term checks remain open.

---

## Principles

- **Free & open-source** — built transparently in Kotlin and Jetpack Compose.
- **No ads, no analytics, no accounts** — your data stays on your device.
- **No foreground service** — `FOREGROUND_SERVICE` is explicitly removed from the merged manifest.
- **Minimal permissions only** — see [docs/PERMISSIONS.md](docs/PERMISSIONS.md) (`INTERNET`, `ACCESS_NETWORK_STATE`, `ACCESS_COARSE_LOCATION`, `POST_NOTIFICATIONS`, `SCHEDULE_EXACT_ALARM`, `RECEIVE_BOOT_COMPLETED`, and WorkManager's `WAKE_LOCK`). Never `USE_EXACT_ALARM`, fine/background location, contacts, or advertising ID.
- **Unmodified scripture & attribution** — Quran and translation text is displayed as received from the source, with a source and version line on every card.

---

## Screenshots

Captured on the Android API 34 emulator (`poswalnoor_api34`, 320×640, commit `d67ad0a`) in demo mode with test city **Makkah**. Quran reader and search-result screenshots are intentionally omitted while QuranEnc API terms remain unverified.

| Welcome | Home (Light) | Home (Dark) |
| :---: | :---: | :---: |
| <img src="docs/images/welcome.png" alt="Welcome screen showing app introduction and privacy summary" width="220" /> | <img src="docs/images/home_light.png" alt="Home screen in light theme showing Makkah prayer times and Hijri date" width="220" /> | <img src="docs/images/home_dark.png" alt="Home screen in dark theme showing Makkah prayer times and Hijri date" width="220" /> |

| Quran List (offline, no text) | Search (empty state) | More (Theme & Privacy) |
| :---: | :---: | :---: |
| <img src="docs/images/quran_list.png" alt="Quran surah list screen without fetched translation text" width="220" /> | <img src="docs/images/search_empty.png" alt="Empty Quran search screen before typing a query" width="220" /> | <img src="docs/images/more_light.png" alt="More screen showing Light and Dark theme toggles and privacy summary" width="220" /> |

---

## Features (v1.0 in development)

### Prayer Times & Alerts
- City picker (no account needed) or optional coarse device location.
- Calculation method defaults, Asr school selection, Hijri calendar date.
- Scheduled prayer alerts (`SCHEDULE_EXACT_ALARM` when granted, inexact fallback with Home warning).

### Quran Reading & Study
- Surah list (1–114) and Juz list (1–30).
- Reader with Arabic and translation text sizes, translation chooser, bookmarks, last-read position, copy, share, and Tafsir (where the language provides one).
- Daily ayah card on Home.
- Personal ayah notes stored locally in Room (`user.db`).

### Offline Download & Search
- Background offline download of full translations via WorkManager (Wi-Fi by default, optional mobile-data switch, progress, cancel, retry).
- Shows on-device saved size and supports deleting a download (with confirmation dialog).
- Full-text search (Room FTS4 in `content.db`) across saved surahs, including Arabic normalization (without harakat) and Indic combining-mark handling.

### Interface
- Light and Dark themes.
- English and Hindi UI strings, with RTL layout support.

---

## Planned (not yet built)

- **v1.1:** Hadith, Duas, Tasbih, Qibla compass, home-screen widgets.
- **v1.2:** Library, audio recitation, share cards, Calendar.

---

## Credits & Data Sources

No Quran, translation, tafsir, or hadith data files are bundled in this repository. Text is fetched at runtime over HTTPS from public APIs (full list with licence status in [docs/CONTENT_SOURCES.md](docs/CONTENT_SOURCES.md)):

- Quran text, translations and tafsir: [QuranEnc.com](https://quranenc.com/en/home/api). Text is shown unchanged with the translation name and version (live API terms **UNVERIFIED**).
- Prayer times: the open-source Adhan library (`adhan2`, Batoul Apps). Hijri date: Umm al-Qura calendar from the Java platform.
- Juz start positions: typed by hand after reading [Wikipedia: Juz'](https://en.wikipedia.org/wiki/Juz%27) and [alquran.cloud/juzs](https://alquran.cloud/juzs). No data file was copied.
- Built with Kotlin, `kotlinx.serialization`, Jetpack Compose, Material 3, Room, WorkManager, and DataStore.
- Planned, not in the app yet: [HadeethEnc.com](https://hadeethenc.com) (v1.1) and [IslamHouse.com](https://github.com/IslamHouse-API/multilingual-quran-hadith-islamic-content-database-api-hub) (v1.2; the owner holds written permission from IslamHouse).

---

## Build & Verify

Prerequisites: JDK 21 (or Android Studio's JBR) and Android SDK (`compileSdk 37.1`, `targetSdk 36`, `minSdk 24`). See [docs/SETUP.md](docs/SETUP.md) for full setup details.

```powershell
# Build debug and release APKs
.\gradlew.bat assembleDebug assembleRelease

# Run unit tests
.\gradlew.bat test

# Code formatting and lint checks
.\gradlew.bat ktlintCheck lintDebug

# Connected UI and Room tests (requires emulator or USB device)
.\gradlew.bat connectedDebugAndroidTest
```

### Latest Emulator Test Snapshot (commit `bcbceca`, report `d6ad7a7`)
- Unit tests: **77 / 77 passed**
- Connected Android tests (API 34 emulator): **33 / 33 passed**
- `ktlintCheck` & `lintDebug`: **0 errors**
- Unsigned release APK size: **2,231,068 bytes** (~2.13 MB)
- Permissions: allowed list only (`FOREGROUND_SERVICE = 0`, `USE_EXACT_ALARM = 0`)
- Open before v1.0 release: real-device testing (Samsung Galaxy M36 5G), Macrobenchmark, real TalkBack pass, Hindi copy review, Juz 14 decision, `user.db-wal` backup check, and QuranEnc terms confirmation.

---

## Project Structure

```text
app/            # MainActivity, navigation, manifest, backup rules
core/model/     # Pure Kotlin models, QuranIndex, SearchText/SearchQuery, ShareText
core/prayer/    # Pure Kotlin prayer-time calculation and Hijri calendar
core/network/   # QuranEnc API client and JSON parser
core/database/  # Room databases (user.db for notes, content.db for FTS4 search index)
core/data/      # Repositories, DataStore settings, WorkManager offline downloads
core/design/    # Material 3 theme, colors, shared UI components
feature/home/   # Home prayer times, location picker, prayer settings, daily ayah card
feature/quran/  # Surah/Juz list, reader, notes dialog, offline download, search
feature/more/   # Theme switcher, privacy notice, sources attribution
brandkit/       # Brand logos and design tokens
docs/           # Architecture, permissions, content sources, roadmap, test tags
scripts/        # Repo hygiene and permission check scripts
```

---

## Contributing

Issues and pull requests are welcome. Please:
1. Do **not** commit Quran/hadith data files, API keys, keystores, or `.env` files.
2. Keep `ktlintCheck`, `lintDebug`, `test`, and `connectedDebugAndroidTest` green.
3. Follow the permission and attribution rules in [docs/PERMISSIONS.md](docs/PERMISSIONS.md) and [docs/CONTENT_SOURCES.md](docs/CONTENT_SOURCES.md).

---

## License

License: **owner to decide** (no `LICENSE` file has been added yet).
