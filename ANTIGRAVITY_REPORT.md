# ANTIGRAVITY TEST REPORT

- **Tested App Commit:** `06fac09` (branch `claude/v1-app`, docs commit `332e759` on top)
- **Round:** Offline download permissions fix (`FOREGROUND_SERVICE` removed via `tools:node="remove"`, `WAKE_LOCK` allowed)
- **Device:** Android Emulator `poswalnoor_api34` (`sdk_gphone64_x86_64`, Android 14 / API 34, RAM `2,534,124 kB` / ~2.42 GB)

---

## Summary Table

| Task | Status | Measured vs Target |
| --- | --- | --- |
| 1. Merged permissions (`aapt2 dump permissions`) | **PASS** | Exact match with `scripts/allowed_permissions.txt` + `DYNAMIC_RECEIVER_NOT_EXPORTED_PERMISSION`; `FOREGROUND_SERVICE = 0`, `USE_EXACT_ALARM = 0` |
| 2. Release (R8) download to 114/114 | **PASS** | `app-release-debugsigned.apk` downloaded all 114 surahs (`Saved for offline use`); `AndroidRuntime:E` = 0 |
| 3. Build + lint + unit + ktlint | **PASS** | `assembleDebug`, `assembleRelease`, `test` (`71/71`, 0 fail, 0 skip), `ktlintCheck` (0 errors), `lintDebug` (0 errors) |
| 4. Connected regression (`connectedDebugAndroidTest`) | **PASS** | `25/25` pass (`AppFlowTest` 4, `HomeDailyAyahTest` 3, `NotesTest` 2, `OfflineDownloadTest` 2, `PrayerAlarmsClockTest` 2, `QuranJuzReaderTest` 3, `RenderingTest` 6, `RoomNoteStoreTest` 3) |
| 5. Secrets, repo hygiene & release APK size | **PASS** | `FORBIDDEN_FILES=0`, `REPO_SECRETS=0`, `DEX_COUNT=2`, `APK_SECRETS=0`; `app-release-unsigned.apk` = `2,202,396` bytes (~2.10 MB < `31,457,280` bytes) |

---

## Task 1 — Exact Merged Permissions (`app-release-unsigned.apk`)

```text
package: com.poswal.noor
uses-permission: name='android.permission.INTERNET'
uses-permission: name='android.permission.ACCESS_NETWORK_STATE'
uses-permission: name='android.permission.ACCESS_COARSE_LOCATION'
uses-permission: name='android.permission.POST_NOTIFICATIONS'
uses-permission: name='android.permission.SCHEDULE_EXACT_ALARM'
uses-permission: name='android.permission.RECEIVE_BOOT_COMPLETED'
uses-permission: name='android.permission.WAKE_LOCK'
permission: com.poswal.noor.DYNAMIC_RECEIVER_NOT_EXPORTED_PERMISSION
uses-permission: name='com.poswal.noor.DYNAMIC_RECEIVER_NOT_EXPORTED_PERMISSION'
```

- `android.permission.FOREGROUND_SERVICE`: **not present**
- `android.permission.USE_EXACT_ALARM`: **0**

---

## Failures

None.

---

## Commands Actually Run

```powershell
git pull --rebase
.\gradlew.bat assembleDebug assembleRelease test ktlintCheck lintDebug --console=plain
D:\Android\Sdk\build-tools\36.0.0\aapt2.exe dump permissions app\build\outputs\apk\release\app-release-unsigned.apk
D:\Android\Sdk\build-tools\36.0.0\apksigner.bat sign --ks D:\Android\user-home\debug.keystore --ks-key-alias androiddebugkey --ks-pass pass:android --key-pass pass:android --out app\build\outputs\apk\release\app-release-debugsigned.apk app\build\outputs\apk\release\app-release-unsigned.apk
.\gradlew.bat connectedDebugAndroidTest --console=plain
D:\Android\Sdk\platform-tools\adb.exe -s emulator-5554 install -r app\build\outputs\apk\release\app-release-debugsigned.apk
D:\Android\Sdk\platform-tools\adb.exe -s emulator-5554 logcat -d -s AndroidRuntime:E
```

## Not Run (with Reason)
- **Macrobenchmark, real-phone TalkBack, Hindi review, `bmgr`:** Kept as "Not run" per round instructions.

---

## Summary
- **Ready for next phase:** **YES** (All 5 tasks pass on `06fac09`; `FOREGROUND_SERVICE` removed, `WAKE_LOCK` allowed, R8 release WorkManager download completed all 114 surahs with 0 crashes).
