# Str3ky — Google Play Store Submission Guide

Ready-to-paste store listing copy, asset paths, and Play Console policy declarations for **`com.toby1907.str3ky`** (`versionName = 1.0.0`).

---

## 1. Store Listing Copy

- **App name** (max 30 chars):
  `Str3ky: Focus Timer & Streaks`
- **Short description** (max 80 chars):
  `Build lasting daily habits with focused Pomodoro sessions, streaks & trophies.`
- **Category**: `Productivity`
- **Tags**: `Productivity`, `Habit tracker`, `Pomodoro timer`, `Focus`, `Time management`

### Full Description (max 4000 chars)
```text
Turn daily intentions into unbreakable streaks with Str3ky — a distraction-free focus timer, habit tracker, and milestone trophy cabinet built to help you show up every day.

KEY FEATURES
• Create Custom Challenges — Set your challenge length (7, 14, 30, 60, or 100 days), daily focus target, color theme, and weekly schedule (Every day, Weekdays, or custom days).
• Today's Momentum Dashboard — See today's progress at a glance, track your active streak, and monitor total focused hours from a clean obsidian-and-gold home screen.
• Structured Focus Sessions — Break longer goals into focused blocks with optional 5-minute short breaks, quick duration presets, and a calm countdown dial.
• Picture-in-Picture & Live Notification Controls — Keep your countdown visible while multitasking, or pause, resume, and stop directly from the notification shade.
• Daily Progress Calendar — Visualize completed days, active sessions, and upcoming schedule across every challenge.
• Trophy Cabinet & Milestones — Unlock streak and total focus-time badges as you build consistency.
• Optional Daily Reminders — Choose custom reminder times so you never miss a day.
• 100% Private & Offline-First — No account required. Your challenges, streaks, and trophies stay locally on your device.
```

### Release Notes (`1.0.0`)
```text
Initial release of Str3ky!
• Create custom habit challenges with focus goals, schedules, colors, and daily reminders
• Structured focus timer with automatic breaks, Picture-in-Picture mini-player, and live notification controls
• Daily progress calendar, Today's Momentum summary, and Trophy Cabinet milestones
• Guided first-time onboarding and interactive Home tour
```

---

## 2. Store Assets Checklist

| Asset | Requirement | Location in Repo |
|---|---|---|
| **App Icon** | `512 × 512` PNG | `store-assets/playstore_icon_512.png` |
| **Feature Graphic** | `1024 × 500` RGB PNG | `store-assets/playstore_feature_graphic_1024x500.png` |
| **Phone Screenshots** (upload 4–7) | `1080 × 2400` (`9:20`) | `screenshots/home.jpg`, `add_challenge.jpg`, `progress.jpg`, `setting.jpg`, `focus_session.jpg`, `completion_screen.jpg`, `achievements.jpg` (or lossless PNGs from Actions artifact `str3ky-screenshots-png`) |
| **Privacy Policy URL** | Public HTTPS URL (enable GitHub Pages on `master` → `/docs`) | `https://toby1907.github.io/Str3ky/privacy-policy.html` |

---

## 3. App Content & Policy Declarations

### Photo and Video Permissions (Google Play Policy)
- **Str3ky does NOT request `READ_MEDIA_IMAGES` or `READ_MEDIA_VIDEO`.**
- In **Play Console → Policy → App content → Photo and video permissions**:
  - Select **"My app does not use photo and video permissions"** (or confirm none are requested).
  - If Play Console still flags an older draft APK/AAB on Internal/Closed Testing that previously included photo/video permissions, upload a fresh signed `app-release.aab` built from `master` with an incremented `versionCode` to every active/draft track (Internal, Closed, Production) to supersede the old artifact.

### Foreground Service Permissions (`FOREGROUND_SERVICE_SPECIAL_USE`)
- **Service**: `com.toby1907.str3ky.core.notification.TimerService`
- **Declaration / Justification**:
  > Str3ky uses a user-initiated `specialUse` foreground service (`TimerService`) exclusively while the user actively runs a focus session countdown timer. The service keeps the timer accurate while the user switches apps or locks the screen, posts a persistent notification with live remaining time and Pause/Resume/Stop actions, and stops automatically (`STOP_FOREGROUND_REMOVE` + `stopSelf()`) as soon as the session completes or is stopped by the user.
- **Required Video Demo**: Record a short (15–30s) screen recording showing:
  1. Opening a challenge and tapping **Start Today's Session → Start Focus Session → Play**.
  2. Pulling down the notification shade to show the live countdown notification and tapping Pause/Resume.
  3. Switching to Home to show the Picture-in-Picture mini-player, then stopping/completing the session to show the notification disappears.

### Alarms & Reminders (`SCHEDULE_EXACT_ALARM`)
- Optional user-configured daily challenge reminders. If exact alarm permission is not granted, Str3ky falls back gracefully to inexact (`setAndAllowWhileIdle`) reminders.

### Data Safety
- **Does your app collect or share any of the required user data types?** → **No**
- All challenges, progress, streaks, and trophies are stored locally on-device using Room and Jetpack DataStore. No analytics, ads, crash uploaders, or third-party SDKs collect user data.

### Advertising ID, Ads, App Access & Content Rating
- **Ads**: No (Str3ky contains no ads).
- **App access**: All functionality is available without login/special access.
- **Content rating (IARC)**: Productivity / Utility — Everyone.
- **Target audience**: General / Ages 13+ (or 18+ if you prefer not to complete Families Policy requirements).

---

## 4. Building Your Signed Release Bundle (`.aab`)

1. Generate an upload keystore (one time — back this `.jks` file up safely and never commit it):
   ```bash
   keytool -genkey -v -keystore str3ky-upload.jks -alias str3ky \
     -keyalg RSA -keysize 2048 -validity 10000
   ```
2. Copy `keystore.properties.example` to `keystore.properties` (gitignored) and fill in:
   ```properties
   storeFile=/absolute/path/to/str3ky-upload.jks
   storePassword=YOUR_STORE_PASSWORD
   keyAlias=str3ky
   keyPassword=YOUR_KEY_PASSWORD
   ```
3. Build the signed Android App Bundle (ensure **JDK 21 / jbr-21** is selected):
   ```bash
   ./gradlew clean testDebugUnitTest lintRelease bundleRelease
   ```
4. Upload `app/build/outputs/bundle/release/app-release.aab` in Google Play Console (start with **Internal testing** or **Closed testing**, verify on a real device, then promote to **Production**).
