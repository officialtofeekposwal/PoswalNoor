# Untested

| What | Why |
| --- | --- |
| Any real phone, and Android versions other than 14 | Only one emulator image runs in CI |
| Alarms after restart, time or time zone change, app update, Doze, force stop | No automated test yet |
| Inexact fallback when exact alarms are refused | The emulator test grants the permission |
| "Use my location" and its permission dialog | No automated test yet |
| Makkah prayer times | No Makkah timetable found; the Saudi table read matched Riyadh (Umm al-Qura passes there) |
| Prayer times against official timetables | Tested only against third-party calculated tables (3 min tolerance; the plan target of 1 min needs an official timetable) |
| Quran offline with airplane mode, and large surahs (scroll speed) | Only unit tests of the cache and Al-Fatihah online |
| All 114 surahs and 6236 ayahs from the live source | Only surah 1 is opened |
| Translation chooser, bookmarks, share | No UI test yet |
| Golden-image screenshot diffs, a real TalkBack run, Arabic/Urdu screens | Emulator tests check Home in Light/Dark, 200% font and RTL by assertions only; other screens are not covered |
| Juz start positions | Checked 2026-12-16 against Wikipedia and alquran.cloud: 29 agree, juz 14 differs between sources; owner chose 15:1 (closed 2026-12-16), checked against quran.com API and alquran.cloud API by Antigravity. No test of the juz list screen yet |
| City coordinates and country-to-method defaults | From memory. UNVERIFIED |
| Hindi strings | Not reviewed by a second person |
| Arabic search matching | Uthmani spellings may not match plain spelling; no search screen yet |
| Juz list, Surah/Juz chips, reader menu, long-press, copy, text size dialog | Antigravity 2026-12-16: 3 UI tests pass on one API 34 emulator. Not checked: a real phone, TalkBack speech order, small screens |
| Tafsir | Keys from the plan, UNVERIFIED. The shape of a tafsir response is unknown (the parser needs `arabic_text` and one row per ayah) |
| Copy to clipboard on Android 12 and older | A toast is shown there; not tried |
| New Hindi strings (juz, tafsir, text size, menu) | Not reviewed by a second person |
| Alarm `Clock` change | Built, not tested; same code paths as before with the system clock |
| `RescheduleReceiver` action filter | Unknown and null actions: 0 alarms (emulator test). The 5 real system actions cannot be sent by an app or shell on a normal emulator; the filter is checked only through `shouldReschedule` |
| Cold start, scroll jank, cache load | Cold start measured only with `am start -W -S` on a 2.4 GB emulator, debug APK: 2144, 1150, 1073 ms (the first run is above 2000 ms). No Macrobenchmark module, no real low-end phone; jank and cache load not measured |
| Hindi UI strings, tafsir keys | Unchanged: no second reader; live list not read |
| Daily ayah card on Home | Antigravity 2026-12-17 (API 34 emulator, commit b3a0453): 3 UI tests pass (Ready, Retry on a missing translation, +1 day, Light/Dark, 200% font, Urdu RTL, long placeholder ayah, Share >= 48dp). NOT checked: fresh-install "choose a translation" line (DataStore carries over between tests), a real airplane-mode toggle, real-phone TalkBack, the real 2:282 text. Hindi strings not reviewed |
| `DailyAyah` and `QuranIndex.ayahAt` | Unit tests pass (62 of 62 on 2026-12-17), including 6,236 different ayahs in 6,236 days |
| Notes (Room `user.db`, KSP 2.3.16, Room 2.8.5), note dialog, note under the ayah | Antigravity 2026-12-18 (API 34 emulator): on `f98cbb1` 65 unit + 23 UI tests pass (add, edit, delete, restart, surah isolation, Light/Dark, 200% font, RTL, 2,000 characters, contrast). On `a040dd6` (ktlint fix): ktlintCheck 0 errors, 23/23 UI tests on the third run, release (R8) APK signed with the debug key: add, edit, restart, delete all worked. NOT checked: a real phone, real TalkBack, Hindi strings, Android versions other than 14 |
| Auto Backup of `user.db` | Not checked: `bmgr` is disabled on the emulator ("Backup is not allowed"). `backup_rules.xml` lists `user.db` only, not `user.db-wal`, so recent notes may be missed. Tracked in DECISIONS.md as "later: WAL backup check" |

