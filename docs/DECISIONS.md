# Decisions

## 2026-12-14 (owner said "go")
| Topic | Decision | Why |
| --- | --- | --- |
| App ID | `com.poswal.noor` (debug builds add `.debug`) | Owner confirmed |
| Test fixtures | Made-up placeholder text in git; real API samples stay local | Public repo may not hold data files |
| Direct API fallback | QuranEnc and HadeethEnc only | The IslamHouse key stays on the Worker |
| Splash | System splash only | Plan contradicted itself |
| Countdown | Updates every minute | Plan contradicted itself |
| Home | City + Hijri, 6 times, card menu: alarm, adjust, method, location | Plan contradicted itself |
| Themes | Light and Dark only | Master prompt |
| Reader motion | Only top bar hide and bookmark fill | Master prompt |
| Bottom bar | Solid translucent fill, no blur in v1.0 | Compose has no built-in backdrop blur |
| UI font | Noto Sans, after licence check | Covers Hindi and English consistently |
| Cold start | Gate 2 s, aim 1.5 s | Plan had both |
| Phase 0 order | 0A (engineering) + font test screen first | 12 hours a week |
| Static analysis | ktlint and Android lint now; detekt later | The plugin portal listed only an alpha of detekt 2.0 |
| Kotlin / AGP / Gradle | 2.5.0 / 9.4.0 / 9.8.1 | Within Kotlin's published compatibility range |

## UNVERIFIED (check before relying on)
- (resolved 2026-12-14, CI) Compose 1.13.1 needs compileSdk 37.1; compileSdk set to 37.1, targetSdk stays 36.
- desugar_jdk_libs 2.1.5 is the latest (seen in search results, not on an official page).
- ktlint-gradle 15.0.1 works with AGP 9.4.
- Font licences, Play exact-alarm policy, Cloudflare Cache API on the free plan.

## Open
- Was PoswalNoor v2.0.0 published on Google Play with `com.poswal.noor`? (affects signing key and version code)
- Code licence for the public repo.
- `FOREGROUND_SERVICE` and `WAKE_LOCK` added by WorkManager's manifest: review when WorkManager is added.
- FTS5 availability on old Android versions: test before Phase 2.

## 2026-12-15
| Topic | Decision | Why |
| --- | --- | --- |
| CI Java | JDK 21 (bytecode stays 17) | adhan2 tests failed on 17 with UnsupportedClassVersionError |
| No build machine | Only pure Kotlin that can be compiled and run locally is written | Untested Android code could break a project that builds |
| Alarm identity | One ID per calculation date and prayer | Rescheduling never creates duplicates |
| Settings | DataStore 1.2.0; not backed up, so location stays on the device | PLAN.md data table |
| DI and navigation | Manual wiring and a screen enum for now; Hilt and Navigation come when screens need them | Fewer moving parts while there are four screens |
| Alarm refresh | Refilled on app start, every alarm and system changes; no WorkManager yet | The 48 h window refills itself |
| Quran cache | Source responses kept as files per translation version; Room comes with search | Text stays untouched and no code generator is needed yet |
| HTTP and JSON | Platform HttpURLConnection and kotlinx.serialization JSON tree; Retrofit later if endpoints grow | Three simple GET requests |
| Default translation | First one QuranEnc lists for the phone language (en, hi, ur) | No translation key is hardcoded or guessed |
| City list | Small built-in list; the full list comes with the starter bundle | Works without permission or network |
| Timetable test tolerance | 3 minutes against third-party tables (Delhi, London MWL; Riyadh Umm al-Qura) | Tables are rounded and unofficial; the 1 minute target stays open until an official table is found |
| Onboarding | One welcome screen, then Home asks for a place; the alert question is a card on Home after a place is set | Plan has 3 screens; permissions still come only when needed |
| App language | Follows the phone (English, Hindi); no in-app language switch yet. Later: per-app language | Needs an extra library below Android 13 |
| Theme | Follows the phone until the user picks Light or Dark in More | Plan: device first, then user choice |
| Screenshot tests | Compose assertions on the emulator (colour, clipping, RTL, touch size), not golden images; Paparazzi not added | Paparazzi with AGP 9.4 and compileSdk 37 is unverified |

