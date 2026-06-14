# Implementation Plan: TadaApp Ride-Booking Application

## Overview

This implementation plan breaks down the TadaApp ride-booking application into discrete, incremental tasks following Clean Architecture principles. The application is built with Jetpack Compose, Hilt dependency injection, and Retrofit networking. The implementation starts with foundational domain models and interfaces, progresses through mock data layer for rapid development, implements core business logic with property-based tests, builds the presentation layer, and finally integrates real API implementations.

## Tasks

- [x] 1. Set up project dependencies and configuration
  - Add Hilt, Retrofit, OkHttp, Kotest, MockK, Google Maps Compose, and Kotlin Coroutines dependencies to `app/build.gradle.kts`
  - Configure BuildConfig with `AQI_API_KEY` and `USE_MOCK_DATA` flags for debug and release builds
  - Enable buildConfig feature in gradle
  - Update `.gitignore` to exclude `local.properties` (API key security)
  - Create `local.properties` template documentation with placeholder for `AQI_API_KEY`
  - Add Google Maps API key configuration to `AndroidManifest.xml`
  - _Requirements: 7.1, 9.1, 9.2, 9.3, 9.5_

- [x] 2. Create domain layer foundation
  - [x] 2.1 Create domain models (pure Kotlin data classes)
    - Create `domain/model/Location.kt` with latitude and longitude properties
    - Create `domain/model/AqiData.kt` with value, location, and timestamp properties
    - Create `domain/model/PriceInfo.kt` with amount, currency, and distanceKm properties
    - Create `domain/model/Booking.kt` with id, pickupLocation, dropoffLocation, price, and timestamp properties
    - _Requirements: 6.1, 6.4_

  - [x] 2.2 Create repository interfaces
    - Create `domain/repository/BookingRepository.kt` interface with `createBooking()` and `getBookingHistory()` methods
    - Create `domain/repository/AqiRepository.kt` interface with `getAqiForLocation()` method
    - Ensure methods return `Result<T>` for error handling and `Flow<Result<List<T>>>` for reactive streams
    - _Requirements: 6.1, 6.3, 8.5_

- [x] 3. Implement domain layer use cases
  - [x] 3.1 Implement CalculateDistanceUseCase
    - Create `domain/usecase/CalculateDistanceUseCase.kt`
    - Implement Haversine formula for great-circle distance calculation
    - Accept two Location objects and return distance in kilometers (Double)
    - _Requirements: 3.1, 3.4, 6.5_

  - [ ]* 3.2 Write property test for distance calculation correctness
    - **Property 1: Distance Calculation Correctness**
    - **Validates: Requirements 3.1, 3.4**
    - Create `test/domain/property/DistanceCalculationPropertyTest.kt`
    - Use Kotest property testing with 100 iterations
    - Generate random valid GPS coordinates (latitude: -90 to 90, longitude: -180 to 180)
    - Assert: distance ≥ 0, symmetric (A→B = B→A), identity (A→A = 0), bounded (< 40,075 km)
    - Tag test with `Feature: tada-ride-booking-app, Property 1: Distance Calculation Correctness`

  - [x] 3.3 Implement CalculatePriceUseCase
    - Create `domain/usecase/CalculatePriceUseCase.kt`
    - Inject CalculateDistanceUseCase dependency
    - Implement pricing formula: basePrice (5.0) + (distanceKm * pricePerKm (2.5))
    - Return PriceInfo object with calculated amount, USD currency, and distance
    - _Requirements: 3.1, 3.4, 6.5_

  - [ ]* 3.4 Write property test for price calculation consistency
    - **Property 2: Price Calculation Consistency**
    - **Validates: Requirements 3.1, 3.4, 15.4**
    - Create `test/domain/property/PriceCalculationPropertyTest.kt`
    - Use Kotest property testing with 100 iterations
    - Generate random coordinate pairs where pickup ≠ dropoff
    - Assert: amount = 5.0 + (distanceKm * 2.5), amount ≥ 5.0, deterministic (same input → same output), currency = "USD"
    - Tag test with `Feature: tada-ride-booking-app, Property 2: Price Calculation Consistency`

  - [x] 3.5 Implement GetAqiForLocationUseCase
    - Create `domain/usecase/GetAqiForLocationUseCase.kt`
    - Inject AqiRepository dependency
    - Implement suspend function returning `Result<AqiData>`
    - _Requirements: 1.2, 1.3, 6.5_

  - [x] 3.6 Implement CreateBookingUseCase
    - Create `domain/usecase/CreateBookingUseCase.kt`
    - Inject BookingRepository dependency
    - Implement suspend function accepting pickup/dropoff locations and price, returning `Result<Booking>`
    - _Requirements: 4.1, 6.5_

  - [x] 3.7 Implement GetBookingHistoryUseCase
    - Create `domain/usecase/GetBookingHistoryUseCase.kt`
    - Inject BookingRepository dependency
    - Implement function returning `Flow<Result<List<Booking>>>`
    - _Requirements: 5.1, 6.5_

  - [ ]* 3.8 Write unit tests for all use cases
    - Create test files for each UseCase in `test/domain/usecase/`
    - Test CalculateDistanceUseCase with specific examples (same location, known distances)
    - Test CalculatePriceUseCase with mock CalculateDistanceUseCase
    - Test GetAqiForLocationUseCase with mock AqiRepository
    - Test CreateBookingUseCase with mock BookingRepository
    - Test GetBookingHistoryUseCase with mock BookingRepository
    - Use MockK for mocking dependencies

