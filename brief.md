# brief.md  (item 10 rest: mobile data, delete, size, 2026-12-19)

Pehle briefs: `docs/briefs/` (aakhri: `brief_2026-12-19_search_done.md`). Search (slice 3) Antigravity report `02497fc` se code ke hisaab se band (Ready YES). Plain markdown.

## 1. Kya ho gaya (Done)
Sab kuch: **BUILT, NOT TESTED**. Sirf itna pata hai: GitHub Actions Build step app commit `bcbceca` par success.

| Kya | Kaise | Files |
| --- | --- | --- |
| **Mobile data ka choice** | Naya setting `allowMobileData` (DataStore, default band = sirf Wi-Fi). Download block mein ek switch row `quran_download_mobile`. Chalu ho to job ko "koi bhi network" chahiye. Job intezaar ya chalte waqt switch badle to job naye rule ke saath dobara shuru hota hai (`REPLACE`; saved surahs skip hote hain) | `UserSettings.kt`, `SettingsStore.kt`, `OfflineDownloads.kt`, `DownloadSection.kt` |
| **Download delete** | Button `quran_download_delete`, phir confirm dialog (`..._confirm`, `..._keep`). Sirf us translation version ke surah files hatte hain, uske search rows, aur khatam hui job ka record (cancel + `pruneWork`, warna card "Saved" par atka rehta). Notes, bookmarks, last read, doosre translations nahi chhute. Download chalte waqt delete nahi dikhta | `QuranRepository.deleteCached`, `SearchRepository.forget`, `SearchDao.deleteTranslation`, `OfflineDownloads.forget` |
| **Saved size** | `quran_download_size`: "Saved text uses X on this phone." (phone ka apna formatter). Search index (`content.db`) isme nahi gina | `QuranRepository.cachedBytes` |
| Labels | Mobile data band ho to purane strings wahi ("Download for offline (Wi-Fi)", "Waiting for Wi-Fi"). Chalu ho to "Download for offline", "Waiting for a network" | strings en + hi |
| Docs | DECISIONS, TESTTAGS, UNTESTED, ROADMAP | `docs/` |

## 2. Kya abhi nahi hua / adhoora
- Total storage ek jagah (More screen) nahi; "Later" mein likha hai.
- Metered network par pehle poochna nahi; "Later".
- UNVERIFIED: `pruneWork()` card ko har device par samay par saaf karta hai ya nahi (card files par bhi bharosa karta hai, to sirf thodi der ki deri hogi); `CONNECTED` constraint metered network par; size line `english_rwwad` ke alawa (5,492,721 bytes measured); Hindi strings ka second reader.
- Addendum 2 ke tools (`ocr`, testers) abhi nahi chale: owner ke "go" ka wait.

## 3. Aage kya karenge (Next)
- Antigravity ki report; jo FAIL ho sirf wahi fix.
- Owner ke jawab: `content.db` faisla, QuranEnc terms, asli phone, testers "go".
- Phir item 9 ke gates (asli phone, TalkBack, Hindi reader) ya item 11 (owner ka kaam pehle).

## 4. Antigravity se kya karwana hai
App code commit `bcbceca`; docs/brief commit uske upar. `git pull --rebase`. Emulator par app data clear karo.

