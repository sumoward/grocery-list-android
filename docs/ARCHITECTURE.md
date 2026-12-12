# Architecture — Grocery List (Android)

Grocery List uses an offline-first MVVM architecture built with Kotlin, Jetpack Compose, Room, and WorkManager, keeping pure business rules in `domain/` free of Android framework dependencies.

## System Flow

```mermaid
flowchart TD
    UI["Jetpack Compose UI (GroceryApp.kt)"] -->|User actions| VM["GroceryViewModel"]
    VM -->|Read / Write| REPO["GroceryRepository"]
    REPO --> DAO["Room GroceryDao"]
    DAO --> DB["SQLite (GroceryDatabase)"]
    VM --> DOM["Pure Domain Logic (Categories, ListSections, Recurrence, ShareFormatter, Staples, Stores)"]
    WM["WorkManager (RecurrenceWorker, 12h)"] --> REPO
    SHARE["WhatsApp / Android ACTION_SEND"] --> MAIN["MainActivity"]
    MAIN --> VM
```

## Module Layout (`com.sumoward.grocerylist`)

| Path | Responsibility |
| --- | --- |
| `GroceryApplication.kt`, `MainActivity.kt` | App setup, `singleTop` activity, and `ACTION_SEND` (`text/plain`) import parsing |
| `data/` (`Entities`, `GroceryDao`, `GroceryDatabase`, `GroceryRepository`) | Local Room SQLite storage (`room-ktx 2.6.1`) behind a repository boundary ready for optional future sync |
| `domain/` (`Categories`, `ListSections`, `Recurrence`, `ShareFormatter`, `Staples`, `Stores`) | Pure Kotlin aisle sorting, recurrence windows, staple suggestions, WhatsApp formatting/parsing, and Irish supermarket deep links |
| `ui/` (`GroceryApp`, `GroceryViewModel`, `Sharing`) | Material 3 Compose UI, state holder, and Android share-sheet integration |
| `work/RecurrenceWorker.kt` | Periodic background check (every 12 hours) to re-add overdue repeating items |
| `app/src/test/.../domain/` | Fast JVM unit tests (`CategoriesTest`, `ListSectionsTest`, `RecurrenceTest`, `ShareFormatterTest`) |

## Build & Verification

- SDK: `compileSdk = 35`, `targetSdk = 35`, `minSdk = 26`, JDK 17
- Local & CI check: `./gradlew testDebugUnitTest assembleDebug lint`