## 2026-12-16 (role split: Claude builds, Antigravity tests)
| Topic | Decision | Why |
| --- | --- | --- |
| Roles | Claude builds and fixes; Antigravity writes and runs every test and gives `ANTIGRAVITY_REPORT.md`; the owner carries `brief.md` and the report between them | Owner's addendum |
| "Done" | A feature is done only when Antigravity's report shows its release-gate rows as PASS. The roadmap's old "Done = CI passed" is replaced for new work | Addendum wins over the roadmap |
| Old tests | Tests of roadmap items 1, 6 and 7 belong to Antigravity. Claude does not edit them. If a change could break one, `brief.md` section 7 says so | Owner decision |
| CI | Claude reads only the Build step of GitHub Actions to fix compile errors. Test and lint results come from the Antigravity report | Owner decision |
| ECC | Installed by the owner on his machine. Testing parts stay off: `tdd-workflow`, `tdd-guide`, `/kotlin-test`, `kotlin-testing`, `verification-loop`, `/security-scan` runs. `silent-failure-hunter` stays on | Owner decision |
| Antigravity input | UNVERIFIED how it takes input. `brief.md` is plain markdown; the owner pastes or attaches it | Addendum rule: do not invent its features |
| Juz data | 29 of 30 starts agree between Wikipedia and alquran.cloud. Juz 14 differs: alquran.cloud and myislam.org say 15:1, Wikipedia says 15:2. **15:1 kept. CLOSED: owner confirmed 15:1 on 2026-12-16.** Antigravity (2026-12-16) measured quran.com API and alquran.cloud API: both 15:1. Wikipedia alone says 15:2. The numbers are typed by hand; no data file was copied. Licence of the sources UNVERIFIED | Rule: do not guess |
| Tafsir | Keys `hindi_mokhtasar` and `urdu_saadi` come from PLAN.md and are UNVERIFIED (the live list could not be read from the workspace). The menu item shows only when the language's source list contains the key. English has no tafsir key | Wrong key must hide the item, not show a wrong text |
| Reader menu | Tap selects an ayah and shows ⋮. Long-press opens the same menu. Bookmark and Share come first. TalkBack gets the same actions as custom actions | PLAN.md: long-press shortcut, nothing depends on a gesture alone |
| Text size | Arabic 20-44 sp (default 28), translation 14-24 sp (default 16); line height 1.8 and 1.5. Line spacing and theme in the sheet are not built (theme is in More) | PLAN.md reader settings |
| Test tags | New tags follow `screen_element`. `surah-N` keeps its old name | An existing test uses it |
| Clock | `PrayerAlarms.reschedule` and `test` take a `Clock` (default: system). The old `now: Instant` parameter is gone; no caller used it. `MainActivity` still uses `Instant.now()` for the UI clock | Testable alarms without waiting |

## Later (scope freeze)
- First 3 days hint for the long-press shortcut (needs a first-run date in the store).
- Line spacing setting in the reader.
- Show a tafsir for several ayahs at once, and a tafsir language chooser.

## 2026-12-16 (after Antigravity report 2)
| Topic | Decision | Why |
| --- | --- | --- |
| Receiver check | The action filter is `shouldReschedule(action)`, an internal function | The 5 system actions cannot be sent in a test; the function can be called directly |
| Macrobenchmark | Not scaffolded yet. Needs a `:benchmark` module and `androidx.benchmark:benchmark-macro-junit4` + UiAutomator (dependencies outside the list in CLAUDE.md). Waiting for the owner's yes and a real phone | Rule: ask before adding a dependency; emulator numbers do not count |