| # | Task | Exact steps | Pass criteria |
| --- | --- | --- | --- |
| 1 | Build + lint + unit | `.\gradlew.bat assembleDebug assembleRelease test ktlintCheck lintDebug` | 0 errors, 76 purane unit pass |
| 2 | Naye unit/instrumented tests (tum likhoge) | `SettingsStore`: `allowMobileData` default false, round-trip true/false, purani file (key na ho) -> false. `QuranRepository` (temp dir, made-up files): `cachedBytes` = files ka total, 0 jab kuch nahi; `deleteCached` sirf us key/version ka folder hatata hai, doosre translation aur `translations_*.json`, `names_*.json` bache rehte hain, `cachedCount` 0 ho jaata hai. `SearchRepository.forget`: us translation ke rows aur `search_indexed` hatte hain, doosre ke rahte hain | sab pass |
| 3 | Mobile data switch (UI) | `quran_download_mobile` dikhta hai (Offer, Progress, Stopped par; Saved par nahi), default band; tap -> chalu, offer button ka text "Download for offline"; wapas band -> "(Wi-Fi)". Download chalte waqt switch chalu/band karo: job dobara shuru ho, saved count kam na ho. Emulator ka network "metered" jaisa karke (`cmd netpolicy` ya Wi-Fi band + mobile data) dekho: band par "Waiting for Wi-Fi", chalu par download chale. 48 dp, 200% font, Urdu RTL, TalkBack label + switch role | sab pass; metered par jo chala wo likho |
| 4 | Delete (UI + asli data) | `english_rwwad` poora download (114) -> `quran_download_size` dikhe (~5.2 MB ke aas-paas; asli bytes likho) -> `quran_download_delete` -> dialog -> "Keep": kuch nahi badla -> dobara delete -> "Delete": card "Download" par wapas (`quran_download_offer`), size line gayi, `quran_download_saved` gaya. Ye bhi: search screen `search_status` ab "No surahs saved" ya "N of 114" ke hisaab se sahi, purane search hits nahi; ek note jo pehle likha tha ab bhi hai; delete ke baad surah kholo (online) -> padhta hai. Partial download (cancel karke) par bhi delete. Dobara download shuru ho jaaye | sab pass |
| 5 | Regression | `.\gradlew.bat connectedDebugAndroidTest` (30 purane) + Release (R8) APK par download + delete ek baar | 30 purane pass, 0 crash |
| 6 | Permissions, secrets, size, backup | pichhle round jaise | `FOREGROUND_SERVICE` 0, `USE_EXACT_ALARM` 0, 0 secrets, APK < 31,457,280 bytes |

Section 4b tools (`ocr`, testers) abhi MAT chalana; owner ka "go" chahiye.

## 5. Antigravity ko kaisa result dena hai
`ANTIGRAVITY_REPORT.md` (overwrite): header mein tested commit hash; table PASS/FAIL measured vs target; FAIL ke steps, log path, suspected file, severity; device; asli commands; Not Run + wajah; "Ready yes/no". `git pull --rebase`, phir push.

## 6. Expected result (success definition)
- Build/lint 0 errors; switch default band aur save hota hai; delete ke baad card, size aur search sahi; notes safe; 30 purane tests pass; Ready YES.

## 7. Known risks
1. **Tumhare purane tests jo toot sakte hain (maine chhue nahi):** `OfflineDownloadTest` (download block ke neeche ab switch row, size line aur delete button aate hain, list neeche khisakti hai; jo element bina scroll ke dhoondta hai wo off-screen ho sakta hai). `Offer` state ka button text bina badle "Download for offline (Wi-Fi)" hai, to text se dhoondne wale tests theek rehne chahiye.
2. `DownloadSection` ka naya optional parameter `search` (default null): direct call karne wale tests compile hote rahenge.
3. `UserSettings` mein naya field aakhir mein, default ke saath: `UserSettings(...)` named arguments se bane tests (jaise `PrayerAlarmsClockTest`) theek.
4. Delete ke baad card `OfflineDownloads.forget` (cancel + `pruneWork`) par bhi chalta hai: `pruneWork` doosre translations ke khatam hue job records bhi saaf karta hai; unka card ab files se tay hota hai (114 files = Saved), to dikhne mein farq nahi aana chahiye.
5. `REPLACE` se chalti job beech mein rukti hai; kuch der "Waiting" dikhe to ye ummeed ke mutabiq hai.
6. Purane open risks: QuranEnc terms; asli phone par search speed (emulator median 347 ms); API 24-33 SQLite; real-phone TalkBack; Macrobenchmark; Hindi strings ka second reader; `user.db-wal` backup.
