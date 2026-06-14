package com.example.tadaapp.domain.repository

import com.example.tadaapp.domain.model.AqiData
import com.example.tadaapp.domain.model.Location

/**
 * Repository interface for accessing Air Quality Index data.
 * Abstracts data source access for AQI operations.
 */
interface AqiRepository {
    
    /**
     * Retrieves Air Quality Index data for a specific location.
     *
     * @param location The geographic coordinates for which to fetch AQI data
     * @return Result containing AqiData on success, or an exception on failure
     */
    suspend fun getAqiForLocation(location: Location): Result<AqiData>
}