| Release APK (R8) signing | The debug-signed copy was tested on 2026-12-18. The real release has no `signingConfig`; the owner decides the key (see DECISIONS: Play v2.0.0 question) |

| Compose 1.13.1 crashes in UI tests | Antigravity 2026-12-18: two earlier runs on `a040dd6` failed once each (`SlotWriter.moveSlotGapTo` index out of bounds in `HomeDailyAyahTest`; `performMeasureAndLayout called during measure layout` in `AppFlowTest`), the third run passed 23/23. Cause unknown; may be the emulator (SwiftShader) or Compose. Watch for repeats |
| Offline download of a whole translation (`QuranDownloader`, `OfflineDownloads`, `DownloadWorker`, download block on the Quran list) | Antigravity 2026-12-18 (API 34 emulator, `e18d713`): unit tests (5 downloader, 1 card), UI test (Light/Dark, 200% font, RTL, touch size, labels), real-network 114-surah download, resume after force-stop, cancel and offer, airplane-mode reader, release (R8) run: all pass. NOT checked: a real phone, Doze and reboot during a download, storage full, a slow or metered network, Android versions other than 14, real TalkBack |
| Permissions merged in by WorkManager | Seen 2026-12-18: `WAKE_LOCK` and `FOREGROUND_SERVICE`. `FOREGROUND_SERVICE` removed in the manifest (`69e7ca3`), `WAKE_LOCK` allowed by the owner. Built, not tested: Antigravity must dump the merged permissions again. UNVERIFIED: what happens to WorkManager if `WAKE_LOCK` were removed |
| Size of one downloaded translation | Measured 2026-12-18: `english_rwwad` 1.0.22 = 5,492,721 bytes (114 files), under 90 s on the emulator's network. Other translations and mobile networks not measured |
| QuranEnc terms for fetching all surahs from every phone | UNVERIFIED. Owner to read the terms |
| Hindi strings of the download block | Not reviewed by a second person |
| Quran list with the new download block | The 23 older emulator tests still passed (25/25 with the 2 new ones) on 2026-12-18 |
| Search (slice 3): `ContentDatabase`, `SearchRepository`, `SearchText`, `SearchQuery`, `SearchScreen`, Quran list "Search" button | Built 2026-12-19, not tested at all. Not known: that it compiles (Build step only), that Hindi and Urdu words match, search time on a low-end phone, memory while indexing 114 surahs, a corrupt or empty `content.db`, an index built while a download is still running |
| Arabic search matching | Now built: the search column drops harakat; typing plain Arabic should find Uthmani text. Not tested |
| Hindi strings of the search screen | Not reviewed by a second person |
| `content.db` schema JSON | Not generated here. Must be committed after a build |
| Search fix round (`a51b26d`): `"word*"` prefix syntax, `SearchText.forIndex` (Indic marks as `q`+hex) | Built 2026-12-19, not tested. Not known: that Hindi words now stay whole (कृपा), Urdu on real data, search on an API 24-33 SQLite (only API 34 was used), index size growth, that old `content.db` rows from `887fbab` are cleared |
| Addendum 2 tools (`ocr`, mobile-agent-testers) | Not run. Waiting for the owner's "go" and cost approval; see `docs/DECISIONS.md` |
| Search after fix round (Antigravity `37cd272`, tested `a51b26d`) | Real data OK on API 34: "merc" 252 hits, "कृपा" 8 hits 5/5 exact, Urdu OK, 76 unit and 30/30 emulator pass. Still not tested: API 24-33 SQLite, median query 274.27 ms is close to the 300 ms target (host SQLite while the emulator ran; in-app time not measured), `ktlint` fix below |
| Offline download: mobile-data switch, saved size, delete (built 2026-12-19) | Not tested at all. Not known: that it compiles beyond the Build step, restart of a waiting job with the new network rule, that Delete clears the card ("Saved" must go back to "Download"), search rows removed, notes untouched, 200% font, RTL, 48 dp rows, TalkBack reads the switch row as a switch with its label, behaviour on a metered network |

