# brief.md  (Phase 0, ROADMAP item 10 slice 2: notes with Room, 2026-12-17)

Pehle briefs: `docs/briefs/`. Antigravity ki pichhli report: commit `b3a0453`, sab PASS (emulator). Open gates abhi bhi: Macrobenchmark real phone, real-phone TalkBack, Hindi review. Plain markdown.

## 1. Kya ho gaya (Done)
Sab kuch: **BUILT, NOT TESTED**. Sirf itna pata hai: GitHub Actions ka Build step (`assembleDebug assembleRelease`) commit `ee99ef5` par compile hua (KSP + Room ke saath). Test, lint, emulator ke results Claude ne nahi padhe.

| Feature | Files | Status |
| --- | --- | --- |
| Room 2.8.5 + KSP 2.3.16 add (owner ki haan) | `gradle/libs.versions.toml`, root `build.gradle.kts`, `core/database/build.gradle.kts`, `core/data/build.gradle.kts` | BUILT, NOT TESTED |
| `user.db`: `UserDatabase` (version 1), tabel `note` (kind, ref, text, updated_at; key = kind+ref), `NoteDao` | `core/database/src/main/java/.../database/*.kt` | BUILT, NOT TESTED |
| `Note`, `NoteRules` (trim, blank = delete, max 2,000) | `core/model/.../Note.kt` | BUILT, NOT TESTED |
| `NoteStore`, `RoomNoteStore`, `InMemoryNoteStore` (fake, sirf dev/test) | `core/data/.../NoteStore.kt` | BUILT, NOT TESTED |
| Reader: ayah menu me "Add note / Edit note", note ayah ke neeche dikhta hai, `NoteDialog` (save, delete, cancel, 2,000 ka counter), TalkBack action | `feature/quran/.../ReaderScreen.kt`, `NoteDialog.kt`, `QuranTab.kt`, strings en + hi | BUILT, NOT TESTED |
| Docs: `docs/DATABASE.md` (naya), TESTTAGS, DECISIONS, UNTESTED, ROADMAP | `docs/` | updated |

## 2. Kya abhi nahi hua / adhoora
- Search (FTS5) aur offline download (WorkManager) shuru nahi hue; WorkManager abhi add nahi kiya.
- "Saved" screen (bookmarks + notes list, export, delete all) nahi bana: `docs/DECISIONS.md` "Later".
- Bookmarks aur reading progress DataStore me hi hain, `user.db` me nahi gaye.
- Schema JSON (`core/database/schemas/`) repo me nahi hai: pehli build isse banati hai.
- **UNVERIFIED:** Auto Backup me `user.db-wal` ka copy hona; FTS5 ka tareeka; naye Hindi strings.

## 3. Aage kya karenge (Next)
- Slice 3: search (FTS5, Arabic harakat hata ke alag column, Hindi/Urdu tokenizer), phir slice 4: offline download (WorkManager 2.12.0, Wi-Fi only, resume). Rough 10-15 ghante (guess).
- Owner se chahiye: Antigravity report; real low-end phone; Hindi reader; Macrobenchmark dependency ki haan (abhi pending).

## 4. Antigravity se kya karwana hai
Commands sirf likhe hain; Claude ne chalaye nahi.

