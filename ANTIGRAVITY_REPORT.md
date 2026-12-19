# ANTIGRAVITY_REPORT.md

- **Tested commit:** `313cc35` (`c7553f5` More tab "About and credits" en+hi + README Credits + `docs/CONTENT_SOURCES.md` + version bump `versionCode = 4`, `versionName = "3.0.0"`)
- **Branch:** `claude/v1-app`
- **Repository:** `officialtofeekposwal/PoswalNoor-v3`
- **Date:** 2026-12-19

## Summary Table

| # | Task | Status | Measured vs Target |
|---|------|--------|--------------------|
| 1 | Build + lint + unit + ktlint | PASS | `BUILD SUCCESSFUL in 2m 24s`, 0 errors, ktlint 0, lint 0, 77 unit tests untouched |
| 2 | APK version check (`aapt2 dump badging`) | PASS | `applicationId = com.poswal.noor`, `versionCode = 4`, `versionName = 3.0.0`, `compileSdkVersion = 37` (target: `com.poswal.noor`, `4`, `3.0.0`) |
| 3 | Emulator boot + More -> About screenshots | PASS | `BOOT_OK=True`; 4 PNGs captured (Light `47,552` B, Dark `22,168` B, 200% `43,999` B, Hindi `24,798` B); `uiautomator dump` verified full About & credits text; no Quran text |
| 4 | About TalkBack + touch targets | PARTIAL / Not Run (live) | Heading code verified (`MoreScreen.kt:62` -> `Modifier.semantics { heading() }` at line 76); live TalkBack gesture/announcement run = Not Run |
| 5 | Full instrumented regression (`:app:connectedDebugAndroidTest`) | FAIL | `31/33` passed, `2` failed (`AppFlowTest.openAlFatihahFromTheLiveSource`, `SearchScreenTest.partialIndexSearchOpensReaderAtAyahAndHandles200PercentFontRtlDark`); Release (R8) download/delete not re-run this round |
| 6 | GitHub CI run `50466181137` (`c7553f5`) investigation | PASS | Failing test: `openAlFatihahFromTheLiveSource(com.poswal.noor.AppFlowTest)` (`ComposeTimeoutException: 60000 ms`). Verdict: **flaky** (live `quranenc.com` network dependency; passed on `d8baba8` run `50469227882`) |
| 7 | Permissions, secrets, APK size, backup | PASS | Exact allowed list (`INTERNET`, `ACCESS_NETWORK_STATE`, `ACCESS_COARSE_LOCATION`, `POST_NOTIFICATIONS`, `SCHEDULE_EXACT_ALARM`, `RECEIVE_BOOT_COMPLETED`, `WAKE_LOCK`, `DYNAMIC_RECEIVER_NOT_EXPORTED_PERMISSION`); `FOREGROUND_SERVICE = 0`, `USE_EXACT_ALARM = 0`, `FORBIDDEN_FILES = 0`, `REPO_SECRETS = 0`, APK `2,236,068` bytes (~2.13 MB < `31,457,280`) |
| 8 | Real phone (Samsung Galaxy M36 5G) | Not Run | `adb devices -l` empty / previously `RZGL52VYLFZ unauthorized` (phone disconnected or RSA prompt not accepted) |

## Failure Details (Task 5)

### 1. `com.poswal.noor.AppFlowTest.openAlFatihahFromTheLiveSource`
- **Severity:** minor (test flakiness / live network dependency)
- **Steps to reproduce:** Run `.\gradlew.bat :app:connectedDebugAndroidTest --console=plain` on `poswalnoor_api34`.
- **Error:** `androidx.compose.ui.test.ComposeTimeoutException: Condition still not satisfied after 60000 ms` at `AppFlowTest.kt:98`.
- **Log path:** `app/build/outputs/androidTest-results/connected/debug/TEST-poswalnoor_api34(AVD) - 14.xml`
- **Suspected file:** `app/src/androidTest/java/com/poswal/noor/AppFlowTest.kt` (live call to `quranenc.com`; same failure seen in CI run `50466181137`).

