# Noctra

**A gamified pre-sleep routine assistant for Filipino college students.**

Noctra guides users through a personalized wind-down routine every night, rewards consistency through Shleepy (a virtual sheep companion that grows with the user), and measures sleep quality using data from the user's smartwatch through Google Health Connect.

> IT411 Capstone and Research 2 · Team `2627-sem1-it411-37` · Cebu Institute of Technology – University

---

## Contents

- [Download](#download)
- [Features](#features)
- [Screenshots](#screenshots)
- [Requirements](#requirements)
- [Tech Stack](#tech-stack)
- [Project Structure](#project-structure)
- [Development Setup](#development-setup)
- [Building and Releasing the APK](#building-and-releasing-the-apk)
- [Backend (Supabase)](#backend-supabase)
- [How Sleep Data Reaches Noctra](#how-sleep-data-reaches-noctra)
- [Background Jobs](#background-jobs)
- [Known Limitations](#known-limitations)
- [Documentation](#documentation)
- [Team](#team)

---

## Download

| | |
|---|---|
| **Latest release** | [GitHub Releases](https://github.com/IcedLattay/Noctra/releases/latest) (current version: 1.2.9) |
| **Download page** | [icedlattay.github.io/Noctra](https://icedlattay.github.io/Noctra/) |
| **Demo account and device setup** | See *Noctra – Access Instructions and Device Setup Guide* in the team's Google Drive (`02_Software_and_Deployment`) |

To install, open the APK on an Android phone. If Android blocks it, allow **Install unknown apps** for your browser or file manager (Settings → Apps → Special app access). Each release also ships a `.sha256` checksum, which the in-app updater uses to verify downloads.

---

## Features

### Routine guidance
- **Onboarding:** set a target bedtime, pick **1 to 3** wind-down activities, arrange their order, and choose how long each one runs (in the activity's own unit, such as breathing cycles, muscle groups, stretches or minutes). Health setup is a walk-through: grant Health Connect access, follow the setup instructions, then review a summary with the daily habits that keep sleep data flowing.
- **Edit Routine:** change the activities, order and durations any time the routine window is closed.
- **Nightly routine:** a wind-down reminder when the routine window opens (target bedtime minus the routine's length), then a guided session through each activity with timers, instructions, animations and audio.
- **Quick Routine:** on tired nights, run every saved activity at its shortest option. It earns the same rewards and counts for the streak.
- **Ten activities:** Slow-Paced Breathing, White/Pink Noise, Gratitude Journaling, Progressive Muscle Relaxation, Bedtime Stretching, Mindfulness, Reading, Warm Shower, Bedtime To-Do List Writing, and Low-Stimulus Audio Listening.
- **Safe to leave and come back:** timers are saved, so leaving the app, Android closing it, or an app update doesn't lose the session. Back within 5 minutes, the routine continues where it paused; after 5 to 60 minutes, it restarts at the first activity and says why; after 60 minutes the session ends.
- **No interruptions:** update prompts wait until the routine is finished.

### Companion and gamification
- **Shleepy the sheep:** evolves through stages as the user earns Growth Points (XP).
- **Rewards:** each completed routine earns 100 Dream Tokens times a streak multiplier (×1.25 from 3 nights, ×1.5 from 7, ×2 from 14). Growth Points (XP) are awarded the next morning based on the sleep quality score (Good +160, Moderate +80, Poor −100, never below zero); the routine itself pays no XP.
- **Streak rules:** the first missed night keeps the streak with a warning, and the streak is marked **At risk**; a second missed night in a row resets it to 0. A night that is still pending (started but not yet judged) neither warns nor resets.
- **Streak Rules sheet:** an ⓘ next to the streak on the Routines tab, the completion screen and the Profile opens a short "How your streak works" sheet, with a link to the help center.
- **Shop and outfits:** Dream Tokens buy outfits for Shleepy.

### Sleep monitoring and analytics
- **Health Connect integration:** reads sleep sessions and heart rate written by the user's smartwatch app.
- **Nightly sleep quality score:** a composite of sleep duration (50%), heart rate (30%) and movement from sleep stages (20%). If a signal is missing, its weight is redistributed across the available ones.
- **Bedtime adherence:** compares when the user actually went to sleep against their target bedtime.
- **Performance tab (analytics dashboard):** a 7-day detail view and a 30-day sleep trend with a trailing average line, plus generated insights.
- **Sync status you can act on:** the Performance tab and the morning summary show whether last night's data arrived, and what to do if it didn't, with a Sync button to check again.
- **Morning summary:** a pop-up with last night's results. On a night with no sleep data it still appears, says what is unavailable, and appears again with the score if the data arrives later.
- **Missing-data reminder:** a 9:00 AM notification, sent only when last night's sleep data is missing, reminding the user to open their watch app to sync.
- **No-data nights stay honest:** a night without sleep data is never counted as a good or bad night in the analytics.

### Social
- **Friends:** add friends and accept or decline friend requests.
- **Leaderboard:** ranks friends by current routine streak, and lets users send encouragement reactions.

### Account
- Registration with email verification (OTP), login, password reset, and profile settings.
- **Help center:** in-app articles on capturing sleep data, streaks and rewards, the routine and sleep insights, opened from Settings.
- **Band-fit guidance:** snug, not tight, shown on the setup screen and in Health Settings, because a loose band may record nothing.
- **In-app updater:** checks GitHub Releases for new versions.

---

## Screenshots

| Onboarding | Nightly routine | Shleepy |
|:---:|:---:|:---:|
| <img src="docs/screenshots/onboarding.png" width="220" alt="Onboarding: bedtime and activity setup"> | <img src="docs/screenshots/routine.png" width="220" alt="Guided nightly routine"> | <img src="docs/screenshots/companion.png" width="220" alt="Shleepy companion screen"> |
| **Performance** | **Leaderboard** | **Sleep Shop** |
| <img src="docs/screenshots/analytics.png" width="220" alt="Performance tab: sleep analytics"> | <img src="docs/screenshots/leaderboard.png" width="220" alt="Friends leaderboard"> | <img src="docs/screenshots/shop.png" width="220" alt="Sleep Shop outfits"> |

---

## Requirements

| Item | Requirement |
|---|---|
| **Phone** | Android 9 (API 28) or higher. iOS is not supported. |
| **Google Play services** | Required. Health Connect does not run without them. |
| **Health Connect** | Built into Android 14 and up. On Android 9–13, install it from the Google Play Store. |
| **Internet** | Needed for login, saving sessions, analytics and the leaderboard. The routine's bundled audio works offline. |
| **Smartwatch** | Needed for sleep data. The recommended setup is **Gadgetbridge**, a free open-source app that pairs many watches and bands directly and writes their sleep data to Health Connect. A watch brand's own phone app also works if it writes sleep data to Health Connect (e.g., Zepp, Samsung Health, Google Health/Fitbit, Garmin Connect, Mi Fitness). |

**Permissions used:** Internet, notifications, exact alarms and boot completion (bedtime reminders), install packages (in-app updater), and Health Connect read access to sleep, heart rate, and health data in the background.

---

## Tech Stack

| Layer | Technology |
|---|---|
| **Language** | Kotlin 2.0, JVM target 11 |
| **Platform** | Android SDK: min 28, target and compile 36 |
| **Build** | Gradle 9.4 (Kotlin DSL), Android Gradle Plugin 9.2, version catalog (`gradle/libs.versions.toml`) |
| **UI** | Android Views with View Binding, Material Components, Navigation Component, ConstraintLayout, Flexbox |
| **Architecture** | MVVM: Fragments → ViewModels (Lifecycle) → Repositories → Supabase / Health Connect |
| **Backend** | Supabase 2.4 (Auth/GoTrue, PostgREST, Realtime) over Ktor |
| **Health data** | Android Health Connect client 1.1 |
| **Background work** | WorkManager 2.11; AlarmManager exact alarms for the wind-down and morning notifications |
| **Charts** | MPAndroidChart 3.1 |
| **Animation** | Lottie 6.4 |
| **Concurrency and serialization** | Kotlin Coroutines, kotlinx.serialization |

---

## Project Structure

```
app/src/main/java/com/noctra/app/
├── data/
│   ├── model/          # Data classes (UserProfile, RoutineSession, SleepRecord, ShopItem, ...)
│   ├── repository/     # Data access: auth, routines, sleep records, friends, shop, sleep sync
│   └── supabase/       # Supabase client setup
├── domain/
│   └── usecase/        # Business logic: sleep scoring, bedtime adherence, rewards,
│                       # companion evolution, insights, leaderboard ranking, HR baseline
├── ui/
│   ├── auth/           # Login, registration, OTP verification, password reset
│   ├── routine/        # Onboarding, routine home, routine execution and activities
│   ├── companion/      # Shleepy, evolution, streak notices, morning sleep pop-up
│   ├── analytics/      # Analytics dashboard
│   ├── health/         # Health Connect permission grant, setup instructions, settings
│   ├── help/           # In-app help center articles
│   ├── social/         # Friends, friend requests, leaderboard
│   ├── profile/        # Profile and settings
│   └── debug/          # Developer debug panel
├── workers/            # WorkManager jobs, plus the wind-down and morning notification schedulers
├── receivers/          # Wind-down notification and boot receivers
├── update/             # In-app updater (GitHub Releases)
└── utils/
```

Assets such as Lottie animations and bundled audio are in `app/src/main/res/raw/`.

---

## Development Setup

### Prerequisites
- A recent version of **Android Studio** that supports Android Gradle Plugin 9.2
- **JDK 17 or newer.** Android Studio's bundled JDK works.
- Access to the team's **Supabase project** for the URL and anon key

### Steps
1. **Clone the repository.**
   ```bash
   git clone https://github.com/IcedLattay/Noctra.git
   ```
2. **Add your Supabase keys.** Create or open `local.properties` in the project root and add:
   ```properties
   SUPABASE_URL=https://<project-ref>.supabase.co
   SUPABASE_ANON_KEY=<anon-key>
   ```
   These are injected into `BuildConfig` at build time. `local.properties` is gitignored, so **never commit it**. Use only the **anon** key; never put the `service_role` key in the app.
3. **Open the project in Android Studio** and let Gradle sync.
4. **Run the app** on a physical device with Health Connect installed. An emulator works for everything except real sleep data.

---

## Building and Releasing the APK

### Build
```bash
./gradlew assembleRelease
```
Output, in `app/build/outputs/apk/release/`:
- `Noctra-<version>.apk`: the publishable APK
- `Noctra-<version>.apk.sha256`: its checksum, generated automatically

### Signing
Release builds are signed when a `keystore.properties` file exists in the project root:
```properties
storeFile=<path-to-keystore>
storePassword=<store-password>
keyAlias=<key-alias>
keyPassword=<key-password>
```
Both `keystore.properties` and keystore files are gitignored. Without them, the release build is unsigned.

### Release
1. Increase `versionCode` and `versionName` in `app/build.gradle.kts`.
2. Run `./gradlew assembleRelease`.
3. Create a GitHub Release tagged `v<version>` (e.g., `v1.2.9`) and attach **both** the APK and its `.sha256` file.

The in-app updater reads the latest GitHub Release, so publishing a release makes it available to existing users.

---

## Backend (Supabase)

Noctra uses Supabase for authentication, data storage and realtime features. Its main tables include `user_profiles`, `routine_configurations`, `routine_sessions`, `sleep_records`, `reward_ledger`, `friendships`, `encouragement_reactions`, `shop_items`, `user_inventory`, `activity_library` and `app_log`. Row Level Security is enabled on the tables the app reads and writes.

`supabase_migrations.sql` contains the **incremental migrations** applied on top of the base schema, including the activity library seed data and Migration 12 (the `quick_mode` marker for Quick Routine). Run them in order in the Supabase **SQL Editor**. The base schema is not included in this repository; contact the team for database access.

> **Note:** The released APK is already connected to the team's Supabase project. Evaluators do not need to set up a backend.

---

## How Sleep Data Reaches Noctra

```
Smartwatch → Gadgetbridge (or the watch brand app) → Health Connect → Noctra → Supabase
```

1. The user wears the watch to sleep.
2. In the morning, Gadgetbridge (or the watch brand app) syncs the night's data while the watch is connected by Bluetooth, and writes it to Health Connect.
3. Noctra reads sleep sessions and heart rate from Health Connect, computes the sleep quality score, and stores the results in Supabase.
4. If nothing has arrived, Noctra says so on the Performance tab and in the morning summary, and sends a 9:00 AM reminder to open the watch app.

Step-by-step setup guides for Gadgetbridge and each companion app are in the in-app help center and in the *Access Instructions and Device Setup Guide*. Verified data-sharing behavior per companion app is recorded in [`COMPANION_APP_DATA_SHARING.md`](COMPANION_APP_DATA_SHARING.md).

---

## Background Jobs

Scheduled with WorkManager when the app starts. Times are device-local, and Android may run them later than scheduled to save battery.

| Worker | Daily schedule | Purpose |
|---|---|---|
| `MorningSyncWorker` | ~9:00 AM | Reads the previous night's Health Connect data and writes a provisional sleep record and score |
| `MissedSessionCheckerWorker` | ~9:30 AM (needs internet) | Refreshes the day's reminder schedule and marks unfinished routines from recent nights (up to 14 days back) as missed |
| `SleepFinalizationWorker` | ~5:00 PM | Re-syncs yesterday's sleep data after the 4:00 PM wake-up window closes, replacing the provisional morning record |
| `AuditBackfillWorker` | ~10:00 PM (needs internet) | Backfills routine history older than 14 days, marking past nights with no completed routine as missed |

Two notifications use exact alarms (AlarmManager), and both are rescheduled after a phone restart:

| Alarm | When | Purpose |
|---|---|---|
| Wind-down reminder | When the routine window opens (target bedtime minus the routine's length), at most once a day | Reminds the user to start the routine |
| Missing-data reminder | 9:00 AM, only when last night's sleep data is missing | Reminds the user to open their watch app to sync |

---

## Known Limitations

- **Android only.** Health Connect is Android-exclusive.
- **No watch app.** Noctra runs on the phone. Watch data reaches it only through the watch brand's phone app and Health Connect.
- **Huawei phones without Google services** cannot run Health Connect, so Noctra cannot read sleep data on them.
- **Huawei watches** need Gadgetbridge (where the model is supported) or the third-party Health Sync app (paid after a 7-day trial) to forward data to Health Connect.
- **Manual sync.** Gadgetbridge and most watch apps only sync when opened with the watch connected, so data may arrive late. Noctra shows the sync status and reminds the user, but cannot pull data that is not yet in Health Connect.
- **Fixed reminder time.** The wind-down reminder follows the routine's length; choosing a different reminder time is planned for a future release.
- **Sleep stages** are used only as a movement signal. Stage classification (Light, Deep, REM) is not scored because consumer-device accuracy is limited.
- **Friend activity updates** use pull-to-refresh rather than realtime push. See [`FUTURE_WORK.md`](FUTURE_WORK.md).

---

## Documentation

| Document | Description |
|---|---|
| [`Noctra-SDD-revised.md`](Noctra-SDD-revised.md) | Software Design Description, working copy in Markdown. The final formatted SDD (v2.3, with all diagrams) is in the team's Google Drive (`03_Updated_Technical_Documentation`). |
| [`Noctra_SRS.docx`](Noctra_SRS.docx) | Software Requirements Specification, earlier version. The current version (v2.2) is in the team's Google Drive (`03_Updated_Technical_Documentation`). |
| [`Noctra_SDD.docx`](Noctra_SDD.docx) | Software Design Description, earlier version (September 2026), replaced by `Noctra-SDD-revised.md` |
| [`SDD_DEVIATIONS.md`](SDD_DEVIATIONS.md) | Where the implementation differs from the SDD, and why |
| [`COMPANION_APP_DATA_SHARING.md`](COMPANION_APP_DATA_SHARING.md) | What each watch app actually sends to Health Connect |
| [`BACKLOG.md`](BACKLOG.md) | Active development backlog |
| [`FUTURE_WORK.md`](FUTURE_WORK.md) | Deferred features and the reasoning behind them |

---

## Team

| Member |
|---|
| Escasinas, Luezyl Dominic C. |
| Lao, Hilary Danne C. |
| Guimoc, Earl John G. |
| Estrada, Julianna Carmel |
| Estela, Gerard Grant M. |

**Adviser:** Erica Jean S. Abadinas

Developed for IT411 Capstone and Research 2, Cebu Institute of Technology – University, A.Y. 2026–2027.
