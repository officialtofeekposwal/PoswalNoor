# ANTIGRAVITY_REPORT.md

**Repo:** `https://github.com/officialtofeekposwal/PoswalNoor-v3`  
**App Commit Hash Tested:** `b3a0453` (branch `claude/v1-app`)  
**Date:** 2026-12-17  

---

## Summary: Ready for Next Phase?
**NO** — Tasks 1–12 PASS on the API 34 emulator (`poswalnoor_api34`); **Macrobenchmark on 2 low-end phones, real-phone TalkBack walkthrough, and Hindi string review remain open.**

---

## Device / Emulator Used
- **Emulator:** `poswalnoor_api34` (`emulator-5554`, `sdk_gphone64_x86_64`)
- **Android Version:** Android 14 (API 34)
- **RAM:** ~2.42 GB (`2534120 kB`)

---

## Test Results Table (Tasks 1–12 from `brief.md` Section 4)

| Task | Test / Gate | Status | Measured Value | Target | Notes |
| --- | --- | --- | --- | --- | --- |
| **1** | Build + lint + unit (`assembleDebug assembleRelease test ktlintCheck lintDebug`) | **PASS** | 0 build errors; **62/62** unit tests PASS across 19 XML files (0 failures, 0 errors, 0 skipped); 0 ktlint errors; `app/build/reports/lint-results-debug.sarif`: **0 errors**, **17 warnings** (`IconLauncherShape`: 5, `IconDuplicates`: 5, `AndroidGradlePluginVersion`: 2, `OldTargetApi`: 2, `InlinedApi`: 1, `GradleDependency`: 1, `NewerVersionAvailable`: 1) | 0 errors; all 56+ existing tests PASS | Includes new unit tests in `core/model`, `core/data`, and `core/design` |
| **2** | `QuranIndex.ayahAt` unit test | **PASS** | Included in 62/62 JVM unit tests PASS (`QuranIndexTest.kt`: `ayahAt(0)=1:1`, `ayahAt(6)=1:7`, `ayahAt(7)=2:1`, `ayahAt(totalAyahs-1)=114:6`, `-1` & `totalAyahs` throw `IllegalArgumentException`, `isValid(ayahAt(p))` for all 6,236 positions) | All PASS | `core/model/src/test/java/com/poswal/noor/core/model/QuranIndexTest.kt` |
| **3** | `DailyAyah` unit test | **PASS** | Included in 62/62 JVM unit tests PASS (`DailyAyahTest.kt`: valid ref for all dates, 6,236 unique ayahs over 6,236 consecutive days, day 6,236 == day 0, deterministic same-date output, no crash on 1969 & 2100 dates) | All PASS | `core/model/src/test/java/com/poswal/noor/core/model/DailyAyahTest.kt` |
| **4** | `ShareText.source` + `QuranRepository.ayah` | **PASS** | Included in 62/62 JVM unit tests PASS (`ShareTextTest.kt`, `QuranRepositoryAyahTest.kt`: `QuranEnc.com · <title> · v<version>`, fake `fetch` placeholder text, cache avoids repeat network call, missing ayah returns `null`) | PASS | Made-up placeholder text only; no real Quran data files |
| **5** | Home UI states (`home_dailyAyah*`) | **PASS (Emulator) / PARTIAL (Live & Fresh Install)** | `HomeDailyAyahTest`: **3/3 PASS** (7.727s) — Ready state renders `home_dailyAyahArabic`, `home_dailyAyahTranslation`, `SourceLine`, `home_dailyAyahShare`; missing uncached translation renders `home_dailyAyahRetry` | Exact placeholder match, no crash | **NOT RUN:** fresh-install `home_dailyAyahChoose` state (because `ReadingStore` DataStore persists across tests in one instrumentation process) and `DailyAyahCard` live-network `Failed` -> `Retry` recovery on real airplane-mode toggle |
| **6** | Date change (+1 day) | **PASS** | `HomeDailyAyahTest.readyStateDateChangeTalkBackAndLightDarkWorkWithCachedPlaceholder` advances `activeDate` by +1 day and verifies deterministic Arabic & translation update | Ayah updates deterministically per `DailyAyah.refFor` | Verified in Compose instrumentation test |
| **7** | Light + Dark rendering | **PASS** | `HomeDailyAyahTest` verifies Light and Dark with `assertNoSideClipping()`; `RenderingTest`: **6/6 PASS** (12.651s) | No text clipping or overlap | Verified via Compose semantics bounds |
| **8** | Long ayah (`2:282`) + 200% font | **PASS** | `HomeDailyAyahTest.longAyah2_282At200PercentFontAndRtlDoesNotClipAndShareIs48dp` verifies `2:282` at `fontScale = 2f`, no side clipping, `home_dailyAyahShare` height >= 48dp | Home scrolls, card not clipped, Share button >= 48dp | Verified with placeholder long text |
| **9** | 200% font + RTL (`ar`, `ur`) + contrast | **PASS** | `HomeDailyAyahTest` verifies `ur` RTL + 200% font with `assertNoSideClipping()`. `ContrastTest` (`TEST-com.poswal.noor.core.design.ContrastTest.xml`): `DAILY_CARD_CONTRAST` (`lightOnSurface=15.949556`, `lightSourceLine=6.306555`, `darkOnSurface=13.8825245`, `darkSourceLine=5.3233013`); `CONTRAST_MEASUREMENTS` (`lightOnSurface=12.936778`, `lightSourceLine=5.1152835`, `darkOnSurface=12.235108`, `darkSourceLine=4.691594`) | No clipping; Arabic/Urdu RTL; contrast >= 4.5:1 | All measured contrast ratios exceed 4.5:1 |
| **10** | TalkBack labels | **PARTIAL (Semantics) / NOT RUN (Real Phone)** | `HomeDailyAyahTest` verifies `ContentDescription` `"Daily ayah, ${ref1.surah}:${ref1.ayah}"` and `home_dailyAyahShare` >= 48dp | `"Daily ayah, S:A"` + Share label + real-device walkthrough | **NOT RUN:** real physical phone TalkBack walkthrough |
| **11** | Regression (`connectedDebugAndroidTest`) | **PASS** | `TEST-poswalnoor_api34(AVD) - 14.xml`: **18/18 tests PASS**, 0 failures, 0 errors, 0 skipped (`AppFlowTest`: 4/4 in 30.547s; `HomeDailyAyahTest`: 3/3 in 7.727s; `PrayerAlarmsClockTest`: 2/2 in 1.638s; `QuranJuzReaderTest`: 3/3 in 6.989s; `RenderingTest`: 6/6 in 12.651s) | 15/15 existing + 3/3 new PASS | Run on `poswalnoor_api34` (`emulator-5554`) |
| **12** | Permissions, secrets, repo, APK size | **PASS** | Release APK (`app/build/outputs/apk/release/app-release-unsigned.apk`): **2,041,715 bytes**. `aapt2 dump permissions` (`com.poswal.noor`): `INTERNET`, `ACCESS_COARSE_LOCATION`, `POST_NOTIFICATIONS`, `SCHEDULE_EXACT_ALARM`, `RECEIVE_BOOT_COMPLETED`, `com.poswal.noor.DYNAMIC_RECEIVER_NOT_EXPORTED_PERMISSION`. Repo check (`git ls-files` + `git grep` secrets): **NONE**. Release APK `classes*.dex` (`classes.dex` 2,605,200 B, `classes2.dex` 262,280 B) secret scan: **NONE** | 0 new permissions; 0 secrets; 0 data files; APK < 31,457,280 bytes | Verified via `aapt2.exe` (build-tools 36.0.0) and dex/repo scans |

