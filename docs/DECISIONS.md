# Decisions

## 2026-12-14 (owner said "go")
| Topic | Decision | Why |
| --- | --- | --- |
| App ID | `com.poswal.noor` (debug builds add `.debug`) | Owner confirmed |
| Test fixtures | Made-up placeholder text in git; real API samples stay local | Public repo may not hold data files |
| Direct API fallback | QuranEnc and HadeethEnc only | The IslamHouse key stays on the Worker |
| Splash | System splash only | Plan contradicted itself |
| Countdown | Updates every minute | Plan contradicted itself |
| Home | City + Hijri, 6 times, card menu: alarm, adjust, method, location | Plan contradicted itself |
| Themes | Light and Dark only | Master prompt |
| Reader motion | Only top bar hide and bookmark fill | Master prompt |
| Bottom bar | Solid translucent fill, no blur in v1.0 | Compose has no built-in backdrop blur |
| UI font | Noto Sans, after licence check | Covers Hindi and English consistently |
| Cold start | Gate 2 s, aim 1.5 s | Plan had both |
| Phase 0 order | 0A (engineering) + font test screen first | 12 hours a week |
| Static analysis | ktlint and Android lint now; detekt later | The plugin portal listed only an alpha of detekt 2.0 |
| Kotlin / AGP / Gradle | 2.5.0 / 9.4.0 / 9.8.1 | Within Kotlin's published compatibility range |

## UNVERIFIED (check before relying on)
- (resolved 2026-12-14, CI) Compose 1.13.1 needs compileSdk 37.1; compileSdk set to 37.1, targetSdk stays 36.
- desugar_jdk_libs 2.1.5 is the latest (seen in search results, not on an official page).
- ktlint-gradle 15.0.1 works with AGP 9.4.
- Font licences, Play exact-alarm policy, Cloudflare Cache API on the free plan.

## Open
- Was PoswalNoor v2.0.0 published on Google Play with `com.poswal.noor`? (affects signing key and version code)
- Code licence for the public repo.
- `FOREGROUND_SERVICE` and `WAKE_LOCK` added by WorkManager's manifest: review when WorkManager is added.
- FTS5 availability on old Android versions: test before Phase 2.

## 2026-12-15
| Topic | Decision | Why |
| --- | --- | --- |
| CI Java | JDK 21 (bytecode stays 17) | adhan2 tests failed on 17 with UnsupportedClassVersionError |
| No build machine | Only pure Kotlin that can be compiled and run locally is written | Untested Android code could break a project that builds |
| Alarm identity | One ID per calculation date and prayer | Rescheduling never creates duplicates |
| Settings | DataStore 1.2.0; not backed up, so location stays on the device | PLAN.md data table |
| DI and navigation | Manual wiring and a screen enum for now; Hilt and Navigation come when screens need them | Fewer moving parts while there are four screens |
| Alarm refresh | Refilled on app start, every alarm and system changes; no WorkManager yet | The 48 h window refills itself |
| Quran cache | Source responses kept as files per translation version; Room comes with search | Text stays untouched and no code generator is needed yet |
| HTTP and JSON | Platform HttpURLConnection and kotlinx.serialization JSON tree; Retrofit later if endpoints grow | Three simple GET requests |
| Default translation | First one QuranEnc lists for the phone language (en, hi, ur) | No translation key is hardcoded or guessed |
| City list | Small built-in list; the full list comes with the starter bundle | Works without permission or network |
| Timetable test tolerance | 3 minutes against third-party tables (Delhi, London MWL; Riyadh Umm al-Qura) | Tables are rounded and unofficial; the 1 minute target stays open until an official table is found |
| Onboarding | One welcome screen, then Home asks for a place; the alert question is a card on Home after a place is set | Plan has 3 screens; permissions still come only when needed |
| App language | Follows the phone (English, Hindi); no in-app language switch yet. Later: per-app language | Needs an extra library below Android 13 |
| Theme | Follows the phone until the user picks Light or Dark in More | Plan: device first, then user choice |
| Screenshot tests | Compose assertions on the emulator (colour, clipping, RTL, touch size), not golden images; Paparazzi not added | Paparazzi with AGP 9.4 and compileSdk 37 is unverified |
