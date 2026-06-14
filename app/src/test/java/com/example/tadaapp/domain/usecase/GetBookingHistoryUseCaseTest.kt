package com.example.tadaapp.domain.usecase

import com.example.tadaapp.domain.model.Booking
import com.example.tadaapp.domain.model.Location
import com.example.tadaapp.domain.model.PriceInfo
import com.example.tadaapp.domain.repository.BookingRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

/**
 * Unit tests for GetBookingHistoryUseCase.
 */
class GetBookingHistoryUseCaseTest {

    private lateinit var useCase: GetBookingHistoryUseCase
    private lateinit var fakeRepository: FakeBookingRepository

    @Before
    fun setup() {
        fakeRepository = FakeBookingRepository()
        useCase = GetBookingHistoryUseCase(fakeRepository)
    }

    @Test
    fun `invoke returns booking history from repository`() = runTest {
        // Arrange
        val expectedBookings = listOf(
            createTestBooking(id = "1", timestamp = 1000L),
            createTestBooking(id = "2", timestamp = 2000L)
        )
        fakeRepository.setBookings(expectedBookings)

        // Act
        val result = useCase().first()

        // Assert
        assertTrue(result.isSuccess)
        assertEquals(expectedBookings, result.getOrNull())
    }

    @Test
    fun `invoke returns empty list when no bookings exist`() = runTest {
        // Arrange
        fakeRepository.setBookings(emptyList())

        // Act
        val result = useCase().first()

        // Assert
        assertTrue(result.isSuccess)
        assertTrue(result.getOrNull()?.isEmpty() == true)
    }

    @Test
    fun `invoke propagates repository errors`() = runTest {
        // Arrange
        val expectedException = Exception("Network error")
        fakeRepository.setError(expectedException)

        // Act
        val result = useCase().first()

        // Assert
        assertTrue(result.isFailure)
        assertEquals(expectedException, result.exceptionOrNull())
    }

    private fun createTestBooking(
        id: String,
        timestamp: Long
    ): Booking {
        return Booking(
            id = id,
            pickupLocation = Location(37.7749, -122.4194),
            dropoffLocation = Location(34.0522, -118.2437),
            price = PriceInfo(amount = 30.0, currency = "USD", distanceKm = 10.0),
            timestamp = timestamp
        )
    }

    /**
     * Fake implementation of BookingRepository for testing.
     */
    private class FakeBookingRepository : BookingRepository {
        private var bookings: List<Booking> = emptyList()
        private var error: Exception? = null

        fun setBookings(bookings: List<Booking>) {
            this.bookings = bookings
            this.error = null
        }

        fun setError(error: Exception) {
            this.error = error
            this.bookings = emptyList()
        }

        override suspend fun createBooking(
            pickupLocation: Location,
            dropoffLocation: Location,
            price: PriceInfo
        ): Result<Booking> {
            throw NotImplementedError("Not used in these tests")
        }

        override fun getBookingHistory(): Flow<Result<List<Booking>>> {
            return if (error != null) {
                flowOf(Result.failure(error!!))
            } else {
                flowOf(Result.success(bookings))
            }
        }
    }
}
