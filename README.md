# Notification Silence Android

Android utility app to block notifications by app, category, and schedule.

## Highlights
- Kotlin + Jetpack Compose + Material 3
- Room persistence (blocked apps, schedules, logs)
- NotificationListenerService-based blocking engine
- Premium model:
  - One-time purchase via Google Play Billing
  - Temporary premium unlock via rewarded ads
- AdMob integration (banner + rewarded)

## Core Features
- App-level notification blocking
- Category-level blocking (premium)
- Multiple schedules (premium)
- Block logs and stats dashboard (premium)

## Tech Stack
- Kotlin
- Jetpack Compose
- Room
- DataStore
- Coroutines / Flow
- Google Play Billing
- Google AdMob

## Run locally
1. Open project in Android Studio
2. Set your Android SDK path in local.properties
3. Sync Gradle
4. Run on a physical Android device

## Notes
- The app requires Notification Access permission from Android Settings.
- This repository excludes local signing files and local environment config.
