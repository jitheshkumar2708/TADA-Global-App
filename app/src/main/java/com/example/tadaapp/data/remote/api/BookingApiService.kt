package com.example.tadaapp.data.remote.api

import com.example.tadaapp.data.remote.dto.BookingRequestDto
import com.example.tadaapp.data.remote.dto.BookingResponseDto
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Query

interface BookingApiService {
    @POST("books")
    suspend fun createBooking(
        @Body request: BookingRequestDto
    ): Response<BookingResponseDto>

    @GET("books")
    suspend fun getBookingHistory(
        @Query("year") year: Int,
        @Query("month") month: Int
    ): Response<List<BookingResponseDto>>
}