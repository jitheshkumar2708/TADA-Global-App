# Design Document: TadaApp Ride-Booking Application

## Overview

TadaApp is an Android ride-booking application built with Jetpack Compose and Material Design 3, following Clean Architecture principles. The application provides an interactive map interface for selecting pickup and drop-off locations, displays real-time Air Quality Index (AQI) data, calculates dynamic pricing based on route parameters, and maintains a history of past bookings.

### Key Design Principles

- **Clean Architecture**: Strict separation of concerns across Presentation, Domain, and Data layers
- **Dependency Inversion**: High-level modules depend on abstractions, not concrete implementations
- **Single Responsibility**: Each component has one well-defined purpose
- **Testability**: All business logic is unit-testable through dependency injection
- **Scalability**: Easy to extend with new features or swap implementations

### Technology Stack

- **UI Framework**: Jetpack Compose with Material Design 3
- **Dependency Injection**: Hilt (Dagger)
- **Networking**: Retrofit with Kotlin Coroutines
- **Reactive Streams**: Kotlin Flow
- **Architecture**: MVVM with Clean Architecture layers
- **Maps**: Google Maps SDK for Android (or compatible map library)
- **Language**: Kotlin with coroutines and Flow

## Architecture

### Layer Structure

The application follows Clean Architecture with three distinct layers:

```
┌─────────────────────────────────────────────────────────┐
│                  PRESENTATION LAYER                      │
│  ┌──────────────┐  ┌──────────────┐  ┌──────────────┐  │
│  │ MainActivity │  │   MapScreen  │  │ HistoryScreen│  │
│  │  (Compose)   │  │  (Compose)   │  │  (Compose)   │  │
│  └──────┬───────┘  └──────┬───────┘  └──────┬───────┘  │
│         │                  │                  │           │
│  ┌──────▼──────────────────▼──────────────────▼───────┐ │
│  │              ViewModels (State Management)          │ │
│  │    MapViewModel           HistoryViewModel          │ │
│  └──────────────────────┬──────────────────────────────┘ │
└─────────────────────────┼───────────────────────────────┘
                          │
┌─────────────────────────▼───────────────────────────────┐
│                    DOMAIN LAYER                          │
│  ┌────────────────────────────────────────────────────┐ │
│  │                 Use Cases                           │ │
│  │  • GetAqiForLocationUseCase                        │ │
│  │  • CalculatePriceUseCase                           │ │
│  │  • CreateBookingUseCase                            │ │
│  │  • GetBookingHistoryUseCase                        │ │
│  │  • CalculateDistanceUseCase                        │ │
│  └────────────────────┬───────────────────────────────┘ │
│  ┌────────────────────▼───────────────────────────────┐ │
│  │           Domain Models (Entities)                  │ │
│  │  • Booking                                          │ │
│  │  • Location                                         │ │
│  │  • AqiData                                          │ │
│  │  • PriceInfo                                        │ │
│  └────────────────────┬───────────────────────────────┘ │
│  ┌────────────────────▼───────────────────────────────┐ │
│  │         Repository Interfaces                       │ │
│  │  • BookingRepository                                │ │
│  │  • AqiRepository                                    │ │
│  └────────────────────┬───────────────────────────────┘ │
└─────────────────────────┼───────────────────────────────┘
                          │
┌─────────────────────────▼───────────────────────────────┐
│                     DATA LAYER                           │
│  ┌────────────────────────────────────────────────────┐ │
│  │        Repository Implementations                   │ │
│  │  • BookingRepositoryImpl (Real/Mock)               │ │
│  │  • AqiRepositoryImpl (Real/Mock)                   │ │
│  └────────────────────┬───────────────────────────────┘ │
│  ┌────────────────────▼───────────────────────────────┐ │
│  │              Data Sources                           │ │
│  │  • RemoteDataSource (Retrofit API)                 │ │
│  │  • MockDataSource (Development/Testing)            │ │
│  └────────────────────┬───────────────────────────────┘ │
│  ┌────────────────────▼───────────────────────────────┐ │
│  │              API Service                            │ │
│  │  • TadaApiService (Retrofit Interface)             │ │
│  └────────────────────────────────────────────────────┘ │
└─────────────────────────────────────────────────────────┘
```

### Dependency Flow

- **Presentation → Domain**: ViewModels invoke UseCases
- **Domain → Data**: UseCases call Repository interfaces
- **Data → Domain**: Repository implementations return Domain models
- **No reverse dependencies**: Data and Domain layers are independent of Presentation

### Module Organization

```
com.example.tadaapp/
├── presentation/
│   ├── map/
│   │   ├── MapScreen.kt
│   │   ├── MapViewModel.kt
│   │   └── MapUiState.kt
│   ├── history/
│   │   ├── HistoryScreen.kt
│   │   ├── HistoryViewModel.kt
│   │   └── HistoryUiState.kt
│   ├── navigation/
│   │   └── NavGraph.kt
│   └── MainActivity.kt
├── domain/
│   ├── model/
│   │   ├── Booking.kt
│   │   ├── Location.kt
│   │   ├── AqiData.kt
│   │   └── PriceInfo.kt
│   ├── repository/
│   │   ├── BookingRepository.kt
│   │   └── AqiRepository.kt
│   └── usecase/
│       ├── GetAqiForLocationUseCase.kt
│       ├── CalculatePriceUseCase.kt
│       ├── CreateBookingUseCase.kt
│       ├── GetBookingHistoryUseCase.kt
│       └── CalculateDistanceUseCase.kt
├── data/
│   ├── repository/
│   │   ├── BookingRepositoryImpl.kt
│   │   └── AqiRepositoryImpl.kt
│   ├── remote/
│   │   ├── TadaApiService.kt
│   │   ├── dto/
│   │   │   ├── BookingDto.kt
│   │   │   └── BookingRequestDto.kt
│   │   └── RemoteDataSource.kt
│   ├── mock/
│   │   └── MockDataSource.kt
│   └── mapper/
│       └── DtoMapper.kt
└── di/
    ├── AppModule.kt
    ├── NetworkModule.kt
    ├── RepositoryModule.kt
    └── UseCaseModule.kt
```

