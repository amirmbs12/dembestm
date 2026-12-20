# DAMEDAST 9 — Implementation progress

## Implemented in the initial Version 9 work
- Created the dedicated `damedast-v9` branch from the Version 8 baseline.
- Bumped the Android app version to `9.0.0`.
- Added local Android task reminders using AlarmManager.
- Added the notification channel and Android 13+ notification permission request.
- Restore pending planner reminders after device restart.
- Added task editing for title and time.
- Sort tasks by scheduled time; tasks without a time appear last.
- Cancel reminders when a task is deleted or marked complete; reschedule when it is marked incomplete.
- Preserved the existing local planner storage format and migrate older tasks by assigning stable fallback IDs when first read.

## Additional implementation completed
- Added a dedicated Saved Files screen with a system file picker, custom titles, and copies stored in the app's private files directory.
- Added a planner table with directly editable task titles and HH:mm time cells; valid time edits update the reminder schedule and invalid/incomplete values cancel the pending alarm.
- Added a restrained DAMEDAST vector launcher mark and applied it as the app icon.

## Not yet implemented
- Calendar dates and recurring daily/weekly schedules.
- Full audit and migration of all original PWA tools (the original PWA source still needs to be added).
- Account registration, cloud backup, and synchronization.
- PRO subscriptions, backend services, and payment.
- Signed release APK/AAB and final device QA.

## Saved file behavior
Saved files are copied into private app storage and listed with their custom title, original filename, MIME type, and size. They remain available across app restarts while the app remains installed; uninstalling the app removes private app files. The current screen supports deletion; opening/sharing saved private copies is a follow-up item.

## Reminder behavior
A task with a time is scheduled for its next upcoming occurrence. If the selected time has already passed today, its first reminder is scheduled for the next day. Android may delay inexact alarms under battery-saving restrictions. Notification permission must be allowed for reminders to appear.


## Follow-up polish
- Corrected the 24-hour time dial so midnight is displayed as 00, matching the stored HH:mm format.
- Reminder notifications now open DAMEDAST when tapped and show expanded task text when available.
