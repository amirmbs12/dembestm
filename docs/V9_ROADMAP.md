# DAMEDAST — Version 9 Roadmap

This is the implementation checklist for Version 9. Version 8 remains the test baseline; items below are planned until they are implemented and verified on an Android device.

## Planner, editable table, and reminders
- Fix the time picker and time persistence. Store hour and minute as numeric values and verify that the displayed time is identical after saving, editing, app restart, and device restart.
- Show planned items in an editable table with clear columns for title, date, time, and status.
- Allow users to type and edit the task title directly in the table; provide a clear save/confirm behavior and prevent accidental loss of edits.
- Add, edit, complete, and delete entries.
- Sort dated and timed entries chronologically.
- Schedule a notification for each item at its saved date and time; reschedule after edits and cancel after deletion/completion where appropriate.
- Handle Android notification permission and device reboot/time-zone changes safely.
- Keep existing planner data compatible during the upgrade.

## Save File
Add a dedicated screen named "ذخیره فایل":
- Let the user choose a photo, video, or document using Android's system file picker.
- Ask for a custom title before saving (example: file "my photo", title "عکس برای کارم").
- Copy the selected file into the app's private persistent storage so it remains available after the app is closed and reopened.
- Show saved files with their title, file type, and preview where supported.
- Allow opening, renaming, and deleting saved files.
- Handle duplicate titles, unsupported formats, large files, and low-storage errors without crashing.
- Explain that uninstalling the app removes files stored only in its private app storage; do not imply cloud backup.

## Brand and logo
- Add the approved DAMEDAST logo to the app launcher icon and suitable in-app locations (such as the home header and About screen).
- Keep the mark simple, restrained, and human-designed in appearance.
- Preserve the existing visual rules: no purple palette, no decorative emoji, Persian-first RTL layout, and no motivational slogans.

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
- Use a plain download label such as "دانلود نسخه اندروید DAMEDAST"; do not include ChatGPT branding in the download label or URL.

## Planning notes
- These are planned items, not claims that the features are already implemented.
- Prioritize fixing the planner/time behavior, editable table, file saving, and logo before account, PRO, and payment infrastructure.
- Keep the Version 8 experience and existing locally stored planner tasks working while adding Version 9 features.
