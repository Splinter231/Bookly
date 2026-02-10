# Bookly - Your Personal Book Companion

Bookly is a modern Android application built with Kotlin and Jetpack Compose. It allows users to discover books via the Google Books API, manage a personal digital library, track reading progress, and share real-time reviews.

## 🌟 Key Features (Hard Mode)

- **📚 Smart Search:** Full-text search across Google Books with a debounce effect (requests are sent 500ms after typing stops) and infinite scrolling for seamless browsing.
- **👤 Personal Profile:** Secure account management featuring a password change functionality that requires re-authentication for enhanced security.
- **📈 Progress Tracking:** Users can categorize books with statuses (Want to Read, Reading, Completed) and update their reading progress by page count.
- **⭐ Real-time Reviews & Ratings:** Integrated with Firebase Realtime Database to instantly reflect new reviews and average rating updates without screen refreshes.
- **🧠 Intelligent Recommendation System:** A "Similar Books" feed on the details screen, powered by smart queries combining book title keywords and categories.
- **✈️ Offline-First Experience:** Fully functional offline mode. Books and library statuses are cached using a Room database, ensuring access even without an internet connection.
- **✨ Advanced UX:** Utilizes Lottie for smooth, high-quality loading animations instead of standard progress bars.

## 🏗 Architecture & Tech Stack

The project follows **Clean Architecture** principles and the **MVVM** design pattern.

- **UI Layer (Jetpack Compose):** Handles the presentation logic. Screens (`Composables`) observe `StateFlow` from `ViewModels` for reactive updates.
- **Domain Layer (Pure Kotlin):** Contains business logic, core entities (`Book`, `Review`), and repository interfaces. This layer is independent of any Android frameworks.
- **Data Layer (Kotlin, Room, Retrofit, Firebase):** Implements repositories. It manages data sourcing logic, deciding between network fetches (Retrofit/Firebase) and local cache (Room).

### 🚀 Technologies Used:
- **Language:** Kotlin
- **UI:** Jetpack Compose
- **Concurrency:** Coroutines & StateFlow
- **Navigation:** Navigation Compose
- **Dependency Injection:** Hilt
- **Networking:** Retrofit & OkHttp
- **Local Persistence:** Room Database
- **Cloud Backend:** Firebase Authentication & Realtime Database
- **Image Loading:** Coil
- **Animations:** Lottie

## 💾 Offline-First & Sync Strategy

1.  **Status Caching:** Book statuses (`UserBookStatus`) are the "source of truth" in offline mode. They are cached in Room to ensure the library is always accessible.
2.  **Dual Data Sourcing:** The repository first emits data from the local database for instant UI response, then fetches updates from Firebase if a connection is available.
3.  **Conflict Resolution:** Employs `OnConflictStrategy.REPLACE`. Remote updates from Firebase overwrite local data to maintain cross-device synchronization.
4.  **Database Versioning:** Uses `fallbackToDestructiveMigration()` for simplified schema updates during development.

## 🧪 Testing

The project includes Unit Tests for critical business logic:
- `AuthRepositoryTest`: Validates user session and authentication logic.
- `BookMappersTest`: Ensures accurate data transformation between Data and Domain layers.
- `BookApiMappingTest`: Verifies DTO mapping from external APIs into domain entities.

## 🛠 Setup & Installation

1.  **Clone the Repository:**
    ```bash
    git clone https://github.com/Splinter231/bookly.git
    ```
2.  **Firebase Configuration:**
    - Create a project in the [Firebase Console](https://console.firebase.com/).
    - Enable **Authentication** (Email/Password) and **Realtime Database**.
    - Download `google-services.json` and place it in the `app/` directory.
    - Set Realtime Database rules:
      ```json
      {
        "rules": {
          ".read": "auth != null",
          ".write": "auth != null"
        }
      }
      ```
3.  **Build and Run** using Android Studio.
