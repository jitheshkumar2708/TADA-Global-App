package com.example.tadaapp.domain.usecase

import com.example.tadaapp.domain.model.Location
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

/**
 * Unit tests for CalculatePriceUseCase.
 *
 * Tests the price calculation logic with specific examples
 * and edge cases.
 */
class CalculatePriceUseCaseTest {
    
    private lateinit var calculateDistanceUseCase: CalculateDistanceUseCase
    private lateinit var calculatePriceUseCase: CalculatePriceUseCase
    
    @Before
    fun setup() {
        calculateDistanceUseCase = CalculateDistanceUseCase()
        calculatePriceUseCase = CalculatePriceUseCase(calculateDistanceUseCase)
    }
    
    @Test
    fun `price should include base price and distance cost`() {
        // Given
        val pickup = Location(latitude = 37.7749, longitude = -122.4194)
        val dropoff = Location(latitude = 37.7849, longitude = -122.4094)
        
        // When
        val priceInfo = calculatePriceUseCase(pickup, dropoff)
        
        // Then
        assertTrue("Price should be at least base price (5.0 USD)", priceInfo.amount >= 5.0)
        assertEquals("Currency should be USD", "USD", priceInfo.currency)
        assertTrue("Distance should be positive", priceInfo.distanceKm > 0.0)
    }
    
    @Test
    fun `price for same location should be base price only`() {
        // Given
        val location = Location(latitude = 37.7749, longitude = -122.4194)
        
        // When
        val priceInfo = calculatePriceUseCase(location, location)
        
        // Then - distance is 0, so price should be base price (5.0)
        assertEquals(5.0, priceInfo.amount, 0.01)
        assertEquals("USD", priceInfo.currency)
        assertEquals(0.0, priceInfo.distanceKm, 0.001)
    }
    
    @Test
    fun `price should follow formula basePrice plus distanceKm times pricePerKm`() {
        // Given
        val pickup = Location(latitude = 0.0, longitude = 0.0)
        val dropoff = Location(latitude = 1.0, longitude = 1.0) // roughly 157 km
        
        // When
        val priceInfo = calculatePriceUseCase(pickup, dropoff)
        val expectedPrice = 5.0 + (priceInfo.distanceKm * 2.5)
        
        // Then
        assertEquals(expectedPrice, priceInfo.amount, 0.01)
    }
    
    @Test
    fun `price calculation should be deterministic`() {
        // Given
        val pickup = Location(latitude = 37.7749, longitude = -122.4194)
        val dropoff = Location(latitude = 34.0522, longitude = -118.2437)
        
        // When
        val priceInfo1 = calculatePriceUseCase(pickup, dropoff)
        val priceInfo2 = calculatePriceUseCase(pickup, dropoff)
        
        // Then - same inputs should produce same outputs
        assertEquals(priceInfo1.amount, priceInfo2.amount, 0.001)
        assertEquals(priceInfo1.distanceKm, priceInfo2.distanceKm, 0.001)
    }
    
    @Test
    fun `price for San Francisco to Los Angeles should be approximately 1402 USD`() {
        // Given
        val sanFrancisco = Location(latitude = 37.7749, longitude = -122.4194)
        val losAngeles = Location(latitude = 34.0522, longitude = -118.2437)
        // Distance is approximately 559 km
        // Expected price: 5.0 + (559 * 2.5) = 5.0 + 1397.5 = 1402.5 USD
        
        // When
        val priceInfo = calculatePriceUseCase(sanFrancisco, losAngeles)
        
        // Then
        assertTrue("Expected price around 1402 USD, got ${priceInfo.amount} USD", 
            priceInfo.amount in 1390.0..1410.0)
        assertEquals("USD", priceInfo.currency)
    }
    
    @Test
    fun `currency should always be USD`() {
        // Given
        val pickup = Location(latitude = 40.7128, longitude = -74.0060)
        val dropoff = Location(latitude = 34.0522, longitude = -118.2437)
        
        // When
        val priceInfo = calculatePriceUseCase(pickup, dropoff)
        
        // Then
        assertEquals("USD", priceInfo.currency)
    }
    
    @Test
    fun `price should match the distance calculation`() {
        // Given
        val pickup = Location(latitude = 51.5074, longitude = -0.1278)
        val dropoff = Location(latitude = 48.8566, longitude = 2.3522)
        
        // When
        val distance = calculateDistanceUseCase(pickup, dropoff)
        val priceInfo = calculatePriceUseCase(pickup, dropoff)
        
        // Then
        assertEquals(distance, priceInfo.distanceKm, 0.001)
        assertEquals(5.0 + (distance * 2.5), priceInfo.amount, 0.01)
    }
    
    @Test
    fun `price should increase with distance`() {
        // Given - progressively longer distances from same pickup
        val pickup = Location(latitude = 0.0, longitude = 0.0)
        val dropoff1 = Location(latitude = 0.1, longitude = 0.1)
        val dropoff2 = Location(latitude = 0.5, longitude = 0.5)
        val dropoff3 = Location(latitude = 1.0, longitude = 1.0)
        
        // When
        val price1 = calculatePriceUseCase(pickup, dropoff1)
        val price2 = calculatePriceUseCase(pickup, dropoff2)
        val price3 = calculatePriceUseCase(pickup, dropoff3)
        
        // Then - prices should increase with distance
        assertTrue("Prices should increase with distance", 
            price1.amount < price2.amount && price2.amount < price3.amount)
    }
    
    @Test
    fun `short distance should have small additional cost`() {
        // Given - two locations close together (about 1 km)
        val pickup = Location(latitude = 0.0, longitude = 0.0)
        val dropoff = Location(latitude = 0.009, longitude = 0.0)
        
        // When
        val priceInfo = calculatePriceUseCase(pickup, dropoff)
        
        // Then - should be close to base price
        assertTrue("Short distance should have price close to base price, got ${priceInfo.amount} USD", 
            priceInfo.amount < 10.0)
        assertTrue("Price should still be above base price for non-zero distance", 
            priceInfo.amount > 5.0)
    }
}
