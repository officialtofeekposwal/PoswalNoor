# Permissions

| Permission | Why | Asked when |
| --- | --- | --- |
| INTERNET | Quran text from quranenc.com, HTTPS only | Install time |
| ACCESS_COARSE_LOCATION | City-level prayer times; optional, a city can be picked instead | "Use my location" is tapped |
| POST_NOTIFICATIONS | Prayer alerts (Android 13+) | An alert is switched on |
| SCHEDULE_EXACT_ALARM | Alerts on time; without it they are inexact and Home warns | The user taps "Allow exact alarms" |
| RECEIVE_BOOT_COMPLETED | Set alarms again after a restart | Install time |
| ACCESS_NETWORK_STATE | Download the Quran for offline use on Wi-Fi only | Install time |
| WAKE_LOCK | WorkManager keeps the phone awake for a moment while the offline download runs. Added by WorkManager; the owner allowed it on 2026-12-18 | Install time |

Planned: VIBRATE (v1.1).

WorkManager 2.12.0 merges `WAKE_LOCK` and `FOREGROUND_SERVICE` into the manifest (seen in the Antigravity report of 2026-12-18). `FOREGROUND_SERVICE` is removed in `AndroidManifest.xml` with `tools:node="remove"`, because we never start a foreground service. `WAKE_LOCK` stays, owner decision 2026-12-18. UNVERIFIED: that removing `WAKE_LOCK` would crash WorkManager; it was not tried.

Never: USE_EXACT_ALARM, fine or background location, contacts, phone state, broad storage, advertising ID.
