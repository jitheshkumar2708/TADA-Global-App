package com.example.tadaapp.data.remote.datasource

import com.example.tadaapp.BuildConfig
import com.example.tadaapp.data.mapper.toDomain
import com.example.tadaapp.data.remote.api.AqiApiService
import com.example.tadaapp.domain.model.AqiData
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AqiRemoteDataSource @Inject constructor(
    private val apiService: AqiApiService
) {
    suspend fun getAqiForLocation(lat: Double, lon: Double): Result<AqiData> {
        return try {
            val response = apiService.getAqiByLocation(lat, lon, BuildConfig.AQI_API_KEY)
            if (response.isSuccessful && response.body()?.status == "ok") {
                val body = response.body()
                val domainData = body?.toDomain(lat, lon)
                if (domainData != null) {
                    Result.success(domainData)
                } else {
                    Result.failure(Exception("Failed to map WAQI data"))
                }
            } else {
                Result.failure(Exception("WAQI API Error: ${response.code()}"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}