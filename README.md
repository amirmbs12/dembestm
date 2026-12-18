# DAMEDAST — Android v8

DAMEDAST is being migrated from its previous PWA form into a native Android application.

## Current status

The `damedast-v8` branch contains:
- Initial native Android project configuration (Kotlin + Jetpack Compose).
- A Persian RTL starter interface with Home, Tools, Saved, and Account navigation.
- A visual baseline documented in `docs/V8_ARCHITECTURE.md`.

This is a starter shell, not a feature-complete release. The previous PWA source and feature inventory have not yet been added to this repository, so tool cards and secondary destinations are placeholders.

## Open the project

Open the repository root in Android Studio. Use JDK 17 and Android SDK 35. Allow Gradle sync to complete, then run the `app` configuration on an Android device or emulator.

## Project structure

```
app/
  build.gradle.kts
  src/main/
    AndroidManifest.xml
    java/com/damedast/app/MainActivity.kt
docs/
  V8_ARCHITECTURE.md
  FEATURE_AUDIT_TEMPLATE.md
  BUILD.md
```

## Design constraints

- No purple palette.
- No emoji in the interface.
- Persian-first, right-to-left layouts.
- Clear typography, restrained surfaces, and accessible touch targets.
- Preserve confirmed existing functionality during migration.

## Next step

Add the existing PWA source or identify its repository and branch. Audit every screen, tool, API, and stored-data flow before replacing placeholders with production functionality.
