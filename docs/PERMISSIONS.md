# Permissions

| Permission | Why | Asked when |
| --- | --- | --- |
| INTERNET | Quran text from quranenc.com, HTTPS only | Install time |
| ACCESS_COARSE_LOCATION | City-level prayer times; optional, a city can be picked instead | "Use my location" is tapped |
| POST_NOTIFICATIONS | Prayer alerts (Android 13+) | An alert is switched on |
| SCHEDULE_EXACT_ALARM | Alerts on time; without it they are inexact and Home warns | The user taps "Allow exact alarms" |
| RECEIVE_BOOT_COMPLETED | Set alarms again after a restart | Install time |

Planned: ACCESS_NETWORK_STATE (v1.0); VIBRATE (v1.1).

Never: USE_EXACT_ALARM, fine or background location, contacts, phone state, broad storage, advertising ID.
