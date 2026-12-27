# DAMEDAST v10 — Implementation Status

## Implemented
- Native Android Kotlin/Jetpack Compose application.
- Persian RTL interface, light/dark theme, home/tools/saved/account sections, tool search and favorites.
- QR scanning through Google Play Services and QR generation with PNG export.
- Text counter and whitespace cleanup.
- Basic calculator, percentage calculator, and length/mass/temperature converter.
- Local task planner with editable task/time fields, reminders, sorting, and reboot restoration.
- File picker, private Saved Files, and local JSON backup/restore.
- In-app PDF page viewer with previous/next navigation.
- Image compression to a new JPEG copy (long edge capped at 1600 px, 80% quality).
- Android 16 target API (36), versionName 10.0.0, versionCode 1000.
- CI workflow for debug APK build.

## Not implemented / still required
- PRO purchase, payment processing, subscription verification, and entitlement enforcement.
- Sign-in, cloud sync, and server APIs.
- Calendar-based recurring tasks.
- PDF editing/merging and image cropping/advanced editing.
- Full migration parity with the original PWA (its source is not in this repository).
- Remote in-app forced-update mechanism in old v8/v9 builds.
- Device QA across supported Android versions, accessibility checks, and signed release AAB/APK.
- Play Console review and policy verification.

## Release notes
- v8 used versionCode 800.
- v9 accidentally reset versionCode to 1; v10 uses 1000 so it can upgrade either earlier build.
- Google Play app updates submitted from 31 August 2026 must target Android 16 / API 36 or higher.
- GitHub Actions artifact is a debug APK for testing, not a signed production release.
