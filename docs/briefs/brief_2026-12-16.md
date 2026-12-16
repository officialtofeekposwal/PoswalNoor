# brief.md  (Phase 0 = ROADMAP item 9 + Clock prep, 2026-12-16)

Branch: `claude/v1-app`. Ye file plain markdown hai. Antigravity ko paste ya attach karein (uska input format UNVERIFIED hai, `docs/DECISIONS.md` dekhein).

## 1. Kya ho gaya (Done)
Sab kuch: **BUILT, NOT TESTED**. Sirf itna pata hai: GitHub Actions ka Build step (`assembleDebug assembleRelease`, run 49771080130, commit 726fafa) compile hua. Test, lint aur emulator ke results Claude ne nahi padhe.

| Feature | Files | Status |
| --- | --- | --- |
| Juz data check (do sources) | `core/model/.../QuranIndex.kt` (sirf comment), `docs/CONTENT_SOURCES.md`, `docs/DECISIONS.md` | BUILT, NOT TESTED. 29/30 sources me match; **juz 14 alag** (15:1 ya 15:2) |
| Juz list screen (Surahs/Juz chips, 30 rows, tap = us surah ko juz ki pehli ayah se kholna) | `feature/quran/.../QuranListScreen.kt`, `QuranTab.kt`, strings en + hi | BUILT, NOT TESTED |
| Reader: ayah tap = select, ⋮ menu, long-press = wahi menu (Bookmark, Share, Copy, Tafsir) | `feature/quran/.../ReaderScreen.kt` | BUILT, NOT TESTED |
| Copy (poori ayah + reference + source line, `ShareText.ayah` se) | `QuranTab.kt` (`copyText`) | BUILT, NOT TESTED |
| Text size dialog: Arabic 20-44 sp (default 28), translation 14-24 sp (default 16), line height 1.8 / 1.5; DataStore me save | `core/model/.../ReaderFont.kt`, `core/data/.../ReadingStore.kt`, `ReaderScreen.kt` | BUILT, NOT TESTED |
| Tafsir dialog (ek ayah ka tafsir, source line ke saath). Menu item tabhi dikhta hai jab language ki source list me key ho | `core/model/.../TafsirSources.kt`, `core/data/.../QuranRepository.kt` (`tafsir`), `QuranTab.kt` (`TafsirDialog`) | BUILT, NOT TESTED. Keys UNVERIFIED |
| TalkBack: har ayah card par same 4 actions custom actions ke roop me, ayah label "Surah, ayah N" | `ReaderScreen.kt` | BUILT, NOT TESTED |
| `Clock` injection: `PrayerAlarms.reschedule(context, settings, clock)` aur `test(context, clock)` | `app/.../PrayerAlarms.kt` | BUILT, NOT TESTED |
| testTags + `docs/TESTTAGS.md`, role split rules in `CLAUDE.md` | `docs/TESTTAGS.md`, `CLAUDE.md` | BUILT, NOT TESTED |

## 2. Kya abhi nahi hua / adhoora
- Long-press ka pehle 3 din wala hint (PLAN.md) nahi bana. `docs/DECISIONS.md` me "Later".
- Reader settings me line spacing nahi bana (sirf do sizes).
- Ek ayah ka hi tafsir; multi-ayah ya tafsir language chooser nahi.
- Hizb/sajda data nahi (juz hi).
- **UNVERIFIED:** juz 14 ka start; tafsir keys `hindi_mokhtasar`, `urdu_saadi`; tafsir response ka shape (parser `arabic_text` aur har ayah ki ek row maanta hai); sources ka licence (Wikipedia, alquran.cloud); naye Hindi strings (kisi doosre ne nahi padhe).
- Cloud me Android compile nahi hota, to compile errors sirf GitHub Actions ke Build step se pata chalenge.

## 3. Aage kya karenge (Next)
- ROADMAP item 10: offline download (WorkManager), notes, search (Room), daily ayah on Home. Rough andaza 20-25 ghante (guess, PLAN.md me is item ka alag number nahi mila), ~2 hafte at 12 hrs/week.
- Pehle: Antigravity report ke blockers/majors fix.
- Owner se chahiye:
  1. Juz 14 ka faisla (15:1 rakhein ya 15:2).
  2. QuranEnc ki Hindi aur Urdu list browser me kholkar batayein ki `hindi_mokhtasar` / `urdu_saadi` hain ya nahi, aur kya wo tafsir hain.
  3. Hindi strings padhne wala ek insaan.
  4. Macrobenchmark ke liye 2 low-end phones ke model (3 GB RAM wala ek).

## 4. Antigravity se kya karwana hai
Commands sirf likhe hain; Claude ne inhe chalaya nahi.

