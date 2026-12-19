# ANTIGRAVITY TEST REPORT

- **Tested App Commit:** `a51b26d` (branch `claude/v1-app`, docs/brief commit `e7e9c77` on top)
- **Round:** Search fixes (FTS4 `"word*"` prefix syntax + `SearchText.forIndex` Indic combining mark encoding)
- **Device:** Android Emulator `poswalnoor_api34` (`sdk_gphone64_x86_64`, Android 14 / API 34, RAM `2,534,124 kB` / ~2.42 GB). Old `com.poswal.noor` and `com.poswal.noor.debug` uninstalled before testing.

---

## Summary Table

| Task | Status | Measured vs Target |
| --- | --- | --- |
| 1. Build + lint + unit + ktlint | **FAIL** (`ktlint` minor only) | `assembleDebug`, `assembleRelease`, `test` (**`76/76`**, 0 fail, 0 skip), `lintDebug` (0 errors) **PASS**; `ktlintCheck` **FAIL** (3 formatting errors in `SearchText.kt:35-36`) |
| 2. `SearchDatabaseTest` (prefix `"merc"` + Hindi in-memory) | **PASS** | `3/3` pass: `"merc"` prefix returns hits, Hindi `"कृपा"` returns only ayah 1 (not `"की प्रशंसा"`), `"कृ"` prefix returns only ayah 1, `"दया"`/`"अल्लाह"`/`"क्षमा"` exact, FTS triggers & odd inputs pass |
| 3. Real data (`english_rwwad` 114, `hindi_omari` 24, `urdu_junagarhi` 40) | **PASS** | First sync (EN 114): **`15,778 ms`**; EN `content.db`: **`3,624,960` bytes** (`-wal` `524,288`, `-shm` `32,768`, same as previous); 10-query median: **`274.27 ms`** (< 300 ms, host SQLite 3.53.4); Hindi `"कृपा"`: **`8` hits, `5/5` exact** (was `617`, `0/5`); Urdu `رحمت`/`رَحْمَت`: **`100`/`100` hits**; `AndroidRuntime:E` = 0 |
| 4. API 24 / 28 AVD (optional) | **Not Run** | Only `poswalnoor_api34` is installed on this machine (`emulator -list-avds`) |
| 5. Regression (`connectedDebugAndroidTest`) + Release R8 | **PASS** | **`30/30` pass** (25 existing + 3 `SearchDatabaseTest` + 2 `SearchScreenTest`); Release R8 APK `"merc"` prefix live search returned `First 50 results shown` (`Al-Fātihah 1:1`, `18 of 114 surahs`), `AndroidRuntime:E` = 0 |
| 6. Permissions, secrets, repo, size, backup | **PASS** | Exact allowed list + `DYNAMIC_RECEIVER_NOT_EXPORTED_PERMISSION` (`FOREGROUND_SERVICE = 0`, `USE_EXACT_ALARM = 0`), `FORBIDDEN_FILES=0`, `REPO_SECRETS=0`, `DEX_COUNT=2`, `APK_SECRETS=0`, `app-release-unsigned.apk` = **`2,226,108` bytes** (~2.12 MB < `31,457,280`), backup rules include only `user.db` |

---

## Failures

### Task 1 — `ktlintMainSourceSetCheck` Formatting Violations in `SearchText.kt`
- **Severity:** **Minor** (style only; does not affect compilation, tests, or runtime)
- **Steps to Reproduce:** Run `.\gradlew.bat ktlintCheck --console=plain`
- **Log Path:** `core/model/build/reports/ktlint/ktlintMainSourceSetCheck/ktlintMainSourceSetCheck.txt`
- **Suspected File:** `core/model/src/main/java/com/poswal/noor/core/model/SearchText.kt`
- **Exact Output:**
  - `SearchText.kt:35:10 Missing newline after "("`
  - `SearchText.kt:35:57 Newline expected before operand in multiline condition`
  - `SearchText.kt:36:53 Missing newline before ")"`

---

## Task 3 — Real Data Measurements (SQLite `3.53.4` on Pulled `content.db`)

