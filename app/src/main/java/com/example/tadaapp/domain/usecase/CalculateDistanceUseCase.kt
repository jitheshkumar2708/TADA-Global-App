package com.example.tadaapp.domain.usecase

import com.example.tadaapp.domain.model.Location
import javax.inject.Inject
import kotlin.math.*

/**
 * Use case for calculating the great-circle distance between two geographic locations
 * using the Haversine formula.
 *
 * The Haversine formula calculates the shortest distance over the earth's surface,
 * giving an accurate distance between two points on a sphere.
 *
 * Formula:
 * a = sin²(Δlat/2) + cos(lat1) * cos(lat2) * sin²(Δlon/2)
 * c = 2 * atan2(√a, √(1-a))
 * distance = R * c
 *
 * Where:
 * - R = Earth's radius (6371 km)
 * - Δlat = lat2 - lat1 (in radians)
 * - Δlon = lon2 - lon1 (in radians)
 */
class CalculateDistanceUseCase @Inject constructor() {
    
    /**
     * Calculates the distance between two locations.
     *
     * @param from Starting location
     * @param to Destination location
     * @return Distance in kilometers (Double)
     */
    operator fun invoke(from: Location, to: Location): Double {
        val earthRadiusKm = 6371.0
        
        // Convert latitude and longitude differences to radians
        val dLat = Math.toRadians(to.latitude - from.latitude)
        val dLon = Math.toRadians(to.longitude - from.longitude)
        
        // Convert latitudes to radians
        val lat1Rad = Math.toRadians(from.latitude)
        val lat2Rad = Math.toRadians(to.latitude)
        
        // Apply Haversine formula
        val a = sin(dLat / 2).pow(2) +
                cos(lat1Rad) * cos(lat2Rad) *
                sin(dLon / 2).pow(2)
        
        val c = 2 * atan2(sqrt(a), sqrt(1 - a))
        
        return earthRadiusKm * c
    }
}
