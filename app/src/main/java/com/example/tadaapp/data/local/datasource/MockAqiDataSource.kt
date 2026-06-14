package com.example.tadaapp.data.local.datasource

import com.example.tadaapp.domain.model.AqiData
import com.example.tadaapp.domain.model.Location
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class MockAqiDataSource @Inject constructor() {
    fun getMockAqi(location: Location): AqiData {
        return AqiData(
            value = (40..60).random(),
            location = location,
            timestamp = System.currentTimeMillis()
        )
    }
}