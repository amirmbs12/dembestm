# DAMEDAST — Android v8

DAMEDAST is being migrated from its previous PWA form into a native Android application.

## Current implementation
- Native Android entry point using Kotlin and Jetpack Compose.
- Persian-first interface with explicit RTL layout direction.
- Home, Tools, Saved, and Account sections.
- Search filters the initial tool-category list.
- Working text analyzer: counts characters, words, and lines.
- Working percentage calculator with input validation.
- Persistent task planner with add, complete, delete, and progress count.
- Remaining category screens clearly identify features that are not implemented yet.
- Persistent light/dark appearance selection during app use and recreation.
- GitHub Actions debug-build workflow.

## Design constraints
- No purple palette.
- No emoji in the interface.
- Persian-first, right-to-left layouts.
- Clear typography, restrained surfaces, and accessible touch targets.
- Preserve confirmed existing functionality during migration.

## Important status
This branch is an Android foundation, not a feature-complete release. The previous PWA source, API definitions, and asset files are not present in the repository. The text analyzer, percentage calculator, and local task planner are implemented. Other displayed categories remain placeholders until the previous PWA source and requirements are available.

## Build
See [docs/BUILD.md](docs/BUILD.md). Use JDK 17 and Android SDK 35. The GitHub Actions workflow attempts a debug build on updates to this branch.

## Next migration requirement
Provide the old PWA source or its repository/branch. Each existing screen, tool, API, and stored-data flow can then be audited and migrated without guessing or dropping functionality.
