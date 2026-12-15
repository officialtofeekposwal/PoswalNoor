# Roadmap

Most important first. "Done" means build and automated tests passed. "Logic only" means pure Kotlin tested locally, with no app build or screen yet.

## Blockers
1. No Android build in the cloud workspace: Google Maven, Maven Central and services.gradle.org are blocked.
2. Pushing a branch and running GitHub Actions was stopped by a safety check. It needs the owner to ask for it by name.

## Order
| # | Item | Release | State |
| --- | --- | --- | --- |
| 1 | CI green (JDK 21 for adhan2) | v1.0 | Edited, not run |
| 2 | Prayer engine: method defaults, Hijri, 48 h alarm planning | v1.0 | Logic only |
| 3 | Settings (DataStore), city choice, coarse location, onboarding | v1.0 | Not started |
| 4 | Alerts: AlarmManager, notifications, reboot and time-change receivers | v1.0 | Not started (planner logic ready) |
| 5 | Published-timetable tests (Delhi, Makkah, London) | v1.0 | Not started |
| 6 | Quran core: surah and juz data, integrity, search text, share text | v1.0 | Logic only |
| 7 | QuranEnc client, Room cache, surah list, reader, SourceLine | v1.0 | Not started |
| 8 | Bookmarks, notes, progress, offline download, search | v1.0 | Not started |
| 9 | More screen, Light/Dark screenshot tests, accessibility | v1.0 | Not started |
| 10 | Hadith, Duas, Tasbih, Qibla, widgets | v1.1 | Not started |
| 11 | Library, audio, share cards, Calendar | v1.2 | Not started |

## Start here next time
1. Get a build machine: either the owner asks to push `claude/v1-app` and run CI, or allows the Maven and Gradle hosts.
2. Run `./gradlew assembleDebug test ktlintCheck lintDebug` and fix what fails.
3. Continue with item 3.