## Components and Interfaces

### Presentation Layer

#### MapViewModel

**Responsibility**: Manages Map Screen UI state and coordinates booking creation workflow.

**Dependencies**:
- `GetAqiForLocationUseCase`
- `CalculatePriceUseCase`
- `CreateBookingUseCase`

**State**:
```kotlin
data class MapUiState(
    val pickupLocation: Location? = null,
    val dropoffLocation: Location? = null,
    val currentAqi: AqiData? = null,
    val calculatedPrice: PriceInfo? = null,
    val isLoading: Boolean = false,
    val error: String? = null,
    val bookingSuccess: Boolean = false
)
```

**Key Functions**:
- `onMapCenterChanged(latitude: Double, longitude: Double)`: Updates AQI when map moves
- `onMapTap(latitude: Double, longitude: Double)`: Sets pickup or dropoff location
- `onConfirmBooking()`: Creates booking via UseCase
- `clearError()`: Resets error state
- `resetBookingSuccess()`: Resets success flag after user acknowledges

**Behavior**:
1. When map center changes, fetch new AQI data
2. When first tap occurs, set as pickup location
3. When second tap occurs, set as dropoff location and calculate price
4. When both locations set, enable booking button
5. When booking confirmed, show loading, then success or error

#### HistoryViewModel

**Responsibility**: Manages History Screen UI state and fetches booking history.

**Dependencies**:
- `GetBookingHistoryUseCase`

**State**:
```kotlin
data class HistoryUiState(
    val bookings: List<Booking> = emptyList(),
    val isLoading: Boolean = false,
    val error: String? = null
)
```

**Key Functions**:
- `loadBookingHistory()`: Fetches bookings from repository
- `retry()`: Retries failed fetch operation

**Behavior**:
1. On screen load, fetch booking history
2. Display loading indicator during fetch
3. On success, display bookings in reverse chronological order
4. On error, show error message with retry option
5. Show empty state if no bookings exist

#### MapScreen

**Composable UI**: Renders interactive map with location markers and booking controls.

**Components**:
- Google Map component (MapView or Compose Maps)
- AQI display card
- Location markers (pickup: A, dropoff: B)
- Price display
- Booking confirmation button
- Loading overlay
- Error dialog

**User Interactions**:
- Pan/zoom map → Update AQI
- Tap map → Set pickup/dropoff locations
- Tap booking button → Create booking
- Tap error dismiss → Clear error

#### HistoryScreen

**Composable UI**: Renders list of past bookings.

**Components**:
- LazyColumn for booking list
- Booking card items showing:
  - Pickup location (coordinates or address)
  - Dropoff location (coordinates or address)
  - Price
  - Timestamp
- Loading indicator
- Error message with retry button
- Empty state message

### Domain Layer

#### Domain Models

**Location**:
```kotlin
data class Location(
    val latitude: Double,
    val longitude: Double
)
```

**AqiData**:
```kotlin
data class AqiData(
    val value: Int,
    val location: Location,
    val timestamp: Long
)
```

**PriceInfo**:
```kotlin
data class PriceInfo(
    val amount: Double,
    val currency: String = "USD",
    val distanceKm: Double
)
```

**Booking**:
```kotlin
data class Booking(
    val id: String,
    val pickupLocation: Location,
    val dropoffLocation: Location,
    val price: PriceInfo,
    val timestamp: Long
)
```

#### Use Cases

**GetAqiForLocationUseCase**:
```kotlin
class GetAqiForLocationUseCase @Inject constructor(
    private val aqiRepository: AqiRepository
) {
    suspend operator fun invoke(location: Location): Result<AqiData>
}
```

**CalculateDistanceUseCase**:
```kotlin
class CalculateDistanceUseCase @Inject constructor() {
    operator fun invoke(from: Location, to: Location): Double {
        // Haversine formula implementation
        val earthRadiusKm = 6371.0
        val dLat = Math.toRadians(to.latitude - from.latitude)
        val dLon = Math.toRadians(to.longitude - from.longitude)
        
        val a = sin(dLat / 2) * sin(dLat / 2) +
                cos(Math.toRadians(from.latitude)) * 
                cos(Math.toRadians(to.latitude)) *
                sin(dLon / 2) * sin(dLon / 2)
        
        val c = 2 * atan2(sqrt(a), sqrt(1 - a))
        return earthRadiusKm * c
    }
}
```

**CalculatePriceUseCase**:
```kotlin
class CalculatePriceUseCase @Inject constructor(
    private val calculateDistanceUseCase: CalculateDistanceUseCase
) {
    operator fun invoke(from: Location, to: Location): PriceInfo {
        val distanceKm = calculateDistanceUseCase(from, to)
        
        // Dynamic pricing formula
        val basePrice = 5.0
        val pricePerKm = 2.5
        val amount = basePrice + (distanceKm * pricePerKm)
        
        return PriceInfo(
            amount = amount,
            currency = "USD",
            distanceKm = distanceKm
        )
    }
}
```

