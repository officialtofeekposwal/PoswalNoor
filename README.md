# PoswalNoor

A free, open-source, online-first Android Islamic app. No ads, no analytics, no account.

**Status:** early development. Prayer times with alerts and a basic Quran reader work in emulator tests. Not ready for release.

Setup: [docs/SETUP.md](docs/SETUP.md). Plan: [docs/PLAN.md](docs/PLAN.md).

## Credits
- Quran text, translations and tafsir: [QuranEnc.com](https://quranenc.com). Text is shown unchanged with the translation name and version.
- Prayer times: the open-source Adhan library (adhan2, Batoul Apps). Hijri date: Umm al-Qura calendar from the Java platform.
- Juz start positions: typed by hand after reading [Wikipedia: Juz'](https://en.wikipedia.org/wiki/Juz%27) and [alquran.cloud/juzs](https://alquran.cloud/juzs). No data file was copied.
- Built with Kotlin, kotlinx.serialization, Jetpack Compose, Material 3, Room, WorkManager and DataStore.
- Planned, not in the app yet: HadeethEnc.com and IslamHouse.com (the owner holds written permission from IslamHouse).

Full list with licence status: [docs/CONTENT_SOURCES.md](docs/CONTENT_SOURCES.md).

## Licence
The app's source code is licensed under the GNU General Public License v3.0 (GPL-3.0). See [LICENSE](LICENSE).

This covers the code only. Quran text, translations and other content come from the sources listed above and stay under their own terms (see `docs/CONTENT_SOURCES.md`); they are not relicensed by this repository.