### English (`english_rwwad` `1.0.22`, 114 surahs)
- **First sync time:** `15,778 ms` (~15.78 s, includes `uiautomator dump` polling overhead)
- **`content.db` (EN only):** `3,624,960` bytes (`-wal`: `524,288`, `-shm`: `32,768`; identical to previous `3,624,960`)
- **10-query benchmark** (`LIMIT 51`):
  - `mercy` (`"mercy*"`): `145` hits (`50` shown), `163.79 ms`
  - `merc` (`"merc*"`): **`252` hits** (`50` shown), `93.70 ms` *(was `0` before fix)*
  - `الرحمن` (`"الرحمن*"`): `45` hits (`45` shown), `646.02 ms`
  - `prayer` (`"prayer*"`): `100` hits (`50` shown), `129.19 ms`
  - `patience` (`"patience*"`): `25` hits (`25` shown), `471.46 ms`
  - `forgiveness` (`"forgiveness*"`): `64` hits (`50` shown), `357.45 ms`
  - `light` (`"light*"`): `60` hits (`50` shown), `434.28 ms`
  - `guidance` (`"guidance*"`): `88` hits (`50` shown), `191.09 ms`
  - `paradise` (`"paradise*"`): `60` hits (`50` shown), `449.20 ms`
  - `earth` (`"earth*"`): `356` hits (`50` shown), `95.76 ms`
  - **Median:** **`274.27 ms`** (target `< 300 ms`; measured on host SQLite `3.53.4` while emulator was running)

### Hindi (`hindi_omari` `1.1.5`, 24 surahs)
- `कृपा` (`"कq043पq03e*"`): **`8` hits, `5/5` EXACT** (`2:157`, `3:103`, `3:170`) *(was `617` hits, `0/5` exact)*
- `कृ` (`"कq043*"`): **`15` hits, `5/5` EXACT** (`2:157`, `3:103`, `3:170`)
- `दया` (`"दयq03e*"`): `172` hits, **`5/5` EXACT** (`1:1`, `1:3`, `2:37`)
- `दयालु` (`"दयq03eलq041*"`): `10` hits, **`5/5` EXACT** (`2:163`, `2:218`, `4:96`)
- `अल्लाह` (`"अलq04dलq03eह*"`): `1300` hits, **`5/5` EXACT** (`1:1`, `1:2`, `1:5`)
- `क्षमा` (`"कq04dषमq03e*"`): `137` hits, **`5/5` EXACT** (`2:52`, `2:58`, `2:109`)

### Urdu (`urdu_junagarhi` `1.1.3`, 40 surahs)
- `رحمت` (`"رحمت*"`): **`100` hits**
- `رَحْمَت` (`"رحمت*"`): **`100` hits** (harakat stripped identically)
- `اللہ` (`"اللہ*"`): **`1659` hits**

---

## Commands Actually Run

```powershell
git pull --rebase
.\gradlew.bat assembleDebug assembleRelease test ktlintCheck lintDebug --console=plain
.\gradlew.bat assembleDebug assembleRelease test lintDebug --console=plain
D:\Android\Sdk\build-tools\36.0.0\aapt2.exe dump permissions app\build\outputs\apk\release\app-release-unsigned.apk
D:\Android\Sdk\build-tools\36.0.0\apksigner.bat sign --ks D:\Android\user-home\debug.keystore --ks-key-alias androiddebugkey --ks-pass pass:android --key-pass pass:android --out app\build\outputs\apk\release\app-release-debugsigned.apk app\build\outputs\apk\release\app-release-unsigned.apk
D:\Android\Sdk\emulator\emulator.exe -list-avds
.\gradlew.bat connectedDebugAndroidTest --console=plain
D:\Android\Sdk\platform-tools\adb.exe -s emulator-5554 logcat -d -s AndroidRuntime:E
python verify_v2.py
```

## Not Run (with Reason)
- **API 24 / 28 AVD (Task 4, optional):** Only `poswalnoor_api34` is installed on this machine.
- **Hindi UI typing on Release R8 APK:** `adb shell input text` only supports ASCII; Release R8 `"merc"` prefix live UI search passed with `0` crashes, and Hindi `"कृपा"` was verified on `content.db` (`8` hits, `5/5` exact) and `SearchDatabaseTest`.
- **Section 4b tools (`ocr`, `mobile-agent-testers`):** Held per instruction waiting for owner's "go".
- **Macrobenchmark, real-phone TalkBack, Hindi review, `bmgr`:** Kept as "Not run".

---

## Summary
- **Ready:** **NO** (Only 1 **minor** blocker to green CI: `ktlintCheck` formatting error in `SearchText.kt:35-36`; both functional search bugs — FTS4 `"word*"` prefix and Hindi `"कृपा"` combining mark splitting — are **100% FIXED** and verified on `76/76` unit tests, `30/30` connected tests, real EN/HI/UR data, and Release R8).
