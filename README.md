# DAMEDAST — Android v9

DAMEDAST is a Persian-first native Android utility app built with Kotlin and Jetpack Compose.

## Working in this branch
- Persian RTL interface with light and dark themes.
- Home, tools, saved tools, and account sections.
- Search across tool categories and save favorite categories.
- Text utility: live character, word, and line counts; whitespace cleanup; copy to clipboard.
- Percentage calculator and four basic arithmetic operations with division-by-zero validation.
- Unit converter for length, mass, and temperature.
- Local task planner: editable table for task titles and HH:mm times; add, edit, complete, delete, sort by time, and schedule reminders.
- Planner reminder restoration when opening the app and after device reboot.
- File picker: select, open, and share a document from the device.
- Saved Files section: copy photos, videos, and documents into private app storage with a custom title; list and delete saved items.
- Custom DAMEDAST launcher mark; no ChatGPT branding in the download label.
- Image picker with local image preview.
- Local JSON backup and restore for planner tasks, saved categories, and appearance preference.
- Android 13+ notification permission request and notification channel.

## Design
- No purple palette.
- No decorative emoji in the interface.
- Persian-first and right-to-left.
- Local-first behavior; no account or cloud service is implied.

## Limitations
- Reminder delivery is subject to Android notification permission and power-management behavior. The current scheduler uses setAndAllowWhileIdle; it is not an exact-alarm guarantee.
- Saved files remain in private app storage while the app stays installed; uninstalling the app removes them.
- The current backup is a user-managed local JSON file, not cloud synchronization.
- The account screen includes a DAMEDAST PRO plan selector with weekly, monthly, quarterly, and yearly prices. Payment, entitlement verification, account sign-in, cloud backup, and server APIs are not implemented yet.
- Calendar-based and recurring daily/weekly tasks are not implemented yet.
- The original PWA source is not present in this repository. Therefore the original PWA feature set cannot yet be fully audited or claimed as migrated.
- The image section currently selects and previews images; it does not yet include advanced editing, filters, or compression.
- Final device QA and a signed release APK/AAB are still required.

## Build
GitHub Actions builds a debug APK for this branch. After a successful run, use the download label: «دانلود نسخه اندروید DAMEDAST» (debug build for testing, not a signed production release).
