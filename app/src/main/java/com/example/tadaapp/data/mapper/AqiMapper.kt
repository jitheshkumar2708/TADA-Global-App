package com.example.tadaapp.data.mapper

import com.example.tadaapp.data.remote.api.WaqiResponseDto
import com.example.tadaapp.domain.model.AqiData
import com.example.tadaapp.domain.model.Location

fun WaqiResponseDto.toDomain(lat: Double, lon: Double): AqiData? {
    val aqiValue = data?.aqi ?: return null
    return AqiData(
        value = aqiValue,
        location = Location(lat, lon),
        timestamp = System.currentTimeMillis()
    )
}