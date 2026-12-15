# Untested

| What | Why it is not tested |
| --- | --- |
| Gradle build, Android lint, ktlint | Dependency hosts are blocked in the workspace |
| `PrayerCalculator` and its tests | Needs the adhan2 library |
| JDK 21 change in CI | CI not run |
| Code in `:core:model` and `:core:prayer` with the project's Kotlin 2.5.0 | Tested only with the Kotlin 2.0.21 compiler bundled with Gradle (`scripts/test_pure.sh`) |
| Juz start positions | From memory. UNVERIFIED until checked against two sources |
| Per-surah ayah counts | From memory; the total is 6236. Not yet compared with QuranEnc |
| Country to calculation-method defaults | UNVERIFIED |
| Arabic search matching | Words spelled differently in Uthmani script may not match plain spelling |
| Emulator UI tests, screenshot tests, alarms on devices | Not written yet |
