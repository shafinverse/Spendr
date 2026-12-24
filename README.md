# Spendr: Daily Khoroch Tracker

Native Android (Kotlin + Jetpack Compose + Room). Offline, no login.

## Build
- Android Studio: open this folder, let Gradle sync, Run.
- GitHub: push to `main`, then download the APK from Actions > Build APK > Artifacts.

## Done in this step
- Project setup (minSdk 24, targetSdk 35)
- Light / Dark / System theme + 8 accent colors
- Bangla / English (Settings > Language)
- Room database: transactions, categories (seeded), budgets
- Screens: Home (today/week/month), Add, History (delete), Reports (category list), Settings

## Next
- Monthly limit + notification, charts, backup/restore, edit transaction, date picker
