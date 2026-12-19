# brief.md  (end of search, slice 3, 2026-12-19)

Pehle briefs: `docs/briefs/brief_2026-12-19_search_round1.md`, `docs/briefs/brief_2026-12-19_search_fix_round.md`. Antigravity ki aakhri report `02497fc` (tested `3912f6e`): code, CI aur correctness ke liye **Ready YES**. Search (slice 3) code ke hisaab se band. Plain markdown.

## 0. Aakhri result (3912f6e)
76 unit, 30/30 emulator, ktlint 0, lint 0; EN "merc*" 252 hits; Hindi "कृपा" 8 hits 5/5 exact; Urdu theek; permissions, secrets, APK 2,226,108 bytes theek. **Ek chhoti baat khuli hai:** emulator ke `sqlite3` 3.39.2 par 3 translations ke saath median 347 ms (target 300 ms). Code abhi nahi badla; asli phone par naapna hai (`docs/DECISIONS.md`).


## 1. Kya ho gaya (Done)
Sab kuch: **BUILT, NOT TESTED**. Sirf itna pata hai: GitHub Actions Build step app commit `a51b26d` par success.

| Report ka finding | Fix | File |
| --- | --- | --- |
| Task 3 aur 9, Major: `"merc"*` se 0 hits (FTS4 mein star quotes ke andar chahiye) | `SearchQuery.match` ab `"merc*"` likhta hai; user ke likhe `"` aur `*` hata deta hai | `core/model/.../SearchText.kt` |
| Task 5, Hindi: "कृपा" matra par toot ke 617 galat hits (0/5 exact) | naya `SearchText.forIndex`: Indic combining marks (U+0900 se U+0DFF) ko `q` + 3 hex digit likhta hai, index aur query dono mein. ASCII hamesha token character hota hai, to Hindi shabd poora rehta hai aur prefix search chalta hai. `SearchText.normalize` badla nahi | `SearchText.kt`, `core/data/.../SearchRepository.kt` |
| Docs | `docs/DECISIONS.md` (fix + dono tools ke docs ka nichod), `docs/UNTESTED.md` | `docs/` |

Jo theek mila (dobara test nahi, sirf report se): 114 surahs index 15.55 s (emulator), `content.db` 3,624,960 bytes, 10-query median 21.47 ms (host SQLite 3.53.4), release R8 par search, permissions, size 2,226,108 bytes, 27/29 emulator tests (sirf `SearchDatabaseTest` fail).

## 2. Kya abhi nahi hua / adhoora
- Urdu real data par nahi chala (pichhle round mein nahi chala). API 24 se 33 ke system SQLite par FTS4 unicode61 kabhi nahi chala (sirf API 34 emulator).
- `scripts/check_repo.sh` Antigravity ke PC par Git Bash na hone se nahi chala (owner ke PC ki baat, app ki nahi).
- Addendum 2 ke do tools (`ocr`, mobile-agent-testers) **abhi nahi chale**. Owner ka "go" aur kharche ki haan chahiye (section 4b). Maine unke docs padhe; kya pata hai aur kya UNVERIFIED hai `docs/DECISIONS.md` mein.
- UNVERIFIED: `"word*"` Arabic aur toote hue shabdon par bhi sahi match deta hai ya nahi (naye tests batayenge); `forIndex` ke baad index ka size kitna badhta hai.

## 3. Aage kya karenge (Next)
- Antigravity ki report. Jo FAIL ho sirf wahi fix.
- Owner ka "go" mile to: `docs/testers/PERSONAS.md` aur `docs/testers/AGENT_BRIEF_poswalnoor.md` likhna, aur clean runner par debug APK ek command se banne ki taiyari (`applicationId` brief mein).
- Search clean ho to item 10 ke bache hisse ya item 9 ke gates.

## 4. Antigravity se kya karwana hai
App code commit `a51b26d`; docs/brief commit uske upar. `git pull --rebase`. **Pehle emulator par app ka data clear karo (ya uninstall karke reinstall)**, kyunki `887fbab` ka purana `content.db` purane roop mein hai.

| # | Task | Exact steps | Pass criteria |
| --- | --- | --- | --- |
| 1 | Build + lint + unit | `.\gradlew.bat assembleDebug assembleRelease test ktlintCheck lintDebug`. `SearchTextTest` ko naye format `"word*"` ke hisaab se update karo, aur `SearchText.forIndex` ke tests jodo: Indic marks `q`+3 hex ho jaate hain (jaise `ृ` U+0943 -> `q043`), Latin/Arabic/ASCII/digits nahi badalte, kisi shabd mein mark na ho to string wahi rehti hai, `match("कृपा")` ek hi phrase deta hai | 0 errors, sab unit pass |
| 2 | `SearchDatabaseTest` dobara | prefix "merc" ab 1 / 11 hits de (jo tumne expected rakhe). Naya in-memory test (made-up Hindi text): ek ayah mein "कृपा", doosre mein alag shabd jisme "क" aur "प" paas-paas aate hain (jaise "की प्रशंसा"). Query "कृपा" sirf pehle ko de; query "कृ" (prefix) pehle ko de; "दया", "अल्लाह", "क्षमा" pehle jaise exact | sab pass, 0 crash |
| 3 | Asli data dobara | `english_rwwad` 114 aur `hindi_omari` (jitne bane, 114 ho to behtar). Naapo: pehli `sync` ka waqt, `content.db` size (naya vs `3,624,960`), median query time. Hindi: "कृपा" ab kitne hits aur exact/5; "दया", "दयालु", "अल्लाह", "क्षमा" bhi. Urdu translation download karke ek Urdu shabd (harakat ke saath aur bina) | "कृपा" 5/5 exact, median < 300 ms, `AndroidRuntime:E` = 0 |
| 4 | Purane SQLite par (optional, agar API 24 ya 28 ka AVD ho) | `SearchDatabaseTest` us AVD par | FTS4 unicode61 kaam kare, ya "Not Run + wajah" |
| 5 | UI + regression | `.\gradlew.bat connectedDebugAndroidTest` (29 tests) + Release R8 par "mercy" aur ek Hindi shabd | sab pass, 0 crash |
| 6 | Permissions, secrets, size, backup | pichhle round jaise | exact allowed list, 0 secrets, APK < 31,457,280 bytes (naya size likho) |