**Test files jo Antigravity khud banayega (Claude ne koi test file nahi likhi):**
- `core/model/src/test/.../ReaderFontTest.kt` (clamp, defaults, `of(null, 999)`), `TafsirSourcesTest.kt`
- `core/data/src/test/.../QuranRepositoryTafsirTest.kt` (fake `fetch`, made-up placeholder text only)
- `core/model/src/test/.../QuranIndexTest.kt` (purana, Antigravity ka; juz table ke liye update)
- `app/src/androidTest/.../QuranJuzReaderTest.kt` (UI), screenshot tests, Macrobenchmark module

| # | Task | Exact steps | Kin tags/files par | Pass criteria |
| --- | --- | --- | --- | --- |
| 1 | Clean clone build | `git clone <repo> && cd <repo> && git checkout claude/v1-app && ./gradlew assembleDebug assembleRelease` | poora repo | 0 errors, 0 warnings jo error bante hon |
| 2 | Unit tests | `./gradlew test`; offline: `./scripts/test_pure.sh` | `core/*` | 100% PASS. Naye tests: ReaderFont range 20..44 / 14..24, default 28/16, tafsir key sirf `hi`, `ur` ke liye |
| 3 | Juz data | 30 juz ki shuruaat ko do alag sources (e.g. quran.com API, Tanzil, ek printed Madinah mushaf) se compare. `QuranIndex.juzStart(n)` ko 1..30 ke liye assert | `QuranIndex.kt` | 30/30 match, ya juz 14 ka disagreement report me likha ho (kaun sa source kya kehta hai) |
| 4 | Juz list UI | Emulator: Quran tab, `quran_tab_juz` tap, `quran_juz_N` tap N=1..30 | `quran_tab_*`, `quran_juz_N` | 30 rows dikhein; har tap par reader sahi surah par khule aur pehli visible ayah = juz start ayah (e.g. juz 2 -> 2:142). Surahs chip par wapas aane par `surah-1` mile |
| 5 | Reader menu | `reader_ayah_1` tap -> `reader_menu_1` dikhe; long-press -> menu khule; Bookmark, Copy, Share check | `reader_*` | Menu me Bookmark, Share, Copy; Tafsir tabhi jab list me key ho; Copy ka clipboard text = `ShareText.ayah` ka poora text (Arabic, translation, ref, source line); koi ayah aadha nahi |
| 6 | Text size | `reader_textSize` -> sliders min/max -> `reader_fontDone` -> app restart | `reader_arabicSlider`, `reader_translationSlider` | Min 20/14, max 44/24; restart ke baad sizes yaad; 44 sp par Arabic text kata nahi |
| 7 | Tafsir | Hindi aur Urdu device language par ayah -> Tafsir; English par menu item na dikhe; offline par | `reader_action_tafsir`, `tafsir_*` | Text unmodified, `QuranEnc.com · title · vVersion` dikhe; galat/missing key par menu item chhupa (crash nahi); response shape alag ho to "Could not load" + Retry, crash nahi |
| 8 | Screenshot tests Light + Dark | Quran list (Surahs, Juz), Reader (normal, selected ayah + menu, text dialog, tafsir dialog) | upar ke sab | Light aur Dark dono me koi text kata/overlap nahi |
| 9 | Contrast spot-check | BRANDKIT_v2 / `tokens.json` ke tokens se: `onSurface` aur `sourceLine` rang **surfaceVariant** (selected card) par, Light + Dark | selected ayah card | Normal text >= 4.5:1; measured numbers report me |
| 10 | Lint | `./gradlew ktlintCheck lintDebug` | naye/badle files | 0 errors (ktlint import order, 140 char line, no semicolon dhyan se) |
| 11 | TalkBack | Real device: Juz row, ayah card, ⋮, dialogs | `reader_menu_N`, ayah cards | Ayah label "<Surah>, ayah N" pehle, phir Arabic, phir translation; 4 custom actions mile; ⋮ label "More options"; koi unlabeled control nahi |
| 12 | 200% font scale | Font scale 2.0, Quran list + Reader + dialogs | chips row, reader top row (Back + Text size), dialogs | Koi text kata nahi, screen scroll ho; dialog scroll ho |
| 13 | RTL (Arabic, Urdu) | Locale `ar`, `ur`, RTL mirroring | list chips, reader top row, ⋮, Urdu translation/tafsir | Layout mirror; Urdu text RTL; ⋮ kone me sahi side |
| 14 | Text integrity | 114 surah, 6,236 ayah, `SurahIntegrity.sha256`; Copy/Share text vs source | `ShareText`, reader | 100% match; `SourceLine` har card par; share/copy me source line hamesha |
| 15 | Permission audit | `./scripts/check_permissions.sh app/build/outputs/apk/release/app-release-unsigned.apk` | manifest | Naya permission zero; `USE_EXACT_ALARM` nahi |
| 16 | Secret scan | repo + APK me keys/tokens search | poora repo, APK | 0 secrets |
| 17 | Data files not in repo | `./scripts/check_repo.sh` | repo | PASS (koi QuranEnc/IslamHouse/HadeethEnc data file nahi, fixtures sirf made-up text) |
| 18 | APK size | `stat -c%s app/build/outputs/apk/release/app-release-unsigned.apk` | release APK | < 31,457,280 bytes |
| 19 | Macrobenchmark | Cold start (2 low-end phones, ek 3 GB RAM); Al-Baqarah scroll (jank); surah load from cache | Reader | Cold start < 2000 ms (aim 1500); scroll jank < 1% aur 60 fps; cache se surah load < 100 ms |
| 20 | Alarm Clock tests | Fake `Clock` se `reschedule`: restart, time change, timezone change, DST | `PrayerAlarms.kt`, `AlarmPlanner` | 48 ghante ka window bina duplicate; purane alarm cancel; roadmap item 4 ke gaps band |

