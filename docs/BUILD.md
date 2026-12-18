# Build and Run — DAMEDAST v8

## Requirements
- Android Studio with Android Gradle Plugin 8.7.3 support.
- JDK 17.
- Android SDK Platform 35.
- Android device or emulator with API 24 or newer.

## Steps
1. Open the repository root in Android Studio.
2. Select JDK 17 in Gradle JDK settings.
3. Install Android SDK Platform 35 if prompted.
4. Sync the project with Gradle files.
5. Select the `app` run configuration.
6. Run on an emulator or connected Android device.

## Build from a terminal

From the repository root, after a Gradle wrapper has been generated or installed:

```bash
gradle :app:assembleDebug
```

The debug APK is normally written to:

```
app/build/outputs/apk/debug/app-debug.apk
```

## Current limitations
- A Gradle wrapper is not committed yet.
- No release signing configuration is included.
- The interface is an initial UI scaffold; several destinations are placeholders.
- No backend URL, API credentials, or production secrets are configured.
- The PWA source has not yet been audited or migrated.

Never commit signing keys, passwords, API secrets, or private user data.
