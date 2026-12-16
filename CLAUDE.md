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
Clean-clone build, tests, lint, Light and Dark screenshot tests, TalkBack labels, 200% font scale, RTL for Arabic/Urdu, release-gate rows updated. These are checked by Antigravity, not by Claude (see Roles).

## Roles (since 2026-12-16)
- Claude builds and fixes. Claude never runs or writes tests, lint, benchmarks or emulator runs, and never says "works" or "passes": only "built, not tested".
- Antigravity writes and runs all tests and returns `ANTIGRAVITY_REPORT.md`. The owner carries `brief.md` and the report between them.
- Tests of roadmap items 1, 6 and 7 belong to Antigravity: do not edit them; list possible breakage in `brief.md` section 7.
- Every interactive element gets a `testTag` (`screen_element`) and is listed in `docs/TESTTAGS.md`. Icons and buttons get a `contentDescription`.
- Logic stays out of composables. Time comes from an injected `Clock`.
- Forbidden ECC parts: `tdd-workflow`, `tdd-guide`, `/kotlin-test`, `kotlin-testing`, `verification-loop`, `/security-scan` runs.
- Phase end: write `brief.md` (format in the owner's addendum), keep the old one in `docs/briefs/`.

