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
| 10 | Offline download (WorkManager), notes, search (Room), daily ayah on Home | v1.0 | Slice 1 (daily ayah on Home) built; Antigravity 2026-12-17: 62 unit + 18 emulator tests pass. Slice 2 (notes with Room) built; Antigravity 2026-12-18 (commit f98cbb1, API 34 emulator): 65 unit + 23 emulator tests pass, schema 1.json committed. Report verdict was NO because of 8 ktlint class-signature errors; fixed in a040dd6 (CI Build step green), built, not tested, retest pending. Open: release (R8) APK notes check (needs a signed release APK), `user.db-wal` backup. Search, offline download not started |
| 11 | Starter bundle and Cloudflare Worker proxy | v1.0 | Needs the owner: terms and deployment |
| 12 | Hadith, Duas, Tasbih, Qibla, widgets | v1.1 | Not started |
| 13 | Library, audio, share cards, Calendar | v1.2 | Not started |

## Start here next time
Branch `claude/v1-app`. Android cannot be built in the cloud workspace, so push and read GitHub Actions (Build step only; test and lint results come from `ANTIGRAVITY_REPORT.md`).
Waiting for Antigravity's retest of `a040dd6` (ktlintCheck plus the 23 connected tests). Slice 3 (search, FTS5) starts only after a clean report or when the owner says "shuru karo". Item 9 still waits for its open gates in `brief.md`. Pushing was approved by the owner on 2026-12-15 for this branch; `main` is unchanged.
