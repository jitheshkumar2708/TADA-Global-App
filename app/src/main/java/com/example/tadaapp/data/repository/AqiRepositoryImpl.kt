package com.example.tadaapp.data.repository

import com.example.tadaapp.BuildConfig
import com.example.tadaapp.data.local.datasource.MockAqiDataSource
import com.example.tadaapp.data.remote.datasource.AqiRemoteDataSource
import com.example.tadaapp.domain.model.AqiData
import com.example.tadaapp.domain.model.Location
import com.example.tadaapp.domain.repository.AqiRepository
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AqiRepositoryImpl @Inject constructor(
    private val remoteDataSource: AqiRemoteDataSource,
    private val mockDataSource: MockAqiDataSource
) : AqiRepository {
    override suspend fun getAqiForLocation(location: Location): Result<AqiData> {
        return if (BuildConfig.USE_MOCK_DATA) {
            Result.success(mockDataSource.getMockAqi(location))
        } else {
            remoteDataSource.getAqiForLocation(location.latitude, location.longitude)
        }
    }
}