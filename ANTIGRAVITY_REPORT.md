# ANTIGRAVITY TEST REPORT

- **Tested App Commit:** `3912f6e` (branch `claude/v1-app`; previous report `37cd272` tested `a51b26d`)
- **Round:** `ktlint` formatting fix of `isIndicMark` in `SearchText.kt` + on-emulator SQLite latency measurement
- **Device:** Android Emulator `poswalnoor_api34` (`sdk_gphone64_x86_64`, Android 14 / API 34, RAM `2,534,124 kB` / ~2.42 GB, built-in `sqlite3 3.39.2`)

---

## Summary Table

| Task | Status | Measured vs Target |
| --- | --- | --- |
| 1. Build + lint + unit + ktlint | **PASS** | `assembleDebug`, `assembleRelease`, `test` (**`76/76`**, 0 fail, 0 skip), `ktlintCheck` (**0 errors**), `lintDebug` (**0 errors**) |
| 2. Regression (`connectedDebugAndroidTest`) | **PASS** | **`30/30` pass** (25 existing + 3 `SearchDatabaseTest` + 2 `SearchScreenTest`, 0 fail, 0 skip) |
| 3. Search accuracy check (EN `"merc*"`, HI `"कृपा"`) | **PASS** | On emulator `sqlite3 3.39.2`: EN `"merc*"` = **`252` hits**; Hindi `"कृपा"` = **`8` hits, `5/5` exact** (`2:157`, `3:103`, `3:170`, `3:171`, `4:70`) |
| 4. On-emulator 10-query FTS4 latency (no `uiautomator` polling) | **FAIL** (perf) | Median **`347 ms`** vs target `< 300 ms` (measured via Android 14 `sqlite3 3.39.2` `.timer on` on `poswalnoor_api34` with 3-translation `10.27 MB` `content.db`; see breakdown below) |
| 5. Permissions, secrets, APK size, backup rules | **PASS** | Exact allowed list + `DYNAMIC_RECEIVER_NOT_EXPORTED_PERMISSION` (`FOREGROUND_SERVICE = 0`, `USE_EXACT_ALARM = 0`), `FORBIDDEN_FILES=0`, `REPO_SECRETS=0`, `DEX_COUNT=2`, `APK_SECRETS=0`, `app-release-unsigned.apk` = **`2,226,108` bytes** (~2.12 MB < `31,457,280`), backup rules include only `user.db` |

---

## Task 4 — On-Emulator SQLite `3.39.2` Latency Breakdown

- **Method:** Pushed the real 3-translation `content.db` (`10,272,768` bytes: `english_rwwad` 114 + `hindi_omari` 24 + `urdu_junagarhi` 40) to `/data/local/tmp/content_bench.db` on `emulator-5554` and ran the exact FTS4 queries directly in Android's built-in `/system/bin/sqlite3` (`3.39.2`) with `.timer on` (zero `uiautomator` polling, zero host SQLite). Note: `merc` query in the script ran without `LIMIT 51` (full count of 252).
- **Raw timings:**
  - `earth` (`51` rows): `91 ms`
  - `mercy` (`51` rows): `129 ms`
  - `prayer` (`51` rows): `129 ms`
  - `guidance` (`51` rows): `193 ms`
  - `forgiveness` (`51` rows): `345 ms`
  - `paradise` (`51` rows): `349 ms`
  - `light` (`51` rows): `415 ms`
  - `patience` (`25` rows): `465 ms`
  - `merc` (full `COUNT` = `252`): `621 ms`
  - `ar_rahman` (`45` rows): `676 ms`
- **Median:** `(345 + 349) / 2` = **`347 ms`** (target `< 300 ms`).

---

## Failures

### Task 4 — Median Search Latency Slightly Above 300 ms on Emulator
- **Severity:** **Minor** (performance on low-RAM x86_64 emulator with 3 translations indexed in `content.db`; no crash or wrong results)
- **Steps to Reproduce:** Push `content.db` (10.27 MB, 3 translations) to `poswalnoor_api34` and run `sqlite3 /data/local/tmp/content_bench.db < bench.sql`.
- **Log Path:** Command output captured in session log.
- **Suspected File:** `core/database/src/main/java/com/poswal/noor/core/database/SearchDao.kt` (FTS4 prefix `*` queries over 3 indexed translations scan more index terms when fewer than 51 hits exist; e.g. `ar_rahman` `676 ms`, `patience` `465 ms`). Suggest re-measuring on a physical phone and/or single-translation `content.db` with `LIMIT 51` for `merc`.

---

## Commands Actually Run

```powershell
git pull --rebase
.\gradlew.bat assembleDebug assembleRelease test ktlintCheck lintDebug --console=plain
D:\Android\Sdk\build-tools\36.0.0\aapt2.exe dump permissions app\build\outputs\apk\release\app-release-unsigned.apk
.\gradlew.bat connectedDebugAndroidTest --console=plain
D:\Android\Sdk\platform-tools\adb.exe -s emulator-5554 push content.db /data/local/tmp/content_bench.db
D:\Android\Sdk\platform-tools\adb.exe -s emulator-5554 shell "sqlite3 /data/local/tmp/content_bench.db < /data/local/tmp/bench.sql; rm -f /data/local/tmp/content_bench.db /data/local/tmp/bench.sql"
```

## Not Run (with Reason)
- **Section 4b tools (`ocr`, `mobile-agent-testers`):** Held per instruction waiting for owner's "go".
- **Macrobenchmark, real-phone TalkBack, Hindi review, `bmgr`:** Kept as "Not run".

---

## Summary
- **Ready:** **YES** for code/CI/correctness (`ktlintCheck` 0 errors, `lintDebug` 0 errors, `76/76` unit tests, `30/30` connected tests, EN `"merc*"` 252 hits, Hindi `"कृपा"` 8 hits 5/5 exact, permissions/secrets/size/backup clean). Note Task 4 emulator latency median was **`347 ms`** vs `< 300 ms` target (`47 ms` over on 3-translation DB in `sqlite3 3.39.2`; worth checking on a real phone).
