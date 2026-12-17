# brief.md  (Phase 0, ROADMAP item 10 slice 1: daily ayah on Home, 2026-12-17)

Pehle briefs: `docs/briefs/`. Antigravity ki pichhli report ke open gates (Macrobenchmark, real-phone TalkBack, Hindi review) abhi bhi khule hain. Juz 14 band: owner ne 15:1 chuna. Plain markdown: paste ya attach karein.

## 1. Kya ho gaya (Done)
Sab kuch: **BUILT, NOT TESTED**.

| Feature | Files | Status |
| --- | --- | --- |
| Daily ayah card on Home (Arabic + translation + SourceLine + Share; states: no translation, loading, failed + Retry) | `feature/home/.../DailyAyahCard.kt`, `HomeScreen.kt` (naya `dailyAyah` slot), `app/.../PoswalNoorApp.kt`, strings en + hi | BUILT, NOT TESTED |
| Ayah chunne ka logic: `DailyAyah.refFor(date)` = (epoch day x 1009) mod 6,236 | `core/model/.../DailyAyah.kt` | BUILT, NOT TESTED |
| `QuranIndex.ayahAt(position)` (0 = 1:1, 6235 = 114:6) | `core/model/.../QuranIndex.kt` | BUILT, NOT TESTED |
| `QuranRepository.ayah(translation, ref)` aur `QuranRepository.cacheDir(filesDir)` (Quran tab aur Home ek hi cache folder) | `core/data/.../QuranRepository.kt`, `QuranTab.kt` | BUILT, NOT TESTED |
| `ShareText.source(translation)`, `ShareText.QURAN_PUBLISHER`; `shareSource` (feature:quran) ab isi ko bulata hai, naam/signature wahi | `core/model/.../ShareText.kt`, `ReaderScreen.kt` | BUILT, NOT TESTED |
| Juz 14 = 15:1 closed (docs + comment) | `docs/DECISIONS.md`, `UNTESTED.md`, `QuranIndex.kt` | done |
| testTags | `docs/TESTTAGS.md` ("Home daily ayah") | BUILT, NOT TESTED |

## 2. Kya abhi nahi hua / adhoora
- Item 10 ke baaki hisse: **notes, search (FTS), offline download (WorkManager)** shuru nahi hue. Room aur WorkManager plan ki list me hain par `libs.versions.toml` me nahi; versions aur KSP setup (AGP 9.4, Kotlin 2.5.0) pehle verify karne hain: UNVERIFIED.
- Daily ayah: surah ka naam, tap karke reader kholna, lambi ayah ka chhota roop (nahi, text poora dikhta hai) abhi nahi. `docs/DECISIONS.md` me "Later".
- Starter bundle nahi hai: translation na chuni ho to card sirf ek line dikhata hai.
- Hindi strings ka doosra reader abhi bhi nahi.

## 3. Aage kya karenge (Next)
- Slice 2: notes (Room `user.db`), phir search (FTS5), phir offline download. Rough 15-20 ghante bacha (guess).
- Owner se chahiye: Antigravity report; real low-end phone; Hindi reader; Macrobenchmark dependency ki haan (abhi pending).

## 4. Antigravity se kya karwana hai
Commands sirf likhe hain, Claude ne chalaye nahi.

