package com.example.tadaapp.domain.usecase

import com.example.tadaapp.domain.model.Booking
import com.example.tadaapp.domain.model.Location
import com.example.tadaapp.domain.model.PriceInfo
import com.example.tadaapp.domain.repository.BookingRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

/**
 * Unit tests for CreateBookingUseCase.
 */
class CreateBookingUseCaseTest {

    private lateinit var useCase: CreateBookingUseCase
    private lateinit var fakeRepository: FakeBookingRepository

    @Before
    fun setup() {
        fakeRepository = FakeBookingRepository()
        useCase = CreateBookingUseCase(fakeRepository)
    }

    @Test
    fun `invoke creates booking with valid inputs`() = runTest {
        // Arrange
        val pickupLocation = Location(37.7749, -122.4194)
        val dropoffLocation = Location(34.0522, -118.2437)
        val price = PriceInfo(amount = 30.0, currency = "USD", distanceKm = 10.0)
        val expectedBooking = Booking(
            id = "booking-123",
            pickupLocation = pickupLocation,
            dropoffLocation = dropoffLocation,
            price = price,
            timestamp = System.currentTimeMillis()
        )
        fakeRepository.setSuccessResult(expectedBooking)

        // Act
        val result = useCase(pickupLocation, dropoffLocation, price)

        // Assert
        assertTrue(result.isSuccess)
        val actualBooking = result.getOrNull()
        assertEquals(expectedBooking.id, actualBooking?.id)
        assertEquals(pickupLocation, actualBooking?.pickupLocation)
        assertEquals(dropoffLocation, actualBooking?.dropoffLocation)
        assertEquals(price, actualBooking?.price)
    }

    @Test
    fun `invoke passes correct parameters to repository`() = runTest {
        // Arrange
        val pickupLocation = Location(40.7128, -74.0060)
        val dropoffLocation = Location(41.8781, -87.6298)
        val price = PriceInfo(amount = 50.0, currency = "USD", distanceKm = 20.0)
        val expectedBooking = Booking(
            id = "booking-456",
            pickupLocation = pickupLocation,
            dropoffLocation = dropoffLocation,
            price = price,
            timestamp = System.currentTimeMillis()
        )
        fakeRepository.setSuccessResult(expectedBooking)

        // Act
        val result = useCase(pickupLocation, dropoffLocation, price)

        // Assert
        assertTrue(result.isSuccess)
        assertEquals(pickupLocation, fakeRepository.lastPickupLocation)
        assertEquals(dropoffLocation, fakeRepository.lastDropoffLocation)
        assertEquals(price, fakeRepository.lastPrice)
    }

    @Test
    fun `invoke propagates repository errors`() = runTest {
        // Arrange
        val pickupLocation = Location(37.7749, -122.4194)
        val dropoffLocation = Location(34.0522, -118.2437)
        val price = PriceInfo(amount = 30.0, currency = "USD", distanceKm = 10.0)
        val expectedException = Exception("Network error")
        fakeRepository.setError(expectedException)

        // Act
        val result = useCase(pickupLocation, dropoffLocation, price)

        // Assert
        assertTrue(result.isFailure)
        assertEquals(expectedException, result.exceptionOrNull())
    }

    @Test
    fun `invoke handles repository timeout error`() = runTest {
        // Arrange
        val pickupLocation = Location(37.7749, -122.4194)
        val dropoffLocation = Location(34.0522, -118.2437)
        val price = PriceInfo(amount = 30.0, currency = "USD", distanceKm = 10.0)
        val timeoutException = Exception("Request timeout")
        fakeRepository.setError(timeoutException)

        // Act
        val result = useCase(pickupLocation, dropoffLocation, price)

        // Assert
        assertTrue(result.isFailure)
        assertEquals("Request timeout", result.exceptionOrNull()?.message)
    }

    @Test
    fun `invoke creates booking with different currencies`() = runTest {
        // Arrange
        val pickupLocation = Location(51.5074, -0.1278)
        val dropoffLocation = Location(48.8566, 2.3522)
        val price = PriceInfo(amount = 100.0, currency = "EUR", distanceKm = 40.0)
        val expectedBooking = Booking(
            id = "booking-789",
            pickupLocation = pickupLocation,
            dropoffLocation = dropoffLocation,
            price = price,
            timestamp = System.currentTimeMillis()
        )
        fakeRepository.setSuccessResult(expectedBooking)

        // Act
        val result = useCase(pickupLocation, dropoffLocation, price)

        // Assert
        assertTrue(result.isSuccess)
        assertEquals("EUR", result.getOrNull()?.price?.currency)
    }

    /**
     * Fake implementation of BookingRepository for testing.
     */
    private class FakeBookingRepository : BookingRepository {
        private var successResult: Booking? = null
        private var error: Exception? = null
        
        var lastPickupLocation: Location? = null
        var lastDropoffLocation: Location? = null
        var lastPrice: PriceInfo? = null

        fun setSuccessResult(booking: Booking) {
            this.successResult = booking
            this.error = null
        }

        fun setError(error: Exception) {
            this.error = error
            this.successResult = null
        }

        override suspend fun createBooking(
            pickupLocation: Location,
            dropoffLocation: Location,
            price: PriceInfo
        ): Result<Booking> {
            // Capture parameters for verification
            lastPickupLocation = pickupLocation
            lastDropoffLocation = dropoffLocation
            lastPrice = price

            return if (error != null) {
                Result.failure(error!!)
            } else {
                Result.success(successResult!!)
            }
        }

        override fun getBookingHistory(): Flow<Result<List<Booking>>> {
            return flowOf(Result.success(emptyList()))
        }
    }
}
