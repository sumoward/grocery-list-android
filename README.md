# Grocery List (Android)

[![Android checks](https://github.com/sumoward/grocery-list-android/actions/workflows/android.yml/badge.svg)](https://github.com/sumoward/grocery-list-android/actions/workflows/android.yml)
[![License: MIT](https://img.shields.io/badge/License-MIT-1f7a4c.svg)](LICENSE)
[![Kotlin + Compose](https://img.shields.io/badge/Android-Kotlin%20%2B%20Compose-7f52ff.svg)](build.gradle.kts)
[![Wiki](https://img.shields.io/badge/Docs-Wiki-2b6777.svg)](https://github.com/sumoward/grocery-list-android/wiki)
[![Learning Lab](https://img.shields.io/badge/Lab-sumoward.github.io-1f7a4c.svg)](https://sumoward.github.io)

A shared family grocery list for Android, built with Kotlin + Jetpack Compose.

## Features

- **Shopping list**: add items (auto-sorted into supermarket aisles), tick them into the basket, then tap **Done shopping** to record what you bought.
- **Repeating items**: set an item to repeat weekly, fortnightly, every 4 weeks or every N days. It goes back on the list automatically once that time has passed since you last bought it (checked when the app opens and every 12 hours in the background).
- **Forgetting?**: a checklist of household staples to run through before you go, plus **Probably running low** suggestions based on how often you usually buy things.
- **WhatsApp**: the share button sends the list, formatted for WhatsApp, to a chat or group. Lists shared *to* the app (e.g. a message your partner sent on WhatsApp → Share → Grocery List) are parsed and added.
- **Irish supermarkets**: each item's menu links straight to a search on Tesco, Dunnes Stores, SuperValu or Lidl. None of them offer a public product/price API, so these are deep links rather than an integration.

## Build

Requires JDK 17 and the Android SDK (platform 35).

```sh
./gradlew testDebugUnitTest assembleDebug
adb install -r app/build/outputs/apk/debug/app-debug.apk
```

## Documentation

- **[GitHub Wiki](https://github.com/sumoward/grocery-list-android/wiki)** — Setup guide, architecture overview, and usage FAQ
- **[Architecture](docs/ARCHITECTURE.md)** — Module breakdown and Mermaid data-flow diagram
- **[Privacy Policy](PRIVACY.md)** — Local-first storage and permissions summary
- **[Changelog](CHANGELOG.md)** — Version history and documentation updates

## Roadmap

- Real-time sync between phones (Firebase Firestore) behind `GroceryRepository`.
- Reminder notifications when repeating items are added.
