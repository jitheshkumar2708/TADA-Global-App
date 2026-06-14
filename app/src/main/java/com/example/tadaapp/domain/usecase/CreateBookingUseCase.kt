package com.example.tadaapp.domain.usecase

import com.example.tadaapp.domain.model.Booking
import com.example.tadaapp.domain.model.Location
import com.example.tadaapp.domain.model.PriceInfo
import com.example.tadaapp.domain.repository.BookingRepository
import javax.inject.Inject

/**
 * Use case for creating a new ride booking.
 * 
 * This use case encapsulates the business logic for creating bookings
 * and coordinates with the BookingRepository to persist booking data.
 * 
 * @property bookingRepository The repository for managing booking operations
 */
class CreateBookingUseCase @Inject constructor(
    private val bookingRepository: BookingRepository
) {
    
    /**
     * Creates a new ride booking with the specified details.
     * 
     * @param pickupLocation The starting point (Point A) for the ride
     * @param dropoffLocation The destination point (Point B) for the ride
     * @param price The pricing information for the ride
     * @return Result containing the created Booking on success, or an exception on failure
     */
    suspend operator fun invoke(
        pickupLocation: Location,
        dropoffLocation: Location,
        price: PriceInfo
    ): Result<Booking> {
        return bookingRepository.createBooking(pickupLocation, dropoffLocation, price)
    }
}
