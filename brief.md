# brief.md  (ROADMAP item 10 slice 2: notes, ktlint fix round, 2026-12-18)

Pehle briefs: `docs/briefs/` (purana notes brief: `brief_2026-12-17_notes.md`). Antigravity ki taaza report (commit `33201e4`, `a040dd6` par): ktlintCheck 0 errors, 23/23 connected tests (teesri run mein), release (R8) APK par notes add/edit/restart/delete theek (debug key se sign ki hui copy), permissions/secrets/size theek. Verdict: slice 2 ke liye **YES**, poore v1.0 ke liye NO. Plain markdown.

## 1. Kya ho gaya (Done)
Sab kuch: **BUILT, NOT TESTED**. Sirf itna pata hai: GitHub Actions ka Build step (`assembleDebug assembleRelease`) commit `a040dd6` par success hai. Test, lint, emulator ke results sirf `ANTIGRAVITY_REPORT.md` se liye.

| Kya | Files | Status |
| --- | --- | --- |
| ktlint `standard:class-signature` ke 8 errors ka fix: class signature ab ek line mein (android_studio style, max line 140). Sirf formatting, logic nahi badla | `core/data/.../NoteStore.kt` (`RoomNoteStore`, 3 errors), `core/database/.../NoteEntity.kt` (5 errors) | BUILT, NOT TESTED (retest pending) |
| Docs update: notes slice ka status, release APK signing ka open item, backup (`user.db-wal`) ka open item | `docs/ROADMAP.md`, `docs/UNTESTED.md`, `brief.md` | updated |

Antigravity ke 2026-12-18 ke results (unki report se, `f98cbb1` par): 65/65 unit tests, 23/23 connected tests (API 34 emulator), `lintDebug` 0 errors, schema `1.json` commit ho gaya, permissions, secrets aur APK size (2,098,744 bytes) theek.

## 2. Kya abhi nahi hua / adhoora
- Release (R8) APK par notes ka check: `app-release-unsigned.apk` install nahi hui (`INSTALL_PARSE_FAILED_NO_CERTIFICATES`). `app/build.gradle.kts` ke release block mein koi `signingConfig` nahi hai. Claude ne koi signing config add nahi kiya (owner se pucho: neeche section 3).
- `bmgr` backup test emulator par disabled; `backup_rules.xml` mein sirf `user.db` hai, `user.db-wal` nahi. `docs/DECISIONS.md` mein "later: WAL backup check" ke tahat pehle se hai. Fix nahi kiya.
- Item 9 ke purane gates: Macrobenchmark real low-end phone par (`:benchmark` module ke liye owner ki haan chahiye), real-phone TalkBack, Hindi strings ka second reader.
- Slice 3 (search, FTS5) aur slice 4 (offline download, WorkManager) shuru nahi hue.
- **UNVERIFIED:** tafsir keys `hindi_mokhtasar` aur `urdu_saadi`; city coordinates aur country-to-method defaults (memory se); naye Hindi strings.

## 3. Aage kya karenge (Next)
- Antigravity ka clean report aane tak ya owner ke "shuru karo" bolne tak slice 3 shuru nahi hoga.
- Owner se chahiye: (a) Antigravity retest; (b) release signing: abhi ke liye debug-keystore se sign ki hui copy se test ho sakta hai (gradle badle bina). Agar owner chahta hai ki `release` build type mein permanent `signingConfig` ho, to Claude se kahe: dependency nahi lagti, par release key ka faisla owner ka hai (Play par v2.0.0 ka sawal `docs/DECISIONS.md` mein khula hai); (c) real low-end phone aur Macrobenchmark ki haan; (d) Hindi reader.

## 4. Antigravity se kya karwana hai
Commands sirf likhe hain; Claude ne chalaye nahi. Test files Antigravity ke hain, Claude ne koi test edit nahi kiya.

