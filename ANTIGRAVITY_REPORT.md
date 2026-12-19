# ANTIGRAVITY TEST REPORT

- **Tested App Commit:** `bcbceca` (branch `claude/v1-app`, docs/brief commit `e4cdeae` on top)
- **Round:** Offline download rest (mobile data switch, delete download, saved size)
- **Device:** Android Emulator `poswalnoor_api34` (`sdk_gphone64_x86_64`, Android 14 / API 34, RAM `2,534,124 kB` / ~2.42 GB)

---

## Summary Table

| Task | Status | Measured vs Target |
| --- | --- | --- |
| 1. Build + lint + unit + ktlint | **PASS** | `assembleDebug`, `assembleRelease`, `test` (**`77/77`**, 0 fail, 0 skip: 76 existing + 1 `QuranCacheManageTest`), `ktlintCheck` (0 errors), `lintDebug` (0 errors) |
| 2. New unit & instrumented tests (`QuranCacheManageTest`, `DownloadManageTest`) | **PASS** | `QuranCacheManageTest` 1/1 (`cachedBytes`, `deleteCached` isolation) + `DownloadManageTest` 3/3 (`SettingsStore.allowMobileData`, `SearchDao.deleteTranslation` + `SearchRepository.forget`, switch/delete UI) |
| 3. Mobile data switch UI + metered network | **PASS** | Switch visible on Offer/Progress (hidden on Saved), default OFF (`"Download for offline (Wi-Fi)"`), ON (`"Download for offline"`), `Role.Switch`, `>= 48dp` touch, 200% font, Urdu RTL, Dark, no clipping. Wi-Fi OFF + switch OFF -> **`Waiting for Wi-Fi… 0 of 114 surahs saved`**; toggle ON while waiting -> **`Downloading… 10 of 114 surahs saved`** (`1.9 MB`) |
| 4. Delete + saved size + Search after delete | **PASS** | Full 114 download -> **`Saved for offline use`**, **`Saved text uses 5.5 MB on this phone.`** (`5,492,721` bytes on disk); `Delete saved surahs` -> dialog -> `Keep`: unchanged (`5.5 MB`); `Delete`: card returns to **`Download for offline`**, size & saved gone; Search shows **`No surahs are saved on this phone yet.`** |
| 5. Regression (`connectedDebugAndroidTest`) + Release R8 | **PASS** | **`33/33` pass** (30 existing + 3 `DownloadManageTest`); Release R8 APK ran live metered download (114/114), Keep, Delete, and Search after delete with **`AndroidRuntime:E` = 0** |
| 6. Permissions, secrets, repo, size, backup | **PASS** | Exact allowed list + `DYNAMIC_RECEIVER_NOT_EXPORTED_PERMISSION` (`FOREGROUND_SERVICE = 0`, `USE_EXACT_ALARM = 0`), `FORBIDDEN_FILES=0`, `REPO_SECRETS=0`, `DEX_COUNT=2`, `APK_SECRETS=0`, `app-release-unsigned.apk` = **`2,231,068` bytes** (~2.13 MB < `31,457,280`), backup rules include only `user.db` |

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
.\gradlew.bat :app:connectedDebugAndroidTest --console=plain
D:\Android\Sdk\platform-tools\adb.exe -s emulator-5554 shell "svc wifi disable; svc data enable"
D:\Android\Sdk\platform-tools\adb.exe -s emulator-5554 logcat -d -s AndroidRuntime:E
```

## Not Run (with Reason)
- **Partial download delete / note persistence / re-download after delete / legacy `SettingsStore` file without `mobile_data` key:** Covered partially by `DownloadManageTest` (1-surah delete -> offer -> `size` gone) and `RoomNoteStore` separate `user.db`; full live end-to-end note + re-download + legacy DataStore file migration not separately scripted on emulator.
- **Section 4b tools (`ocr`, `mobile-agent-testers`):** Held per instruction waiting for owner's "go".
- **Macrobenchmark, real-phone TalkBack, Hindi review, `bmgr`:** Kept as "Not run".

---

## Summary
- **Ready:** **YES** (All 6 tasks pass on `bcbceca`; `77/77` unit tests, `33/33` connected tests, `ktlintCheck` 0 errors, `lintDebug` 0 errors, Release R8 live metered download + Keep/Delete + Search after delete verified with 0 crashes).
