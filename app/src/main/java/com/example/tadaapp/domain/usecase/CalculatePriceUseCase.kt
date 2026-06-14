package com.example.tadaapp.domain.usecase

import com.example.tadaapp.domain.model.Location
import com.example.tadaapp.domain.model.PriceInfo
import javax.inject.Inject

/**
 * Use case for calculating ride price based on distance between two locations.
 *
 * The pricing formula is:
 * price = basePrice + (distanceKm * pricePerKm)
 *
 * Where:
 * - basePrice = 5.0 USD (minimum fare)
 * - pricePerKm = 2.5 USD per kilometer
 * - distanceKm = calculated using CalculateDistanceUseCase (Haversine formula)
 *
 * @property calculateDistanceUseCase Use case for calculating distance between locations
 */
class CalculatePriceUseCase @Inject constructor(
    private val calculateDistanceUseCase: CalculateDistanceUseCase
) {
    
    companion object {
        private const val BASE_PRICE = 5.0
        private const val PRICE_PER_KM = 2.5
        private const val CURRENCY = "USD"
    }
    
    /**
     * Calculates the ride price between two locations.
     *
     * @param from Pickup location
     * @param to Drop-off location
     * @return PriceInfo object containing the calculated amount, currency (USD), and distance
     */
    operator fun invoke(from: Location, to: Location): PriceInfo {
        val distanceKm = calculateDistanceUseCase(from, to)
        
        // Calculate price using dynamic pricing formula
        val amount = BASE_PRICE + (distanceKm * PRICE_PER_KM)
        
        return PriceInfo(
            amount = amount,
            currency = CURRENCY,
            distanceKm = distanceKm
        )
    }
}