| # | Task | Exact steps | Kin tags/files par | Pass criteria |
| --- | --- | --- | --- | --- |
| 1 | Build + lint + unit | `git pull`; `.\gradlew.bat assembleDebug assembleRelease test ktlintCheck lintDebug` | poora repo | 0 errors; saare purane 56+ tests PASS |
| 2 | `QuranIndex.ayahAt` unit test | `ayahAt(0)=1:1`, `ayahAt(6)=1:7`, `ayahAt(7)=2:1`, `ayahAt(totalAyahs-1)=114:6`; `-1` aur `totalAyahs` par `IllegalArgumentException`; har position p ke liye `QuranIndex.isValid(ayahAt(p))` | `QuranIndex.kt` | sab PASS |
| 3 | `DailyAyah` unit test | (a) har date ke liye valid ref; (b) 6,236 lagataar dinon me 6,236 alag ayah (set size == 6236); (c) din 6,236 par wahi ayah jo din 0 par; (d) ek hi date par hamesha wahi; (e) 1969 aur 2100 ki dates par crash nahi | `DailyAyah.kt` | sab PASS |
| 4 | `ShareText.source` + `QuranRepository.ayah` | source = `QuranEnc.com · <title> · v<version>`; `ayah()` fake `fetch` (made-up text) se: sahi ayah, cache dobara network na bulaye, missing ayah par `null` | `ShareText.kt`, `QuranRepository.kt` | PASS |
| 5 | Home UI states | Emulator: (a) fresh install, translation nahi: `home_dailyAyahChoose` dikhe; (b) Quran tab me translation chuno, Home par wapas: `home_dailyAyahArabic` + `home_dailyAyahTranslation` + `SourceLine`; (c) airplane mode par wahi ayah (pehle padhi ho to); (d) airplane mode + cache nahi: Failed + `home_dailyAyahRetry`, network aate hi Retry se load; (e) `home_dailyAyahShare` ka text = `ShareText.ayah` poora | `home_dailyAyah*` | text `AyahText` se bit-for-bit match; koi crash nahi |
| 6 | Date badalna | Device date +1 din, app restart | `home_dailyAyah` | Arabic text badla, aur test 3 ki date ke hisaab se sahi ayah |
| 7 | Screenshot Light + Dark | Home (Ready, Choose, Failed) | `home_dailyAyah` | koi text kata/overlap nahi |
| 8 | Lambi ayah | Date jab `DailyAyah.refFor` = 2:282 ho (ya fake Clock se), 200% font | `home_dailyAyah` | Home scroll ho, card kata nahi, Share button 48dp |
| 9 | 200% font + RTL (`ar`, `ur`) + contrast | font 2.0; locale ar/ur; card ka `onSurface`/`sourceLine` rang `surface` par, Light + Dark | `home_dailyAyah*` | no clipping; Arabic RTL; contrast >= 4.5:1 (measured number report me) |
| 10 | TalkBack labels | Real device ya emulator semantics | `home_dailyAyah` | reference label "Daily ayah, S:A"; Share button label |
| 11 | Regression | `.\gradlew.bat connectedDebugAndroidTest` (`RenderingTest`, `AppFlowTest`, `QuranJuzReaderTest`) | Home, Quran tab | pehle jaisa 15/15 PASS |
| 12 | Permission, secret, repo, APK size | pichhle brief ke tasks 15-18 | repo, APK | 0 naya permission; 0 secrets; 0 data files; APK < 31,457,280 bytes |

**Test files jo Antigravity khud banayega:** `core/model/src/test/.../DailyAyahTest.kt`, `QuranIndexTest.kt` me `ayahAt` ke cases, `ShareTextTest.kt`, `core/data/src/test/.../QuranRepositoryAyahTest.kt`, `app/src/androidTest/.../HomeDailyAyahTest.kt` (made-up placeholder text, koi asli Quran data file nahi).

## 5. Antigravity ko kaisa result dena hai
`ANTIGRAVITY_REPORT.md`: table (test / PASS-FAIL / measured vs target), har FAIL ke steps + screenshot/log path + suspected file + severity, device/emulator (model, Android, RAM), asli commands, jo nahi chala + reason, summary "ready yes/no", aur test files ka commit hash.

## 6. Expected result (success definition)
- Tasks 1-12 PASS; koi blocker nahi; text integrity 100%; contrast >= 4.5:1.
- Release-gate rows: Functional (Home daily ayah), Accessibility, Content quality (source line har card par). Performance/Macrobenchmark pehle jaise open.

## 7. Known risks
1. **Compile**: `DailyAyahCard` me `when (val state = daily)` ke andar `if (translation != null)` ek branch me; sealed `data object` states; `HomeScreen` ka naya slot parameter.
2. **Purane tests**: `RenderingTest` Home render karta hai; slot default khaali hai, isliye bachna chahiye. `QuranJuzReaderTest` `shareSource` import karta hai: naam aur signature wahi rakhe hain, ab `ShareText.source` ko bulata hai. `QuranTab` ab `File` import nahi karta, `QuranRepository.cacheDir` use karta hai: cache folder wahi `filesDir/quran`, to purani cache files milti rahengi.
3. **Network**: card Home khulte hi (translation chuni ho to) poori surah fetch karta hai (2:282 ke liye Al-Baqarah, ~286 ayah). Pehli baar slow ho sakta hai; cache ke baad theek. Cold start par asar Macrobenchmark se hi pata chalega.
4. **Lambi ayah** (2:282): text kata nahi jata, card bahut lamba ho sakta hai.
5. **Date**: shehar ke zone ki date; zone badalne par ayah badal sakti hai.
6. **Do ReadingStore**: Home aur Quran tab dono `ReadingStore(context)` banate hain; DataStore top-level delegate (ek per process) hai, to crash nahi hona chahiye, par device par dekhein.
7. Pichhle risks (real-phone TalkBack, Hindi strings, tafsir shape) abhi bhi open.
