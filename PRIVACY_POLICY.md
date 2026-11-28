# Privacy Policy for Str3ky

**Last updated:** November 27, 2026

Str3ky ("the App") is an offline-first productivity, habit-building, and focus timer application. Your privacy is important to us.

## 1. Data We Collect
Str3ky does **not** require an account and does **not** collect, transmit, sell, or share any personal data with external servers or third parties.

All information you create in the App — including your challenges/goals, focus session durations, daily progress, streaks, reminder schedules, and unlocked achievements — is stored **locally on your device** using Android's Room database and Jetpack DataStore.

## 2. Permissions Used
- **Notifications (`POST_NOTIFICATIONS`)**: Used solely to display active focus session timer controls, completion alerts, achievement unlocks, and goal reminders you configure.
- **Alarms & Reminders (`SCHEDULE_EXACT_ALARM`, `RECEIVE_BOOT_COMPLETED`)**: Used solely to deliver goal reminders at the times you choose and restore scheduled reminders after a device reboot. If exact alarm permission is not granted, Str3ky falls back to approximate reminders.
- **Foreground Service (`FOREGROUND_SERVICE`, `FOREGROUND_SERVICE_SPECIAL_USE`)**: Used solely to keep a user-initiated focus session countdown timer running reliably with an ongoing notification.
- **Vibration (`VIBRATE`)**: Used for optional session completion feedback.

## 3. Data Backup & Deletion
- Standard Android device backup rules exclude transient timer state while allowing Android Auto Backup (if enabled in your device settings) to preserve your goals and achievements.
- You can delete individual challenges inside the App at any time, or permanently erase all local data by clearing the App's storage or uninstalling Str3ky.

## 4. Third-Party Services
Str3ky does not integrate advertising SDKs, analytics trackers, or external cloud accounts.

## 5. Children's Privacy
Str3ky does not knowingly collect personal information from anyone, including children under 13.

## 6. Changes to This Policy
If future versions of Str3ky introduce optional cloud sync or other online features, this Privacy Policy will be updated prior to release.

## 7. Contact
For questions about this Privacy Policy, please contact the developer via the project repository:
https://github.com/toby1907/Str3ky
