# MuteMate

MuteMate is an Android schedule-based sound mode manager.

## Features
- Schedule Silent or Vibrate mode by selected weekdays and start/end times.
- Restore Normal (Ring) mode when no enabled schedule is active.
- Daily alarm page.
- English, বাংলা, and العربية UI languages.
- System, Light, and Dark themes.
- First-launch permission guide for Do Not Disturb access, exact alarms, and notifications.
- About page credits creator Tamjid.

## Build
The GitHub Actions workflow builds a debug APK with JDK 17 and Gradle 8.9.

Open **Actions → Build MuteMate APK → Run workflow**. Download the APK from the completed workflow's Artifacts section.

## Android permissions
Android requires the user to grant Do Not Disturb access and, on Android 12+, exact-alarm access from system settings. Android 13+ also asks for notification permission at runtime. The app presents shortcuts to these settings; Android does not allow apps to silently grant these permissions.

## Notes
The app requests Android's ringer mode to switch between Silent, Vibrate, and Normal. Actual behavior can vary by device manufacturer and Android version, especially when system Do Not Disturb policies or OEM battery restrictions are enabled.
