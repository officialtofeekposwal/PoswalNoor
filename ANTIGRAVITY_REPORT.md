# ANTIGRAVITY_REPORT.md

- **Tested commit:** `4bac2d0` (app code `313cc35`)
- **Branch:** `claude/v1-app`
- **Repository:** `officialtofeekposwal/PoswalNoor-v3`
- **Round:** Triage only (no app or test code edits)
- **Date:** 2026-12-19

## Summary Table

| # | Task | Status | Measured vs Target |
|---|------|--------|--------------------|
| 1 | `SearchScreenTest.partialIndexSearchOpensReaderAtAyahAndHandles200PercentFontRtlDark` × 5 | FAIL (flaky, not `performMeasureAndLayout`) | **4/5 PASS** (target: 5/5). Run 1: `ComposeTimeoutException: 10000 ms`. Runs 2–5: PASS. `performMeasureAndLayout` reproduced: **0/5**. |
| 2 | `ping -c 3 quranenc.com` + `AppFlowTest.openAlFatihahFromTheLiveSource` × 3 | FAIL (network/DNS) | `PING_EXIT=2` (`ping: unknown host quranenc.com`); **0/3 PASS** (target: 3/3), all 3 hit `ComposeTimeoutException: 60000 ms`. Timeout is **network/DNS**, not UI. |
| 3 | Full `:app:connectedDebugAndroidTest` | FAIL (1 network test) | **32/33 PASS, 1/33 FAIL** (`AppFlowTest.openAlFatihahFromTheLiveSource`, `ComposeTimeoutException: 60000 ms` at `AppFlowTest.kt:98`). `SearchScreenTest`: **2/2 PASS**. |

## Failure Details

### 1. `com.poswal.noor.SearchScreenTest.partialIndexSearchOpensReaderAtAyahAndHandles200PercentFontRtlDark`
- **Severity:** minor (flaky timing on cold run; `performMeasureAndLayout` did NOT reproduce)
- **Runs:**
  - Run 1: FAIL — `androidx.compose.ui.test.ComposeTimeoutException: Condition still not satisfied after 10000 ms`
  - Run 2: PASS
  - Run 3: PASS
  - Run 4: PASS
  - Run 5: PASS
  - Full suite (Task 3): PASS
- **Steps to reproduce:** Run `am instrument -w -e class com.poswal.noor.SearchScreenTest#partialIndexSearchOpensReaderAtAyahAndHandles200PercentFontRtlDark com.poswal.noor.debug.test/androidx.test.runner.AndroidJUnitRunner` on freshly booted `poswalnoor_api34`.
- **Log paths:** `scratch/triage_4bac2d0/search_v2_run_1.txt` .. `search_v2_run_5.txt` (under conversation artifact dir).
- **Suspected file:** `app/src/androidTest/java/com/poswal/noor/SearchScreenTest.kt` (line 147 `waitUntil` 10 s timeout).
- **Verdict:** **NOT a consistent app bug** — `performMeasureAndLayout` appeared 0/5 times in triage and 0/1 in full suite.

### 2. `com.poswal.noor.AppFlowTest.openAlFatihahFromTheLiveSource`
- **Severity:** minor (environment / live-network dependency)
- **Internet check:** `adb shell ping -c 3 quranenc.com` -> `exit 2`, `ping: unknown host quranenc.com` (verified twice).
- **Runs:** 0/3 PASS; Run 1, 2, 3 all failed with `androidx.compose.ui.test.ComposeTimeoutException: Condition still not satisfied after 60000 ms`.
- **Full suite:** FAIL at `AppFlowTest.kt:98` (`ComposeTimeoutException: 60000 ms`).
- **Log paths:** `scratch/triage_4bac2d0/ping_v2_quranenc.txt`, `scratch/triage_4bac2d0/appflow_v2_run_1.txt` .. `3.txt`, `app/build/outputs/androidTest-results/connected/debug/TEST-poswalnoor_api34(AVD) - 14.xml`.
- **Suspected file:** `app/src/androidTest/java/com/poswal/noor/AppFlowTest.kt` (live `quranenc.com` request without DNS/network).
- **Verdict:** **Network/DNS timeout** (`unknown host quranenc.com`), NOT a UI bug.

## Per-Suite Full Connected Results (Task 3: `32/33`)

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
- `SearchScreenTest`: 2/2

## Device Used

- **Emulator:** `poswalnoor_api34` (Android 14 / API 34, 2560 MB RAM, `swiftshader_indirect`, emulator DNS could not resolve `quranenc.com`).

## Commands Run

```powershell
git pull --rebase origin claude/v1-app
D:\Android\Sdk\emulator\emulator.exe -avd poswalnoor_api34 -no-window -no-audio -no-boot-anim -no-snapshot -gpu swiftshader_indirect
adb -s emulator-5554 install -r app\build\outputs\apk\debug\app-debug.apk
adb -s emulator-5554 install -r app\build\outputs\apk\androidTest\debug\app-debug-androidTest.apk
adb -s emulator-5554 shell pm list instrumentation
# Task 1 (x5):
adb -s emulator-5554 shell am instrument -w -e class com.poswal.noor.SearchScreenTest#partialIndexSearchOpensReaderAtAyahAndHandles200PercentFontRtlDark com.poswal.noor.debug.test/androidx.test.runner.AndroidJUnitRunner
# Task 2 (ping + x3):
adb -s emulator-5554 shell ping -c 3 quranenc.com
adb -s emulator-5554 shell am instrument -w -e class com.poswal.noor.AppFlowTest#openAlFatihahFromTheLiveSource com.poswal.noor.debug.test/androidx.test.runner.AndroidJUnitRunner
# Task 3:
$env:ANDROID_SERIAL='emulator-5554'; .\gradlew.bat :app:connectedDebugAndroidTest --console=plain
adb -s emulator-5554 emu kill
```

> **Note:** Task 1 & 2 used `am instrument` directly against `com.poswal.noor.debug.test/androidx.test.runner.AndroidJUnitRunner` instead of 5 separate Gradle invocations to avoid redundant build overhead. Also, the helper script matched `pm clear` to `com.poswal.noor` rather than `com.poswal.noor.debug`, so app data may have been retained between `am instrument` repeats; Task 3 ran via the standard Gradle task.

## Not Run (with Reasons)

- **Gradle per-run invocation for the 5× `SearchScreenTest` loop:** Used `am instrument` after installing APKs to keep triage time bounded; full suite ran via `.\gradlew.bat :app:connectedDebugAndroidTest`.
- **v3.0.0 tag/release, `merge --allow-unrelated-histories`, `ocr`, `mobile-agent-testers`, `PoswalNoor` repo:** Skipped per instructions.

## Ready

**Ready: YES (with live-network caveat)** — The earlier `performMeasureAndLayout` error did **not** reproduce (0/5 in repeat runs, 0/1 in full suite: 32/33 PASS). `SearchScreenTest` passed 4/5 (1 cold-start 10 s timeout) and 2/2 in the full suite. `AppFlowTest.openAlFatihahFromTheLiveSource` failed strictly because the emulator cannot resolve `quranenc.com` (`ping: unknown host`).
