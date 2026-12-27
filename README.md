# DAMEDAST — Android v10

DAMEDAST is a Persian-first native Android utility app built with Kotlin and Jetpack Compose.

## v10 updates
- In-app PDF viewer with page navigation, using Android PdfRenderer.
- Image compression: creates a JPEG copy, limits the long edge to 1600 px, and saves at 80% quality in Pictures/DAMEDAST.
- Keeps the existing QR scanner and QR generator, text tools, calculator, unit converter, planner and reminders, private saved files, file picker, local backup/restore, favorites, and light/dark appearance.
- Version name 10.0.0 and Play versionCode 1000, greater than the v8 code 800 and the incorrect v9 code 1.
- Targets Android 16 (API 36) to meet the Google Play app-update target API requirement effective 31 August 2026.

## Design
- Persian-first and right-to-left.
- No purple palette or decorative emoji.
- Local-first behavior; no account or cloud service is implied.

## Important limitations
- The PRO screen is not a completed billing system. Purchase flow, subscription verification, and entitlement enforcement still need to be implemented and tested.
- Account sign-in and cloud backup/server APIs are not implemented.
- Calendar-based recurring tasks are not implemented.
- The PDF viewer currently displays one page at a time; it does not edit or merge PDFs.
- Image compression creates a new JPEG copy; it does not overwrite the original.
- The original PWA source is not present in this repository, so full PWA feature parity cannot be audited.
- No remote forced-update checker exists in v8 or v9. A new v10 build cannot make already-installed older APKs display a new in-app message retroactively. Publishing v10 with a higher versionCode lets Google Play offer the normal app update.
- Final device QA, Play Console validation, and a signed release AAB/APK are still required. CI output is a debug APK for testing, not a production release.

## Build
GitHub Actions builds a debug APK for this branch. Download artifact: `damedast-v10-debug-apk`.
