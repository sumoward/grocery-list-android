# Changelog

All notable changes to **Grocery List (Android)** are documented in this file.

## [Unreleased]

### Added
- Project documentation: `docs/ARCHITECTURE.md` (with Mermaid system diagram), `PRIVACY.md`, `CHANGELOG.md`, and a 5-page [GitHub Wiki](https://github.com/sumoward/grocery-list-android/wiki).
- Repository metadata topics and MIT `LICENSE`.

## [0.2.0]

### Added
- Aisle auto-sorting shopping list with basket check-off and purchase history.
- Repeating items checked on launch and every 12 hours via `WorkManager`.
- "Forgetting?" staples checklist and "Probably running low" suggestions.
- Two-way WhatsApp list sharing and parsing via `ACTION_SEND`.
- Deep links to Tesco, Dunnes Stores, SuperValu, and Lidl.
- GitHub Actions CI workflow (`Android checks`) running JVM unit tests, debug APK build, and Android lint.
