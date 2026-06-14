package com.example.tadaapp.domain.usecase

import com.example.tadaapp.domain.model.Booking
import com.example.tadaapp.domain.repository.BookingRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

/**
 * Use case for retrieving booking history.
 *
 * This use case fetches the list of past bookings from the repository
 * as a reactive stream. The bookings are ordered newest first.
 *
 * @property bookingRepository Repository for accessing booking data
 *
 * **Validates: Requirements 5.1, 6.5**
 */
class GetBookingHistoryUseCase @Inject constructor(
    private val bookingRepository: BookingRepository
) {
    /**
     * Retrieves the booking history as a reactive Flow.
     *
     * @return Flow emitting Result containing list of bookings ordered by timestamp (newest first),
     *         or an exception on failure
     */
    operator fun invoke(): Flow<Result<List<Booking>>> {
        return bookingRepository.getBookingHistory()
    }
}