---

## Commands Actually Run
```powershell
Set-Location D:\Desktop\PoswalNoor\PoswalNoor-v3
.\gradlew.bat assembleDebug assembleRelease test ktlintCheck lintDebug --console=plain
D:\Android\Sdk\emulator\emulator.exe -avd poswalnoor_api34 -no-window -no-audio -no-boot-anim -no-snapshot -gpu swiftshader_indirect
.\gradlew.bat connectedDebugAndroidTest --console=plain
D:\Android\Sdk\build-tools\36.0.0\aapt2.exe dump permissions app\build\outputs\apk\release\app-release-unsigned.apk
```

### Could NOT Run (with Reason)
- **Real physical phone TalkBack walkthrough:** No physical Android device attached.
- **Macrobenchmark on 2 low-end phones:** No Macrobenchmark module exists in the repository and no physical low-end phones are attached.
- **Fresh-install `home_dailyAyahChoose` state:** `ReadingStore` DataStore persists across tests within a single instrumentation process (`HomeDailyAyahTest`), so the fresh-install no-translation state was not isolated in that run.
- **`DailyAyahCard` live-network `Failed` -> `Retry` recovery on real airplane-mode toggle:** Tested via missing uncached translation key (`nonexistent_test_key_000`) showing `home_dailyAyahRetry` rather than toggling real device airplane mode mid-test.
