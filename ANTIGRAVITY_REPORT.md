# ANTIGRAVITY TEST REPORT

- **Tested App Commit:** `e18d713` (branch `claude/v1-app`, docs commit `2da7cfa` on top)
- **Round:** Offline download, part 1 (WorkManager 2.12.0, `ACCESS_NETWORK_STATE`, `QuranDownloader`, `DownloadCard`, `DownloadSection`)
- **Device:** Android Emulator `poswalnoor_api34` (`sdk_gphone64_x86_64`, Android 14 / API 34, RAM `2,534,124 kB` / ~2.42 GB)

---

## Summary Table

| Task | Status | Measured vs Target |
| --- | --- | --- |
| 1. Build + lint + unit + ktlint | **PASS** | `assembleDebug`, `assembleRelease`, `test` (71/71: 65 existing + 6 new, 0 fail, 0 skip), `ktlintCheck` (0 errors), `lintDebug` (0 errors) |
| 2. Release APK permissions | **FAIL** | 2 extra permissions merged by WorkManager 2.12.0 (`WAKE_LOCK`, `FOREGROUND_SERVICE`) vs `scripts/allowed_permissions.txt`; `USE_EXACT_ALARM = 0` |
| 3. `QuranDownloaderTest` (unit) | **PASS** | 5/5 tests pass (114 save, skip cached, 1 fail->pass, 3 fail->`IOException` + saved kept, `onProgress` sequence, cancellation, fake `pause`) |
| 4. `DownloadCardTest` (unit) | **PASS** | 1/1 test passes (`Saved`, `Progress` running/waiting, `Stopped`, `Offer` idle & with saved count) |
| 5. Download block UI test | **PASS** | `offer -> status/progress -> cancel -> offer` verified in Compose test + real-network 114 -> `Saved for offline use` |
| 6. Full download size, time & offline reader | **PASS** | `english_rwwad` `1.0.22`: 114 files, `5,492,721` bytes (`5.24 MiB` / `5.49 MB`, `du -sk = 6052` KB), `< 90s` active download; Surah 2 & Surah 114 open in Airplane Mode |
| 7. `am force-stop` mid-download & resume | **PASS** | Force-stopped at 17 files; relaunched -> WorkManager resumed (`40 of 114`); canceled at 51 -> Offer showed `51 of 114 surahs saved`; resumed to 114/114 |
| 8. Light/Dark, 200% font, RTL, 48dp touch | **PASS** | `OfflineDownloadTest`: 200% font + RTL + Dark = 0 clipped text; `touchBoundsInRoot.height >= 48dp` for Offer & Cancel (M3 `Button` visual height is 40dp, touch target 48dp) |
| 9. TalkBack semantics | **PASS** | Non-empty `SemanticsProperties.Text` verified on `quran_download_offer`, `quran_download_status`, `quran_download_cancel`, `quran_download_saved` |
| 10. Release (R8) APK download | **PASS** | `app-release-debugsigned.apk` installed & ran download (`Downloading… 5 of 114 surahs saved`); `AndroidRuntime:E` = 0 |
| 11. Connected regression + new UI tests | **PASS** | 25/25 pass (`AppFlowTest` 4, `HomeDailyAyahTest` 3, `NotesTest` 2, `OfflineDownloadTest` 2, `PrayerAlarmsClockTest` 2, `QuranJuzReaderTest` 3, `RenderingTest` 6, `RoomNoteStoreTest` 3) |
| 12. Secrets, repo hygiene & release APK size | **PASS** | `FORBIDDEN_FILES=0`, `REPO_SECRETS=0`, `DEX_COUNT=2`, `APK_SECRETS=0`; `app-release-unsigned.apk` = `2,202,432` bytes (~2.10 MB < `31,457,280` bytes) |

---

## Failures

### Task 2 — Extra Permissions Merged in Release APK (`WAKE_LOCK`, `FOREGROUND_SERVICE`)
- **Severity:** Blocker
- **Steps to Reproduce:**
  1. Run `.\gradlew.bat assembleRelease --console=plain`
  2. Run `D:\Android\Sdk\build-tools\36.0.0\aapt2.exe dump permissions app\build\outputs\apk\release\app-release-unsigned.apk`
  3. Compare output against `scripts/allowed_permissions.txt`
- **Observed Merged Permissions:**
  - `android.permission.INTERNET`
  - `android.permission.ACCESS_NETWORK_STATE`
  - `android.permission.ACCESS_COARSE_LOCATION`
  - `android.permission.POST_NOTIFICATIONS`
  - `android.permission.SCHEDULE_EXACT_ALARM`
  - `android.permission.RECEIVE_BOOT_COMPLETED`
  - `android.permission.WAKE_LOCK` *(NOT in `scripts/allowed_permissions.txt`)*
  - `android.permission.FOREGROUND_SERVICE` *(NOT in `scripts/allowed_permissions.txt`)*
  - `com.poswal.noor.DYNAMIC_RECEIVER_NOT_EXPORTED_PERMISSION`
  - `USE_EXACT_ALARM`: `0`
- **Suspected File:** `app/src/main/AndroidManifest.xml` / WorkManager 2.12.0 manifest merger (`androidx.work:work-runtime-ktx`). Needs `tools:node="remove"` (if unused) or owner sign-off to update `scripts/allowed_permissions.txt` and privacy docs.

---

## Commands Actually Run

```powershell
git pull --rebase
.\gradlew.bat assembleDebug assembleRelease test ktlintCheck lintDebug --console=plain
D:\Android\Sdk\build-tools\36.0.0\aapt2.exe dump permissions app\build\outputs\apk\release\app-release-unsigned.apk
.\gradlew.bat connectedDebugAndroidTest --console=plain
.\gradlew.bat ktlintCheck --console=plain
D:\Android\Sdk\build-tools\36.0.0\apksigner.bat sign --ks D:\Android\user-home\debug.keystore --ks-key-alias androiddebugkey --ks-pass pass:android --key-pass pass:android --out app\build\outputs\apk\release\app-release-debugsigned.apk app\build\outputs\apk\release\app-release-unsigned.apk
D:\Android\Sdk\platform-tools\adb.exe -s emulator-5554 install -r app\build\outputs\apk\release\app-release-debugsigned.apk
D:\Android\Sdk\platform-tools\adb.exe -s emulator-5554 logcat -d -s AndroidRuntime:E
```

## Not Run (with Reason)
- **Macrobenchmark, real-phone TalkBack, Hindi review, `bmgr`:** Kept as "Not run" per round instructions.

---

## Summary
- **Ready for next phase:** **NO** (Blocked by Task 2: WorkManager 2.12.0 merged `WAKE_LOCK` and `FOREGROUND_SERVICE` into the release APK manifest outside `scripts/allowed_permissions.txt`).
