package com.example.tadaapp.domain.model

/**
 * Represents a ride booking.
 *
 * @property id Unique booking identifier
 * @property pickupLocation Starting point (Point A)
 * @property dropoffLocation Destination point (Point B)
 * @property price Pricing information for the ride
 * @property timestamp Booking creation time (Unix milliseconds)
 */
data class Booking(
    val id: String,
    val pickupLocation: Location,
    val dropoffLocation: Location,
    val price: PriceInfo,
    val timestamp: Long
)
