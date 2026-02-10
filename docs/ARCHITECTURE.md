# Architecture Documentation - Bookly

## Overview
Bookly is built using **Clean Architecture** and **MVVM (Model-View-ViewModel)** pattern. This ensures separation of concerns, testability, and maintainability.

## Layers

### 1. UI Layer (Presentation)
- **Framework:** Jetpack Compose.
- **Components:** Composables, ViewModels, StateFlow.
- **Responsibility:** Observes the state from ViewModels and renders the UI. It handles user interactions and delegates them to ViewModels.

### 2. Domain Layer (Business Logic)
- **Components:** Entities, Repository Interfaces.
- **Responsibility:** Contains the pure business logic and models of the application. It is independent of any external libraries or Android frameworks.

### 3. Data Layer
- **Components:** Repository Implementations, Mappers, Remote (Retrofit/Firebase), Local (Room).
- **Responsibility:** Manages data sourcing. It orchestrates between network and local cache.
- **Offline Strategy:** Implements a cache-first approach. All remote data is persisted locally in Room.

## Data Flow Diagram
```mermaid
graph TD
    UI[Jetpack Compose UI] --> VM[ViewModel]
    VM --> RepoInt[Repository Interface]
    RepoInt --> RepoImpl[Repository Implementation]
    RepoImpl --> Remote[Retrofit / Firebase]
    RepoImpl --> Local[Room Database]
```

## Concurrency
- **Kotlin Coroutines:** Used for all asynchronous operations (API calls, DB transactions).
- **Flow/StateFlow:** Used for reactive data streams from Data layer to UI.
