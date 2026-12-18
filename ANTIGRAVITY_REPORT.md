# ANTIGRAVITY_REPORT.md

**Repo:** `https://github.com/officialtofeekposwal/PoswalNoor-v3`  
**App Branch / Commit Tested:** `claude/v1-app` (`f98cbb1`)  
**Date:** 2026-12-18  

---

## Summary: Ready for Next Phase?
**NO.**

- **FAIL in Task 1 (`ktlintCheck`):** 8 `standard:class-signature` ktlint violations in Claude's new app code (`NoteStore.kt` and `NoteEntity.kt`) fail CI lint (`ktlintCheck`).
- **Remaining open items:** Release-build (R8) note persistence could not be installed/tested because `app-release-unsigned.apk` has no signing certificate (`INSTALL_PARSE_FAILED_NO_CERTIFICATES`), `bmgr` backup on `poswalnoor_api34` is disabled (`Backup is not allowed`), and prior-round gates (Macrobenchmark on 2 low-end phones, real-phone TalkBack walkthrough, Hindi string review) remain open.
- **All functional & test suites PASS:** 65/65 unit tests PASS, `lintDebug` 0 errors, **23/23 `connectedDebugAndroidTest` PASS** on `poswalnoor_api34` (including `RoomNoteStoreTest` 3/3 and `NotesTest` 2/2).

---

## Device / Emulator Used
- **Emulator:** `poswalnoor_api34` (`emulator-5554`, `sdk_gphone64_x86_64`, `system-images;android-34;google_apis;x86_64`)
- **Android Version:** 14 (API 34)
- **RAM:** `2534120 kB` (~2.42 GB)
- **Host:** Windows 10.0.26300, OpenJDK 21.0.12.1

---

## Test Results Table (Slice 2: Notes with Room, Tasks 1–14)

| # | Task | Status | Measured Value | Target | Notes |
| --- | --- | --- | --- | --- | --- |
| 1 | `assembleDebug assembleRelease test ktlintCheck lintDebug` | **FAIL (`ktlintCheck`) / PASS (build, unit, lint)** | `assembleDebug` + `assembleRelease`: 0 errors; `test`: **65/65 PASS** (0 failures, 0 errors, 0 skipped); `lintDebug`: 0 errors (17 warnings/info); `ktlintCheck`: **8 errors** in app code | 0 errors across build, unit tests, lint, ktlint | See FAIL details below (`NoteStore.kt`, `NoteEntity.kt`) |
| 2 | Schema JSON (`core/database/schemas/.../1.json`) | **PASS** | Generated & committed: `version: 1`, `tableName: "note"`, 4 columns (`kind`, `ref`, `text`, `updated_at`), `primaryKey: ["kind", "ref"]` | Valid v1 schema JSON committed | Fixture only |
| 3 | `NoteRules` unit test (`NoteRulesTest`) | **PASS** | Included in 65/65 unit tests PASS | `clean` trim/blank/2000 ok, 2001 throws `IllegalArgumentException` | `core/model/src/test/.../NoteRulesTest.kt` |
| 4 | `InMemoryNoteStore` unit test (`InMemoryNoteStoreTest`) | **PASS** | Included in 65/65 unit tests PASS | Prefix isolation, update, blank=delete, delete, invalid ref throws, fake `now` | `core/data/src/test/.../InMemoryNoteStoreTest.kt` |
| 5 | `RoomNoteStore` / `NoteDao` androidTest (`RoomNoteStoreTest`) | **PASS** | **3/3 PASS** in `0.328s` on `emulator-5554` | In-memory `NoteDao` prefix/update/delete, two instances on same DB file, `RoomNoteStore.create(context)` | Added `androidTestImplementation(project(":core:database"))` in `app/build.gradle.kts` |
| 6 | Reader UI: note add/edit/delete/blank-delete/restart | **PASS (Debug) / NOT RUN (Release R8)** | `NotesTest` **2/2 PASS** in `12.090s`; `RoomNoteStoreTest` file persistence PASS; Release APK install failed (`INSTALL_PARSE_FAILED_NO_CERTIFICATES`) | Persist, delete hides `reader_note_1`, counter accurate, R8 release check | `app-release-unsigned.apk` is unsigned |
| 7 | Surah isolation (`reader_note_N` across surahs) | **PASS** | Verified in `NotesTest#addEditDeleteBlankDeleteAndSurahIsolation` (Surah 2 vs Surah 1) & `RoomNoteStoreTest` (`2:` vs `20:`) | No cross-surah mixing | PASS |
| 8 | Screenshot / UI Light + Dark (`note_dialog`, `reader_note_N`) | **PASS** | `NotesTest` Light & Dark assertions PASS | No clipping or overlap | Compose UI assertions on `emulator-5554` |
| 9 | 200% font scale, RTL (`ar`, `ur`), 2,000-char note | **PASS** | `NotesTest#longNote2000Chars200PercentFontAndRtlInDarkDoNotClip` PASS | No clipping, dialog scrolls, RTL direction | Tested with `fontScale = 2f`, `LayoutDirection.Rtl`, `Dark`, 2,000-char placeholder |
| 10 | Contrast (`reader_note_N` `onSurface` on `surface` & `surfaceVariant`) | **PASS** | `surface`: Light **15.95:1**, Dark **13.88:1**; `surfaceVariant`: Light **12.94:1**, Dark **12.24:1** | >= 4.5:1 | Measured in `ContrastTest` |
| 11 | TalkBack labels & custom actions | **PASS (Semantics)** | `NotesTest` verifies `Add note` / `Edit note` custom actions & dialog tags; `reader_note_N` tagged | No unlabeled controls | Real physical phone TalkBack walkthrough still open |
| 12 | Regression (`connectedDebugAndroidTest`) | **PASS** | **23/23 PASS** (`AppFlowTest` 4/4 in 40.605s, `HomeDailyAyahTest` 3/3 in 9.383s, `NotesTest` 2/2 in 12.090s, `PrayerAlarmsClockTest` 2/2 in 2.249s, `QuranJuzReaderTest` 3/3 in 9.311s, `RenderingTest` 6/6 in 9.005s, `RoomNoteStoreTest` 3/3 in 0.328s) | 18+ existing + new tests PASS | Updated `AppFlowTest` (`waitForText(Quran)` before click to remove race) |
| 13 | Backup (`bmgr` + `backup_rules.xml`) | **NOT RUN** | `bmgr enabled` -> `Backup Manager currently disabled`; `bmgr backupnow com.poswal.noor.debug` -> `Backup is not allowed` | Verify `user.db` / `user.db-wal` backup | `backup_rules.xml` includes `user.db` only (does not list `user.db-wal`) |
| 14 | Permission, secret, repo, APK size | **PASS** | 5 allowed permissions + `DYNAMIC_RECEIVER_NOT_EXPORTED_PERMISSION` (0 `USE_EXACT_ALARM`); 0 repo secrets; 0 secrets in 2 DEX files; 0 forbidden files; APK **2,098,744 bytes** (~2.00 MB) | 0 extra permissions, 0 secrets, 0 data files, APK < 31,457,280 bytes | Measured on `app-release-unsigned.apk` |

