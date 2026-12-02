# MuteMate Android app

MuteMate is an Android app for recurring sound-mode schedules and a daily alarm.

## Features
- English is the default app language; Bengali and Arabic are available in Settings.
- Create, edit, enable/disable, and delete recurring schedules.
- Choose Silent or Vibrate, start/end times, and weekdays.
- Automatically returns the phone to Ring mode when no enabled schedule is active.
- Daily alarm with a notification and Stop action.
- Light, Dark, and System theme options.
- Restores schedules and the daily alarm after device restart.

## Build APK with GitHub Actions (phone-friendly)
1. Create a GitHub repository and upload the contents of this folder (the `app`, `.github`, and Gradle files must be at repository root).
2. Open the repository's **Actions** tab.
3. Select **Build MuteMate APK** and tap **Run workflow** (or push to `main`).
4. When the workflow finishes, open the run and download the `MuteMate-debug-apk` artifact.
5. Extract the ZIP artifact and install `app-debug.apk` on your Android phone.

## First launch permissions
- Open Settings inside MuteMate and grant **Do Not Disturb access**. Android requires this special access for automatic Silent mode.
- Grant **Exact alarm access** so schedules and the daily alarm can fire at the selected minute.
- Allow notifications so the daily alarm can alert you.

## Important Android behavior
Android and some phone manufacturers may restrict exact alarms or background activity. The app requests exact alarms and restores alarms after reboot, but the user must grant the relevant Android special access. The app cannot bypass system permissions.

## Package
`com.mutemate.smartsilence`
