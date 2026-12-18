# brief.md  (ROADMAP item 10, offline download first part, 2026-12-18)

Pehle briefs: `docs/briefs/` (purana: `brief_2026-12-18_ktlint_round.md`). Antigravity ki taaza report (`33201e4`, `a040dd6` par): ktlintCheck 0 errors, 23/23 connected tests (teesri run), release (R8) notes theek, permissions/secrets/size theek; slice 2 ke liye YES. Plain markdown.

## 1. Kya ho gaya (Done)
Sab kuch: **BUILT, NOT TESTED**. Sirf itna pata hai: GitHub Actions ka Build step (`assembleDebug assembleRelease`) data layer ke commit `7acc52f` par success hai (WorkManager 2.12.0 compile hua). Owner ke faisle (2026-12-18): search ke liye `@Fts4` (koi nayi library nahi), aur pehle offline download, phir search.

| Feature | Files | Status |
| --- | --- | --- |
| WorkManager 2.12.0 add (plan ki list mein hai) | `gradle/libs.versions.toml`, `core/data/build.gradle.kts` | BUILT, NOT TESTED |
| `QuranDownloader`: 114 surahs ek ek karke, jo pehle se saved hain unhe skip (resume), har surah par 3 koshish, har surah ke baad 250 ms ruk-ke | `core/data/.../QuranDownloader.kt` | BUILT, NOT TESTED |
| `OfflineDownloads` (start, cancel, state as Flow), `DownloadWorker` (Wi-Fi only, backoff 30 s, 4 runs) | `core/data/.../OfflineDownloads.kt` | BUILT, NOT TESTED |
| `QuranRepository.isCached`, `cachedCount` (sirf file check) | `core/data/.../QuranRepository.kt` | BUILT, NOT TESTED |
| Permission `ACCESS_NETWORK_STATE` (PERMISSIONS.md mein "planned" thi) | `app/src/main/AndroidManifest.xml`, `scripts/allowed_permissions.txt`, `docs/PERMISSIONS.md` | BUILT, NOT TESTED |
| Quran list par download block: Offer, Waiting/Running (progress + Cancel), Stopped (Retry), Saved; en + hi strings; testtags | `feature/quran/.../DownloadCard.kt` (pure logic), `DownloadSection.kt`, `QuranListScreen.kt`, `QuranTab.kt`, `strings.xml`, `docs/TESTTAGS.md` | UI commit abhi push hona hai; Build step ka result neeche "Next" mein |
| Docs: DECISIONS (search faisle, offline download), ROADMAP, UNTESTED, PERMISSIONS | `docs/` | updated |

## 2. Kya abhi nahi hua / adhoora
- "Mobile data se bhi download" ka choice, download hatana, storage size dikhana, tafsir download: `docs/DECISIONS.md` "Later".
- Search (slice 3, `@Fts4`): offline download ke baad.
- Item 9 ke purane gates: Macrobenchmark real phone (`:benchmark` ke liye owner ki haan), real-phone TalkBack, Hindi second reader. `user.db-wal` backup bhi open.
- **UNVERIFIED:** WorkManager 2.12.0 apne manifest se kaun si permissions merge karta hai (AAR is workspace se padh nahi sakte); QuranEnc ke terms: 114 requests har phone se; ek translation ka size aur download ka time.

## 3. Aage kya karenge (Next)
- UI commit ka Build step padhna; phir Antigravity ki report.
- Owner se chahiye: (a) QuranEnc terms padho (bulk fetch theek hai ya nahi); ye item 11 (starter bundle, proxy) ko bhi decide karta hai; (b) real low-end phone, Macrobenchmark ki haan; (c) Hindi reader.
- Antigravity ka clean report aane par: search slice 3 (`@Fts4`, Arabic harakat hata ke alag column, `unicode61`).

## 4. Antigravity se kya karwana hai
Commands sirf likhe hain; Claude ne chalaye nahi. Test files Antigravity ke hain.

