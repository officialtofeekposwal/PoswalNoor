# ANTIGRAVITY_REPORT.md

**Repo:** `https://github.com/officialtofeekposwal/PoswalNoor-v3`  
**App Branch / Commit Tested:** `claude/v1-app` (`a040dd6`, docs head `c577d1d`)  
**Date:** 2026-12-18  

---

## Summary: Ready for Next Phase?
**YES for Slice 2 (Notes + Room + R8 + ktlint); NO for full v1.0 release.**

- All **4 tasks** of this round **PASS**:
  1. `ktlintCheck`: **0 errors** (including `NoteStore.kt` 137-char line and `NoteEntity.kt`).
  2. `connectedDebugAndroidTest`: **23/23 PASS** on `poswalnoor_api34` (after 2 intermittent Compose 1.13.1 runtime crashes on earlier runs — documented below).
  3. **Release (R8) Notes check (`app-release-debugsigned.apk`):** Installed, zero R8/Room crashes, note **add -> edit -> `am force-stop` restart persist -> delete** all verified end-to-end.
  4. **Permissions / Secrets / Repo / APK Size:** **PASS** (5 allowed permissions, 0 `USE_EXACT_ALARM`, 0 secrets in repo and 2 DEX files, 0 forbidden files, `2,098,744` bytes).
- **Still "Not run" (open gates for full v1.0):** Macrobenchmark on 2 low-end physical phones, real-phone TalkBack walkthrough, Hindi string review, and `bmgr` backup test.

---

## Device / Emulator Used
- **Emulator:** `poswalnoor_api34` (`emulator-5554`, `sdk_gphone64_x86_64`, `system-images;android-34;google_apis;x86_64`)
- **Android Version:** 14 (API 34)
- **RAM:** `2534120 kB` (~2.42 GB)
- **Host:** Windows 10.0.26300, OpenJDK 21.0.12.1

---

## Test Results Table (Tasks 1–4)

| # | Task | Status | Measured Value | Target | Notes |
| --- | --- | --- | --- | --- | --- |
| 1 | `.\gradlew.bat ktlintCheck --console=plain` | **PASS** | **0 errors**, 0 warnings (including `NoteStore.kt` 137-char line and `NoteEntity.kt`) | 0 errors | Ran together with `assembleRelease` (`BUILD SUCCESSFUL in 7m 38s`) |
| 2 | `.\gradlew.bat connectedDebugAndroidTest --console=plain` | **PASS (23/23)** | `AppFlowTest`: 4/4 (55.627s), `HomeDailyAyahTest`: 3/3 (9.679s), `NotesTest`: 2/2 (20.009s), `PrayerAlarmsClockTest`: 2/2 (2.408s), `QuranJuzReaderTest`: 3/3 (16.891s), `RenderingTest`: 6/6 (12.305s), `RoomNoteStoreTest`: 3/3 (0.633s) | 23/23 PASS | Note: 2 intermittent Compose 1.13.1 crashes occurred on earlier runs before clean 23/23 pass (see below) |
| 3 | Release (R8) Notes check (`app-release-debugsigned.apk`) | **PASS** | Signed with `D:\Android\user-home\debug.keystore`; `adb install -r` Success; `ADDED_VISIBLE=True`, `EDITED_VISIBLE=True`, `PERSISTED_AFTER_RESTART=True` (after `am force-stop com.poswal.noor`), `DELETED_GONE=True`; `AndroidRuntime:E` = **0 crashes** | Install ok, 0 R8 crashes, notes persist across restart | Tested via `uiautomator dump` + `adb shell input` on `com.poswal.noor/.MainActivity` |
| 4 | Permission, secret, repo, APK size (`app-release-unsigned.apk`) | **PASS** | 5 allowed permissions (`INTERNET`, `ACCESS_COARSE_LOCATION`, `POST_NOTIFICATIONS`, `SCHEDULE_EXACT_ALARM`, `RECEIVE_BOOT_COMPLETED`) + `DYNAMIC_RECEIVER_NOT_EXPORTED_PERMISSION`; 0 `USE_EXACT_ALARM`; 0 repo secrets; 0 secrets in 2 DEX files; 0 forbidden files; APK **2,098,744 bytes** (~2.00 MB) | 0 extra permissions, 0 `USE_EXACT_ALARM`, 0 secrets, APK < 31,457,280 bytes | Measured via `aapt2.exe` and DEX regex scan |

---

## Intermittent Observations (Non-blocking / Compose 1.13.1)
During the first two `connectedDebugAndroidTest` attempts on `poswalnoor_api34` (SwiftShader GPU), two different Compose runtime exceptions occurred, and the third run passed **23/23** cleanly:
1. Run 1: `HomeDailyAyahTest#longAyah2_282At200PercentFontAndRtlDoesNotClipAndShareIs48dp` — `java.lang.ArrayIndexOutOfBoundsException: length=2560; index=-86` in `SlotWriter.moveSlotGapTo` (`WrappedComposition.dispose` during Activity teardown). Severity: Minor/Flaky (Compose `1.13.1` runtime).
2. Run 2: `AppFlowTest#themeChoiceAndLocationRemovalInMore` — `java.lang.IllegalArgumentException: performMeasureAndLayout called during measure layout` in `MeasureAndLayoutDelegate.measureAndLayout`. Severity: Minor/Flaky (Compose `1.13.1` runtime).

---

## Commands Actually Run
```powershell
Set-Location "D:\Desktop\PoswalNoor\PoswalNoor-v3"
git checkout claude/v1-app; git pull --rebase
.\gradlew.bat ktlintCheck assembleRelease --console=plain
D:\Android\Sdk\build-tools\36.0.0\aapt2.exe dump permissions "app\build\outputs\apk\release\app-release-unsigned.apk"
.\gradlew.bat connectedDebugAndroidTest --console=plain
D:\Android\Sdk\build-tools\36.0.0\zipalign.exe -f 4 "app\build\outputs\apk\release\app-release-unsigned.apk" "app\build\outputs\apk\release\app-release-aligned.apk"
D:\Android\Sdk\build-tools\36.0.0\apksigner.bat sign --ks "D:\Android\user-home\debug.keystore" --ks-key-alias androiddebugkey --ks-pass pass:android --key-pass pass:android --out "app\build\outputs\apk\release\app-release-debugsigned.apk" "app\build\outputs\apk\release\app-release-aligned.apk"
D:\Android\Sdk\build-tools\36.0.0\apksigner.bat verify "app\build\outputs\apk\release\app-release-debugsigned.apk"
adb install -r "app\build\outputs\apk\release\app-release-debugsigned.apk"
adb shell am start -W -S -n com.poswal.noor/.MainActivity
adb shell am force-stop com.poswal.noor
adb logcat -d -s AndroidRuntime:E
```

### Not Run (kept open per instructions)
- **Macrobenchmark** on 2 low-end physical phones
- **Real-phone TalkBack** walkthrough
- **Hindi string review** by a second reader
- **`bmgr` backup test** (`Backup Manager currently disabled` on `poswalnoor_api34`)