## 5. Antigravity ko kaisa result dena hai
Ek file `ANTIGRAVITY_REPORT.md`:
- Table: test / PASS ya FAIL / measured value vs target (upar ke targets, `docs/PLAN.md`).
- Har FAIL: steps to reproduce, screenshot/log path, suspected file, severity (blocker / major / minor).
- Device/emulator: model, Android version, RAM.
- Jo commands asli me chalaye (copy-paste) aur jo **chala nahi paya**, reason ke saath.
- Chhota summary: "ready for next phase: yes/no".

## 6. Expected result (success definition)
- Targets: cold start < 2 s; Al-Baqarah scroll jank < 1%; surah cache load < 100 ms; APK < 30 MB; contrast >= 4.5:1; touch >= 48dp; 6,236 ayah integrity 100%.
- Release-gate rows (`docs/PLAN.md` "Release gates", v1.0 column) jo is phase se judti hain: **Functional** (Quran reader, bookmarks), **Performance**, **Security aur privacy** (permission audit, HTTPS only), **Accessibility** (TalkBack, 200% font, contrast, RTL), **Content quality** (6,236 ayah integrity, har card par source aur version).
- "Phase accepted" = koi blocker nahi aur upar ki rows PASS. Hindi strings ka doosre insaan se review aur Stability (beta crash-free) is phase me nahi aate.

## 7. Known risks
Code test nahi hua, isliye pehle yahan dekhein:
1. **Compile**: `ReaderScreen` ka signature badla (naye `AyahActions`, `savedFont`, `onFontSaved`); `combinedClickable`, `AlertDialog` aur `getSystemService(ClipboardManager::class.java)` pehli baar use hue. Build step ek baar compile ho chuka hai (upar), lekin runtime behaviour koi nahi dekha.
2. **Purane tests (Antigravity ke) jo toot sakte hain**: `AppFlowTest` ka Quran flow (`surah-1`, `onNodeWithText("1:1")`, `QuranEnc.com` text): ayah card ab clickable hai, to uske andar ka text ek merged node ban jaata hai; ayah ke Bookmark/Share buttons hata diye gaye (ab ⋮ menu me). `PrayerAlarms.reschedule` ka `now: Instant` parameter `clock: Clock` ban gaya (kisi caller ne use nahi kiya tha). Claude ne inhe edit nahi kiya.
3. **Selected card ka contrast**: selected ayah `surfaceVariant` par hai; `SourceLine` ka rang (`extras.sourceLine`) us par check nahi hua, khaaskar Dark.
4. **200% font**: Reader ke top row me do TextButtons aur list ke chips ek Row me hain; chhote screen par clip ho sakte hain.
5. **RTL**: `SpaceBetween` rows aur ⋮ ki jagah Arabic/Urdu me.
6. **Tafsir**: key galat ya response shape alag ho to "Could not load" dikhega. Parser `arabic_text` maanta hai.
7. **Long-press**: haptic aur menu anchor (⋮ sirf selected ayah par hota hai, long-press use select bhi karta hai) device par dekhna.
8. **Alarm**: `cancelAll` abhi device ke `LocalDate` se chalta hai, place ke zone se nahi. Ye purana behaviour hai, timezone change par alag dikh sakta hai.
9. **Hindi**: naye strings (`juz`, `tafsir`, `text_size`...) ka review nahi hua.
10. **Juz 14**: 15:1 rakha hai; agar sahi 15:2 nikla to `QuranIndex.juzStarts` aur `QuranIndexTest` dono badlenge (test Antigravity ka).
