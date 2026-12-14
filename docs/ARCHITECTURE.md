# Architecture

MVVM with one-way data flow (StateFlow), repositories, Room as the single source of truth. Details: PLAN.md, "Tech architecture".

| Module | Holds | State |
| --- | --- | --- |
| `:app` | Activity, navigation, DI wiring | Shows app name only |
| `:core:design` | Theme, motion tokens, `SourceLine` | Started |
| `:core:model` | Plain Kotlin data classes | Empty |
| `:core:prayer` | Prayer calculation (plain Kotlin) | Empty |
| `:core:network` | API clients | Empty |
| `:core:database` | `content.db` and `user.db` | Empty |
| `:core:data` | Repositories | Empty |
| `:feature:home`, `:feature:quran`, `:feature:more` | Screens | Empty |

Data flow: Screen -> ViewModel -> Repository -> Room -> (empty or stale) API -> Room.
