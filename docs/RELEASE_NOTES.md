# Release Notes - Bookly v1.1.0 (Final)

This release focuses on quality, stability, and preparing the application for a production environment. It builds upon the Endterm project by hardening existing features and adding several key improvements.

## ✨ What's New

- **Release Configuration:** The project now has separate build configurations for `debug` and `release`. Release builds include code shrinking (R8) and have all logging disabled to improve performance and security.
- **Automatic Retries:** Implemented an exponential backoff retry mechanism for all network requests. The app will automatically retry failed requests up to 3 times, improving reliability on unstable connections.
- **Performance Boost:** Added database indexing to the `books` table on `title` and `authors` fields, significantly speeding up local search operations.
- **Input Validation:** All user input fields (login, registration, password change) now have robust validation to prevent invalid data from being processed.

## 🛠 Bug Fixes

- **Offline Library Crash:** Fixed a critical bug where the "My Library" screen would be empty or crash if opened offline. The app now correctly caches and retrieves library statuses from the local Room database.
- **Inaccurate Recommendations:** Overhauled the recommendation engine to use a combination of title keywords and categories, resulting in much more relevant suggestions.
- **Database Schema Integrity:** Resolved a `Room` crash that occurred after schema changes by implementing a `fallbackToDestructiveMigration` strategy.

## 📋 Known Limitations

- **Single API Source:** The app currently relies exclusively on the Google Books API. An outage of this API would impact search and detail-fetching functionality.
- **No Real-time Sync for Book Details:** While user statuses and reviews are real-time, changes to book metadata (e.g., description updated by the publisher) are not automatically synced.
