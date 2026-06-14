package com.example.tadaapp.data.repository

import com.example.tadaapp.BuildConfig
import com.example.tadaapp.data.remote.datasource.BookingRemoteDataSource
import com.example.tadaapp.domain.model.Booking
import com.example.tadaapp.domain.model.Location
import com.example.tadaapp.domain.model.PriceInfo
import com.example.tadaapp.domain.repository.BookingRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map
import java.util.UUID
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class BookingRepositoryImpl @Inject constructor(
    private val remoteDataSource: BookingRemoteDataSource
) : BookingRepository {
    
    private val bookings = MutableStateFlow<List<Booking>>(emptyList())

    override suspend fun createBooking(
        pickupLocation: Location,
        dropoffLocation: Location,
        price: PriceInfo
    ): Result<Booking> {
        val result = if (BuildConfig.USE_MOCK_DATA) {
            val newBooking = Booking(
                id = UUID.randomUUID().toString(),
                pickupLocation = pickupLocation,
                dropoffLocation = dropoffLocation,
                price = price,
                timestamp = System.currentTimeMillis()
            )
            Result.success(newBooking)
        } else {
            remoteDataSource.createBooking(pickupLocation, dropoffLocation, price)
        }

        result.onSuccess { newBooking ->
            bookings.value = listOf(newBooking) + bookings.value
        }
        
        return result
    }

    override fun getBookingHistory(): Flow<Result<List<Booking>>> {
        return bookings.map { Result.success(it) }
    }
}