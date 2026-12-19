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
Debug builds need none. A signed release APK needs a keystore that lives only on the owner's machine (`*.jks` and `*.keystore` are gitignored).
`:app` signs the release build only when all four environment variables are set; otherwise the release APK stays unsigned (CI does this):

    POSWALNOOR_KEYSTORE        full path to the .jks file
    POSWALNOOR_STORE_PASSWORD
    POSWALNOOR_KEY_ALIAS
    POSWALNOOR_KEY_PASSWORD

Then `./gradlew assembleRelease` writes `app-release.apk`. Keep the keystore and its passwords backed up outside the repo: if the key is lost, updates cannot be signed with the same key. Never paste passwords into chat; if one leaks, change it.