---

## Every FAIL (with Details)

1. **`ktlintCheck` failed on `NoteStore.kt` (3 violations) — Minor / CI-gate blocker**
   - **Steps to reproduce:** Run `.\gradlew.bat ktlintCheck` on `claude/v1-app` (`f98cbb1`).
   - **Log / Report path:** `core/data/build/reports/ktlint/ktlintMainSourceSetCheck/ktlintMainSourceSetCheck.txt`
   - **Suspected file:** `core/data/src/main/java/com/poswal/noor/core/data/NoteStore.kt` (lines 38–39: `standard:class-signature` — `No whitespace expected between opening parenthesis and first parameter name`, `Single whitespace expected before parameter`, `No whitespace expected between last parameter and closing parenthesis`).
   - **Severity:** Minor (breaks CI `ktlintCheck` gate).

2. **`ktlintCheck` failed on `NoteEntity.kt` (5 violations) — Minor / CI-gate blocker**
   - **Steps to reproduce:** Run `.\gradlew.bat ktlintCheck` on `claude/v1-app` (`f98cbb1`).
   - **Log / Report path:** `core/database/build/reports/ktlint/ktlintMainSourceSetCheck/ktlintMainSourceSetCheck.txt`
   - **Suspected file:** `core/database/src/main/java/com/poswal/noor/core/database/NoteEntity.kt` (lines 9–12: `standard:class-signature` — 5 formatting errors on primary constructor parameters).
   - **Severity:** Minor (breaks CI `ktlintCheck` gate).

---

## Commands Actually Run
```powershell
Set-Location "D:\Desktop\PoswalNoor\PoswalNoor-v3"
git checkout claude/v1-app; git pull --rebase
.\gradlew.bat assembleDebug assembleRelease test lintDebug ktlintCheck --continue --console=plain
.\gradlew.bat test :app:ktlintCheck --console=plain
.\gradlew.bat :app:ktlintCheck connectedDebugAndroidTest --console=plain
D:\Android\Sdk\build-tools\36.0.0\aapt2.exe dump permissions "app\build\outputs\apk\release\app-release-unsigned.apk"
adb install -r "app\build\outputs\apk\release\app-release-unsigned.apk"
adb shell bmgr enabled
adb shell bmgr backupnow com.poswal.noor.debug
```

### Could NOT Run (with Reason)
- **Task 6 on Release APK (R8 on):** `adb install -r app\build\outputs\apk\release\app-release-unsigned.apk` failed with `INSTALL_PARSE_FAILED_NO_CERTIFICATES` because the release APK is unsigned.
- **Task 13 (`bmgr` backup test):** `Backup Manager currently disabled` / `Backup is not allowed` on `poswalnoor_api34` emulator.
- **Prior-round open items:** Macrobenchmark on 2 physical low-end phones, real-phone TalkBack walkthrough, and Hindi string review by a second reader.
