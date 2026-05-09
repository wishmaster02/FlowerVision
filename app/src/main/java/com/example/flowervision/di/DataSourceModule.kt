package com.example.flowervision.di

import com.example.flowervision.data.source.network.RemoteComparisonDataSource
import com.example.flowervision.data.source.network.RemoteFavoriteDataSource
import com.example.flowervision.data.source.network.RemoteObservationDataSource
import com.example.flowervision.data.source.network.interfaces.ComparisonDataSource
import com.example.flowervision.data.source.network.interfaces.FavoriteDataSource
import com.example.flowervision.data.source.network.interfaces.ObservationDataSource
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class DataSourceModule {

    @Binds
    @Singleton
    abstract fun bindComparisonDataSource(comparisonDataSource: RemoteComparisonDataSource): ComparisonDataSource

    @Binds
    @Singleton
    abstract fun bindFavoriteDataSource(favoriteDataSource: RemoteFavoriteDataSource): FavoriteDataSource

    @Binds
    @Singleton
    abstract fun bindObservationDataSource(observationDataSource: RemoteObservationDataSource): ObservationDataSource
}