- [~] 4. Checkpoint - Verify domain layer
  - Ensure all use case tests pass, ask the user if questions arise.

- [ ] 5. Implement data layer with mock repositories
  - [~] 5.1 Create DTO models and mappers
    - Create `data/remote/dto/BookingRequestDto.kt` with snake_case JSON field names using @SerializedName
    - Create `data/remote/dto/BookingDto.kt` with snake_case JSON field names and toDomainModel() extension function
    - Create `data/mapper/DtoMapper.kt` if additional mapping logic is needed
    - _Requirements: 6.4, 8.2_

  - [~] 5.2 Create Retrofit API service interface
    - Create `data/remote/TadaApiService.kt` interface
    - Define POST /books endpoint for creating bookings accepting BookingRequestDto
    - Define GET /books endpoint for fetching booking history returning List<BookingDto>
    - Use Retrofit annotations (@POST, @GET, @Body)
    - _Requirements: 8.1, 8.2_

  - [~] 5.3 Implement MockBookingRepository
    - Create `data/repository/MockBookingRepository.kt` implementing BookingRepository
    - Use mutableList to store bookings in memory
    - Generate unique booking IDs using UUID.randomUUID()
    - Add delay(1000) to simulate network latency for createBooking
    - Add delay(500) to simulate network latency for getBookingHistory
    - Return bookings in reverse chronological order (newest first)
    - _Requirements: 7.2, 15.2, 15.5_

  - [ ]* 5.4 Write property test for booking history sort order
    - **Property 3: Booking History Sort Order**
    - **Validates: Requirements 5.6**
    - Create `test/domain/property/BookingSortPropertyTest.kt`
    - Use Kotest property testing with 100 iterations
    - Generate random booking lists with various timestamps
    - Assert: adjacent bookings satisfy booking[i].timestamp ≥ booking[i+1].timestamp, all bookings present
    - Tag test with `Feature: tada-ride-booking-app, Property 3: Booking History Sort Order`

  - [~] 5.5 Implement MockAqiRepository
    - Create `data/repository/MockAqiRepository.kt` implementing AqiRepository
    - Generate deterministic AQI based on coordinates: seed = (lat * 1000 + lon * 1000).toInt(), aqiValue = (seed % 150) + 20
    - Add delay(300) to simulate network latency
    - Return AqiData with calculated value, input location, and current timestamp
    - _Requirements: 7.2, 15.2, 15.3_

  - [ ]* 5.6 Write property test for dynamic mock data generation
    - **Property 5: Dynamic Mock Data Generation**
    - **Validates: Requirements 15.2, 15.3**
    - Create `test/domain/property/MockDataGenerationPropertyTest.kt`
    - Use Kotest property testing with 100 iterations
    - Generate distinct coordinate pairs (lat1, lon1) ≠ (lat2, lon2)
    - Assert: different coordinates produce different AQI values, same coordinates produce same AQI, AQI in range 20-170, returned location matches input
    - Tag test with `Feature: tada-ride-booking-app, Property 5: Dynamic Mock Data Generation`

  - [ ]* 5.7 Write unit tests for mock repositories
    - Create `test/data/repository/MockBookingRepositoryTest.kt`
    - Test booking creation adds to list and returns success
    - Test getBookingHistory returns bookings in reverse chronological order
    - Create `test/data/repository/MockAqiRepositoryTest.kt`
    - Test AQI generation produces deterministic values for same coordinates
    - Test AQI values differ for different coordinates

