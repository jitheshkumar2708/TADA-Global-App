package com.example.tadaapp.domain.repository

import com.example.tadaapp.domain.model.Booking
import com.example.tadaapp.domain.model.Location
import com.example.tadaapp.domain.model.PriceInfo
import kotlinx.coroutines.flow.Flow

/**
 * Repository interface for managing ride bookings.
 * Abstracts data source access for booking operations.
 */
interface BookingRepository {
    
    /**
     * Creates a new ride booking.
     *
     * @param pickupLocation The starting point for the ride
     * @param dropoffLocation The destination point for the ride
     * @param price The pricing information for the ride
     * @return Result containing the created Booking on success, or an exception on failure
     */
    suspend fun createBooking(
        pickupLocation: Location,
        dropoffLocation: Location,
        price: PriceInfo
    ): Result<Booking>
    
    /**
     * Retrieves the booking history as a reactive stream.
     *
     * @return Flow emitting Result containing list of bookings ordered newest first,
     *         or an exception on failure
     */
    fun getBookingHistory(): Flow<Result<List<Booking>>>
}
