# Setup

## Requirements
- JDK 21
- Android Studio with the Android SDK (platform 37.1, build tools 36 or newer)

## Build
    git clone <repo-url>
    cd PoswalNoor-v3
    ./gradlew assembleDebug

The APK is written to `app/build/outputs/apk/debug/`.

## Without Android Studio
Every CI run uploads `poswalnoor-debug-apk`. Open the run in the GitHub Actions tab, download it, unzip and install on the phone.
Each CI run signs with a new debug key, so uninstall the previous debug build first.

## Keys
None are needed yet. When they are, put them in `local.properties` (gitignored).
