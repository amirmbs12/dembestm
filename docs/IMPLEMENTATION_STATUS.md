# DAMEDAST v8 — Implementation Status

## Implemented in this branch
- Native Android application module using Kotlin and Jetpack Compose.
- Persian RTL layout.
- Home, tool directory, saved items, and account/settings screens.
- Search across the current category directory.
- Saved category preferences persisted locally.
- Light/dark mode preference persisted locally.
- Android CI workflow that builds a debug APK and uploads it as an artifact.

## Not implemented yet
- Actual utility implementations from the previous PWA.
- Authentication, profile service, and cloud synchronization.
- PRO purchase/subscription and payment verification.
- Server/API integration.
- Import/export and migration of previous user data.
- Release signing, Play Store packaging, and production QA.

## Required input for feature parity
The previous PWA source tree, including its package/config files, assets, and any API contract or backend repository. Until those are available, the app must not claim that placeholder categories are working tools.

## Delivery stages
1. Foundation: native project and navigable UI.
2. Feature migration: map each previous PWA feature to a native screen/service.
3. Integration: authentication, backend, subscriptions, and data migration where applicable.
4. Validation: build, device testing, accessibility, offline/error states, and regression tests.
5. Release: signing configuration, versioning, store assets, and final APK/AAB.

A CI artifact is a development APK, not a production release.
