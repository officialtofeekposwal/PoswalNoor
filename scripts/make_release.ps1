# Builds a signed release APK on the owner's Windows PC.
# Run from the repo root in PowerShell:   .\scripts\make_release.ps1
# First run: creates a keystore (outside the repo) and asks you to type a password.
# The password is never written into the repo or printed.
$ErrorActionPreference = "Stop"

$keyDir = Join-Path $env:USERPROFILE "poswalnoor-keys"
$keystore = Join-Path $keyDir "poswalnoor-release.jks"
$alias = "poswalnoor"

# 1. Find keytool (comes with Android Studio's JDK).
$keytool = (Get-Command keytool -ErrorAction SilentlyContinue).Source
if (-not $keytool) {
    foreach ($c in @(
        "$env:JAVA_HOME\bin\keytool.exe",
        "C:\Program Files\Android\Android Studio\jbr\bin\keytool.exe",
        "C:\Program Files\Android\Android Studio1\jbr\bin\keytool.exe"
    )) {
        if (Test-Path $c) { $keytool = $c; break }
    }
}
if (-not $keytool) { throw "keytool not found. Install Android Studio or a JDK, then run again." }

# 2. Password (typed here, kept only in this window and in your own User environment variables).
$secure = Read-Host "Type a strong password for the release key (min 8 characters)" -AsSecureString
$plain = [Runtime.InteropServices.Marshal]::PtrToStringAuto([Runtime.InteropServices.Marshal]::SecureStringToBSTR($secure))
if ($plain.Length -lt 8) { throw "Password must be at least 8 characters." }

# 3. Create the keystore once.
if (-not (Test-Path $keystore)) {
    New-Item -ItemType Directory -Force -Path $keyDir | Out-Null
    & $keytool -genkeypair -v -keystore $keystore -alias $alias -keyalg RSA -keysize 4096 -validity 10000 `
        -storepass $plain -keypass $plain -dname "CN=PoswalNoor, O=PoswalNoor, C=IN"
    if ($LASTEXITCODE -ne 0) { throw "keytool failed." }
    Write-Host "Keystore created: $keystore"
} else {
    Write-Host "Keystore already exists, reusing: $keystore"
}

# 4. Environment variables (this window, and saved for your user so Antigravity can use them in a new terminal).
$vars = @{
    "POSWALNOOR_KEYSTORE"       = $keystore
    "POSWALNOOR_STORE_PASSWORD" = $plain
    "POSWALNOOR_KEY_ALIAS"      = $alias
    "POSWALNOOR_KEY_PASSWORD"   = $plain
}
foreach ($k in $vars.Keys) {
    [Environment]::SetEnvironmentVariable($k, $vars[$k], "Process")
    [Environment]::SetEnvironmentVariable($k, $vars[$k], "User")
}

# 5. Build.
.\gradlew.bat assembleRelease --console=plain
if ($LASTEXITCODE -ne 0) { throw "Build failed." }

$apk = "app\build\outputs\apk\release\app-release.apk"
if (-not (Test-Path $apk)) { throw "Signed APK not found at $apk (still unsigned?)." }

# 6. Verify signature if apksigner is available.
$sdk = if ($env:ANDROID_HOME) { $env:ANDROID_HOME } elseif ($env:ANDROID_SDK_ROOT) { $env:ANDROID_SDK_ROOT } else { "D:\Android\Sdk" }
$apksigner = Get-ChildItem -Path (Join-Path $sdk "build-tools") -Recurse -Filter "apksigner.bat" -ErrorAction SilentlyContinue |
    Sort-Object FullName -Descending | Select-Object -First 1
if ($apksigner) {
    & $apksigner.FullName verify --print-certs $apk
} else {
    Write-Host "apksigner not found, skipped signature check."
}

$hash = (Get-FileHash $apk -Algorithm SHA256).Hash
Write-Host ""
Write-Host "DONE. Signed APK: $((Resolve-Path $apk).Path)"
Write-Host "Size: $((Get-Item $apk).Length) bytes   SHA-256: $hash"
Write-Host ""
Write-Host "IMPORTANT: back up this folder somewhere safe (not in the repo): $keyDir"
Write-Host "If you lose the keystore or password, future updates cannot be signed with the same key."
