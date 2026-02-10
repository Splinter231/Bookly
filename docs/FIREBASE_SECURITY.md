# Firebase Security Rules Assumptions

## Authentication
All data access in Bookly requires a valid Firebase Authentication token.

## Realtime Database Rules
The application assumes the following security structure:

```json
{
  "rules": {
    "reviews": {
      ".read": "auth != null",
      ".write": "auth != null",
      "indexOn": ["bookId"]
    },
    "user_statuses": {
      "$userId": {
        // Only the owner can read or write their library statuses
        ".read": "$userId === auth.uid",
        ".write": "$userId === auth.uid"
      }
    }
  }
}
```

## Security Strategy
1. **User Scoping:** Every status and library item is nested under the user's unique ID (`uid`). This prevents users from accessing or modifying each other's data.
2. **Public Reviews:** Reviews are readable by all authenticated users to foster a community experience, but can only be written by authenticated users.
3. **Data Sanitization:** The application validates and trims all inputs on the client-side before sending them to Firebase.
