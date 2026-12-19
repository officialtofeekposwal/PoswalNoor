# brief.md  (search, slice 3, 2026-12-19)

Pehle briefs: `docs/briefs/` (purana: `brief_2026-12-18_permission_fix.md`). Antigravity ki taaza report (`5a55aae`, `06fac09` par): permissions exact, R8 download 114/114, 71/71 unit, 25/25 emulator, Ready YES. Isliye search (slice 3) shuru kiya. Plain markdown.

## 1. Kya ho gaya (Done)
Sab kuch: **BUILT, NOT TESTED**. Sirf itna pata hai: GitHub Actions ka Build step app commit `887fbab` par: success (`assembleDebug assembleRelease`; isme `0d08f80` ka search code aur `887fbab` ka thread fix dono hain).

| Kya | Files | Status |
| --- | --- | --- |
| Naya `content.db` (`ContentDatabase`, version 1): `search_ayah`, FTS4 `search_ayah_fts` (unicode61, external content), `search_indexed` | `core/database/.../ContentDatabase.kt`, `SearchEntities.kt`, `SearchDao.kt` | BUILT, NOT TESTED |
| Search text: Arabic se harakat/Quranic marks hataye, alef/yeh/kaf ek roop; query ko safe MATCH banata hai (`"word"*`, max 8 words, kam se kam 2 akshar) | `core/model/.../SearchText.kt` (`SearchText`, `SearchQuery`) | BUILT, NOT TESTED |
| `SearchRepository`: `sync` (saved surahs index mein, ek transaction per surah, purane version hataye, background thread) aur `search` (50 tak hits, "more" flag; text cache file se padhta hai) | `core/data/.../SearchRepository.kt` | BUILT, NOT TESTED |
| `QuranRepository.cachedSurah`: sirf saved file se surah, network kabhi nahi | `core/data/.../QuranRepository.kt` | BUILT, NOT TESTED |
| Search screen: Quran list par "Search" button, box, status line, result cards (Arabic + translation + SourceLine), tap par reader us ayah par | `feature/quran/.../SearchScreen.kt`, `SearchStatus.kt`, `QuranListScreen.kt`, `QuranTab.kt` | BUILT, NOT TESTED |
| Strings English + Hindi, testTags (`docs/TESTTAGS.md`) | `feature/quran/src/main/res/` | BUILT, NOT TESTED |
| Docs: DECISIONS, DATABASE, TESTTAGS, UNTESTED, ROADMAP | `docs/` | updated |

**Faisla jo owner ko confirm karna hai:** index `user.db` version 2 mein nahi, naye `content.db` mein hai. Wajah: PLAN.md `search_fts` ko `content.db` mein rakhta hai; `user.db` hi akela backup hota hai, aur derived index backup mein bhari padta aur notes par migration lagti. `content.db` kabhi bhi mita ke dobara ban jaata hai. Agar aap `user.db` v2 hi chahte hain to bata dein, badal dunga.

## 2. Kya abhi nahi hua / adhoora
- Search sirf is phone par saved surahs mein chalta hai (download ya reader mein khuli). Kam saved ho to screen par "N of 114" line aati hai.
- Index tab banta hai jab search screen khulti hai (download ke dauran nahi). Download chalte waqt screen khuli ho to naya saved surah agli baar index hoga.
- Ranking nahi (Quran order), match highlight nahi, reader se wapas search par nahi: `docs/DECISIONS.md` "Later".
- **`content.db` ki schema JSON** (`core/database/schemas/com.poswal.noor.core.database.ContentDatabase/1.json`) cloud mein ban nahi sakti (build nahi hota). Antigravity ke build ke baad ye file ban jaayegi; use commit karna hai (Task 7).
- **UNVERIFIED:** Hindi shabd unicode61 par poore jude rehte hain ya matra par tootte hain; `fallbackToDestructiveMigration(true)` aur `@Fts4(contentEntity=...)` Room 2.8.5 par behaviour; FTS4 unicode61 API 24-33 ke system SQLite par; search ki speed low-end phone par (target 300 ms); Hindi strings ka second reader.

## 3. Aage kya karenge (Next)
- Antigravity ki report. Jo FAIL ho sirf wahi fix karunga.
- Report clean ho to: item 10 ka bacha hua (mobile data choice, download delete, storage size) ya item 9 ke gates. Owner se: `content.db` faisla, QuranEnc terms, real phone ki haan, Hindi reader.

## 4. Antigravity se kya karwana hai
App code commit `887fbab`; docs/brief commit uske upar hoga. `git pull --rebase`, latest `claude/v1-app` par test karo.