| # | Task | Exact steps | Kin tags/files par | Pass criteria |
| --- | --- | --- | --- | --- |
| 1 | Build + lint + unit | `git pull`; `.\gradlew.bat assembleDebug assembleRelease test ktlintCheck lintDebug` | poora repo (KSP + Room pehli baar) | 0 errors, saare purane tests (62) PASS |
| 2 | Schema JSON commit | Build ke baad `core/database/schemas/com.poswal.noor.core.database.UserDatabase/1.json` ban jaati hai; usse commit karein (ye generated test fixture hai, app code nahi). Pehle check: `git status` me dikhe | `core/database/schemas/` | file repo me, version 1, tabel `note` ke 4 columns, PK (kind, ref) |
| 3 | `NoteRules` unit test | `clean("  hi  ")="hi"`, `clean("")=null`, `clean("   ")=null`, `clean` 2,000 chars OK, 2,001 par `IllegalArgumentException` | `Note.kt` | PASS |
| 4 | `InMemoryNoteStore` unit test | save, observeSurah (sirf us surah ki notes, `2:` ko `20:` se mix na kare), update (ek ayah par ek hi note), blank save = delete, `delete`, galat ref (`115:1`, `2:287`) par `IllegalArgumentException`; fake `now` se `updatedAt` | `NoteStore.kt` | PASS |
| 5 | `RoomNoteStore` / `NoteDao` androidTest | In-memory Room (`Room.inMemoryDatabaseBuilder`) ya `RoomNoteStore.create(context)`: wahi cases task 4 ke; `observe` surah prefix (`2:` vs `20:`, `2:` vs `2` ke aage `255`); do alag instance ek hi file | `NoteDao.kt`, `RoomNoteStore` | PASS. (app androidTest me `core:database` dependency test config me jod sakte hain) |
| 6 | Reader UI: note | Surah 1 kholo, ayah tap, ⋮ -> `reader_action_note` -> `note_input` me text -> `note_save`; `reader_note_1` dikhe; dobara Edit, text badlo; `note_delete`; blank text save = delete; app restart ke baad note bacha rahe | `reader_action_note`, `note_*`, `reader_note_N` | note persist, delete ke baad `reader_note_1` na mile, counter sahi |
| 7 | Doosri surah ki note | Surah 2 me note, surah 1 me wo na dikhe; surah 20 aur 2 alag | `reader_note_N` | mix nahi |
| 8 | Screenshot Light + Dark | Reader (note ke saath/bina), `note_dialog` (khali, bhara, 2,000 chars) | `note_dialog`, `reader_note_N` | koi text kata/overlap nahi |
| 9 | 200% font, RTL (`ar`, `ur`), lamba note | dialog aur note card | `note_dialog`, `reader_note_N` | no clipping; dialog scroll ho; Urdu/Arabic note ka direction sahi |
| 10 | Contrast | `reader_note_N` ka text rang (`onSurface`) `surface` aur selected `surfaceVariant` par, Light + Dark | note text | >= 4.5:1, measured number report me |
| 11 | TalkBack labels | semantics: menu item, TalkBack custom action "Add note"/"Edit note", dialog buttons | `reader_action_note`, `note_*` | koi unlabeled control nahi |
| 12 | Regression | `.\gradlew.bat connectedDebugAndroidTest` (18 tests: `AppFlowTest`, `QuranJuzReaderTest`, `HomeDailyAyahTest`, `RenderingTest`, `PrayerAlarmsClockTest`) | Reader, Home | 18/18 PASS |
| 13 | Backup | `adb shell bmgr` se ya `adb backup` jaisa jo ho sake: `user.db` (aur `user.db-wal`) backup me aata hai ya nahi | `backup_rules.xml` | jo mila wo report me; na chal paye to reason |
| 14 | Permission, secret, repo, APK size | pichhle briefs jaise | repo, APK | 0 naya permission; 0 secrets; 0 data files; APK < 31,457,280 bytes |

**Test files jo Antigravity khud banayega:** `core/model/src/test/.../NoteRulesTest.kt`, `core/data/src/test/.../InMemoryNoteStoreTest.kt`, `app/src/androidTest/.../NotesTest.kt`, `app/src/androidTest/.../RoomNoteStoreTest.kt`.

## 5. Antigravity ko kaisa result dena hai
`ANTIGRAVITY_REPORT.md` repo root me (overwrite): header me tested commit hash; table (task / PASS-FAIL / measured vs target); har FAIL ke steps + log path + suspected file + severity; device (model, Android, RAM); asli commands + jo nahi chala + reason; summary "ready yes/no". Test files, schema JSON aur report push (`git pull --rebase` ke baad).

## 6. Expected result (success definition)
- Tasks 1-14 PASS; koi blocker nahi; notes ka text bit-for-bit wahi jo user ne likha (trim ke alawa); contrast >= 4.5:1.
- Release-gate rows: Functional (bookmarks/notes), Accessibility, Security aur privacy (data device par, koi naya permission nahi).

## 7. Known risks
1. **KSP/Room:** Build step me compile ho gaya, lekin runtime par Room ka kaam (database banna, query, restart ke baad data) kisi ne nahi dekha. Build step me `assembleRelease` (R8, minify on) bhi compile hua, par R8 ke baad Room release APK me chalta hai ya nahi, ye kisi ne nahi dekha: release APK par bhi notes ek baar try karein (task 6 ka chhota roop).
2. **Schema JSON** commit na ho to migration test baad me nahi ban sakte.
3. **Purane tests:** `AyahActions` aur `ReaderScreen` ke naye parameters default wale hain, isliye `QuranJuzReaderTest` compile hona chahiye. `QuranTab` ab `RoomNoteStore.create` se Room kholta hai: pehli baar database banne me chhota delay ho sakta hai (cold start / reader khulna).
4. **Room singleton:** `UserDatabase.get` ek hi instance deta hai; androidTest me in-memory DB alag banani hogi.
5. **Backup:** WAL file ka backup me aana verify nahi hua; notes kho sakte hain (`docs/UNTESTED.md`).
6. **Do jagah ki rules:** note ka max length `NoteRules.MAX_LENGTH` (2,000) aur dialog ka `take` ek hi constant use karte hain.
7. **RTL/200% font:** `NoteDialog` ka text field aur counter; note card `TextDirection.Content`.
8. Pichhle risks (real-phone TalkBack, Hindi strings, tafsir shape, Macrobenchmark) abhi bhi open.
