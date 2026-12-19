# DAMEDAST — Version 9 Roadmap

This document tracks features that are not part of the current Version 8 build and are planned for Version 9. Version 8 remains the current test baseline.

## Planner improvements
- Add Android notifications/reminders for tasks with a scheduled time.
- Add task editing, including changing its title and time.
- Sort timed tasks chronologically and make upcoming tasks easy to identify.
- Add optional dates and recurring schedules (daily/weekly) where appropriate.

## Restore and complete the original toolset
- Audit the original DAMEDAST PWA feature set and implement the tools that are still missing from the native Android app.
- Verify each migrated tool on-device and document any feature that cannot be carried over.

## Accounts and data
- Design account registration and sign-in.
- Add secure cloud backup and synchronization across devices.
- Provide a safe migration/import path for existing user data where available.

## PRO and service infrastructure
- Implement the PRO subscription experience and feature limits.
- Add a backend for account, subscription, and service operations.
- Integrate payment only after the subscription flow and backend are tested.

## Release quality and distribution
- Complete device testing, accessibility checks, and regression testing.
- Prepare a signed release APK/AAB (the current CI artifact is a debug build).
- Publish a public GitHub Release with a direct APK download asset and clear installation notes.

## Planning notes
- These are planned items, not claims that the features are already implemented.
- Prioritize planner reminders and the missing original PWA tools before account, PRO, and payment infrastructure.
- Keep the Version 8 experience and existing locally stored planner tasks working while adding Version 9 features.