| # | Task | Exact steps | Kin files/tags par | Pass criteria |
| --- | --- | --- | --- | --- |
| 1 | Build + lint + ktlint + purane unit tests | `.\gradlew.bat assembleDebug assembleRelease test ktlintCheck lintDebug` | repo | 0 errors, purane 71 unit pass |
| 2 | Naye unit tests (pure Kotlin) | `SearchQuery.match`: "mercy" -> `"mercy"*`; 2 shabd -> 2 phrases; double quote hata deta hai; 9 shabd -> 8; khali, "a", "!!!" -> null; Arabic harakat wala input normalize hota hai. `SearchText.normalize`: harakat hatte hain, ٱ/أ/إ/آ -> ا, ى aur ی -> ي, ک -> ك, English/Hindi text badalta nahi. `searchStatus(...)`: har branch (translation nahi, Busy, Failed, NothingSaved, saved>0 par indexed==0, Searching, TooShort, Failed, NoResults, Results) | `core/model`, `feature/quran` | sab pass; ye files tum likhoge, main nahi |
| 3 | `SearchRepository` + `ContentDatabase` (instrumented, in-memory Room) | Made-up placeholder surahs (1 aur 112, `SurahIntegrity` ke hisaab se poori) temp cache dir mein. Check: `sync` sirf saved surah index karta hai (`IndexReport.saved/indexed`); dobara `sync` kuch naya nahi; translation ka naya version purane rows hata deta hai; plain Arabic (bina harakat) harakat wale text ko dhoondta hai; English prefix ("merc" -> "mercy"); do shabd AND; `limit` aur `hasMore`; saved file hata do to hit chhoot jaata hai; ek surah dobara index karne par purana shabd ab nahi milta (FTS triggers theek); `"`, `*`, `-`, `AND`, `NEAR` jaise input se crash nahi | `core/data`, `core/database` | sab pass, 0 crash |
| 4 | Search screen UI tests | `quran_search` tap -> `search_input`; translation nahi chuna: input disabled + status; kuch saved nahi: `search_status` NothingSaved; 1 surah saved: `search_partial`; type -> `search_result_S_A`; result tap -> `reader_ayah_A` us surah mein; Light/Dark, 200% font, Urdu RTL, 48dp touch, contentDescription/label, `search_retry` sirf error par; purane Quran list tests | tags: `quran_search`, `search_*` | sab pass |
| 5 | Asli data par search (real network, emulator) | `english_rwwad` poora download (114). Search: "mercy", plain Arabic "الرحمن", ek Hindi translation download karke ek Hindi shabd jisme matra ho (jaise "दया"), ek Urdu shabd agar translation ho. Naapo: pehli baar `sync` ka waqt (114 surah), search ka median (10 queries), `content.db` ka size bytes mein, hits ka count, aur kya Hindi shabd poora match hota hai ya matra par toot ke galat ayahs aate hain (2-3 example likho) | `content.db` | sync/search ke numbers report mein; search median < 300 ms (target); `AndroidRuntime:E` = 0 |
| 6 | Release (R8) search | debug-signed release APK par wahi search flow (Task 5 ka chhota hissa: "mercy" aur Arabic) | release APK | results aate hain, 0 crash |
| 7 | Schema JSON commit | Build ke baad `core/database/schemas/com.poswal.noor.core.database.ContentDatabase/1.json` ban chuki hogi. `git status` mein dekho; `UserDatabase/1.json` **badli nahi** honi chahiye (`git diff` khali). `ContentDatabase/1.json` ko report ke saath commit karo | `core/database/schemas/` | file committed, UserDatabase schema unchanged |
| 8 | Permissions, secrets, repo, size, backup | pichhle rounds jaise (`aapt2 dump permissions`, secrets, `check_repo`, APK size); `backup_rules.xml` aur `data_extraction_rules.xml` mein sirf `user.db` | repo, APK | permissions allowed list ke barabar, 0 secrets, APK < 31,457,280 bytes (naya size likho), `content.db` backup mein nahi |
| 9 | Regression | `.\gradlew.bat connectedDebugAndroidTest` | sab tests | purane 25 + naye sab pass |

## 5. Antigravity ko kaisa result dena hai
`ANTIGRAVITY_REPORT.md` repo root mein (overwrite): header mein tested commit hash; table (task / PASS-FAIL / measured vs target); har FAIL ke steps, log path, suspected file, severity; device; asli commands aur jo nahi chala + reason; summary "ready yes/no". `git pull --rebase` ke baad push.

## 6. Expected result (success definition)
- Build, ktlint, lint 0 errors; saare purane aur naye tests pass; search "mercy", plain Arabic aur Hindi shabd se sahi ayahs deta hai; search median < 300 ms; release R8 par bhi chalta hai; permissions allowed list ke barabar; `ContentDatabase` ki schema JSON committed; "Ready: YES" for search (slice 3).

## 7. Known risks
1. **Purane tests jo toot sakte hain (maine unhe chhua nahi):** Quran list par ab ek extra `quran_search` button hai, to list thodi neeche khisakti hai. Jo test bina scroll kiye `surah-N` ya `quran_juz_N` par click karta hai (`QuranJuzReaderTest`, `OfflineDownloadTest`, `AppFlowTest`) wo off-screen ho sakta hai. `QuranListScreen` ka naya parameter `onSearch` default null hai, to seedhe `QuranListScreen(...)` banane wale tests compile hote rahenge, par unme button nahi dikhega.
2. `QuranTab` ab composition mein `SearchRepository.create(...)` banata hai, jo `ContentDatabase` builder banata hai. File tab tak nahi khulti jab tak search screen nahi khulti, par `ContentDatabase_Impl` ka class load hota hai: R8 release par dekhna (Task 6).
3. **Hindi tokenizer** (UNVERIFIED): unicode61 matra par tod sakta hai. Query phrase ke roop mein jaati hai, to toota hua shabd bhi apne aap se match karna chahiye, par galat ayahs aa sakte hain. Task 5 isi ka naap hai. Agar bahut kharab nikla to fix: Hindi ke liye alag tokenizer option ya search column mein matra badalna; wo main karunga, tum nahi.
4. Index banate waqt 114 surahs ka kaam background mein hai par `content.db` ke WAL mein likhta hai; kam RAM (2.4 GB emulator) par memory dekhna.
5. `fallbackToDestructiveMigration(true)` ka matlab: bhavishya mein `content.db` ka version badla to index mit jaata hai aur app dobara banata hai. `user.db` par ye lagu nahi hota (wo alag class hai).
6. Index purana ho sakta hai agar saved file badle bina version badle (aisa abhi hota nahi: files version ke hisaab se alag folder mein hain).
7. Purane open risks: QuranEnc terms, real-phone TalkBack, Hindi strings, Macrobenchmark, `user.db-wal` backup, Compose flaky crashes, `WAKE_LOCK` ka batterystats.
