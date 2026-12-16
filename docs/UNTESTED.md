# Untested

| What | Why |
| --- | --- |
| Any real phone, and Android versions other than 14 | Only one emulator image runs in CI |
| Alarms after restart, time or time zone change, app update, Doze, force stop | No automated test yet |
| Inexact fallback when exact alarms are refused | The emulator test grants the permission |
| "Use my location" and its permission dialog | No automated test yet |
| Makkah prayer times | No Makkah timetable found; the Saudi table read matched Riyadh (Umm al-Qura passes there) |
| Prayer times against official timetables | Tested only against third-party calculated tables (3 min tolerance; the plan target of 1 min needs an official timetable) |
| Quran offline with airplane mode, and large surahs (scroll speed) | Only unit tests of the cache and Al-Fatihah online |
| All 114 surahs and 6236 ayahs from the live source | Only surah 1 is opened |
| Translation chooser, bookmarks, share | No UI test yet |
| Golden-image screenshot diffs, a real TalkBack run, Arabic/Urdu screens | Emulator tests check Home in Light/Dark, 200% font and RTL by assertions only; other screens are not covered |
| Juz start positions | Checked 2026-12-16 against Wikipedia and alquran.cloud: 29 agree, juz 14 differs (15:1 or 15:2). No test of the juz list screen yet |
| City coordinates and country-to-method defaults | From memory. UNVERIFIED |
| Hindi strings | Not reviewed by a second person |
| Arabic search matching | Uthmani spellings may not match plain spelling; no search screen yet |
| Juz list, Surah/Juz chips, reader menu, long-press, copy, text size dialog | Built 2026-12-16, not tested; no compiler run in the cloud workspace |
| Tafsir | Keys from the plan, UNVERIFIED. The shape of a tafsir response is unknown (the parser needs `arabic_text` and one row per ayah) |
| Copy to clipboard on Android 12 and older | A toast is shown there; not tried |
| New Hindi strings (juz, tafsir, text size, menu) | Not reviewed by a second person |
| Alarm `Clock` change | Built, not tested; same code paths as before with the system clock |
| `RescheduleReceiver` ignores any action outside the five in the manifest | Built 2026-12-16 after the lint finding; not tested. Keep the code list and the manifest filter equal |
