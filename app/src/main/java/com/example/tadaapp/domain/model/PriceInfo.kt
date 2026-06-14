package com.example.tadaapp.domain.model

/**
 * Represents ride pricing information.
 *
 * @property amount Price amount
 * @property currency Currency code (default: "USD")
 * @property distanceKm Distance in kilometers
 */
data class PriceInfo(
    val amount: Double,
    val currency: String = "USD",
    val distanceKm: Double
)
