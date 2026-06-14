package com.example.tadaapp.domain.model

/**
 * Represents geographic coordinates.
 *
 * @property latitude Latitude in decimal degrees (-90 to 90)
 * @property longitude Longitude in decimal degrees (-180 to 180)
 */
data class Location(
    val latitude: Double,
    val longitude: Double
)