| # | Task | Exact steps | Kin files/tags par | Pass criteria |
| --- | --- | --- | --- | --- |
| 1 | ktlint | `git pull --rebase`; `.\gradlew.bat ktlintCheck --console=plain` | poora repo, khaas kar `NoteStore.kt`, `NoteEntity.kt` | 0 errors |
| 2 | Regression | `.\gradlew.bat connectedDebugAndroidTest --console=plain` | 23 tests: `AppFlowTest` 4, `HomeDailyAyahTest` 3, `NotesTest` 2, `PrayerAlarmsClockTest` 2, `QuranJuzReaderTest` 3, `RenderingTest` 6, `RoomNoteStoreTest` 3 | 23/23 PASS |
| 3 | Release (R8) notes check | `assembleRelease` ke baad `app-release-unsigned.apk` ko `zipalign` (agar zaroori ho) aur `apksigner` se debug keystore (`%USERPROFILE%\.android\debug.keystore`, alias `androiddebugkey`, password `android`) se sign karke ek alag file mein save karo (jaise `app-release-debugsigned.apk`; repo mein commit mat karo, gradle file mat badlo). `adb install -r` karo, phir notes add, edit, delete, app restart | `reader_action_note`, `note_*`, `reader_note_N` | install ho; note persist ho; R8 crash nahi; jo na chale uska reason report mein |
| 4 | Permission, secret, size | pichhle rounds jaise, release APK par | repo, APK | 0 naya permission, 0 `USE_EXACT_ALARM`, 0 secrets, APK < 31,457,280 bytes |

## 5. Antigravity ko kaisa result dena hai
`ANTIGRAVITY_REPORT.md` repo root mein (overwrite): header mein tested commit hash; table (task / PASS-FAIL / measured vs target); har FAIL ke steps, log path, suspected file, severity; device (model, Android, RAM); asli commands aur jo nahi chala + reason; summary "ready yes/no". Report aur koi bhi test file `git pull --rebase` ke baad `claude/v1-app` par push.

## 6. Expected result (success definition)
- Task 1: 0 ktlint errors; Task 2: 23/23; Task 3: release APK par notes theek; Task 4: koi naya risk nahi.
- Agar sab PASS: "Ready for next phase: YES" (slice 3 ke liye owner ka "shuru karo" phir bhi chahiye).

## 7. Known risks
1. **Ek line ki signature:** `RoomNoteStore` ki line 137 characters ki hai (limit 140). Agar ktlint abhi bhi shikayat kare, to report ka exact message bhejo; Claude sirf formatting badlega.
2. **Release signing:** debug-signed release APK sirf R8 ka check hai, Play release nahi. `INSTALL_PARSE_FAILED_NO_CERTIFICATES` signing se aata hai, code se nahi.
3. **Purane tests:** is round mein sirf do files ke formatting badle (koi logic, naam ya parameter nahi). `RoomNoteStoreTest`, `InMemoryNoteStoreTest` aur `NotesTest` par asar nahi hona chahiye; Antigravity ke tests Claude ne nahi chhue.
4. **Backup:** `user.db-wal` ka backup mein aana verify nahi hua; recent notes kho sakte hain (`docs/UNTESTED.md`).
5. Pichhle risks (real-phone TalkBack, Hindi strings, tafsir shape, Macrobenchmark) abhi bhi open hain.
6. **Flaky UI tests:** Antigravity ke `a040dd6` round mein pehli 2 runs mein ek-ek Compose 1.13.1 crash aaya (`HomeDailyAyahTest` mein `SlotWriter.moveSlotGapTo`, `AppFlowTest` mein `performMeasureAndLayout called during measure layout`), teesri run 23/23. Wajah pata nahi (emulator SwiftShader ya Compose). Dobara aaye to report mein exact stack bhejo.

## 8. Slice 3 (search) ke liye owner ke faisle chahiye
`docs/DECISIONS.md` ("Search (slice 3), added 2026-12-18") dekho: (1) FTS4 (koi nayi library nahi) ya FTS5 (`sqlite-bundled` dependency, tumhari haan chahiye); (2) search kis text par chalega: abhi sirf wahi surahs local hain jo khuli hain, isliye offline download pehle ya search sirf cached surahs par.