- [ ] 6. Implement dependency injection with Hilt
  - [~] 6.1 Create Application class with Hilt
    - Create `TadaApplication.kt` extending Application with @HiltAndroidApp annotation
    - Register in AndroidManifest.xml
    - _Requirements: 7.1, 7.3_

  - [~] 6.2 Create NetworkModule
    - Create `di/NetworkModule.kt` with @Module and @InstallIn(SingletonComponent::class)
    - Provide OkHttpClient with logging interceptor, 30s timeouts
    - Provide Retrofit with base URL, OkHttpClient, and GsonConverterFactory
    - Provide TadaApiService from Retrofit
    - Provide AQI API key from BuildConfig.AQI_API_KEY
    - _Requirements: 7.4, 8.1, 8.3, 8.6, 9.2, 9.4_

  - [~] 6.3 Create RepositoryModule
    - Create `di/RepositoryModule.kt` with @Module and @InstallIn(SingletonComponent::class)
    - Provide BookingRepository: return MockBookingRepository if BuildConfig.USE_MOCK_DATA, else BookingRepositoryImpl
    - Provide AqiRepository: return MockAqiRepository if BuildConfig.USE_MOCK_DATA, else AqiRepositoryImpl
    - _Requirements: 7.2, 7.5_

  - [~] 6.4 Create UseCaseModule
    - Create `di/UseCaseModule.kt` with @Module and @InstallIn(ViewModelComponent::class)
    - Provide GetAqiForLocationUseCase
    - Provide CalculateDistanceUseCase
    - Provide CalculatePriceUseCase
    - Provide CreateBookingUseCase
    - Provide GetBookingHistoryUseCase
    - _Requirements: 7.3, 7.4_

- [~] 7. Checkpoint - Verify dependency injection and mock implementations
  - Ensure all Hilt modules compile and dependencies resolve correctly, ask the user if questions arise.

- [ ] 8. Implement presentation layer - ViewModels and UI state
  - [~] 8.1 Create MapViewModel with UI state
    - Create `presentation/map/MapUiState.kt` data class with pickupLocation, dropoffLocation, currentAqi, calculatedPrice, isLoading, error, bookingSuccess fields
    - Create `presentation/map/MapViewModel.kt` with @HiltViewModel annotation
    - Inject GetAqiForLocationUseCase, CalculatePriceUseCase, CreateBookingUseCase
    - Expose StateFlow<MapUiState> for UI observation
    - Implement onMapCenterChanged(lat, lon) to fetch and update AQI
    - Implement onMapTap(lat, lon) to set pickup (first tap) or dropoff (second tap) and calculate price when both set
    - Implement onConfirmBooking() to create booking via UseCase and update state
    - Implement clearError() and resetBookingSuccess() helper functions
    - _Requirements: 6.2, 6.6, 10.1, 10.2, 10.3, 10.4_

  - [ ]* 8.2 Write unit tests for MapViewModel
    - Create `test/presentation/map/MapViewModelTest.kt`
    - Test initial state is idle with null locations
    - Test onMapCenterChanged updates AQI and sets loading state
    - Test onMapTap sets pickup first, then dropoff, then calculates price
    - Test onConfirmBooking creates booking and updates state to success
    - Test error handling when UseCases return failures
    - Use MockK for mocking UseCases, Turbine for testing StateFlow

  - [~] 8.3 Create HistoryViewModel with UI state
    - Create `presentation/history/HistoryUiState.kt` data class with bookings list, isLoading, error fields
    - Create `presentation/history/HistoryViewModel.kt` with @HiltViewModel annotation
    - Inject GetBookingHistoryUseCase
    - Expose StateFlow<HistoryUiState> for UI observation
    - Implement loadBookingHistory() to fetch bookings via UseCase and update state
    - Implement retry() to reload history after errors
    - Call loadBookingHistory() in init block
    - _Requirements: 6.2, 6.6, 10.1, 10.2, 10.3, 10.4_

  - [ ]* 8.4 Write unit tests for HistoryViewModel
    - Create `test/presentation/history/HistoryViewModelTest.kt`
    - Test initial load fetches bookings and updates state
    - Test loading state is set during fetch
    - Test success state displays bookings
    - Test error state displays error message
    - Test retry() reloads bookings
    - Use MockK for mocking GetBookingHistoryUseCase, Turbine for testing StateFlow