## 2026-12-17 (item 10, slice 1: daily ayah)
| Topic | Decision | Why |
| --- | --- | --- |
| Item 10 order | Four parts, one slice at a time: (1) daily ayah on Home, (2) notes, (3) search, (4) offline download. Parts 2-4 need Room and WorkManager, which are in the plan's list but not yet in `libs.versions.toml`; their versions and the KSP setup for AGP 9.4 / Kotlin 2.5.0 must be checked first (UNVERIFIED) | One PR-sized feature at a time; no guessing versions |
| Daily ayah choice | `DailyAyah.refFor(date)`: position = (epoch day x 1009) mod 6,236, then `QuranIndex.ayahAt`. Depends only on the date, so no network to choose. Every ayah appears once in 6,236 days | Plan says only "daily ayah card" |
| Daily ayah text | Whole ayah, never shortened (Quran text unmodified), so a long ayah makes a tall card. Uses the translation chosen in the Quran tab and the same cache folder. No translation chosen: one line asking to choose one (no starter bundle yet) | Rules in CLAUDE.md |
| Date | The date of the chosen city (`HomeUiState.date`), so it changes at local midnight | Same date as the Hijri line |
| Wiring | `HomeScreen` takes a `dailyAyah` slot (default empty), the app fills it. Older Home tests are unaffected | Lower risk for existing tests |
| Shared bits | `ShareText.source(translation)` and `QURAN_PUBLISHER` moved to `:core:model`; `shareSource` in `:feature:quran` stays (a test imports it) and calls it. `QuranRepository.cacheDir` is the one cache folder | Avoid two copies of the source line |

## Later (scope freeze), added 2026-12-17
- Daily ayah: surah name on the card, tap to open the reader at that ayah, a "skip" for ayahs that are only separate letters.

## 2026-12-17 (versions checked for item 10 slices 2-4; read from the official pages, not built)
| Library | Finding | Source |
| --- | --- | --- |
| Room 2.x | Stable 2.8.5 (page date 2026-09-09). Needs KSP (recommended), Kotlin 2.0 or newer, minSdk 23. Page does not name a KSP version | developer.android.com/jetpack/androidx/releases/room |
| Room 3 | New package `androidx.room3`, KMP-first. Stable 3.0.3 (2026-09-09), alpha 3.1.0-alpha04. KSP only, coroutines only, a `SQLiteDriver` is required, `schemaDirectory` required. Not a drop-in for 2.x | developer.android.com/jetpack/androidx/releases/room3 |
| WorkManager | Stable 2.12.0 (2026-09-23). minSdk raised to 24 (ours is 24), needs compileSdk 33+ (ours 37). `work-runtime-ktx` is empty since 2.9.0; `work-runtime` is enough | developer.android.com/jetpack/androidx/releases/work |
| KSP | UNVERIFIED for Kotlin 2.5.0 + AGP 9.4.0 (built-in Kotlin). A maintainer says KSP 2.3.1 works with AGP 9.0; one third-party page lists 2.3.12 as newer. Whether the plugin works with built-in Kotlin was not stated. Only the CI Build step can settle it | github.com/google/ksp/issues/2615 |
| FTS5 | UNVERIFIED how Room 2.8 or Room 3 declares FTS5 and whether the phone's own SQLite has it on API 24-33. Plan wants FTS5 per language | not checked |

## 2026-12-17 (item 10, slice 2: notes, with Room)
Owner chose: Room 2.8.5, and adding the KSP plugin.