**CreateBookingUseCase**:
```kotlin
class CreateBookingUseCase @Inject constructor(
    private val bookingRepository: BookingRepository
) {
    suspend operator fun invoke(
        pickupLocation: Location,
        dropoffLocation: Location,
        price: PriceInfo
    ): Result<Booking>
}
```

**GetBookingHistoryUseCase**:
```kotlin
class GetBookingHistoryUseCase @Inject constructor(
    private val bookingRepository: BookingRepository
) {
    operator fun invoke(): Flow<Result<List<Booking>>>
}
```

#### Repository Interfaces

**BookingRepository**:
```kotlin
interface BookingRepository {
    suspend fun createBooking(
        pickupLocation: Location,
        dropoffLocation: Location,
        price: PriceInfo
    ): Result<Booking>
    
    fun getBookingHistory(): Flow<Result<List<Booking>>>
}
```

**AqiRepository**:
```kotlin
interface AqiRepository {
    suspend fun getAqiForLocation(location: Location): Result<AqiData>
}
```

### Data Layer

#### Repository Implementations

**BookingRepositoryImpl**:
```kotlin
class BookingRepositoryImpl @Inject constructor(
    private val apiService: TadaApiService
) : BookingRepository {
    
    override suspend fun createBooking(
        pickupLocation: Location,
        dropoffLocation: Location,
        price: PriceInfo
    ): Result<Booking> {
        return try {
            val request = BookingRequestDto(
                pickupLat = pickupLocation.latitude,
                pickupLng = pickupLocation.longitude,
                dropoffLat = dropoffLocation.latitude,
                dropoffLng = dropoffLocation.longitude,
                price = price.amount
            )
            val response = apiService.createBooking(request)
            Result.success(response.toDomainModel())
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    override fun getBookingHistory(): Flow<Result<List<Booking>>> = flow {
        try {
            val response = apiService.getBookings()
            emit(Result.success(response.map { it.toDomainModel() }))
        } catch (e: Exception) {
            emit(Result.failure(e))
        }
    }
}
```

**MockBookingRepository** (for development):
```kotlin
class MockBookingRepository @Inject constructor() : BookingRepository {
    
    private val bookings = mutableListOf<Booking>()
    
    override suspend fun createBooking(
        pickupLocation: Location,
        dropoffLocation: Location,
        price: PriceInfo
    ): Result<Booking> {
        delay(1000) // Simulate network delay
        
        val booking = Booking(
            id = UUID.randomUUID().toString(),
            pickupLocation = pickupLocation,
            dropoffLocation = dropoffLocation,
            price = price,
            timestamp = System.currentTimeMillis()
        )
        bookings.add(0, booking)
        return Result.success(booking)
    }
    
    override fun getBookingHistory(): Flow<Result<List<Booking>>> = flow {
        delay(500) // Simulate network delay
        emit(Result.success(bookings.toList()))
    }
}
```

**AqiRepositoryImpl**:
```kotlin
class AqiRepositoryImpl @Inject constructor(
    private val aqiApiKey: String
) : AqiRepository {
    
    override suspend fun getAqiForLocation(location: Location): Result<AqiData> {
        // Call AQI API (e.g., AirVisual, OpenAQ, etc.)
        return try {
            val client = OkHttpClient()
            val url = "https://api.airvisual.com/v2/nearest_city?" +
                      "lat=${location.latitude}&lon=${location.longitude}&key=$aqiApiKey"
            
            val request = Request.Builder().url(url).build()
            val response = client.newCall(request).execute()
            
            // Parse response and extract AQI
            val aqiValue = parseAqiFromResponse(response.body?.string())
            
            Result.success(AqiData(
                value = aqiValue,
                location = location,
                timestamp = System.currentTimeMillis()
            ))
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
```

**MockAqiRepository** (for development):
```kotlin
class MockAqiRepository @Inject constructor() : AqiRepository {
    
    override suspend fun getAqiForLocation(location: Location): Result<AqiData> {
        delay(300) // Simulate network delay
        
        // Generate dynamic AQI based on coordinates (not hardcoded)
        val seed = (location.latitude * 1000 + location.longitude * 1000).toInt()
        val aqiValue = (seed % 150) + 20 // Range: 20-170
        
        return Result.success(AqiData(
            value = aqiValue,
            location = location,
            timestamp = System.currentTimeMillis()
        ))
    }
}
```

#### API Service

**TadaApiService**:
```kotlin
interface TadaApiService {
    
    @POST("books")
    suspend fun createBooking(
        @Body request: BookingRequestDto
    ): BookingDto
    
    @GET("books")
    suspend fun getBookings(): List<BookingDto>
}
```

#### DTOs (Data Transfer Objects)

**BookingRequestDto**:
```kotlin
data class BookingRequestDto(
    @SerializedName("pickup_lat") val pickupLat: Double,
    @SerializedName("pickup_lng") val pickupLng: Double,
    @SerializedName("dropoff_lat") val dropoffLat: Double,
    @SerializedName("dropoff_lng") val dropoffLng: Double,
    @SerializedName("price") val price: Double
)
```