- [ ] 9. Implement UI layer with Jetpack Compose
  - [~] 9.1 Create MapScreen composable
    - Create `presentation/map/MapScreen.kt`
    - Add GoogleMap composable with camera position state
    - Implement onMapClick to call onMapTap callback
    - Display AQI card overlay showing current AQI value
    - Display location markers for pickup (A) and dropoff (B) when set
    - Display price card when both locations are set
    - Add "Confirm Booking" button enabled only when both locations and price exist
    - Display loading overlay when isLoading is true
    - Display error dialog when error is not null with dismiss action
    - Display success dialog when bookingSuccess is true
    - Add FloatingActionButton to navigate to History screen
    - _Requirements: 1.1, 1.2, 1.5, 2.1, 2.2, 2.3, 2.4, 2.5, 3.2, 4.2, 4.3, 4.4, 10.1, 10.2, 10.3, 11.1, 11.2, 11.3_

  - [~] 9.2 Create HistoryScreen composable
    - Create `presentation/history/HistoryScreen.kt`
    - Use LazyColumn for displaying booking list
    - Create BookingCard composable showing pickup/dropoff locations, price, timestamp
    - Display loading indicator when isLoading is true
    - Display empty state message when bookings list is empty
    - Display error message with retry button when error is not null
    - Add TopAppBar with back navigation
    - _Requirements: 5.1, 5.2, 5.3, 5.4, 5.5, 10.1, 10.2, 10.3, 11.1, 11.2, 11.3_

  - [~] 9.3 Create navigation graph
    - Create `presentation/navigation/NavGraph.kt`
    - Define NavHost with "map" as start destination
    - Add composable("map") route with MapScreen and hiltViewModel()
    - Add composable("history") route with HistoryScreen and hiltViewModel()
    - Wire navigation actions (navigate to history, navigate back)
    - _Requirements: 12.1, 12.2, 12.3, 12.4, 12.5, 12.6_

  - [~] 9.4 Update MainActivity to use navigation
    - Update `MainActivity.kt` to use TadaNavGraph composable
    - Apply Material3 theme
    - Remove default template code
    - _Requirements: 11.1, 11.2, 12.1_

- [~] 10. Checkpoint - Test app with mock data
  - Ensure all tests pass, ask the user if questions arise.

