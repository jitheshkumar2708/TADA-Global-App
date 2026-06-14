package com.example.tadaapp.domain.usecase

import com.example.tadaapp.domain.model.AqiData
import com.example.tadaapp.domain.model.Location
import com.example.tadaapp.domain.repository.AqiRepository
import javax.inject.Inject

/**
 * Use case for retrieving Air Quality Index data for a specific location.
 * 
 * This use case encapsulates the business logic for fetching AQI information
 * and coordinates with the AqiRepository to retrieve data.
 * 
 * @property aqiRepository The repository for accessing AQI data
 */
class GetAqiForLocationUseCase @Inject constructor(
    private val aqiRepository: AqiRepository
) {
    
    /**
     * Retrieves Air Quality Index data for the specified location.
     * 
     * @param location The geographic coordinates for which to fetch AQI data
     * @return Result containing AqiData on success, or an exception on failure
     */
    suspend operator fun invoke(location: Location): Result<AqiData> {
        return aqiRepository.getAqiForLocation(location)
    }
}
