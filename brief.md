# brief.md  (Phase 0, fix round 2, 2026-12-16)

Pehle briefs: `docs/briefs/brief_2026-12-16.md`, `docs/briefs/brief_2026-12-16_fix1.md`. Report jo padhi: `ANTIGRAVITY_REPORT.md` (app commit `e2f2355`, tests commit `1675490`). Plain markdown: paste ya attach karein.

## 1. Kya ho gaya (Done)
Report me koi FAIL nahi tha. Ek gap tha: Task B me 4 protected system actions bheje nahi ja sake. Fix (sirf testability):

| Kya | Files | Status |
| --- | --- | --- |
| Action check ab `internal fun shouldReschedule(action: String?): Boolean` hai; `RescheduleReceiver.onReceive` use isi se chalta hai. Ab 5 actions ka check system broadcast ke bina, seedha function bula kar ho sakta hai | `app/src/main/java/com/poswal/noor/PrayerAlarms.kt` | BUILT, NOT TESTED |
| Docs: ROADMAP, UNTESTED, DECISIONS | `docs/*.md` | updated |

Koi naya feature nahi.

## 2. Kya abhi nahi hua / adhoora
- **Macrobenchmark module repo me nahi hai.** Banane ke liye `:benchmark` module aur `androidx.benchmark:benchmark-macro-junit4` + UiAutomator chahiye (CLAUDE.md ki list se bahar ki dependencies). Owner ki haan ka intezaar. Claude ne abhi nahi banaya.
- Real phone par TalkBack aur Macrobenchmark (2 low-end phones, ek 3 GB RAM): phones nahi hain.
- Juz 14 faisla (15:1 rakha hai), Hindi strings ka doosra reader, tafsir keys ki live jaanch: owner ke paas.
- Cold start: report me emulator (2.4 GB RAM, debug APK) par 2144, 1150, 1073 ms aaya. Pehla run 2000 ms se upar hai; median 1150 ms. Ye gate ka number nahi maana ja raha (gate = Macrobenchmark, real phone).

## 3. Aage kya karenge (Next)
- Owner "haan" de to `:benchmark` module scaffold (Claude), benchmark test code (Antigravity). Phir ROADMAP item 10, rough 20-25 ghante (guess).
- Owner se chahiye: (1) Macrobenchmark dependency ki haan, (2) real low-end phone(s), (3) juz 14 faisla, (4) Hindi reader, (5) QuranEnc Hindi/Urdu list me `hindi_mokhtasar`, `urdu_saadi` ki jaanch.

## 4. Antigravity se kya karwana hai
| # | Task | Exact steps | Pass criteria |
| --- | --- | --- | --- |
| A | Re-check | `git pull`; `.\gradlew.bat assembleDebug test ktlintCheck lintDebug` | Build, 56+ unit tests PASS, 0 ktlint/lint errors |
| B | Action filter, JVM test | Unit test (`:app` test source set) jo `shouldReschedule` ko 5 actions par `true`, aur `"com.poswal.noor.UNKNOWN_ACTION"`, `""`, `null` par `false` assert kare. Ek test jo `app/src/main/AndroidManifest.xml` ke `RescheduleReceiver` intent-filter ki actions ko in 5 se compare kare | 5/5 true, 3/3 false, manifest list == code list |
| C | Emulator regression | `.\gradlew.bat connectedDebugAndroidTest` | 15/15 PASS (pehle jaisa) |
| D | Push | Naye test files push (sirf test code), commit hash report me | hash likha |

## 5. Antigravity ko kaisa result dena hai
Wahi format: `ANTIGRAVITY_REPORT.md` (table, FAIL steps, device, asli commands, jo nahi chala + reason, summary yes/no).

## 6. Expected result (success definition)
- A, B, C, D PASS. Baaki gates (Macrobenchmark real phone, TalkBack real device, Hindi review) ke bina phase "accepted" nahi hoga.

## 7. Known risks
1. `shouldReschedule` ko `RESCHEDULE_ACTIONS` se banaya hai aur manifest filter alag likha hai: do jagah ki list. Task B ka manifest test isi ke liye hai.
2. Valid action par `onReceive` seedha bulane se `goAsync()` null hoga (system dispatch ke bina). Isliye valid actions ko `shouldReschedule` se hi test karein, `onReceive` se nahi.
3. Pichhle briefs ke risks (RTL/200% font sirf emulator par dekhe, real phone nahi; tafsir shape; Hindi strings) abhi bhi open hain.
