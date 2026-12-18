# Permissions

| Permission | Why | Asked when |
| --- | --- | --- |
| INTERNET | Quran text from quranenc.com, HTTPS only | Install time |
| ACCESS_COARSE_LOCATION | City-level prayer times; optional, a city can be picked instead | "Use my location" is tapped |
| POST_NOTIFICATIONS | Prayer alerts (Android 13+) | An alert is switched on |
| SCHEDULE_EXACT_ALARM | Alerts on time; without it they are inexact and Home warns | The user taps "Allow exact alarms" |
| RECEIVE_BOOT_COMPLETED | Set alarms again after a restart | Install time |
| ACCESS_NETWORK_STATE | Download the Quran for offline use on Wi-Fi only | Install time |

Planned: VIBRATE (v1.1).

UNVERIFIED (2026-12-18): WorkManager 2.12.0 merges its own permissions into the manifest (probably WAKE_LOCK, FOREGROUND_SERVICE and the two above). The AAR could not be read from this workspace (dl.google.com is blocked). If the CI permission check or the Antigravity report lists extras, remove them with `tools:node="remove"` or ask the owner. We never start a foreground service.

Never: USE_EXACT_ALARM, fine or background location, contacts, phone state, broad storage, advertising ID.
