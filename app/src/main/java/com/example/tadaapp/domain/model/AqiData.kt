package com.example.tadaapp.domain.model

/**
 * Represents Air Quality Index information for a specific location.
 *
 * @property value AQI value (0-500 scale)
 * @property location Geographic coordinates where AQI was measured
 * @property timestamp Unix timestamp in milliseconds when the data was retrieved
 */
data class AqiData(
    val value: Int,
    val location: Location,
    val timestamp: Long
)
