# ANTIGRAVITY_REPORT.md

- **Tested commit:** `4b7282c` (app code `313cc35`)
- **Branch:** `claude/v1-app`
- **Repository:** `officialtofeekposwal/PoswalNoor-v3`
- **Round:** Re-run & Release Gates Verification (no app or test code edits; release steps halted because Gate 1 failed and signing keystore is missing)
- **Date:** 2026-12-19

## Summary Table

| # | Gate / Task | Status | Measured vs Target |
|---|-------------|--------|--------------------|
| 1 | Emulator DNS (`-dns-server 8.8.8.8`) + `ping -c 3 quranenc.com` | FAIL | `PING_EXIT=2` (`ping: unknown host quranenc.com`). Host PC resolves fine (`104.21.72.175`, `172.67.153.84`; DNS `103.212.157.21, 103.212.157.244`; proxy: Direct; VPN: none). |
| 2 | `AppFlowTest.openAlFatihahFromTheLiveSource` × 3 | FAIL | **0/3 PASS** (target: 3/3). All 3 hit `ComposeTimeoutException: 60000 ms` due to emulator DNS failure. |
| 3 | `SearchScreenTest.partialIndexSearchOpensReaderAtAyahAndHandles200PercentFontRtlDark` × 5 (fresh `pm clear` on both packages) | FAIL (1 flake) | **4/5 PASS** (target: 5/5). Run 2: `ComposeTimeoutException: 10000 ms`. `performMeasureAndLayout`: **0/5**. |
| 4 | Full `:app:connectedDebugAndroidTest` | FAIL | **31/33 PASS, 2/33 FAIL** (target: 33/33): `AppFlowTest.openAlFatihahFromTheLiveSource` (`60000 ms`), `SearchScreenTest.nothingSavedShowsNothingSavedStatusAndNoRetry` (`5000 ms`). |
| 5 | Release APK badging, size & signing | PARTIAL | `applicationId = com.poswal.noor`, `versionCode = 4`, `versionName = 3.0.0`, `2,236,068` bytes (`< 31,457,280`), SHA-256 `A6DCA7772873849E2F24EF65773B4DF02B74AE617F5057AF31AFF7E975045D01`. **Unsigned:** no `.jks`/`.keystore` in repo and `%USERPROFILE%\.android\debug.keystore` does not exist. |
| 6 | GitHub CI (`build` + `ui-test`) | PASS | `4b7282c` run `50474409959`: **success** (4m44s); `313cc35` run `50469555942`: **success** (4m43s). |
| 7 | Permissions, secrets, forbidden files | PASS | Exact allowed list (`INTERNET`, `ACCESS_NETWORK_STATE`, `ACCESS_COARSE_LOCATION`, `POST_NOTIFICATIONS`, `SCHEDULE_EXACT_ALARM`, `RECEIVE_BOOT_COMPLETED`, `WAKE_LOCK`, `DYNAMIC_RECEIVER_NOT_EXPORTED_PERMISSION`); `FOREGROUND_SERVICE = 0`, `USE_EXACT_ALARM = 0`, `FORBIDDEN_FILES = 0`, `SECRET_HITS = 0`. |
| 8 | Real phone (Samsung Galaxy M36 5G) | Not Run | `adb devices -l` empty (device not connected/authorized). |
| 9 | Release steps (a–d) on `PoswalNoor` | BLOCKED / Stopped | Halted per instructions because Gate 1 failed. Also noted: `LICENSE` file is missing (`Test-Path LICENSE = False`), no signing keystore exists locally, and `officialtofeekposwal/PoswalNoor` already has `v3.0.0` release (`assets: []`, `https://github.com/officialtofeekposwal/PoswalNoor/releases/tag/v3.0.0`). |

## Failure Details

### 1. Emulator DNS (`-dns-server 8.8.8.8`)
- **Severity:** minor (environment / emulator networking issue)
- **Steps to reproduce:** Boot `poswalnoor_api34` with `-dns-server 8.8.8.8`, run `adb -s emulator-5554 shell ping -c 3 quranenc.com`.
- **Result:** `ping: unknown host quranenc.com` (`exit 2`). Emulator log confirms `host_dns: Some("8.8.8.8")`. Host PC resolves `quranenc.com` to `104.21.72.175` / `172.67.153.84` / IPv6 `2606:4700:3037::6815:48af` / `2606:4700:3030::ac43:9954`. WinHTTP proxy is Direct; no VPN active.
- **Log path:** `scratch/rerun_4b7282c/ping_quranenc.txt` (under conversation artifact dir).

### 2. `com.poswal.noor.AppFlowTest.openAlFatihahFromTheLiveSource`
- **Severity:** minor (live-network dependency / DNS)
- **Runs:** 0/3 individual runs + FAIL in full suite (`ComposeTimeoutException: Condition still not satisfied after 60000 ms` at `AppFlowTest.kt:98`).
- **Log paths:** `scratch/rerun_4b7282c/appflow_run_1.txt` .. `3.txt`, `scratch/rerun_4b7282c/full_results.xml`.
- **Suspected file:** `app/src/androidTest/java/com/poswal/noor/AppFlowTest.kt` (live `quranenc.com` fetch).

