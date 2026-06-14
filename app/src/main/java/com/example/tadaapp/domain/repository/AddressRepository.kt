package com.example.tadaapp.domain.repository

import com.example.tadaapp.domain.model.Location

interface AddressRepository {
    suspend fun getAddressFromLocation(location: Location): Result<String>
}