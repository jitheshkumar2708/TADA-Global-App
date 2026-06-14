package com.example.tadaapp.di

import com.example.tadaapp.data.repository.AqiRepositoryImpl
import com.example.tadaapp.data.repository.BookingRepositoryImpl
import com.example.tadaapp.domain.repository.AqiRepository
import com.example.tadaapp.domain.repository.BookingRepository
import com.example.tadaapp.data.repository.AddressRepositoryImpl
import com.example.tadaapp.domain.repository.AddressRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {

    @Binds
    @Singleton
    abstract fun bindBookingRepository(
        bookingRepositoryImpl: BookingRepositoryImpl
    ): BookingRepository

    @Binds
    @Singleton
    abstract fun bindAqiRepository(
        aqiRepositoryImpl: AqiRepositoryImpl
    ): AqiRepository

    @Binds
    @Singleton
    abstract fun bindAddressRepository(
        addressRepositoryImpl: AddressRepositoryImpl
    ): AddressRepository
}