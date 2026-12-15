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
| Juz start positions | From memory. UNVERIFIED; not used by any screen yet |
| City coordinates and country-to-method defaults | From memory. UNVERIFIED |
| Hindi strings | Not reviewed by a second person |
| Arabic search matching | Uthmani spellings may not match plain spelling; no search screen yet |