- [ ] 11. Implement real data layer implementations
  - [~] 11.1 Implement BookingRepositoryImpl
    - Create `data/repository/BookingRepositoryImpl.kt` implementing BookingRepository
    - Inject TadaApiService
    - Implement createBooking() by calling apiService.createBooking() and mapping DTO to domain model
    - Implement getBookingHistory() by calling apiService.getBookings() and mapping DTOs to domain models
    - Wrap network calls in try-catch and return Result.success or Result.failure
    - _Requirements: 6.4, 8.1, 8.5, 8.6_

  - [~] 11.2 Implement AqiRepositoryImpl
    - Create `data/repository/AqiRepositoryImpl.kt` implementing AqiRepository
    - Inject AQI API key from Hilt
    - Implement getAqiForLocation() by calling external AQI API (e.g., AirVisual)
    - Use OkHttpClient to make HTTP request with API key
    - Parse JSON response and extract AQI value
    - Return AqiData with parsed value, input location, current timestamp
    - Wrap network calls in try-catch and return Result.success or Result.failure
    - _Requirements: 6.4, 8.1, 8.5, 8.6, 9.2, 9.4_

  - [ ]* 11.3 Write unit tests for real repository implementations
    - Create `test/data/repository/BookingRepositoryImplTest.kt`
    - Test createBooking maps DTO correctly and returns success
    - Test createBooking handles network errors and returns failure
    - Test getBookingHistory maps DTOs correctly
    - Create `test/data/repository/AqiRepositoryImplTest.kt`
    - Test getAqiForLocation parses response and returns AqiData
    - Test getAqiForLocation handles API errors
    - Use MockK to mock TadaApiService and OkHttpClient

- [ ] 12. Implement input validation
  - [~] 12.1 Add validation logic for Location inputs
    - Create `domain/validation/LocationValidator.kt`
    - Implement validateLocation(lat, lon) function
    - Check: -90 ≤ latitude ≤ 90 AND -180 ≤ longitude ≤ 180
    - Check: latitude and longitude are not NaN or Infinite
    - Return validation result with error message if invalid
    - _Requirements: 13.4_

  - [ ]* 12.2 Write property test for input validation coverage
    - **Property 4: Input Validation Coverage**
    - **Validates: Requirements 13.4**
    - Create `test/domain/property/InputValidationPropertyTest.kt`
    - Use Kotest property testing with 100 iterations
    - Generate valid and invalid GPS coordinates
    - Assert: valid coordinates are accepted, invalid coordinates are rejected with error message
    - Tag test with `Feature: tada-ride-booking-app, Property 4: Input Validation Coverage`

  - [~] 12.3 Integrate validation into MapViewModel
    - Update onMapTap to validate coordinates before setting pickup/dropoff
    - Display error message in UI state if validation fails
    - _Requirements: 13.4_

- [ ] 13. Add error handling and user feedback
  - [~] 13.1 Define user-facing error messages
    - Create `presentation/util/ErrorMessages.kt` with constants for network errors, server errors, validation errors
    - _Requirements: 10.3, 13.2_

  - [~] 13.2 Update ViewModels to use error messages
    - Update MapViewModel to use ErrorMessages for consistent error display
    - Update HistoryViewModel to use ErrorMessages for consistent error display
    - _Requirements: 10.3, 13.2_

  - [~] 13.3 Add retry logic to UI
    - Ensure HistoryScreen displays retry button on error (already in task 9.2)
    - Ensure MapScreen clears error on user action
    - _Requirements: 10.3, 13.2_

- [ ] 14. Optimize performance
  - [~] 14.1 Add debouncing for AQI fetching
    - Update MapViewModel.onMapCenterChanged to debounce rapid map movements (300-500ms)
    - Use Kotlin Flow debounce operator
    - _Requirements: 14.1, 14.5_

  - [~] 14.2 Ensure background thread execution
    - Verify all network operations use Dispatchers.IO
    - Verify all UseCase suspend functions are called from ViewModel coroutine scopes
    - Verify UI updates use Dispatchers.Main
    - _Requirements: 14.2, 14.3_

  - [~] 14.3 Optimize LazyColumn for booking history
    - Verify LazyColumn uses proper keys for items
    - Add contentType parameter if needed for optimization
    - _Requirements: 14.1_

- [ ] 15. Add Material Design 3 theming
  - [~] 15.1 Define custom theme colors and typography
    - Update `ui/theme/Color.kt` with Material3 color scheme
    - Update `ui/theme/Type.kt` with custom typography if needed
    - Update `ui/theme/Theme.kt` to use Material3 theme with custom colors
    - _Requirements: 11.2, 11.3, 11.4_

  - [~] 15.2 Apply theme to all composables
    - Ensure all screens use Material3 components (Button, Card, Text, TopAppBar, etc.)
    - Verify theme is applied in MainActivity
    - _Requirements: 11.2, 11.3, 11.4, 11.5_