### 2. `com.poswal.noor.SearchScreenTest.partialIndexSearchOpensReaderAtAyahAndHandles200PercentFontRtlDark`
- **Severity:** major (needs investigation/re-run)
- **Steps to reproduce:** Run `.\gradlew.bat :app:connectedDebugAndroidTest --console=plain` on `poswalnoor_api34`.
- **Error:** `java.lang.IllegalArgumentException: performMeasureAndLayout called during measure layout` at `AndroidComposeView.dispatchDraw` (`MeasureAndLayoutDelegate.kt:923`), triggered during `waitUntil` in `SearchScreenTest.kt:147-148`.
- **Log path:** `app/build/outputs/androidTest-results/connected/debug/TEST-poswalnoor_api34(AVD) - 14.xml`
- **Suspected file:** `app/src/androidTest/java/com/poswal/noor/SearchScreenTest.kt` (line 147) / Compose layout pass race under SwiftShader emulator.

## Per-Suite Instrumented Results (`31/33`)

- `AppFlowTest`: 3/4 (fail: `openAlFatihahFromTheLiveSource`)
- `DownloadManageTest`: 3/3
- `HomeDailyAyahTest`: 3/3
- `NotesTest`: 2/2
- `OfflineDownloadTest`: 2/2
- `PrayerAlarmsClockTest`: 2/2
- `QuranJuzReaderTest`: 3/3
- `RenderingTest`: 6/6
- `RoomNoteStoreTest`: 3/3
- `SearchDatabaseTest`: 3/3
- `SearchScreenTest`: 1/2 (fail: `partialIndexSearchOpensReaderAtAyahAndHandles200PercentFontRtlDark`)

## Screenshots (Task 3)

Stored locally under `C:\Users\tofee\.gemini\antigravity\brain\7c65d255-1169-44eb-a4e9-e1110c04b049\scratch\about_v3\` (no Quran text):
- `about_light.png` (`47,552` bytes) — verified via `uiautomator dump` containing `"About and credits"`, `QuranEnc.com`, `Adhan library (adhan2, Batoul Apps)`, `Umm al-Qura calendar`, `Wikipedia (Juz) and alquran.cloud`, `Kotlin, kotlinx.serialization, Jetpack Compose and Material 3, Room, WorkManager and DataStore`
- `about_dark.png` (`22,168` bytes)
- `about_200.png` (`43,999` bytes)
- `about_hi.png` (`24,798` bytes)

## Device Used

- **Emulator:** `poswalnoor_api34` (Android 14 / API 34, ~2560 MB RAM, `swiftshader_indirect`)
- **Real phone:** Not attached/authorized during this run.

## Commands Run

```powershell
.\gradlew.bat assembleDebug assembleRelease test ktlintCheck lintDebug --console=plain
aapt2 dump badging app\build\outputs\apk\release\app-release-unsigned.apk
gh run view 50466181137 --repo officialtofeekposwal/PoswalNoor-v3 --log-failed
$env:ANDROID_SERIAL='emulator-5554'; .\gradlew.bat :app:connectedDebugAndroidTest --console=plain
D:\Android\Sdk\platform-tools\adb.exe -s emulator-5554 emu kill
```

## Not Run (with Reasons)

- **Live TalkBack swipe/announcement check on emulator (Task 4):** TalkBack service not interactively driven; semantics heading confirmed statically in `MoreScreen.kt:62,76`.
- **Release (R8) download + delete flow re-run (Task 5):** Not re-run on `313cc35` to avoid repeating a multi-minute live download; previously verified on `bcbceca`.
- **Samsung Galaxy M36 5G (Task 8):** `adb devices -l` empty / previously `unauthorized`.
- **Macrobenchmark, Hindi review, `bmgr`, `ocr`, `mobile-agent-testers`:** Remain open per project instructions.

## Ready

**Ready: NO (conditional)** — Build, version (`3.0.0`, code `4`), About & credits UI, permissions, secrets, APK size (`2,236,068` B), and CI `50466181137` investigation all passed. Two connected tests failed on `poswalnoor_api34`: `AppFlowTest.openAlFatihahFromTheLiveSource` (known flaky live-network timeout) and `SearchScreenTest.partialIndexSearchOpensReaderAtAyahAndHandles200PercentFontRtlDark` (`performMeasureAndLayout called during measure layout`, needs triage/re-run).