**BookingDto**:
```kotlin
data class BookingDto(
    @SerializedName("id") val id: String,
    @SerializedName("pickup_lat") val pickupLat: Double,
    @SerializedName("pickup_lng") val pickupLng: Double,
    @SerializedName("dropoff_lat") val dropoffLat: Double,
    @SerializedName("dropoff_lng") val dropoffLng: Double,
    @SerializedName("price") val price: Double,
    @SerializedName("timestamp") val timestamp: Long
)

fun BookingDto.toDomainModel() = Booking(
    id = id,
    pickupLocation = Location(pickupLat, pickupLng),
    dropoffLocation = Location(dropoffLat, dropoffLng),
    price = PriceInfo(price, "USD", 0.0),
    timestamp = timestamp
)
```

### Dependency Injection

#### NetworkModule

**Provides**: Retrofit, OkHttpClient, API Service

```kotlin
@Module
@InstallIn(SingletonComponent::class)
object NetworkModule {
    
    @Provides
    @Singleton
    fun provideOkHttpClient(): OkHttpClient {
        return OkHttpClient.Builder()
            .connectTimeout(30, TimeUnit.SECONDS)
            .readTimeout(30, TimeUnit.SECONDS)
            .addInterceptor(HttpLoggingInterceptor().apply {
                level = HttpLoggingInterceptor.Level.BODY
            })
            .build()
    }
    
    @Provides
    @Singleton
    fun provideRetrofit(okHttpClient: OkHttpClient): Retrofit {
        return Retrofit.Builder()
            .baseUrl("https://api.tadaapp.com/") // Replace with actual base URL
            .client(okHttpClient)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
    }
    
    @Provides
    @Singleton
    fun provideTadaApiService(retrofit: Retrofit): TadaApiService {
        return retrofit.create(TadaApiService::class.java)
    }
    
    @Provides
    @Singleton
    fun provideAqiApiKey(): String {
        // Read from BuildConfig or local.properties
        return BuildConfig.AQI_API_KEY
    }
}
```

#### RepositoryModule

**Provides**: Repository implementations (switch between Mock and Real)

```kotlin
@Module
@InstallIn(SingletonComponent::class)
object RepositoryModule {
    
    @Provides
    @Singleton
    fun provideBookingRepository(
        apiService: TadaApiService
    ): BookingRepository {
        // Switch between implementations
        return if (BuildConfig.USE_MOCK_DATA) {
            MockBookingRepository()
        } else {
            BookingRepositoryImpl(apiService)
        }
    }
    
    @Provides
    @Singleton
    fun provideAqiRepository(
        aqiApiKey: String
    ): AqiRepository {
        // Switch between implementations
        return if (BuildConfig.USE_MOCK_DATA) {
            MockAqiRepository()
        } else {
            AqiRepositoryImpl(aqiApiKey)
        }
    }
}
```

#### UseCaseModule

**Provides**: Use case instances

```kotlin
@Module
@InstallIn(ViewModelComponent::class)
object UseCaseModule {
    
    @Provides
    fun provideGetAqiForLocationUseCase(
        aqiRepository: AqiRepository
    ): GetAqiForLocationUseCase {
        return GetAqiForLocationUseCase(aqiRepository)
    }
    
    @Provides
    fun provideCalculateDistanceUseCase(): CalculateDistanceUseCase {
        return CalculateDistanceUseCase()
    }
    
    @Provides
    fun provideCalculatePriceUseCase(
        calculateDistanceUseCase: CalculateDistanceUseCase
    ): CalculatePriceUseCase {
        return CalculatePriceUseCase(calculateDistanceUseCase)
    }
    
    @Provides
    fun provideCreateBookingUseCase(
        bookingRepository: BookingRepository
    ): CreateBookingUseCase {
        return CreateBookingUseCase(bookingRepository)
    }
    
    @Provides
    fun provideGetBookingHistoryUseCase(
        bookingRepository: BookingRepository
    ): GetBookingHistoryUseCase {
        return GetBookingHistoryUseCase(bookingRepository)
    }
}
```

### Navigation

**NavGraph**:
```kotlin
@Composable
fun TadaNavGraph(
    navController: NavHostController = rememberNavController()
) {
    NavHost(
        navController = navController,
        startDestination = "map"
    ) {
        composable("map") {
            val viewModel: MapViewModel = hiltViewModel()
            MapScreen(
                uiState = viewModel.uiState.collectAsState().value,
                onMapCenterChanged = viewModel::onMapCenterChanged,
                onMapTap = viewModel::onMapTap,
                onConfirmBooking = viewModel::onConfirmBooking,
                onNavigateToHistory = { navController.navigate("history") },
                onClearError = viewModel::clearError
            )
        }
        
        composable("history") {
            val viewModel: HistoryViewModel = hiltViewModel()
            HistoryScreen(
                uiState = viewModel.uiState.collectAsState().value,
                onRetry = viewModel::retry,
                onNavigateBack = { navController.popBackStack() }
            )
        }
    }
}
```

## Data Models

### Domain Models (Pure Kotlin)

**Location**: Represents geographic coordinates
- `latitude: Double` - Latitude in decimal degrees (-90 to 90)
- `longitude: Double` - Longitude in decimal degrees (-180 to 180)

**AqiData**: Represents Air Quality Index information
- `value: Int` - AQI value (0-500 scale)
- `location: Location` - Geographic coordinates
- `timestamp: Long` - Unix timestamp in milliseconds

**PriceInfo**: Represents ride pricing information
- `amount: Double` - Price amount
- `currency: String` - Currency code (default: "USD")
- `distanceKm: Double` - Distance in kilometers

