# Architecture

MVVM with one-way data flow (StateFlow), repositories, Room as the single source of truth. Details: PLAN.md, "Tech architecture".

| Module | Holds |
| --- | --- |
| `:app` | Activity, tabs, alarms, device location |
| `:core:design` | Theme, motion tokens, `SourceLine` |
| `:core:model` | Quran index, integrity, share text, cities |
| `:core:prayer` | Prayer calculation, Hijri, alarm planning (plain Kotlin) |
| `:core:network` | QuranEnc client and parser |
| `:core:data` | Settings, reading state, Quran cache |
| `:core:database` | Empty until search and notes |
| `:feature:home`, `:feature:quran` | Screens |
| `:feature:more` | Empty |

Data flow today: Screen -> Repository -> cached file -> (missing or stale) API -> file. Room and ViewModels come with search and downloads.
