# CLAUDE.md

Free, open-source, online-first Android Islamic app. Kotlin, Jetpack Compose, Material 3. minSdk 24 (desugaring on), targetSdk 36.
Planned libraries (added when first used): Hilt, Room, DataStore, Retrofit/OkHttp, kotlinx.serialization, WorkManager, adhan-kotlin.

Full plan: `docs/PLAN.md`. Brand: `brandkit/`. Decisions: `docs/DECISIONS.md` (wins over the plan where they differ).
The owner writes Hinglish; reply in simple Hinglish, code and commit messages in English.

## Commands
- Build: `./gradlew assembleDebug`
- Tests: `./gradlew test`
- Without network: `./scripts/test_pure.sh` (plain-Kotlin code only)
- Lint: `./gradlew ktlintCheck lintDebug`
- Repo check: `./scripts/check_repo.sh`

## Rules
- No secrets in repo or APK. `local.properties` and `.env` are gitignored; `.env.example` has empty values.
- Quran and hadith text unmodified, with the `SourceLine` composable on every card.
- No IslamHouse/QuranEnc/HadeethEnc data files in git. Test fixtures in git use made-up placeholder text only.
- No ads, analytics SDKs or accounts. Permissions only as in `docs/PERMISSIONS.md`. Never `USE_EXACT_ALARM`.
- MCP servers are dev-machine tools only, never inside the app.
- Two themes only (Light, Dark). Use tokens from `:core:design`; do not hardcode colours or durations.
- Scope freeze: ideas go to `docs/DECISIONS.md` as "later".
- Unsure fact? Mark UNVERIFIED and tell the owner. Do not guess.
- Ask before adding a dependency outside the plan's list.

## Done means
Clean-clone build, tests, lint, Light and Dark screenshot tests, TalkBack labels, 200% font scale, RTL for Arabic/Urdu, release-gate rows updated.