### 3. `com.poswal.noor.SearchScreenTest.partialIndexSearchOpensReaderAtAyahAndHandles200PercentFontRtlDark`
- **Severity:** minor (flaky timing on SwiftShader; `performMeasureAndLayout` = 0/5)
- **Package verification:** `pm list packages | findstr poswal` -> `com.poswal.noor.debug`, `com.poswal.noor`, `com.poswal.noor.debug.test`.
- **Fresh runs (`pm clear com.poswal.noor.debug` + `pm clear com.poswal.noor.debug.test` before each):**
  - Run 1: PASS
  - Run 2: FAIL — `androidx.compose.ui.test.ComposeTimeoutException: Condition still not satisfied after 10000 ms`
  - Run 3: PASS
  - Run 4: PASS
  - Run 5: PASS
  - Full suite: PASS
- **Log paths:** `scratch/rerun_4b7282c/search_run_1.txt` .. `5.txt`.
- **Suspected file:** `app/src/androidTest/java/com/poswal/noor/SearchScreenTest.kt` (10 s timeout).

### 4. `com.poswal.noor.SearchScreenTest.nothingSavedShowsNothingSavedStatusAndNoRetry`
- **Severity:** minor (flaky timing in full suite)
- **Error:** `androidx.compose.ui.test.ComposeTimeoutException: Condition still not satisfied after 5000 ms` at `SearchScreenTest.kt:114`.
- **Log path:** `scratch/rerun_4b7282c/full_results.xml`.
- **Suspected file:** `app/src/androidTest/java/com/poswal/noor/SearchScreenTest.kt` (5 s `waitUntil` timeout).

## Per-Suite Full Connected Results (`31/33`)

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
- `SearchScreenTest`: 1/2 (fail: `nothingSavedShowsNothingSavedStatusAndNoRetry`)

## Device Used

- **Emulator:** `poswalnoor_api34` (Android 14 / API 34, 2560 MB RAM, `swiftshader_indirect`, `-dns-server 8.8.8.8`).
- **Real phone:** Not attached/authorized.

## Commands Run

```powershell
git pull --rebase origin claude/v1-app
adb devices -l
D:\Android\Sdk\emulator\emulator.exe -avd poswalnoor_api34 -no-window -no-audio -no-boot-anim -no-snapshot -gpu swiftshader_indirect -dns-server 8.8.8.8
adb -s emulator-5554 shell ping -c 3 quranenc.com
Get-DnsClientServerAddress -AddressFamily IPv4; Resolve-DnsName quranenc.com; netsh winhttp show proxy; Get-VpnConnection
adb -s emulator-5554 shell pm list packages | Select-String poswal
# Task 2 (x3) & Task 3 (x5) with pm clear com.poswal.noor.debug & com.poswal.noor.debug.test before each run:
adb -s emulator-5554 shell am instrument -w -e class <test> com.poswal.noor.debug.test/androidx.test.runner.AndroidJUnitRunner
# Task 4:
$env:ANDROID_SERIAL='emulator-5554'; .\gradlew.bat :app:connectedDebugAndroidTest --console=plain
adb -s emulator-5554 emu kill
# Gates 2-4:
gh run list --repo officialtofeekposwal/PoswalNoor-v3 --limit 6
aapt2.exe dump badging app\build\outputs\apk\release\app-release-unsigned.apk
aapt2.exe dump permissions app\build\outputs\apk\release\app-release-unsigned.apk
Get-FileHash app\build\outputs\apk\release\app-release-unsigned.apk -Algorithm SHA256
gh release view v3.0.0 --repo officialtofeekposwal/PoswalNoor --json tagName,targetCommitish,url,assets
```

## Not Run (with Reasons)

- **Samsung Galaxy M36 5G (Task 5):** `adb devices -l` returned empty.
- **Release signing & GitHub Release attachment (steps a–d):** Stopped because Gate 1 failed (`31/33`, `4/5`, emulator DNS unresolved), no release keystore exists locally (nor `%USERPROFILE%\.android\debug.keystore`), and `LICENSE` is not present in `PoswalNoor-v3`.
- **Macrobenchmark, real-phone TalkBack, Hindi review, `bmgr`, `ocr`, `mobile-agent-testers`:** Remain open per project instructions.

## Ready

**Ready: NO** — Gate 1 failed on local emulator (`31/33` full suite, `4/5` `SearchScreenTest`, `0/3` `AppFlowTest` due to `ping: unknown host quranenc.com` even with `-dns-server 8.8.8.8`). `performMeasureAndLayout` did **not** reproduce (0/5). CI on `4b7282c` and `313cc35` is **green**. Release signing keystore and `LICENSE` file are not yet present.
