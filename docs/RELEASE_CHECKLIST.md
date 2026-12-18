# DAMEDAST v8 — Release Checklist

This checklist must be completed before publishing an APK or calling the migration complete.

## Project and build
- [ ] Gradle sync succeeds with JDK 17.
- [ ] Debug build completes on a clean checkout.
- [ ] Release build completes with a verified signing setup.
- [ ] Application ID, version code, and version name are reviewed.
- [ ] No signing keys, tokens, or private configuration are committed.

## Product parity
- [ ] Every existing PWA route has a migration decision.
- [ ] Every confirmed tool has a working Android implementation.
- [ ] Account and subscription rules match the verified backend.
- [ ] Existing user data has a tested migration or export path.
- [ ] Deferred features are documented and visible to users.

## Android behavior
- [ ] Persian RTL layout is verified on both Persian and non-Persian device locales.
- [ ] Small-screen and large-screen layouts are checked.
- [ ] Back navigation and process recreation behave correctly.
- [ ] Loading, empty, offline, timeout, and server-error states are tested.
- [ ] Permissions are requested only when needed and explained.
- [ ] Accessibility labels, contrast, and touch targets are reviewed.

## Privacy and release
- [ ] Network traffic uses secure transport.
- [ ] Logs do not expose credentials or personal data.
- [ ] Privacy policy and support details are current.
- [ ] Backup and restore behavior is understood.
- [ ] APK is tested on a physical Android device.
