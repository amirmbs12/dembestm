# DAMEDAST — Version 8
## Android application redesign plan

**Status:** Design baseline  
**Target:** Native Android application  
**Previous format:** PWA  
**Working branch:** `damedast-v8`

## 1. Product direction
Version 8 moves DAMEDAST from a browser-installed PWA to a genuine Android application while preserving the useful capabilities and familiar workflows of the existing product. The migration must be incremental: existing features and user data must not be discarded simply to achieve a native shell.

## 2. Design principles
- No purple in the visual system.
- No emoji in navigation, labels, buttons, or headings.
- No motivational slogans or filler copy.
- Use a clean, professional interface with clear hierarchy and restrained decoration.
- Support Persian (RTL) as the primary interface language.
- Make layouts usable on compact Android screens.
- Provide accessible contrast, readable typography, and large touch targets.

## 3. Proposed visual system
- **Primary:** deep navy / charcoal for structure and key actions.
- **Surface:** white or very light neutral backgrounds.
- **Accent:** restrained teal or blue for active states and important actions.
- **Status colors:** semantic green, amber, and red only when status meaning requires them.
- **Typography:** Persian-friendly system font stack; consistent title, body, and caption scales.
- **Components:** rounded cards, subtle borders, consistent spacing, and clear pressed/disabled states.

## 4. Main application structure
1. **Home** — overview and shortcuts to available tools.
2. **Tools** — categorized access to everyday utilities.
3. **Saved items** — user-created or saved content, where supported.
4. **Account** — profile, subscription status, preferences, and support.
5. **Settings** — language, theme, permissions, and application information.

The exact tool inventory and existing feature parity must be verified against the current PWA before implementation. Do not invent or silently remove features.

## 5. Android migration architecture
- Native Android entry point and application lifecycle.
- Feature-oriented UI modules rather than one oversized screen.
- Centralized navigation and design tokens.
- A data/repository layer separated from UI.
- Secure storage for credentials and private settings.
- Network calls isolated behind service interfaces.
- Explicit loading, empty, offline, and error states.
- Preserve backend/API contracts wherever possible.

## 6. Migration sequence
### Phase A — Audit
- Inventory the current repository and PWA screens.
- Identify all features, routes, APIs, assets, and persistent data.
- Record permissions and external integrations.
- Establish a feature-parity checklist.

### Phase B — Foundation
- Select and document the Android implementation stack based on the existing project and build constraints.
- Add app configuration, navigation, theme tokens, RTL support, and reusable components.
- Establish build and validation workflows.

### Phase C — Screen migration
- Rebuild the shared shell and home screen.
- Migrate each existing feature one at a time.
- Verify behavior and data compatibility after each migration.

### Phase D — Quality and release
- Test on compact and large Android screens.
- Validate offline/error handling, accessibility, and RTL.
- Produce a signed release build only after project configuration and signing details are verified.

## 7. Acceptance criteria
- The deliverable installs as an Android application, not only as a PWA shortcut.
- Existing confirmed features remain available or have an explicitly documented migration status.
- No purple visual styling, emoji-based interface labels, or motivational filler copy.
- Persian RTL layouts work throughout the app.
- Network failures and empty states are handled visibly.
- Build instructions and release requirements are documented.

## 8. Current repository baseline
At the start of this branch, the repository contains only a minimal README. No PWA source, design assets, API definitions, or Android project files were present in the default-branch root listing. Implementation must wait for an audit of the actual source and feature inventory rather than guessing at missing code.

## 9. Next required input
Bring the current PWA source (or its repository/branch) into this repository, or provide its location. Then complete the feature inventory and map every existing screen to its Android replacement before writing migration code.