**Booking**: Represents a ride booking
- `id: String` - Unique booking identifier
- `pickupLocation: Location` - Starting point
- `dropoffLocation: Location` - Destination point
- `price: PriceInfo` - Pricing information
- `timestamp: Long` - Booking creation time (Unix milliseconds)

### DTO Models (Network)

**BookingRequestDto**: Request payload for creating bookings
- Uses snake_case JSON field names
- Flattened structure for API compatibility

**BookingDto**: Response payload for booking data
- Maps to Domain Booking via extension function
- Includes all fields from request plus id and timestamp

## Algorithms

### Distance Calculation (Haversine Formula)

**Purpose**: Calculate great-circle distance between two GPS coordinates.

**Formula**:
```
a = sin²(Δlat/2) + cos(lat1) * cos(lat2) * sin²(Δlon/2)
c = 2 * atan2(√a, √(1-a))
distance = R * c
```

Where:
- R = Earth's radius (6371 km)
- Δlat = lat2 - lat1 (in radians)
- Δlon = lon2 - lon1 (in radians)

**Implementation Location**: `CalculateDistanceUseCase`

**Input**: Two `Location` objects
**Output**: Distance in kilometers (Double)

**Example**:
- From: (37.7749, -122.4194) San Francisco
- To: (34.0522, -118.2437) Los Angeles
- Distance: ~559 km

### Dynamic Pricing

**Purpose**: Calculate ride price based on distance.

**Formula**:
```
price = basePrice + (distanceKm * pricePerKm)
```

**Parameters**:
- `basePrice = 5.0` USD (minimum fare)
- `pricePerKm = 2.5` USD per kilometer

**Implementation Location**: `CalculatePriceUseCase`

**Input**: 
- `from: Location` - Pickup location
- `to: Location` - Dropoff location

**Output**: `PriceInfo` object with amount, currency, and distance

**Example**:
- Distance: 10 km
- Price: 5.0 + (10 * 2.5) = 30.0 USD

**Future Enhancements**:
- Time-based surge pricing
- Traffic multiplier
- Demand-based pricing
- Promo code discounts

### AQI Data Retrieval

**Purpose**: Fetch Air Quality Index for a given location.

**Mock Implementation**:
- Generate deterministic AQI based on coordinates
- Seed: `(lat * 1000 + lon * 1000) mod 150 + 20`
- Range: 20-170 (Good to Unhealthy)

**Real Implementation**:
- Call external AQI API (AirVisual, OpenAQ, etc.)
- Parse JSON response
- Extract AQI value

**Implementation Location**: `AqiRepositoryImpl` or `MockAqiRepository`

**Input**: `Location` object
**Output**: `Result<AqiData>`

## Correctness Properties

*A property is a characteristic or behavior that should hold true across all valid executions of a system—essentially, a formal statement about what the system should do. Properties serve as the bridge between human-readable specifications and machine-verifiable correctness guarantees.*

Before writing properties, I need to perform prework analysis on the acceptance criteria to determine which are suitable for property-based testing.


### Property Reflection

After analyzing all acceptance criteria, I identified the following properties suitable for property-based testing:

**Identified Properties**:
1. Distance calculation (3.1, 3.4) - Pure calculation logic
2. Price calculation based on distance (3.1) - Pure calculation logic
3. Booking list sorting (5.6) - Universal ordering property
4. Input validation (13.4) - Universal validation property
5. Dynamic mock AQI generation (15.2, 15.3) - Mock data varies with input
6. Dynamic mock data generation (15.2) - General mock behavior

**Redundancy Analysis**:
- Properties 3.1 and 3.4 both test distance/price calculation - can be combined into comprehensive distance and price properties
- Property 15.4 is redundant with 3.1 (price calculation) - already covered
- Properties 15.2 and 15.3 overlap - both test that mock data varies with coordinates - can be consolidated into one property about dynamic mock behavior

**Consolidated Properties** (after removing redundancy):
1. **Distance Calculation Correctness**: Haversine formula produces valid distances
2. **Price Calculation Consistency**: Price is always based on calculated distance
3. **Booking Sort Order**: History list is always sorted newest first
4. **Input Validation Coverage**: Invalid inputs are rejected, valid inputs accepted
5. **Dynamic Mock Data Generation**: Mock repository outputs vary with input coordinates

### Property 1: Distance Calculation Correctness

