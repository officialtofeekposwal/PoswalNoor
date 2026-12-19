# Content sources

| Source | Used for | Terms | Checked |
| --- | --- | --- | --- |
| [QuranEnc.com](https://quranenc.com/en/home/api) | Arabic, translations, tafsir (v1.0) | No changes to text; show source and version; keep updated | Terms summary read 2026-12-14; live API UNVERIFIED |
| [HadeethEnc.com](https://hadeethenc.com) | Hadith (v1.1) | No changes to text; show source per hadith; translations stay free | Same |
| [IslamHouse.com](https://github.com/IslamHouse-API/multilingual-quran-hadith-islamic-content-database-api-hub) | Library, audio (v1.2) | No changes; show author, translator, page link | Same |

| Juz starts | Juz list, opening a juz | 30 start positions (surah:ayah) typed by hand after reading [Wikipedia Juz'](https://en.wikipedia.org/wiki/Juz%27) and [alquran.cloud/juzs](https://alquran.cloud/juzs). Juz 14 differs between sources. Licence of both pages UNVERIFIED; no file copied | 2026-12-16 |

Also: no inappropriate ads next to Quran or hadith; no ISBN or ownership claim; report errors to the source.
The owner holds written permission by email from IslamHouse (13 Dec 2026).

## Not chosen yet
Fonts (licences UNVERIFIED), hizb data, Home artwork.

## Credits shown to users (README and More > About and credits)
Rule: a resource is credited in both places when the app uses it. Update this list and the strings `about_*` together.

In the app now:
| Resource | Used for | Licence |
| --- | --- | --- |
| QuranEnc.com | Quran text, translations, tafsir | Terms above |
| Adhan (adhan2, `com.batoulapps.adhan`) | Prayer times | MIT per the GitHub repo page (batoulapps/adhan-kotlin). The LICENSE file text itself was not read: UNVERIFIED until the owner or Antigravity opens it |
| Umm al-Qura calendar (Java `HijrahDate`) | Hijri date | Platform |
| Wikipedia Juz, alquran.cloud/juzs | Reading only, for juz start positions | UNVERIFIED; no file copied |
| Kotlin, kotlinx.serialization, AndroidX (Compose, Material 3, Room, WorkManager, DataStore, Activity) | Build and runtime | Apache-2.0 (UNVERIFIED per artefact, check before release) |
| Android desugar_jdk_libs | Java time on API 24 | UNVERIFIED |

Planned, not in the app yet (do not credit in About until used): HadeethEnc.com, IslamHouse.com.
Fonts: none bundled, so none credited. Add a row when a font is added.
