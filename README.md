# TadaApp - Ride-Booking Android Application

TadaApp is a production-ready Android application demonstrating modern mobile engineering practices, Clean Architecture, and a unidirectional data flow (MVI) using Jetpack Compose.

## 🚀 Features

- **Interactive Map**: Built with Google Maps Compose for intuitive pickup location selection.
- **Real-time Air Quality (AQI)**: Live data fetched from the World Air Quality Index (WAQI) API based on the map center, with a 500ms debounce to optimize network traffic.
- **Smart Geocoding**: Automatic reverse geocoding via BigDataCloud API to provide readable addresses for selected locations.
- **Dynamic Pricing**: Instant fare estimation based on the distance between pickup and dropoff points.
- **Booking Management**: Create bookings with a simulated `POST /books` API and view history via `GET /books`.
- **Offline Support/Mock Mode**: Toggleable mock mode for development without active API keys.

## 🏗️ Architecture

The project follows **Clean Architecture** principles across four distinct layers to ensure testability, scalability, and maintainability.

### 1. Infrastructure Layer
- Handles low-level networking and framework configurations.
- Contains Retrofit services, OkHttp clients, and API definitions.

### 2. Data Layer
- Implementation details of the repositories.
- Handles data mapping (DTO to Domain models) and coordinates between remote and mock data sources.

### 3. Domain Layer
- **Core Business Logic**: Contains pure Kotlin models, repository interfaces, and Use Cases.
- This layer has zero dependencies on Android frameworks or external libraries.

### 4. Presentation Layer (MVI / Store Pattern)
- **Unidirectional Data Flow**: Views dispatch `Actions`, the `Store` (ViewModel) processes them, and the `State` is updated reactively.
- **Jetpack Compose**: Modern declarative UI that renders based on the emitted state.

## 🛠️ Tech Stack

- **Language**: Kotlin 2.1
- **UI Framework**: Jetpack Compose
- **Dependency Injection**: Hilt (Dagger)
- **Networking**: Retrofit 2.11 + OkHttp
- **Asynchrony**: Kotlin Coroutines & Flow
- **Maps**: Google Maps SDK for Android (Compose)
- **Architecture**: MVI / Clean Architecture

## 🔑 Setup & API Keys

The app requires API keys for Google Maps and WAQI.

1.  Create a `local.properties` file in the root directory.
2.  Add your keys as follows:
    ```properties
    MAPS_API_KEY=your_google_maps_key
    AQI_API_KEY=your_waqi_api_key
    ```
3.  For detailed setup instructions, see [API_KEYS_SETUP.md](./API_KEYS_SETUP.md).

## 🔨 How to Build

To build the project, run:
```bash
./gradlew assembleDebug
```

## 🧪 Testing

The project is structured for easy unit testing of Use Cases and ViewModels using MockK and Kotest.

```bash
./gradlew test
```

## 📜 Requirements Compliance

- **Security**: No API keys are hardcoded in the source.
- **DI**: 100% constructor injection.
- **Performance**: Network calls are debounced to handle frequent map movements.
- **Reliability**: Structured error handling and UI state management.
