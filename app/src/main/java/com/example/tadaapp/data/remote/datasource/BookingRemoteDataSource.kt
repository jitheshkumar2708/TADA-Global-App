package com.example.tadaapp.data.remote.datasource

import com.example.tadaapp.data.remote.api.BookingApiService
import com.example.tadaapp.data.remote.dto.BookingRequestDto
import com.example.tadaapp.domain.model.Booking
import com.example.tadaapp.domain.model.Location
import com.example.tadaapp.domain.model.PriceInfo
import java.util.UUID
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class BookingRemoteDataSource @Inject constructor(
    private val apiService: BookingApiService
) {
    suspend fun createBooking(
        pickupLocation: Location,
        dropoffLocation: Location,
        price: PriceInfo
    ): Result<Booking> {
        return try {
            val bookingId = UUID.randomUUID().toString()
            val request = BookingRequestDto(
                title = "Booking $bookingId",
                body = "From: ${pickupLocation.latitude},${pickupLocation.longitude} To: ${dropoffLocation.latitude},${dropoffLocation.longitude} Price: ${price.amount}"
            )
            
            val response = apiService.createBooking(request)
            if (response.isSuccessful) {
                // Success - we map it back to our domain model
                Result.success(
                    Booking(
                        id = bookingId,
                        pickupLocation = pickupLocation,
                        dropoffLocation = dropoffLocation,
                        price = price,
                        timestamp = System.currentTimeMillis()
                    )
                )
            } else {
                Result.failure(Exception("Booking API Error: ${response.code()}"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}