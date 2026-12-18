# Build and Run — DAMEDAST v8

## Requirements
- Android Studio with Android Gradle Plugin 8.7.3 support.
- JDK 17.
- Android SDK Platform 35.
- Android device or emulator with API 24 or newer.

## Open in Android Studio
1. Download or clone the `damedast-v8` branch.
2. Open the repository root in Android Studio.
3. Select JDK 17 in Gradle JDK settings.
4. Install Android SDK Platform 35 if prompted.
5. Sync Gradle and run the `app` configuration.

## Build from a terminal
If Gradle is installed:
```bash
gradle --no-daemon :app:assembleDebug
```
The debug APK is normally written to `app/build/outputs/apk/debug/app-debug.apk`.

## Automated validation
The GitHub Actions workflow at `.github/workflows/android.yml` runs a debug build for pushes and pull requests targeting `damedast-v8`.

## Current limitations
- The repository does not yet include a Gradle wrapper.
- No release signing configuration is included.
- The current screens are a native application shell; tool execution, login, cloud sync, and subscription flows are not implemented.
- The previous PWA source and feature inventory have not yet been supplied.
- A successful build has not yet been confirmed locally; check the Actions run for the actual build result.

Never commit signing keys, passwords, API secrets, or private user data.
