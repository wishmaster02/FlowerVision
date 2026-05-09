package com.example.flowervision.di

import com.example.flowervision.data.service.location.DefaultLocationService
import com.example.flowervision.domain.interfaces.LocationService
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class LocationModule {

    @Binds
    @Singleton
    abstract fun bindLocationService(defaultLocationService: DefaultLocationService): LocationService
}