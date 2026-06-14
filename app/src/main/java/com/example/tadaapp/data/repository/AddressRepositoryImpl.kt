package com.example.tadaapp.data.repository

import com.example.tadaapp.domain.model.Location
import com.example.tadaapp.domain.repository.AddressRepository
import com.example.tadaapp.infrastructure.network.GeocodingApiService
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AddressRepositoryImpl @Inject constructor(
    private val apiService: GeocodingApiService
) : AddressRepository {
    override suspend fun getAddressFromLocation(location: Location): Result<String> {
        return try {
            val response = apiService.reverseGeocode(location.latitude, location.longitude)
            if (response.isSuccessful) {
                val address = response.body()?.toAddress() ?: "Unknown Address"
                Result.success(address)
            } else {
                Result.failure(Exception("Geocoding Error"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}