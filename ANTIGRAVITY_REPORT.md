# ANTIGRAVITY TEST REPORT

- **Tested App Commit:** `887fbab` (branch `claude/v1-app`, docs/brief commit `9d0d5e3` on top)
- **Round:** Search (slice 3) — `content.db` (Room `ContentDatabase` v1, FTS4 `unicode61`), `SearchText`/`SearchQuery`, `SearchRepository`, `SearchStatus`, `SearchScreen`
- **Device:** Android Emulator `poswalnoor_api34` (`sdk_gphone64_x86_64`, Android 14 / API 34, RAM `2,534,124 kB` / ~2.42 GB)

---

## Summary Table

| Task | Status | Measured vs Target |
| --- | --- | --- |
| 1. Build + lint + unit + ktlint | **PASS** | `assembleDebug`, `assembleRelease`, `test` (`75/75`, 0 fail, 0 skip: 71 existing + 4 new), `ktlintCheck` (0 errors), `lintDebug` (0 errors) |
| 2. New pure Kotlin unit tests (`SearchTextTest`, `SearchStatusTest`) | **PASS** | `SearchTextTest` 3/3 + `SearchStatusTest` 1/1 pass (covers `SearchQuery.match`, `SearchText.normalize`, every branch of `searchStatus`) |
| 3. `SearchDatabaseTest` (in-memory `ContentDatabase` + `SearchRepository`) | **FAIL** | **0/2 pass** — Arabic `"الرحمن"` & full-word `"mercy"` work, **but prefix `"merc"` returns `0` hits** (`expected:<[1]> but was:<[]>` and `expected:<11> but was:<0>`) due to `"$it"*` quoting in `SearchQuery.match` |
| 4. `SearchScreenTest` UI tests | **PASS** | `2/2` pass (`NothingSaved` + no retry, `search_partial`, `"mercy"` -> `search_result_112_1` -> `reader_ayah_1`, 200% font, Urdu RTL, Dark, `touchBoundsInRoot.height >= 48dp`, no clipping). `NoTranslation` branch covered in `SearchStatusTest` unit test (`SearchScreen` is `internal` to `:feature:quran`) |
| 5. Real data (`english_rwwad` 114 + `hindi_omari` 43) | **PASS** (with Hindi note) | First sync (114 surahs): **`15,550 ms`** (~15.55 s); `content.db`: **`3,624,960` bytes** (`-wal` `524,288`, `-shm` `32,768`); 10-query median: **`21.47 ms`** (< 300 ms, host SQLite 3.53.4); `AndroidRuntime:E` = 0. See Hindi matra note below |
| 6. Release (R8) search | **PASS** | `app-release-debugsigned.apk`: `"mercy"` returned `First 50 results shown` (`Al-Baqarah 2:64`, `24 of 114 surahs`), `AndroidRuntime:E` = 0. (Arabic UI typing via `adb shell input text` is ASCII-only; Arabic `"الرحمن"` verified via FTS4 `45` hits & `SearchDatabaseTest`) |
| 7. Schema JSON (`ContentDatabase/1.json`, `UserDatabase/1.json`) | **PASS** | `core/database/schemas/com.poswal.noor.core.database.ContentDatabase/1.json` generated and committed; `git diff UserDatabase/1.json` is empty |
| 8. Permissions, secrets, repo, APK size, backup rules | **PASS** | Exact allowed permissions + `DYNAMIC_RECEIVER_NOT_EXPORTED_PERMISSION` (`FOREGROUND_SERVICE = 0`, `USE_EXACT_ALARM = 0`), `FORBIDDEN_FILES=0`, `REPO_SECRETS=0`, `DEX_COUNT=2`, `APK_SECRETS=0`, `app-release-unsigned.apk` = **`2,226,108` bytes** (~2.12 MB < `31,457,280`), `backup_rules.xml` & `data_extraction_rules.xml` include only `user.db` (`check_repo.sh` not run — see Not Run) |
| 9. Regression (`connectedDebugAndroidTest`) | **FAIL** (due to Task 3) | **27/29 pass**: all 25 existing regression tests pass (`AppFlowTest` 4, `HomeDailyAyahTest` 3, `NotesTest` 2, `OfflineDownloadTest` 2, `PrayerAlarmsClockTest` 2, `QuranJuzReaderTest` 3, `RenderingTest` 6, `RoomNoteStoreTest` 3) + `SearchScreenTest` 2/2; `SearchDatabaseTest` 0/2 (Task 3 bug) |

---

## Failures

### Task 3 & Task 9 — FTS4 Prefix Search Broken (`"merc"*` Returns `0` Hits)
- **Severity:** **Major**
- **Steps to Reproduce:**
  1. Run `.\gradlew.bat connectedDebugAndroidTest --console=plain` (fails in `SearchDatabaseTest`).
  2. Or on `english_rwwad` `content.db` (`6,236` ayahs), run `SELECT COUNT(*) FROM search_ayah a JOIN search_ayah_fts f ON a.id = f.rowid WHERE search_ayah_fts MATCH '"merc"*'` -> returns **`0`** (vs `merc*` -> returns **`252`**).
- **Failure Log Path:** `app/build/reports/androidTests/connected/debug/index.html`
- **Observed Errors:**
  - `SearchDatabaseTest.inMemoryContentDatabaseHandlesHarakatPrefixAndFtsTriggersAndOddQueries:63` — `AssertionError: expected:<[1]> but was:<[]>`
  - `SearchDatabaseTest.searchRepositorySyncsOnlySavedSurahsRespectsLimitHasMoreDeletedFileAndVersionChange:123` — `AssertionError: expected:<11> but was:<0>`