| Topic | Decision | Why |
| --- | --- | --- |
| Versions | Room 2.8.5, KSP 2.3.16 (latest on 2026-12-16; its notes mention AGP built-in Kotlin fixes and a minimum Kotlin Gradle Plugin 2.2.10). The CI Build step compiled with AGP 9.4.0 + Kotlin 2.5.0 on commit ee99ef5 (2026-12-17); nothing else is tested | Owner's choice; only a build settles it |
| KSP | New dependency outside the plan's list, approved by the owner (needed by Room's compiler) | Rule: ask before adding |
| WorkManager | Not added yet (needed only for offline download, slice 4) | One slice at a time |
| `user.db` | Room database `UserDatabase`, file name `user.db` (already in `backup_rules.xml` and `data_extraction_rules.xml`). Version 1, one table `note`. Schema JSON is exported to `core/database/schemas/` and must be committed for later migration tests | PLAN.md: two databases, user data backed up |
| Note key | Primary key is (kind, ref), e.g. ("quran", "2:255"), not a generated `id` as in PLAN.md. One note per ayah, replace on save | Natural key; simpler, no duplicate rows |
| Note rules | Trimmed; blank text = delete; at most 2,000 characters (`NoteRules`) | Keep the table small and the dialog simple |
| Bookmarks, progress | Stay in DataStore for now. Moving them into `user.db` is a later, separate step | Not needed for notes; avoids a data move |
| Store | `NoteStore` interface, `RoomNoteStore` (real), `InMemoryNoteStore` (for development and tests only, never used by the app) | Testable without a device |
| UI | "Add note / Edit note" in the ayah menu; the note is shown under the ayah card; dialog with delete | PLAN.md: notes in Quran, Saved screen later |
| Reader API | `AyahActions.onNote` and `ReaderScreen(notes = ...)` have defaults, so existing callers still compile | Existing tests construct these |

## Later (scope freeze), added 2026-12-17 (notes)
- "Saved" screen in More listing bookmarks and notes, with export (Markdown, JSON) and "delete all".
- Notes on hadith (after v1.1).
- Backup: Room uses a write-ahead log, so recent notes may sit in `user.db-wal`; check what Auto Backup copies and checkpoint before backup.

## Search (slice 3), added 2026-12-18
Checked on 2026-12-18 (web, not run on a device):
- Room docs now list `@Fts3`, `@Fts4` and `@Fts5` for FTS-backed entities. With `AndroidSQLiteDriver`, FTS3/4/5 depend on the phone's SDK; with `BundledSQLiteDriver` Room supports all FTS versions on every SDK. UNVERIFIED: that Room 2.8.5 (our version) already has `@Fts5`; the release notes page was too long to read fully.
- CommonsWare says FTS5 is only likely on API 24+; an old SQLDelight issue reports "no such module: FTS5" on Android. The two sources disagree and neither is an official Android page. UNVERIFIED: FTS5 on the phone's own SQLite for API 24-33 (minSdk is 24).
- FTS4 via `@Fts4` works since Room 2.1 and does not need a new library.

| Open point | Options | Claude's lean (not decided) |
| --- | --- | --- |
| FTS type | (a) `@Fts4` + `unicode61`, no new dependency, works on minSdk 24, deviates from PLAN.md's FTS5. (b) `@Fts5` with `androidx.sqlite:sqlite-bundled`: a dependency outside the plan list, adds native libraries (APK size UNVERIFIED), needs the owner's "haan" | (a) |
| What gets indexed | The Quran cache is files per surah and online-first, so today only surahs the user opened exist locally. Search before offline download finds only those. Options: (1) search the cached surahs only and say so on the screen; (2) do offline download (slice 4) first, then search over the full text | (2) |

Owner decided 2026-12-18: (1) FTS type: `@Fts4` through Room with `unicode61`, no new library; this differs from PLAN.md's FTS5 and DECISIONS wins. (2) Order: offline download (slice 4, WorkManager 2.12.0, which is in the plan's list) comes first; search (slice 3) then runs over the full downloaded text. Slice numbers stay as in the 2026-12-17 order, but the work order is now 4, then 3.



