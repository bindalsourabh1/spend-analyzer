# Spend Analyzer

A privacy-first Android app that reads **transactional SMS** on your phone and turns them into a monthly spending dashboard — spent vs received, categorized transactions, and insights — **entirely on-device**.

## What it does

- Parses bank / UPI debit & credit SMS into transactions
- Shows **Spent** and **Received** totals for the selected month
- Categorizes spends (Groceries, Food & Drinks, Shopping, Travel, Bills, and more)
- **Insights** tab with a category breakdown chart
- Filter the transaction list by category
- Rescan SMS or wipe all stored data anytime

## Privacy

- Only permission: `READ_SMS`
- **No internet permission** — the app cannot send data off the device
- Transactions are stored locally (Room DB); you can delete them from the app

## Screenshots

_Screenshots coming soon._

## Tech stack

- Kotlin + Jetpack Compose (Material 3)
- Room for local storage
- SMS inbox parsing + deduplication for duplicate bank/merchant messages
- minSdk 24 · targetSdk 37

## Build & run

Requirements: Android Studio (or JDK 17+) and an Android SDK.

```bash
./gradlew assembleDebug
./gradlew installDebug   # with a device/emulator connected
```

Unit tests:

```bash
./gradlew :app:testDebugUnitTest
```

## Project layout

| Path | Purpose |
|------|---------|
| `app/src/main/java/.../MainActivity.kt` | Entry + SMS permission gate |
| `.../ui/DashboardScreen.kt` | Monthly summary & transaction list |
| `.../ui/InsightsScreen.kt` | Category insights chart |
| `.../data/sms/` | SMS reading, parsing, categories, dedupe |
| `.../data/local/` | Room database |

## License

Personal / educational use for now. Add a license if you open-source this publicly.
