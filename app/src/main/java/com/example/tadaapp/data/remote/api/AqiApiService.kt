package com.example.tadaapp.data.remote.api

import com.google.gson.annotations.SerializedName
import retrofit2.Response
import retrofit2.http.GET
import retrofit2.http.Path
import retrofit2.http.Query

interface AqiApiService {
    @GET("feed/geo:{lat};{lng}/")
    suspend fun getAqiByLocation(
        @Path("lat") lat: Double,
        @Path("lng") lng: Double,
        @Query("token") token: String
    ): Response<WaqiResponseDto>
}

data class WaqiResponseDto(
    @SerializedName("status") val status: String,
    @SerializedName("data") val data: WaqiDataDto?
)

data class WaqiDataDto(
    @SerializedName("aqi") val aqi: Int,
    @SerializedName("city") val city: WaqiCityDto?
)

data class WaqiCityDto(
    @SerializedName("name") val name: String
)