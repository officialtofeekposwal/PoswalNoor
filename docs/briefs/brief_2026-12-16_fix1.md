# brief.md  (Phase 0, fix round 1, 2026-12-16)

Pehla brief: `docs/briefs/brief_2026-12-16.md`. Report jo padhi: `ANTIGRAVITY_REPORT.md` (commit `1c4431f`). Plain markdown: paste ya attach karein.

## 1. Kya ho gaya (Done)
Report me koi FAIL nahi tha. Sirf ek Minor finding tha, uska fix:

| Finding | Fix | Files | Status |
| --- | --- | --- | --- |
| `UnsafeProtectedBroadcastReceiver` on `RescheduleReceiver` (Minor) | `onReceive` ab sirf wahi 5 actions maanta hai jo manifest filter me hain (`BOOT_COMPLETED`, `MY_PACKAGE_REPLACED`, `TIME_SET`, `TIMEZONE_CHANGED`, `SCHEDULE_EXACT_ALARM_PERMISSION_STATE_CHANGED`); baaki ignore | `app/src/main/java/com/poswal/noor/PrayerAlarms.kt` | BUILT, NOT TESTED |

Docs: `docs/ROADMAP.md`, `docs/UNTESTED.md`, `docs/DECISIONS.md` update.
Koi naya feature nahi joda (report ke fix ke dauran feature band).

## 2. Kya abhi nahi hua / adhoora
- Item 9 ke device tasks (4, 5, 6, 7-UI, 8, 11, 12, 13, 14-UI, 19, 20-device) report me **NOT RUN** hain: test machine par device/emulator nahi tha. Item 9 tab tak "done" nahi.
- Antigravity ke naye/updated test files (`ReaderFontTest`, `TafsirSourcesTest`, `QuranRepositoryTafsirTest`, `AlarmClockTest`, `QuranJuzReaderTest`, `PrayerAlarmsClockTest`, `QuranIndexTest`, `ContrastTest`, `AppFlowTest`) abhi GitHub par push nahi hue. Claude ne unhe nahi dekha.
- Juz 14 par owner ka faisla baaki (15:1 rakha hai; quran.com + alquran.cloud + myislam.org = 15:1, sirf Wikipedia = 15:2).
- UNVERIFIED: tafsir keys aur response shape (live list), naye Hindi strings ka review, sources ka licence.
- Lint ki baaki 16 warnings (OldTargetApi, version updates, launcher icon) Claude ne nahi chhuyi: purani aur intentional/info hain.

## 3. Aage kya karenge (Next)
- Device tasks ke PASS aane tak item 9 band nahi hoga. Phir ROADMAP item 10 (offline download, notes, search, daily ayah), rough 20-25 ghante (guess).
- Owner se chahiye: (1) Juz 14 faisla, (2) test machine par emulator ya phone, (3) Antigravity ke test files `claude/v1-app` par push, (4) QuranEnc Hindi/Urdu list me `hindi_mokhtasar`, `urdu_saadi` ki jaanch, (5) Hindi strings ka reader, (6) 2 low-end phones (ek 3 GB RAM) Macrobenchmark ke liye.

## 4. Antigravity se kya karwana hai
Pehle device ka intezaam: Android emulator install karein (API 34 `google_apis x86_64`, jaisa `.github/workflows/ci.yml` me) ya real phone USB debugging se jodein. Phir:

| # | Task | Exact steps | Pass criteria |
| --- | --- | --- | --- |
| A | Fix re-check | `git pull`; `.\gradlew.bat assembleDebug test ktlintCheck lintDebug` | Build + 56 unit tests PASS, 0 ktlint/lint errors; `UnsafeProtectedBroadcastReceiver` ab nahi aana chahiye |
| B | Receiver action check | `PrayerAlarmsClockTest` me ya naye test me: `RescheduleReceiver` ko har 5 action par chalao (reschedule hona chahiye) aur ek anjaan/null action par (kuch nahi hona chahiye) | 5/5 reschedule, anjaan action par 0 alarm badle |
| C | Device tasks, brief 1 ke wahi numbers | `.\gradlew.bat connectedDebugAndroidTest`; phir TalkBack, 200% font, RTL (`ar`, `ur`), Macrobenchmark | Brief `docs/briefs/brief_2026-12-16.md` section 4 ke tasks 4, 5, 6, 7, 8, 11, 12, 13, 14, 19, 20 ke wahi pass criteria |
| D | Push | Apne test files `claude/v1-app` par push karein (sirf test code) | Commit hash report me |

Test files jo Antigravity khud badlega: `QuranJuzReaderTest.kt`, `PrayerAlarmsClockTest.kt`, `AppFlowTest.kt` (agar receiver ke naye check se kuch toote).

## 5. Antigravity ko kaisa result dena hai
Wahi format: ek `ANTIGRAVITY_REPORT.md`: table (test / PASS-FAIL / measured vs target), har FAIL ke steps + screenshot/log path + suspected file + severity, device model/Android/RAM, asli commands, jo nahi chala + reason, summary "ready yes/no".

## 6. Expected result (success definition)
- Targets pehle jaise: cold start < 2 s, Al-Baqarah jank < 1%, cache se surah load < 100 ms, contrast >= 4.5:1, APK < 30 MB, 6,236 ayah integrity.
- "Phase accepted" = koi blocker nahi, aur Functional, Performance, Accessibility, Content quality gate rows (is phase ki) PASS, device par.

## 7. Known risks
1. **Receiver ka naya check**: agar kisi test ya system broadcast ne in 5 ke alawa action (ya bina action) se `RescheduleReceiver` ko chalaya, ab wo ignore hoga. `AppFlowTest` / `PrayerAlarmsClockTest` is par nirbhar ho to toot sakte hain (Antigravity ke tests; Claude ne nahi dekhe).
2. Manifest filter aur code ki list alag ho gayi to rescheduling chup-chaap band ho sakti hai (do jagah same list).
3. Pichhle brief ke risks (selected card, 200% font, RTL, tafsir shape, long-press, `cancelAll` ka device-date, Hindi strings, juz 14) device par abhi bhi unchecked hain.