## Offline download (slice 4, first part), added 2026-12-18
| Topic | Decision | Why |
| --- | --- | --- |
| What is downloaded | All 114 surahs of the chosen translation version, saved by `QuranRepository` as the same cache files the reader already uses | No second copy of the text; the reader and search read one place |
| Resume | Skip surahs already saved; a stopped job continues after the last saved surah. 3 tries per surah, then WorkManager retries the job (4 runs in all, exponential backoff from 30 s) | PLAN.md: resume, 3 retries, then a Retry button |
| Network | Wi-Fi only (`NetworkType.UNMETERED`), fixed in this part | PLAN.md: Wi-Fi only is the default. Later: a "use mobile data" choice, which needs replace-not-keep work |
| Progress | Counted from the files on the phone plus the job's own progress; no `download_job` table | A table would be a Room migration (version 2) for little gain; revisit if the Downloads screen needs history |
| Pace | 250 ms rest after each surah | Be gentle with the source |
| UI | One block under the translation button on the Quran list: offer, waiting/running with progress and cancel, stopped with Retry, saved | PLAN.md: progress and storage size shown |

UNVERIFIED: QuranEnc's terms for fetching all 114 surahs of a translation from every phone (rate limits, bulk use). The owner should read the terms; this also decides item 11 (starter bundle and proxy).
Measured by Antigravity 2026-12-18: `english_rwwad` 1.0.22 is 114 files, 5,492,721 bytes (5.24 MiB), under 90 s on the emulator's network. Other translations not measured.
Owner decided 2026-12-18: `WAKE_LOCK` (merged by WorkManager) is allowed; `FOREGROUND_SERVICE` is removed in the manifest.
Later (scope freeze): a "use mobile data" choice; delete a download; storage size on a Downloads screen; downloading the tafsir; Quran text in the Arabic column for search.

## Search (slice 3), built 2026-12-19 (not tested)
Antigravity's permission recheck on `06fac09` was clean (report `5a55aae`, Ready YES), so slice 3 started. ECC `/ecc:plan` is not available in the cloud workspace; the plan below was written by hand.

| Topic | Decision | Why |
| --- | --- | --- |
| Which database | The index goes in a new `content.db` (`ContentDatabase`, version 1), **not** in `user.db` version 2 as the owner's note said | PLAN.md puts `search_fts` in `content.db`; `user.db` is the only backed-up file and a derived index would bloat the backup and need migrations on the user's notes. `content.db` is rebuilt from the cache, so a version change just drops it. Easy to move if the owner disagrees. **Owner to confirm** |
| FTS type | `@Fts4` with `unicode61`, external content table `search_ayah`, no new library | Owner decision 2026-12-18 |
| Columns | `arabic_norm` (`SearchText.normalize`: no harakat or Quranic marks, alef variants to alef, alef maqsura and Persian yeh to Arabic yeh, Persian kaf to Arabic kaf) and `translation_norm` (the same function; it only touches Arabic-script letters, so English and Hindi are unchanged) | Plan: separate search column, original text never touched. `ArabicSearchText` is unchanged (its tests stay valid); `SearchText` adds the yeh and kaf mapping |
| Query | Each typed word becomes a quoted prefix phrase in **FTS4** syntax `"word*"` (the star is inside the quotes), all words must match, at most 8 words, at least 2 characters in all (`SearchQuery.match`). Quotes and stars typed by the person are removed. The word goes through `SearchText.forIndex` first | First version wrote `"word"*` (FTS5 syntax); Antigravity found it returns 0 hits for a prefix like "merc" (report `4327ef3`). Fixed 2026-12-19 |
| What is searched | Saved surahs only (downloaded, or opened once). The screen says "Searching N of 114 surahs saved" when fewer than 114 | Honest scope; no network in search |
| When indexed | Each time the search screen opens (`SearchRepository.sync`): skip surahs already marked, index saved ones, one transaction per surah, old versions of the same translation dropped. Not run in `DownloadWorker` | No new background work; no `FOREGROUND_SERVICE` risk |
| Text of a hit | Read from the cache file when shown (`QuranRepository.cachedSurah`, never the network). Up to 50 hits, "more" flag when there were more | One copy of the text (2026-12-18 decision) |
| Order | Quran order, no ranking | Simple first version |
| Result card | Reference, Arabic, translation, `SourceLine`; tap opens the reader at the ayah; Back from the reader goes to the Quran list | Rule: `SourceLine` on every card |