| # | Task | Exact steps | Kin files/tags par | Pass criteria |
| --- | --- | --- | --- | --- |
| 1 | Build + lint + unit | `git pull --rebase`; `.\gradlew.bat assembleDebug assembleRelease test ktlintCheck lintDebug` | poora repo | 0 errors; purane 65 unit tests PASS |
| 2 | Permissions (zaroori) | `aapt2 dump permissions` release APK par | `AndroidManifest` (merged) | Sirf allowed list. **Exact merged list report mein likho** (WorkManager ne `WAKE_LOCK`, `FOREGROUND_SERVICE` jaisi koi extra jodi to FAIL, naam likho); `USE_EXACT_ALARM` 0 |
| 3 | `QuranDownloader` unit test | `QuranRepository(tempDir, fetch = fake)` ke saath, **made-up placeholder text** se (surah ka JSON parser jaisa; ayah count `QuranIndex.ayahCount`). Cases: 114 surahs save; pehle se saved surahs skip (fetch count); 1st fail, 2nd pass; 3 fail par `IOException` aur ab tak ke saved bache; `onProgress` ki sequence (pehle cached count, phir +1 har surah); cancellation beech mein; `pause` ko fake do taaki test tez ho | `QuranDownloader.kt`, `QuranRepository.kt` | PASS |
| 4 | `downloadCard` unit test | `onPhone >= 114` ya `Finished` = Saved; Running/Waiting = Progress (waitingForWifi sahi, `max(state.saved, onPhone)`); Failed = Stopped; Idle = Offer(onPhone) | `DownloadCard.kt` | PASS |
| 5 | Download block UI | Quran list par: `quran_download_offer` dikhe; tap -> `quran_download_status` aur `quran_download_progress` ya waiting; `quran_download_cancel` -> wapas offer; sab 114 aane par `quran_download_saved`. Real network chahiye; na ho to jo hua wo likho | `quran_download_*` | states sahi badlein |
| 6 | Poora download, size, time | Ek translation poori download karo, time naapo; `files/quran/<key>/<version>/` ka size MB mein; phir airplane mode: surah 2 aur surah 114 reader mein khule | files, reader | 114 files; offline reader kaam kare; size aur time report mein |
| 7 | Stop/restart | Download beech mein `am force-stop`, phir app kholo: block sahi count dikhe, Offer par tap se resume (skip hui surahs dobara fetch na hon) | `DownloadSection` | resume sahi |
| 8 | Light/Dark, 200% font, RTL (`ar`, `ur`), touch size, contrast | download block ki saari states | `quran_download_*` | no clipping; buttons >= 48dp; text >= 4.5:1 |
| 9 | TalkBack labels | semantics: buttons ke naam, progress ka text | `quran_download_*` | koi unlabeled control nahi |
| 10 | Release (R8) | debug-signed release APK par ek download shuru karo, `AndroidRuntime:E` dekho; WorkManager R8 ke baad chale | release APK | 0 crash, job chale |
| 11 | Regression | `.\gradlew.bat connectedDebugAndroidTest` (23 tests) | list screen, reader | 23/23 (ek block upar badha hai; `surah-1`, `quran_chooseTranslation` ke tests dekhna) |
| 12 | Secret, repo, APK size | pichhle rounds jaise | repo, APK | 0 secrets, 0 data files, APK < 31,457,280 bytes; size ka naya number likho |

**Test files jo Antigravity khud banayega:** `core/data/src/test/.../QuranDownloaderTest.kt`, `feature/quran/src/test/.../DownloadCardTest.kt` (feature module mein unit test setup nahi hai to `core/data` ya `app` androidTest mein rakho; jo bhi), `app/src/androidTest/.../OfflineDownloadTest.kt`. `work-testing` jaisi nayi test dependency chahiye to pehle owner se pucho.

## 5. Antigravity ko kaisa result dena hai
`ANTIGRAVITY_REPORT.md` repo root mein (overwrite): header mein tested commit hash; table (task / PASS-FAIL / measured vs target); har FAIL ke steps, log path, suspected file, severity; device (model, Android, RAM); asli commands aur jo nahi chala + reason; summary "ready yes/no". Test files aur report `git pull --rebase` ke baad `claude/v1-app` par push.

## 6. Expected result (success definition)
- Tasks 1-12 PASS; merged permissions sirf allowed list; poora download resume hota hai; offline reader kaam karta hai; naye numbers (size, time) report mein.
- Release-gate rows: Functional (offline), Performance (size/time), Security aur privacy (koi naya permission sirf `ACCESS_NETWORK_STATE`, network inventory mein quranenc.com pehle se hai).

## 7. Known risks
1. **Merged permissions:** WorkManager `WAKE_LOCK`/`FOREGROUND_SERVICE` merge kar sakta hai. CI ka "Permission check" aur task 2 pakdenge. Agar aayein to Claude `tools:node="remove"` lagayega ya owner se poochhega (foreground service kabhi nahi).
2. **QuranEnc terms/rate limit:** 114 requests har phone se (250 ms ke gap se). Terms UNVERIFIED. Server 429 de to job retry par chalega.
3. **Purane tests:** `QuranListScreen` ka signature same hai (naya parameter optional). Par list ke header mein ek block aur judta hai, isliye `surah-N` waale tests ke liye scroll/visibility badal sakti hai (`AppFlowTest`, `QuranJuzReaderTest`). Tests Claude ne nahi chhue.
4. **WorkManager + R8:** release build par job chalta hai ya nahi, kisi ne nahi dekha (task 10).
5. **Hindi strings** ka second reader nahi; `note_*` ke kuch strings hi mein English hain (purana, Claude ne is round mein nahi chhua).
6. **Compose flaky:** pichhle round mein 2 intermittent crashes; dobara aaye to exact stack bhejo.
7. Purane risks (real-phone TalkBack, tafsir shape, Macrobenchmark, `user.db-wal` backup) open hain.
