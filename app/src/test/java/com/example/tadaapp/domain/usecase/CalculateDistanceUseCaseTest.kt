package com.example.tadaapp.domain.usecase

import com.example.tadaapp.domain.model.Location
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import kotlin.math.abs

/**
 * Unit tests for CalculateDistanceUseCase.
 *
 * Tests the Haversine formula implementation with specific examples
 * and edge cases.
 */
class CalculateDistanceUseCaseTest {
    
    private lateinit var calculateDistanceUseCase: CalculateDistanceUseCase
    
    @Before
    fun setup() {
        calculateDistanceUseCase = CalculateDistanceUseCase()
    }
    
    @Test
    fun `distance between same location should be zero`() {
        // Given
        val location = Location(latitude = 37.7749, longitude = -122.4194)
        
        // When
        val distance = calculateDistanceUseCase(location, location)
        
        // Then
        assertEquals(0.0, distance, 0.001)
    }
    
    @Test
    fun `distance should be symmetric`() {
        // Given
        val sanFrancisco = Location(latitude = 37.7749, longitude = -122.4194)
        val losAngeles = Location(latitude = 34.0522, longitude = -118.2437)
        
        // When
        val distanceAtoB = calculateDistanceUseCase(sanFrancisco, losAngeles)
        val distanceBtoA = calculateDistanceUseCase(losAngeles, sanFrancisco)
        
        // Then - distances should be equal (within rounding tolerance)
        assertEquals(distanceAtoB, distanceBtoA, 0.001)
    }
    
    @Test
    fun `distance between San Francisco and Los Angeles should be approximately 559 km`() {
        // Given
        val sanFrancisco = Location(latitude = 37.7749, longitude = -122.4194)
        val losAngeles = Location(latitude = 34.0522, longitude = -118.2437)
        
        // When
        val distance = calculateDistanceUseCase(sanFrancisco, losAngeles)
        
        // Then - approximately 559 km (allow 10 km tolerance for different calculation methods)
        assertTrue("Expected distance around 559 km, got $distance km", 
            abs(distance - 559.0) < 10.0)
    }
    
    @Test
    fun `distance between New York and London should be approximately 5570 km`() {
        // Given
        val newYork = Location(latitude = 40.7128, longitude = -74.0060)
        val london = Location(latitude = 51.5074, longitude = -0.1278)
        
        // When
        val distance = calculateDistanceUseCase(newYork, london)
        
        // Then - approximately 5570 km (allow 30 km tolerance)
        assertTrue("Expected distance around 5570 km, got $distance km", 
            abs(distance - 5570.0) < 30.0)
    }
    
    @Test
    fun `distance should always be non-negative`() {
        // Given
        val location1 = Location(latitude = 10.0, longitude = 20.0)
        val location2 = Location(latitude = -10.0, longitude = -20.0)
        
        // When
        val distance = calculateDistanceUseCase(location1, location2)
        
        // Then
        assertTrue("Distance should be non-negative, got $distance", distance >= 0.0)
    }
    
    @Test
    fun `distance across International Date Line should be calculated correctly`() {
        // Given - two locations across the International Date Line
        val tokyo = Location(latitude = 35.6762, longitude = 139.6503)
        val sanFrancisco = Location(latitude = 37.7749, longitude = -122.4194)
        
        // When
        val distance = calculateDistanceUseCase(tokyo, sanFrancisco)
        
        // Then - approximately 8280 km (allow 50 km tolerance)
        assertTrue("Expected distance around 8280 km, got $distance km", 
            abs(distance - 8280.0) < 50.0)
    }
    
    @Test
    fun `distance should be less than Earth's half circumference`() {
        // Given - antipodal points (nearly opposite sides of Earth)
        val location1 = Location(latitude = 0.0, longitude = 0.0)
        val location2 = Location(latitude = 0.0, longitude = 179.0)
        
        // When
        val distance = calculateDistanceUseCase(location1, location2)
        
        // Then - should be less than half of Earth's circumference (~20,037 km)
        assertTrue("Distance $distance km exceeds half Earth's circumference", 
            distance < 20037.0)
    }
    
    @Test
    fun `small distance should be calculated accurately`() {
        // Given - two locations about 1 km apart
        val location1 = Location(latitude = 0.0, longitude = 0.0)
        val location2 = Location(latitude = 0.009, longitude = 0.009) // roughly 1.4 km apart
        
        // When
        val distance = calculateDistanceUseCase(location1, location2)
        
        // Then - should be positive and small
        assertTrue("Expected small distance, got $distance km", 
            distance > 0.0 && distance < 2.0)
    }
}
