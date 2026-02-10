# QA Log & Bug Tracking - Bookly

This document logs the issues found during internal testing and their resolutions.

| Issue ID | Screen/Component | Description | Severity | Status | Fix Description |
|---|---|---|---|---|---|
| QA-001 | My Library | Screen empty when offline even if books were cached. | High | Fixed | Statuses were not being cached locally. Added `UserBookStatusEntity` and Room DAO to cache library IDs. |
| QA-002 | Search | App crashes when Room schema is updated without version bump. | Medium | Fixed | Implemented `fallbackToDestructiveMigration` and bumped DB version to 5. |
| QA-003 | Profile | No validation for password length during change. | Low | Fixed | Added `InputValidator` with a minimum 6-character rule for new passwords. |
| QA-004 | Book Details | Recommendations showing unrelated books. | Medium | Fixed | Improved search query by combining title keywords and specific subject filters. |
| QA-005 | Global | Verbose debug logs visible in production builds. | Medium | Fixed | Implemented `AppLogger` utility that automatically disables all logs in `release` builds. |
| QA-006 | Networking | Requests fail permanently on transient connection drops. | High | Fixed | Integrated a retry mechanism with exponential backoff for all API calls. |
| QA-007 | Search List | App crashes during infinite scroll or search refresh. | Critical | Fixed | Google Books API returned duplicate IDs. Added distinct ID filtering in SearchViewModel to prevent LazyColumn key collisions. |