*For any* two distinct valid GPS coordinates (latitude: -90 to 90, longitude: -180 to 180), the `CalculateDistanceUseCase` SHALL return a positive distance value in kilometers that satisfies the Haversine formula properties:
- Distance is always ≥ 0
- Distance(A, B) = Distance(B, A) (symmetry)
- Distance(A, A) = 0 (identity)
- Distance result is finite and reasonable (< Earth's circumference ~40,075 km)

**Validates: Requirements 3.1, 3.4**

### Property 2: Price Calculation Consistency

*For any* two valid GPS coordinates where pickup ≠ dropoff, the `CalculatePriceUseCase` SHALL return a `PriceInfo` where:
- `amount = basePrice + (distanceKm * pricePerKm)` where basePrice = 5.0 and pricePerKm = 2.5
- `amount` ≥ basePrice (minimum fare applies)
- `distanceKm` matches the Haversine distance between the coordinates
- `currency` = "USD"
- Given the same input coordinates, the price SHALL always be identical (deterministic)

**Validates: Requirements 3.1, 3.4, 15.4**

### Property 3: Booking History Sort Order

*For any* non-empty list of bookings with various timestamps, when the booking history is displayed, the bookings SHALL be ordered such that:
- For any adjacent bookings (i, i+1) in the list: booking[i].timestamp ≥ booking[i+1].timestamp
- The first booking in the list has the highest (most recent) timestamp
- The last booking in the list has the lowest (oldest) timestamp
- All bookings from the input list are present in the output (no bookings lost)

**Validates: Requirements 5.6**

### Property 4: Input Validation Coverage

*For any* location input (latitude, longitude), the validation logic SHALL:
- Accept inputs where: -90 ≤ latitude ≤ 90 AND -180 ≤ longitude ≤ 180
- Reject inputs where: latitude < -90 OR latitude > 90 OR longitude < -180 OR longitude > 180
- Reject inputs where latitude or longitude are NaN or Infinite
- Provide meaningful error messages for rejected inputs

**Validates: Requirements 13.4**

### Property 5: Dynamic Mock Data Generation

*For any* two distinct valid GPS coordinates (lat1, lon1) and (lat2, lon2), when the `MockAqiRepository` is called with these coordinates:
- `getAqiForLocation(Location(lat1, lon1))` SHALL return a different AQI value than `getAqiForLocation(Location(lat2, lon2))` when (lat1, lon1) ≠ (lat2, lon2)
- The AQI value SHALL be deterministic for the same coordinates (same input → same output)
- The AQI value SHALL be in a reasonable range (20-170)
- The returned `AqiData` SHALL contain the input `Location` coordinates

**Validates: Requirements 15.2, 15.3**

## Error Handling

### Error Categories

**Network Errors**:
- Connection timeout
- No internet connection
- Server unreachable (5xx errors)
- Invalid response format

**Client Errors**:
- Invalid coordinates (out of bounds)
- Missing required fields
- Authentication failures (if implemented)

**Application Errors**:
- Null pointer exceptions (prevented by Kotlin null safety)
- Calculation errors (division by zero, etc.)
- State inconsistencies

### Error Handling Strategy

**Repository Layer**:
- Wrap all network calls in try-catch blocks
- Return `Result<T>` type: `Result.success(data)` or `Result.failure(exception)`
- Log errors with appropriate severity levels
- Include error context (operation, timestamp, input parameters)

**UseCase Layer**:
- Propagate errors from Repository layer
- Add business logic error handling (validation failures)
- Transform technical errors into domain errors when appropriate

**ViewModel Layer**:
- Catch all errors from UseCases
- Update UI state to Error state with user-friendly messages
- Provide retry mechanisms for transient failures
- Log errors for debugging

**UI Layer**:
- Display error messages in user-friendly language
- Show error dialogs or snackbars
- Provide actionable feedback (retry buttons, navigation options)
- Maintain app stability (no crashes)

### Error Messages

**User-Facing Messages**:
- Network errors: "Unable to connect. Please check your internet connection and try again."
- Server errors: "Service temporarily unavailable. Please try again later."
- Validation errors: "Invalid location selected. Please choose a valid location on the map."
- Booking creation failure: "Failed to create booking. Please try again."
- History fetch failure: "Unable to load booking history. Tap to retry."

**Developer Logs**:
- Include exception stack traces
- Log request/response data (sanitized)
- Include timestamp and operation context
- Use appropriate log levels (ERROR, WARN, INFO, DEBUG)

### Retry Logic

**Transient Failures**:
- Network timeouts → Provide manual retry button
- Server 5xx errors → Provide manual retry button
- No internet → Monitor connectivity and auto-retry when connection restored

**Permanent Failures**:
- Validation errors → No retry, user must correct input
- Client 4xx errors → Show error message, no retry

## Testing Strategy

### Overview

TadaApp employs a comprehensive testing strategy covering unit tests, integration tests, property-based tests, and UI tests. The testing approach ensures correctness, reliability, and maintainability of the application.

### Property-Based Testing

**Library**: [Kotest Property Testing](https://kotest.io/docs/proptest/property-based-testing.html)

**Configuration**:
- Minimum 100 iterations per property test
- All property tests SHALL reference their corresponding design document property
- Tag format: `@Tag("Feature: tada-ride-booking-app, Property {number}: {property_text}")`

**Property Tests to Implement**:

1. **Distance Calculation Correctness** (Property 1)
   - Generator: Random valid GPS coordinates
   - Assertions: Non-negative, symmetric, identity, bounded
   - Tagged: `Feature: tada-ride-booking-app, Property 1: Distance Calculation Correctness`

2. **Price Calculation Consistency** (Property 2)
   - Generator: Random coordinate pairs
   - Assertions: Formula correctness, minimum fare, determinism
   - Tagged: `Feature: tada-ride-booking-app, Property 2: Price Calculation Consistency`

3. **Booking History Sort Order** (Property 3)
   - Generator: Random booking lists with various timestamps
   - Assertions: Descending order, completeness
   - Tagged: `Feature: tada-ride-booking-app, Property 3: Booking History Sort Order`

4. **Input Validation Coverage** (Property 4)
   - Generator: Valid and invalid GPS coordinates
   - Assertions: Correct acceptance/rejection
   - Tagged: `Feature: tada-ride-booking-app, Property 4: Input Validation Coverage`

5. **Dynamic Mock Data Generation** (Property 5)
   - Generator: Distinct coordinate pairs
   - Assertions: Different outputs, determinism, reasonable range
   - Tagged: `Feature: tada-ride-booking-app, Property 5: Dynamic Mock Data Generation`

### Unit Testing

**Scope**: Individual components in isolation

**ViewModel Tests**:
- Test state transitions (idle → loading → success/error)
- Test UseCase invocation with correct parameters
- Test error handling and state updates
- Use mock UseCases and test coroutines

**UseCase Tests**:
- Test business logic correctness
- Test error propagation
- Test input validation
- Use mock Repositories

**Repository Tests**:
- Test data transformation (DTO → Domain model)
- Test error handling for network failures
- Test mock implementations generate dynamic data
- Use mock API services

**Tools**:
- JUnit 5
- MockK for mocking
- Kotlin Coroutines Test for testing suspend functions
- Turbine for testing Flows

### Integration Testing

**Scope**: Multiple components working together

**API Integration Tests**:
- Test Retrofit service with MockWebServer
- Test request/response serialization
- Test error handling for various HTTP status codes
- Verify correct API endpoints and methods

**Repository Integration Tests**:
- Test real vs. mock implementation switching
- Verify both implementations produce valid domain models
- Test end-to-end data flow from API to domain

**Navigation Tests**:
- Test screen transitions
- Test back stack management
- Test deep links (if implemented)

**Tools**:
- MockWebServer for API testing
- Hilt testing for DI in tests
- Navigation Testing library

### UI Testing

**Scope**: User interface and interactions

**Compose Tests**:
- Test UI component rendering
- Test user interactions (taps, swipes)
- Test state-driven UI updates
- Test accessibility properties

**End-to-End Tests**:
- Test complete user flows (book ride, view history)
- Test error scenarios
- Test loading states

**Tools**:
- Compose Testing library
- Espresso (for map interactions)
- UI Automator (for system interactions)

### Test Organization

```
app/src/test/ (Unit Tests)
├── domain/
│   ├── usecase/
│   │   ├── CalculateDistanceUseCaseTest.kt
│   │   ├── CalculatePriceUseCaseTest.kt
│   │   ├── GetAqiForLocationUseCaseTest.kt
│   │   ├── CreateBookingUseCaseTest.kt
│   │   └── GetBookingHistoryUseCaseTest.kt
│   └── property/ (Property-Based Tests)
│       ├── DistanceCalculationPropertyTest.kt
│       ├── PriceCalculationPropertyTest.kt
│       ├── BookingSortPropertyTest.kt
│       ├── InputValidationPropertyTest.kt
│       └── MockDataGenerationPropertyTest.kt
├── data/
│   ├── repository/
│   │   ├── BookingRepositoryImplTest.kt
│   │   ├── MockBookingRepositoryTest.kt
│   │   └── AqiRepositoryImplTest.kt
│   └── mapper/
│       └── DtoMapperTest.kt
└── presentation/
    ├── map/
    │   └── MapViewModelTest.kt
    └── history/
        └── HistoryViewModelTest.kt

app/src/androidTest/ (Integration & UI Tests)
├── di/
│   └── HiltTestModule.kt
├── api/
│   └── TadaApiServiceIntegrationTest.kt
├── navigation/
│   └── NavigationTest.kt
└── ui/
    ├── MapScreenTest.kt
    └── HistoryScreenTest.kt
```

### Testing Principles

**Unit Tests Focus**:
- Specific examples demonstrating correct behavior
- Edge cases (empty lists, zero distances, boundary coordinates)
- Error conditions (invalid inputs, API failures)
- DO NOT write too many unit tests for input coverage—property tests handle that

**Property Tests Focus**:
- Universal properties holding for all inputs
- Comprehensive input coverage through randomization
- Invariants and mathematical properties
- Minimum 100 iterations per test

**Balance**:
- Use unit tests for specific scenarios and integration points
- Use property tests for universal behaviors and input coverage
- Together they provide comprehensive correctness guarantees

### Test Coverage Goals

- **Unit Test Coverage**: > 80% for domain and data layers
- **Property Test Coverage**: All 5 correctness properties implemented
- **Integration Test Coverage**: All API endpoints, navigation flows
- **UI Test Coverage**: Critical user journeys (booking creation, history view)

### Continuous Integration

- Run all tests on every pull request
- Fast feedback loop with unit tests (< 1 minute)
- Property tests run with 100 iterations in CI
- UI tests run on emulator in CI pipeline
- Block merges if tests fail

## Implementation Notes

### Development Workflow

1. **Phase 1: Foundation**
   - Set up project structure with Clean Architecture layers
   - Configure Hilt dependency injection
   - Implement domain models
   - Create repository interfaces

2. **Phase 2: Mock Implementation**
   - Implement mock repositories with dynamic data generation
   - Verify mock data varies with inputs (Property 5)
   - Build and test with mocks for rapid iteration

3. **Phase 3: Use Cases**
   - Implement all UseCases with business logic
   - Write property-based tests for calculations (Properties 1, 2)
   - Write unit tests for validation (Property 4)

4. **Phase 4: Presentation Layer**
   - Implement ViewModels with state management
   - Write ViewModel unit tests
   - Implement Compose UI screens

5. **Phase 5: Real Implementation**
   - Implement real API service with Retrofit
   - Implement real repositories
   - Add API key configuration
   - Test real implementations with integration tests

6. **Phase 6: Integration**
   - Implement navigation
   - Connect all components
   - Write end-to-end tests
   - Perform manual testing

7. **Phase 7: Polish**
   - Refine UI/UX
   - Add animations and transitions
   - Optimize performance
   - Complete documentation

### API Key Configuration

**BuildConfig Approach** (Recommended):

1. Add to `app/build.gradle.kts`:
```kotlin
android {
    buildTypes {
        debug {
            buildConfigField("String", "AQI_API_KEY", "\"${project.findProperty("AQI_API_KEY") ?: ""}\"")
            buildConfigField("boolean", "USE_MOCK_DATA", "true")
        }
        release {
            buildConfigField("String", "AQI_API_KEY", "\"${project.findProperty("AQI_API_KEY") ?: ""}\"")
            buildConfigField("boolean", "USE_MOCK_DATA", "false")
        }
    }
    buildFeatures {
        buildConfig = true
    }
}
```

2. Add to `local.properties`:
```properties
AQI_API_KEY=your_actual_api_key_here
```

3. Ensure `local.properties` is in `.gitignore`

4. Access in code:
```kotlin
val apiKey = BuildConfig.AQI_API_KEY
val useMockData = BuildConfig.USE_MOCK_DATA
```

### Map Integration

**Google Maps SDK**:

1. Add dependency in `app/build.gradle.kts`:
```kotlin
implementation("com.google.android.gms:play-services-maps:18.2.0")
implementation("com.google.maps.android:maps-compose:4.3.0")
```

2. Add API key to `AndroidManifest.xml`:
```xml
<meta-data
    android:name="com.google.android.geo.API_KEY"
    android:value="${MAPS_API_KEY}" />
```

3. Use in Compose:
```kotlin
GoogleMap(
    modifier = Modifier.fillMaxSize(),
    cameraPositionState = cameraPositionState,
    onMapClick = { latLng -> onMapTap(latLng.latitude, latLng.longitude) }
) {
    // Markers for pickup and dropoff
}
```

### State Management Pattern

All screens follow consistent state pattern:

```kotlin
sealed interface UiState<out T> {
    object Idle : UiState<Nothing>
    object Loading : UiState<Nothing>
    data class Success<T>(val data: T) : UiState<T>
    data class Error(val message: String) : UiState<Nothing>
}
```

Or use data class with nullable fields:
```kotlin
data class MapUiState(
    val data: MapData? = null,
    val isLoading: Boolean = false,
    val error: String? = null
)
```

### Performance Considerations

**Map Rendering**:
- Use efficient marker rendering (cluster markers for many points)
- Debounce AQI fetching during rapid map movements (300-500ms delay)
- Cache AQI data for recently viewed locations

**List Rendering**:
- Use `LazyColumn` for booking history (virtualizes off-screen items)
- Implement pagination if booking history grows large
- Cache booking history locally to avoid repeated network calls

**Network Optimization**:
- Implement request cancellation when user navigates away
- Use connection pooling with OkHttp
- Implement timeout values (connect: 30s, read: 30s)
- Consider caching strategies for AQI data (time-based expiration)

### Security Considerations

**API Keys**:
- Never commit API keys to version control
- Use BuildConfig or environment variables
- Document API key setup for new developers
- Rotate keys if accidentally exposed

**Network Communication**:
- Use HTTPS only (enforce with network security config)
- Implement certificate pinning for production (optional)
- Validate all server responses
- Sanitize error messages shown to users

**Data Validation**:
- Validate all inputs before processing
- Sanitize data before display
- Use Kotlin null safety to prevent null pointer exceptions

## Appendix

### Haversine Formula Derivation

The Haversine formula calculates great-circle distance between two points on a sphere given their longitudes and latitudes.

**Formula Components**:
- φ₁, φ₂: latitude of point 1 and latitude of point 2 (in radians)
- λ₁, λ₂: longitude of point 1 and longitude of point 2 (in radians)
- Δφ: φ₂ - φ₁
- Δλ: λ₂ - λ₁
- R: Earth's radius (mean radius = 6,371 km)

**Calculation**:
```
a = sin²(Δφ/2) + cos(φ₁) · cos(φ₂) · sin²(Δλ/2)
c = 2 · atan2(√a, √(1−a))
d = R · c
```

**Properties**:
- Always produces positive distance
- Symmetric: distance(A, B) = distance(B, A)
- Identity: distance(A, A) = 0
- Bounded: distance ≤ Earth's circumference (≈40,075 km)

### AQI Scale Reference

**AQI Values and Health Implications**:
- 0-50: Good (Green)
- 51-100: Moderate (Yellow)
- 101-150: Unhealthy for Sensitive Groups (Orange)
- 151-200: Unhealthy (Red)
- 201-300: Very Unhealthy (Purple)
- 301-500: Hazardous (Maroon)

### Technology Versions

- Kotlin: 2.2.10
- Compose BOM: 2026.02.01
- Hilt: 2.48 (to be added)
- Retrofit: 2.9.0 (to be added)
- OkHttp: 4.12.0 (to be added)
- Kotest: 5.8.0 (to be added for property testing)
- MockK: 1.13.8 (to be added for mocking)
- Google Maps Compose: 4.3.0 (to be added)

### References

- [Clean Architecture by Robert C. Martin](https://blog.cleancoder.com/uncle-bob/2012/08/13/the-clean-architecture.html)
- [Jetpack Compose Documentation](https://developer.android.com/jetpack/compose)
- [Hilt Dependency Injection](https://developer.android.com/training/dependency-injection/hilt-android)
- [Retrofit Documentation](https://square.github.io/retrofit/)
- [Kotest Property Testing](https://kotest.io/docs/proptest/property-based-testing.html)
- [Material Design 3](https://m3.material.io/)
- [Haversine Formula](https://en.wikipedia.org/wiki/Haversine_formula)