### 4b. Tool runs for Antigravity (SIRF owner ke "go" aur kharche ki haan ke baad)
**Pehle owner ye kare (is kram mein):** (1) `gh auth login`. (2) Faisla: testers repo public hogi (template public hai; reports encrypted hain). (3) Claude token / API key, `setup.sh` (Windows: `.\setup.ps1`) **apne terminal mein khud** chalana; koi key chat mein paste nahi. (4) `ocr` ke liye LLM provider aur key: `ocr config provider` mein khud daalna. (5) Kharche ki haan: har tester phone lagbhag 0.15 se 0.55 USD (unka dava, UNVERIFIED), pehle 2 personas. `ocr` ka bhi token kharch hota hai.

- **ocr task:** `npm install -g @alibaba-group/open-code-review` (Git >= 2.41). `ocr --help` aur `ocr review --help` padhke asli flags likho. Is phase ka diff: `ocr review --from 5a55aae --to HEAD` (agar commit hash `--from` mein na chale to ek local tag `phase-offline-download` `5a55aae` par banao). Output `reports/ocr_search.md` (sirf json mile to json). Har finding: `file:line`, severity, real defect ya false positive, ek line ki wajah. `reports/` mein koi key ya secret nahi jaana chahiye.
- **Tester task:** owner ne template se testers repo banaya ho (`gh repo create my-testers --public --template pierridotite/mobile-agent-testers --clone`) aur `setup.sh` chala chuka ho. Phir: `gh workflow run agent-testers.yml -f source_repo=officialtofeekposwal/PoswalNoor-v3 -f app_id=<id> -f android_personas=<do personas> -f ios_personas=none`, phir `bash scripts/collect.sh <run id>`, `SUMMARY.md` report mein copy. `app_id`: debug build `com.poswal.noor.debug`, release `com.poswal.noor` (jo runner install kare wahi do). Template ke `docs/configuration.md` mein dekho ki native Kotlin app kaise banta hai (build input / prebuilt APK); jo na mile wo UNVERIFIED likho aur rukk jao. Logs ya screenshots kabhi print mat karo (repo public hai).

## 5. Antigravity ko kaisa result dena hai
`ANTIGRAVITY_REPORT.md` (overwrite): header mein tested commit hash; table PASS/FAIL measured vs target; har FAIL ke steps, log path, suspected file, severity; device; asli commands; Not Run + wajah; "Ready yes/no". Agar 4b chala to ye bhi:
- **OCR results:** severity ke hisaab se count, real defects ki list, false positives ki list wajah ke saath.
- **Agent-tester results:** run id, personas, device images, har finding: severity, persona, repro steps, screenshot path, aur real bug / known-not-built / duplicate.
- Jo nahi chala + wajah.
`git pull --rebase` phir push.

## 6. Expected result (success definition)
- Build/lint 0 errors; "merc" prefix hits deta hai; "कृपा" 5/5 exact; Urdu aur Arabic sahi; median < 300 ms; regression 29/29; Ready YES for search (slice 3).

## 7. Known risks
1. **Tumhare tests jo ab toot'ne chahiye (maine nahi chhue):** `SearchTextTest` aur `SearchDatabaseTest` mein `"word"*` wala purana format ya `match` ka expected string. Ab `"word*"`. Ye bug ka hi fix hai, isliye test badalna zaroori hai.
2. Purana `content.db` (`887fbab`) emulator par purane roop mein hai; data clear na kiya to naye aur purane rows mil jaayenge. `ContentDatabase` version 1 hi hai (kuch release nahi hua).
3. Index mein Hindi ab padhne layak nahi (`q043` jaisa). Ye sirf search ke liye hai; dikhne wala text cache file se aata hai.
4. `forIndex` Indic marks ko lambi `q...` string banata hai, to Hindi translation ka index bada ho sakta hai. Size naapna.
5. Agar query ka aakhri akshar mark par kate (prefix), to `q` + 3 hex poora likha jaata hai; adhoora mark nahi banta. Fir bhi Hindi prefix ke edge cases (virama ke baad) test karna.
6. Purane risks: Quran list par `quran_search` button se list neeche khisakti hai (pichhli baar ke tests pass hue); API 24-33 SQLite; QuranEnc terms; real-phone TalkBack; Macrobenchmark; Hindi strings ka second reader; `user.db-wal` backup.