UNVERIFIED (do not rely on these; Antigravity's tests settle them):
- That unicode61 keeps Hindi words whole. SQLite's docs say letters and numbers are token characters; Devanagari vowel signs are marks and may split a word. The query builder is written so a split word still matches itself (phrase), but ranking and false matches are unknown.
- That `fallbackToDestructiveMigration(true)` and `@Fts4(contentEntity ...)` compile and behave as expected on Room 2.8.5. Only the Build step can show the first.
- FTS4 `unicode61` on the phone's own SQLite for API 24-33 (it should exist since SQLite 3.7.13).
- Search speed on a low-end phone (plan target 300 ms).
- The `content.db` schema JSON could not be generated here (no build). It must be committed after a build.

Later (scope freeze), added 2026-12-19:
- Highlight the matched words in a result; rank by relevance.
- Return to the search results from the reader.
- Search inside Hindi or Urdu tafsir; search the footnotes.
- Index while downloading (so search is ready when the download ends), and refresh the index when the screen is open during a download.
- Alef/ya/ta marbuta spelling variants beyond the four mappings above, and spelling-correction.

### Search fixes after Antigravity's first round (2026-12-19), built, not tested
Report `4327ef3` (tested `887fbab`): Ready NO. Real data was good (114 surahs indexed in 15.55 s on the emulator, `content.db` 3,624,960 bytes, median query 21.47 ms on a host SQLite). Two problems:
1. **FTS4 prefix syntax (Major):** `"merc"*` found nothing. FTS4 wants the star inside the quotes: `"merc*"`. Fixed in `SearchQuery.match`.
2. **Hindi words cut at vowel signs:** unicode61 treats combining marks as separators, so कृपा became pieces and matched 617 unrelated ayahs (0 of 5 exact). Fix: `SearchText.forIndex` writes every Indic combining mark (U+0900 to U+0DFF, categories Mn, Mc, Me) as `q` + 3 hex digits, for the index and for the query. ASCII letters and digits are always token characters, so a Hindi word stays one token and prefix search still works. `SearchText.normalize` is unchanged, so its tests stay valid. The index text is no longer readable Hindi, which is fine because it is never shown; the shown text comes from the cache file. Existing `content.db` files on phones built from `887fbab` hold the old form: nobody has them except the tester emulator; **`ContentDatabase` version stays 1** (nothing is released), so Antigravity must clear app data (or reinstall) before testing, otherwise old rows stay.
- Still UNVERIFIED: that `"word*"` also matches correctly for Arabic and for a word that the tokenizer splits (needs the new tests), and Urdu on real data (not run last time).

## Testing tools from Addendum 2 (read 2026-12-19, nothing run yet)
Addendum 2 (open-code-review `ocr`, mobile-agent-testers) was given at project start; its "reply first, then wait for go" step was missed until 2026-12-19. Status: **waiting for the owner's "go" and cost approval.** Claude does not run either tool (role split). Antigravity runs them.

What the docs say (read via the READMEs and docs pages, not by running anything):
- `ocr` (alibaba/open-code-review, Apache-2.0, needs Git >= 2.41): install `npm install -g @alibaba-group/open-code-review`. `ocr review` (workspace changes), `ocr review --from <ref> [--to <ref>]`, `ocr review --commit <hash>`, `ocr scan` (whole files), `--format json --output file`, `--resume <session-id>`. LLM set with `ocr config provider` / `ocr config model` (interactive, key entry and connection test); config file `~/.opencodereview/config.json` (mode 0600), `OCR_CONFIG_PATH`, `OCR_LLM_*` and `ANTHROPIC_*` environment variables as fallbacks, per-provider `api_key` or `api_key_cmd`, protocols `anthropic` and `openai`. CI docs exist for GitHub Actions, GitLab CI and others (https://open-codereview.ai/docs). Sources: [README](https://raw.githubusercontent.com/alibaba/open-code-review/HEAD/README.md), [configuration page](https://deepwiki.com/alibaba/open-code-review/4.1-user-and-provider-configuration).
- mobile-agent-testers (pierridotite, MIT): template repo, `setup.sh` / `setup.ps1`, workflow `agent-testers.yml` with inputs `source_repo`, `app_id`, `android_personas`, `ios_personas`, plus build, brief and cost options. Personas live in `personas.json`. `bash scripts/collect.sh <run id>` decrypts reports into `runs/<id>/SUMMARY.md`. Cost about 0.15 to 0.55 USD per phone; demo with 4 testers took about 20 minutes. Reports are encrypted before upload (`PRIVACY.md`). Sources: [README mirror](https://gitee.com/devai/mobile-agent-testers), [explainer](https://explainx.ai/blog/mobile-agent-testers-claude-code-github-actions-parallel-qa-november-2026).

Still UNVERIFIED (not stated in what was readable):
- `ocr`: which languages it covers (Kotlin/Compose not named), exact environment variable names for key/provider/model, a ready GitHub Actions example, whether a commit hash works for `--from`, whether a markdown output format exists (only `json` was seen).
- Testers: the `personas.json` fields and how to add a custom persona; how an Android app is built from `source_repo` (the docs mention React Native and Expo build paths and say Flutter needs forking, so a native Kotlin app may need a custom build step or a prebuilt APK); how a brief (`AGENT_BRIEF.md`-style) is chosen; whether screenshots are encrypted too; run time for our app.
- Which `app_id` to give: the debug build is `com.poswal.noor.debug`, the release build is `com.poswal.noor`. It must match what the runner installs.
- Whether the app repo must be public for `source_repo` (it is only known that the testers repo is public).

### Search: result of the fix round (2026-12-19)
Antigravity report `02497fc` (tested `3912f6e`): Ready YES for code, CI and correctness. 76 unit, 30/30 emulator, ktlint and lint 0 errors, English "merc*" 252 hits, Hindi "कृपा" 8 hits 5/5 exact, Urdu with and without harakat 100 hits each.
- **Open, minor (performance):** with English, Hindi (24 surahs) and Urdu (40 surahs) indexed (`content.db` 10,272,768 bytes), the 10-query median in Android 14's `sqlite3` 3.39.2 on the emulator was 347 ms, target 300 ms. Slowest: `ar_rahman` 676 ms, `patience` 465 ms. That run used the `sqlite3` shell, not the app, and an unlimited COUNT for `merc`. I did not change code for this: I cannot tell from the numbers what is slow, and a guess (for example `prefix=` indexes) would only help prefixes of the lengths listed. **Decision: measure on a real phone first** (owner's phone, see open items). If it is still slow, the ideas are: one FTS table per translation so a query does not scan the others, an Arabic-only table that is shared (the Arabic column is stored once per translation now), and a `LIMIT` inside a subquery. Any schema change needs `ContentDatabase` version 2 (the old file would fail Room's integrity check otherwise; the destructive fallback then rebuilds it).

## Offline download: mobile data, delete, size (item 10, rest), built 2026-12-19 (not tested)
Owner said "you decide" for the next slice. Chosen: the rest of item 10, because item 9's open gates need a real phone, TalkBack and a Hindi reader, not code. Plan written by hand (ECC `/ecc:plan` is not available in the cloud).

| Topic | Decision | Why |
| --- | --- | --- |
| Mobile data | New setting `allowMobileData` (DataStore, default false = Wi-Fi only). A switch row inside the download block. When on, the job needs any connected network instead of an unmetered one | Default stays the safe one; the choice sits where the person is looking at the download |
| Changing it mid-download | A waiting or running job is started again with `ExistingWorkPolicy.REPLACE` (`OfflineDownloads.start(..., replace = true)`) | WorkManager keeps the old network rule otherwise. Safe because the download skips surahs that are already saved |
| Labels | Offer button says "(Wi-Fi)" only when mobile data is off; waiting text says "network" when it is on. Old strings are unchanged, so the default screen reads as before | Honest text |
| Size | Bytes of the saved surah files of the chosen translation version (`QuranRepository.cachedBytes`), shown with the phone's own formatter. The search index (`content.db`) is not counted | Simple; index size is a separate, rebuildable cache |
| Delete | Button, then a confirm dialog. Deletes the version folder of that translation only (`QuranRepository.deleteCached`), its search rows (`SearchRepository.forget`), and the finished job record (`OfflineDownloads.forget`: cancel + `pruneWork`). Not offered while a download waits or runs | Without pruning, a finished job would keep the card on "Saved" after the files are gone. Notes, bookmarks, last read, other translations and the surah names are not touched. A surah opened later is fetched online again (cache first) |
| Failure | If the search rows cannot be removed the files are still deleted; leftover rows are skipped at search time. The card re-reads the files afterwards, so it shows the truth even if a file could not be removed | No silent wrong state |

UNVERIFIED: that `pruneWork()` clears the card in time on all devices (the card also trusts the files, so a short delay only); that mobile-data constraint `CONNECTED` behaves as expected on a metered network (needs a real phone or a metered emulator network); the size line for translations other than `english_rwwad` (5,492,721 bytes measured); Hindi strings not reviewed by a second person.

Later (scope freeze): total storage line on the More screen (Quran text + search index + notes); delete only the search index; per-translation list of downloads; ask before downloading on a metered network.


## Release signing (2026-12-19)
| Topic | Decision | Why |
| --- | --- | --- |
| Where keys live | Keystore and passwords only on the owner's PC, read from four environment variables (`POSWALNOOR_KEYSTORE`, `POSWALNOOR_STORE_PASSWORD`, `POSWALNOOR_KEY_ALIAS`, `POSWALNOOR_KEY_PASSWORD`) | No secret in repo or APK |
| No variables set | Release APK stays unsigned; CI Build step is unchanged | Clean-clone builds keep working |

UNVERIFIED: that the signed release APK installs and runs (built, not tested); Antigravity must check `apksigner verify` once the owner creates the keystore. Adhan licence is MIT per the repo page only; the file text was not read. Release `v3.0.0` already exists on the old PoswalNoor repo with no assets (reported by Antigravity); who made it and whether it can be reused is an owner question.

## Licence (2026-12-19)
| Topic | Decision | Why |
| --- | --- | --- |
| Code licence | GPL-3.0, chosen by the owner | Owner's choice; derived apps must stay open |
| Content | Not covered. Quran and other text keep their sources' own terms | The repo holds no source data files |

`LICENSE` was compared with gnu.org/licenses/gpl-3.0.txt by Antigravity (report 24f96c4): only 4 `http://` vs `https://` URL lines differed, and those were then aligned. Dependencies are MIT (Adhan, per repo page) and Apache-2.0 (AndroidX, Kotlin; UNVERIFIED per artefact): both are normally one-way compatible with GPL-3.0, but the owner should confirm before a Play Store release (store terms and GPL can conflict; not checked).

## QuranEnc terms (2026-12-19)
Owner says: the only thing the QuranEnc terms need from this project is a credit in the README saying whose resources are used. The README Credits section and More > About and credits already name QuranEnc.com, and the reader shows the translation name and version with the text unchanged.
UNVERIFIED: this is the owner's statement; Claude has not read the full terms text. Rate limits or bulk-use rules for fetching all 114 surahs from every phone (114 requests per phone, 250 ms gap) are not confirmed either way. This still decides item 11 (starter bundle and proxy).