- [ ] 16. Write integration tests
  - [ ]* 16.1 Write API integration tests
    - Create `androidTest/api/TadaApiServiceIntegrationTest.kt`
    - Use MockWebServer to simulate API responses
    - Test POST /books endpoint with valid request
    - Test GET /books endpoint returns booking list
    - Test error handling for 4xx and 5xx responses
    - _Requirements: 8.2, 8.6_

  - [ ]* 16.2 Write navigation integration tests
    - Create `androidTest/navigation/NavigationTest.kt`
    - Test navigation from MapScreen to HistoryScreen
    - Test back navigation from HistoryScreen to MapScreen
    - Test back button exits app from MapScreen
    - Use Navigation Testing library
    - _Requirements: 12.1, 12.2, 12.3, 12.4, 12.5, 12.6_

  - [ ]* 16.3 Write UI integration tests
    - Create `androidTest/ui/MapScreenTest.kt`
    - Test map tap sets pickup and dropoff locations
    - Test booking confirmation shows success dialog
    - Test error handling displays error dialog
    - Create `androidTest/ui/HistoryScreenTest.kt`
    - Test booking list displays correctly
    - Test empty state displays when no bookings
    - Test retry button reloads data
    - Use Compose Testing library
    - _Requirements: 13.1, 13.2_

- [~] 17. Final checkpoint and manual testing
  - Ensure all tests pass, ask the user if questions arise.

## Notes

- Tasks marked with `*` are optional testing tasks and can be skipped for faster MVP
- Each task references specific requirements for traceability
- Property-based tests validate universal correctness properties (5 properties total)
- Unit tests validate specific examples, edge cases, and integration points
- Mock implementations enable rapid development without backend dependencies
- Real implementations can be switched in via Hilt configuration (BuildConfig.USE_MOCK_DATA)
- All business logic resides in Domain layer (UseCases), not in ViewModels or UI
- Clean Architecture ensures testability and maintainability
- Checkpoints ensure incremental validation and allow for early user feedback

## Task Dependency Graph

```json
{
  "waves": [
    {
      "id": 0,
      "tasks": ["1.1", "2.1", "2.2"]
    },
    {
      "id": 1,
      "tasks": ["3.1", "3.5", "3.6", "3.7"]
    },
    {
      "id": 2,
      "tasks": ["3.2", "3.3"]
    },
    {
      "id": 3,
      "tasks": ["3.4", "3.8"]
    },
    {
      "id": 4,
      "tasks": ["5.1", "5.2"]
    },
    {
      "id": 5,
      "tasks": ["5.3", "5.5"]
    },
    {
      "id": 6,
      "tasks": ["5.4", "5.6", "5.7"]
    },
    {
      "id": 7,
      "tasks": ["6.1", "6.2"]
    },
    {
      "id": 8,
      "tasks": ["6.3", "6.4"]
    },
    {
      "id": 9,
      "tasks": ["8.1"]
    },
    {
      "id": 10,
      "tasks": ["8.2", "8.3"]
    },
    {
      "id": 11,
      "tasks": ["8.4", "9.1", "9.2"]
    },
    {
      "id": 12,
      "tasks": ["9.3"]
    },
    {
      "id": 13,
      "tasks": ["9.4"]
    },
    {
      "id": 14,
      "tasks": ["11.1", "11.2"]
    },
    {
      "id": 15,
      "tasks": ["11.3", "12.1"]
    },
    {
      "id": 16,
      "tasks": ["12.2", "12.3"]
    },
    {
      "id": 17,
      "tasks": ["13.1"]
    },
    {
      "id": 18,
      "tasks": ["13.2", "13.3"]
    },
    {
      "id": 19,
      "tasks": ["14.1", "14.2", "14.3"]
    },
    {
      "id": 20,
      "tasks": ["15.1"]
    },
    {
      "id": 21,
      "tasks": ["15.2"]
    },
    {
      "id": 22,
      "tasks": ["16.1", "16.2", "16.3"]
    }
  ]
}
```
