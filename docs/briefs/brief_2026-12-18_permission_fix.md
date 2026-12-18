# brief.md  (offline download, permission fix round, 2026-12-18)

Pehle briefs: `docs/briefs/` (purana: `brief_2026-12-18_offline_download.md`). Antigravity ki taaza report (`2104c1b`, `e18d713` par): 71/71 unit, 25/25 emulator tests, real download, resume, offline reader, release (R8) sab PASS. Sirf Task 2 FAIL: WorkManager ne `WAKE_LOCK` aur `FOREGROUND_SERVICE` merge kiye. Verdict: NO. Plain markdown.

## 1. Kya ho gaya (Done)
Sab kuch: **BUILT, NOT TESTED**. Sirf itna pata hai: GitHub Actions ka Build step (`assembleDebug assembleRelease`) commit `06fac09` par success hai (isme `69e7ca3` ka manifest fix bhi hai).

| Kya | Files | Status |
| --- | --- | --- |
| `FOREGROUND_SERVICE` manifest se hata di (`tools:node="remove"`), kyunki PLAN: foreground service kabhi nahi | `app/src/main/AndroidManifest.xml` | BUILT, NOT TESTED (`69e7ca3`, Build step `06fac09` par success) |
| `WAKE_LOCK` allow (owner ka faisla): allowed list aur PERMISSIONS.md mein row | `scripts/allowed_permissions.txt`, `docs/PERMISSIONS.md` | BUILT, NOT TESTED |
| Docs: ROADMAP, UNTESTED, DECISIONS (size measured, permission faisla) | `docs/` | updated |

Antigravity ke measured numbers: `english_rwwad` 1.0.22 = 114 files, 5,492,721 bytes (5.24 MiB), 90 s se kam; airplane mode mein surah 2 aur 114 khule; force-stop ke baad resume theek.

## 2. Kya abhi nahi hua / adhoora
- Mobile data choice, download hatana, storage size screen, tafsir download: `docs/DECISIONS.md` "Later".
- Search (slice 3, `@Fts4`): permission recheck clean hone ke baad.
- Open gates: Macrobenchmark real phone (`:benchmark` ke liye owner ki haan), real-phone TalkBack, Hindi second reader, `user.db-wal` backup, Doze/reboot ke dauran download.
- **UNVERIFIED:** `WAKE_LOCK` hatane par WorkManager ka kya hota (try nahi kiya); QuranEnc ke terms (bulk fetch); dusri translations ka size.

## 3. Aage kya karenge (Next)
- Antigravity ka permission recheck (tested commit `06fac09`). Clean aane par search (slice 3).
- Owner se chahiye: QuranEnc terms padho (item 11 bhi isi par); real phone ki haan; Hindi reader.

## 4. Antigravity se kya karwana hai
| # | Task | Exact steps | Kin files/tags par | Pass criteria |
| --- | --- | --- | --- | --- |
| 1 | Merged permissions | `git pull --rebase`; `.\gradlew.bat assembleRelease`; `aapt2 dump permissions` release APK par; `scripts/allowed_permissions.txt` se milao (CI ka permission check bhi) | merged manifest | Sirf allowed list (ab 7 lines: INTERNET, ACCESS_NETWORK_STATE, ACCESS_COARSE_LOCATION, POST_NOTIFICATIONS, SCHEDULE_EXACT_ALARM, RECEIVE_BOOT_COMPLETED, WAKE_LOCK) + `DYNAMIC_RECEIVER_NOT_EXPORTED_PERMISSION`; `FOREGROUND_SERVICE` na ho; `USE_EXACT_ALARM` 0. Exact list report mein |
| 2 | Download dobara (release R8) | debug-signed release APK par download shuru karo, 114 tak; `AndroidRuntime:E` dekho. Check karo ki `FOREGROUND_SERVICE` hatne ke baad WorkManager job chalti hai (kabhi expedited/foreground request nahi hoti) | release APK | job chale, 0 crash |
| 3 | Build + lint + unit + ktlint | `.\gradlew.bat assembleDebug assembleRelease test ktlintCheck lintDebug` | repo | 0 errors, 71/71 unit |
| 4 | Regression | `.\gradlew.bat connectedDebugAndroidTest` | 25 tests | 25/25 |
| 5 | Secret, repo, APK size | pichhle rounds jaise | repo, APK | 0 secrets, 0 data files, APK < 31,457,280 bytes; naya size likho |

## 5. Antigravity ko kaisa result dena hai
`ANTIGRAVITY_REPORT.md` repo root mein (overwrite): header mein tested commit hash; table (task / PASS-FAIL / measured vs target); har FAIL ke steps, log path, suspected file, severity; device; asli commands aur jo nahi chala + reason; summary "ready yes/no". `git pull --rebase` ke baad push.

## 6. Expected result (success definition)
- Merged permissions allowed list ke barabar; `FOREGROUND_SERVICE` nahi; download release build par bhi chalta hai; baaki sab pehle jaisa PASS. Phir "Ready: YES" for offline download part 1.

## 7. Known risks
1. **`WAKE_LOCK`** ek normal permission hai (koi prompt nahi). Play ka wake-lock metric (3 ghante se zyada partial wake lock) tab bura hai jab app khud lamba lock rakhe; WorkManager ke jobs chhote hain, par `batterystats` se kabhi naapa nahi gaya.
2. **`FOREGROUND_SERVICE` hataya:** agar kabhi `setForeground`, expedited work ya `SystemForegroundService` chale to Android 14+ par fail hoga. Ab kuch aisa nahi chalta; naya background kaam jodte waqt yaad rakho.
3. **Antigravity ke tests Claude ne nahi chhue** (`QuranDownloaderTest`, `DownloadCardTest`, `OfflineDownloadTest`).
4. Purane open risks: QuranEnc terms, real-phone TalkBack, Hindi strings, Macrobenchmark, `user.db-wal` backup, Compose flaky crashes.
