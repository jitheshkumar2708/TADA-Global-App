package com.example.tadaapp.data.remote.dto

import com.google.gson.annotations.SerializedName

data class BookingRequestDto(
    @SerializedName("userId") val userId: Int = 1,
    @SerializedName("title") val title: String, // We'll use this for booking ID or info
    @SerializedName("body") val body: String // We'll use this for pickup/dropoff details
)

data class BookingResponseDto(
    @SerializedName("id") val id: Int,
    @SerializedName("userId") val userId: Int,
    @SerializedName("title") val title: String,
    @SerializedName("body") val body: String
)