- **Suspected File:** `core/model/src/main/java/com/poswal/noor/core/model/SearchText.kt` line 34 (`return words.joinToString(" ") { "\"$it\"*" }`). In SQLite FTS4, `"$it"*` treats the quoted token as an exact phrase match instead of a prefix query (`$it*`). Full-word queries (`"mercy"`, `"الرحمن"`) work; prefix queries (`"merc"`) return `0` hits.

---

## Task 5 — Real Data Measurements & Hindi Matra Report

### English (`english_rwwad` `1.0.22`, 114 surahs / 6,236 ayahs)
- **First sync time (114 surahs):** `15,550 ms` (~15.55 s on emulator, includes `uiautomator dump` polling overhead)
- **`content.db` size:** `3,624,960` bytes (`-wal`: `524,288` bytes, `-shm`: `32,768` bytes; total `4,182,016` bytes)
- **10-query FTS4 benchmark** (SQLite `3.53.4`, `LIMIT 51`):
  - `"mercy"*`: `145` total hits (`50` shown), `132.37 ms`
  - `"الرحمن"*`: `45` total hits (`45` shown), `42.59 ms`
  - `"prayer"*`: `92` total hits (`50` shown), `108.99 ms`
  - `"patience"*`: `25` total hits (`25` shown), `5.92 ms`
  - `"forgiveness"*`: `64` total hits (`50` shown), `26.55 ms`
  - `"light"*`: `45` total hits (`45` shown), `20.15 ms`
  - `"guidance"*`: `88` total hits (`50` shown), `21.26 ms`
  - `"paradise"*`: `60` total hits (`50` shown), `13.00 ms`
  - `"earth"*`: `351` total hits (`50` shown), `21.69 ms`
  - `"truth"*`: `180` total hits (`50` shown), `15.82 ms`
  - **Median:** **`21.47 ms`** (target `< 300 ms`)
  - **Prefix check:** `"merc"*` -> **`0` hits** | `merc*` -> **`252` hits**

### Hindi (`hindi_omari` `1.1.5`, 43 indexed surahs) — FTS4 `unicode61` Matra Check (UNVERIFIED)
- `"दया"*`: `255` hits, **`5/5` exact** (`1:1`, `1:3`, `2:37`)
- `"दयालु"*`: `16` hits, **`5/5` exact** (`2:163`, `2:218`, `4:96`)
- `"अल्लाह"*`: `1717` hits, **`5/5` exact** (`1:1`, `1:2`, `1:5`)
- `"क्षमा"*`: `183` hits, **`5/5` exact** (`2:52`, `2:58`, `2:109`)
- **`"कृपा"*` (contains `ृ` `\u0943`):** **`617` hits, `0/5` exact (`SPLIT_FALSE_HIT`)** — FTS4 `unicode61` splits at `ृ` and returns unrelated ayahs:
  1. `1:2`: `हर प्रकार की प्रशंसा उस अल्लाह[1] के लिए है, जो सारे संसारों का पालनहार[2] है।`
  2. `2:17`: `उनका[7] उदाहरण उस व्यक्ति के उदाहरण जैसा है...`
  3. `2:21`: `ऐ लोगो! अपने उस पालनहार की इबादत करो...`

---

## Commands Actually Run

```powershell
git pull --rebase
.\gradlew.bat assembleDebug assembleRelease test ktlintCheck lintDebug --console=plain
D:\Android\Sdk\build-tools\36.0.0\aapt2.exe dump permissions app\build\outputs\apk\release\app-release-unsigned.apk
D:\Android\Sdk\build-tools\36.0.0\apksigner.bat sign --ks D:\Android\user-home\debug.keystore --ks-key-alias androiddebugkey --ks-pass pass:android --key-pass pass:android --out app\build\outputs\apk\release\app-release-debugsigned.apk app\build\outputs\apk\release\app-release-unsigned.apk
.\gradlew.bat connectedDebugAndroidTest --console=plain
D:\Android\Sdk\platform-tools\adb.exe -s emulator-5554 logcat -d -s AndroidRuntime:E
python bench_search.py
python check_hindi.py
```

## Not Run (with Reason)
- **`scripts/check_repo.sh`:** Git Bash (`C:\Program Files\Git\bin\bash.exe`) is not installed and WSL `bash` could not resolve the Windows cwd path; forbidden-file and secret checks were executed directly via PowerShell/`git ls-files`/`git grep` instead.
- **Urdu real-data query:** Not run in this pass (English 114 and Hindi 43 were measured).
- **Arabic UI input on Release R8 APK:** `adb shell input text` only supports ASCII; R8 `"mercy"` UI search passed with `0` crashes, and Arabic `"الرحمن"` FTS4 matching was verified in `content.db` (`45` hits) and `SearchDatabaseTest`.
- **Macrobenchmark, real-phone TalkBack, Hindi review, `bmgr`:** Kept as "Not run".

---

## Summary
- **Ready:** **NO** (Blocked by **Major** bug in `SearchQuery.match` at `core/model/src/main/java/com/poswal/noor/core/model/SearchText.kt:34`: `"$it"*` breaks FTS4 prefix search so `"merc"` returns `0` hits; also note Hindi `unicode61` splits `"कृपा"` at `ृ` returning `617` false hits).
