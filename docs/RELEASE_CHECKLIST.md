# Release Checklist - Bookly Final (v1.1.0)

This checklist covers 15 critical items to ensure the quality and stability of the production release.

## 🔑 Installation & Auth
- [ ] 1. Fresh install from APK/AAB works without issues.
- [ ] 2. User can register a new account with valid email/password.
- [ ] 3. Login works for existing users.
- [ ] 4. Password change requires old password and validates new one.
- [ ] 5. Session persists after app restart (Auto-login).

## 📚 Main Flow & Realtime
- [ ] 6. Search returns results for various queries (books, authors).
- [ ] 7. Infinite scrolling loads more books as user scrolls down.
- [ ] 8. Clicking a book opens correct details.
- [ ] 9. Similar books лента shows relevant recommendations.
- [ ] 10. Reviews added by one user appear instantly for others (Realtime feature).

## ✈️ Offline Mode & Error Handling
- [ ] 11. "My Library" displays books correctly without internet connection.
- [ ] 12. Reading status can be changed offline (local cache update).
- [ ] 13. App shows "No Internet" screen/indicator instead of crashing.
- [ ] 14. Network retry mechanism kicks in during transient connection drops.
- [ ] 15. Empty search results show a user-friendly "No books found" message.

## 🛠 Stability & Perf
- [ ] 16. No verbose debug logs visible in logcat (Release build).
- [ ] 17. Database indexing improves search responsiveness in library.
