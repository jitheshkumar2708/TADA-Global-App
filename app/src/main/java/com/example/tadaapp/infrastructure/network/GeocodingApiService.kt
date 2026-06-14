package com.example.tadaapp.infrastructure.network

import retrofit2.Response
import retrofit2.http.GET
import retrofit2.http.Query

interface GeocodingApiService {
    @GET("https://api.bigdatacloud.net/data/reverse-geocode-client")
    suspend fun reverseGeocode(
        @Query("latitude") lat: Double,
        @Query("longitude") lng: Double,
        @Query("localityLanguage") lang: String = "en"
    ): Response<GeocodingResponseDto>
}

data class GeocodingResponseDto(
    val city: String?,
    val principalSubdivision: String?,
    val locality: String?
) {
    fun toAddress(): String {
        return listOfNotNull(locality, city, principalSubdivision).joinToString(", ")
    }
}