# Roadmap

Most important first. "Done" for items 1-8 means build, lint, unit tests and emulator tests passed in CI (branch `claude/v1-app`). From item 9 on, "Done" means the release-gate rows are PASS in `ANTIGRAVITY_REPORT.md`.

| # | Item | Release | State |
| --- | --- | --- | --- |
| 1 | CI: build, unit tests, lint, permissions, size, emulator tests | v1.0 | Done |
| 2 | Prayer engine: method defaults, Hijri, 48 h alarm planning | v1.0 | Done |
| 3 | City choice, coarse location, prayer settings | v1.0 | Done (device location not in an automated test) |
| 4 | Prayer alerts and rescheduling | v1.0 | Done (restart and clock-change paths untested) |
| 5 | Quran: surah list, reader, translation choice, cache, bookmarks, last read, share | v1.0 | Done |
| 6 | Published-timetable tests (Delhi, London, Riyadh; 3 min tolerance) | v1.0 | Done (Makkah and official tables still missing) |
| 7 | Light/Dark, 200% font, RTL and touch-size render tests (Home only) | v1.0 | Done (no golden images, no real TalkBack run, other screens not covered) |
| 8 | Welcome screen, alert prompt, More screen (theme, sources, privacy, remove location) | v1.0 | Done (in-app language switch later) |
| 9 | Juz list (check juz data first), tafsir, reader font sizes, copy, long-press menu | v1.0 | Built. Antigravity 2026-12-16 (API 34 emulator): build, 56 unit tests, 15 UI tests, lint, permissions, secrets, APK size PASS. Open: Macrobenchmark on real phones, real TalkBack, Hindi review, juz 14 decision. Not done until those PASS |
| 10 | Offline download (WorkManager), notes, search (Room), daily ayah on Home | v1.0 | Slice 1 (daily ayah on Home) built; Antigravity 2026-12-17: 62 unit + 18 emulator tests pass. Slice 2 (notes with Room) built; Antigravity 2026-12-18: on `f98cbb1` 65 unit + 23 emulator tests pass; on `a040dd6` (ktlint fix) ktlintCheck 0 errors, 23/23 emulator tests (third run; two earlier runs hit Compose 1.13.1 crashes), release (R8) notes add/edit/restart/delete on a debug-signed APK, permissions, secrets and size ok. Slice 2 ready: YES; full v1.0 still NO. Open: `user.db-wal` backup, flaky Compose crashes. Owner decided 2026-12-18: offline download first (FTS4 for search later). Offline download, first part (whole translation in the background, Wi-Fi only, progress, cancel, Retry): Antigravity 2026-12-18 on `e18d713`: 71 unit + 25 emulator tests pass, real download of `english_rwwad` 1.0.22 = 114 files, 5,492,721 bytes, under 90 s, offline reader opens surah 2 and 114, resume after force-stop, release (R8) ok. Report verdict NO: WorkManager merged `WAKE_LOCK` and `FOREGROUND_SERVICE`. Fixed 2026-12-18 (`69e7ca3` removes `FOREGROUND_SERVICE`; owner allowed `WAKE_LOCK`), built, not tested, permission recheck pending. Not yet: mobile-data choice, delete a download, storage size. Permission recheck on `06fac09` (Antigravity 2026-12-18, report `5a55aae`): permissions exact, R8 download 114/114, 71 unit + 25 emulator tests pass, offline download part 1 Ready YES. Search (slice 3) built 2026-12-19 (FTS4 in `content.db`, search screen on the Quran tab), built, not tested |
| 11 | Starter bundle and Cloudflare Worker proxy | v1.0 | Needs the owner: terms and deployment |
| 12 | Hadith, Duas, Tasbih, Qibla, widgets | v1.1 | Not started |
| 13 | Library, audio, share cards, Calendar | v1.2 | Not started |

## Start here next time
Branch `claude/v1-app`. Android cannot be built in the cloud workspace, so push and read GitHub Actions (Build step only; test and lint results come from `ANTIGRAVITY_REPORT.md`).
Waiting for Antigravity's test round of search (slice 3), including committing `core/database/schemas/.../ContentDatabase/1.json` after its build. Fix only what that report shows. Owner to confirm: the index is in `content.db`, not `user.db` version 2 (see `docs/DECISIONS.md`). Open for the owner: QuranEnc terms for bulk fetching (UNVERIFIED). Item 9 still waits for its open gates in `brief.md`. Pushing was approved by the owner on 2026-12-15 for this branch; `main` is unchanged.
