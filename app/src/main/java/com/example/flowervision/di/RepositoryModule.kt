package com.example.flowervision.di

import com.example.flowervision.data.DefaultComparisonRepository
import com.example.flowervision.data.DefaultFavoriteRepository
import com.example.flowervision.data.DefaultFlowerRepository
import com.example.flowervision.data.DefaultObservationRepository
import com.example.flowervision.domain.interfaces.ComparisonRepository
import com.example.flowervision.domain.interfaces.FavoriteRepository
import com.example.flowervision.domain.interfaces.FlowerRepository
import com.example.flowervision.domain.interfaces.ObservationRepository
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
    abstract fun bindComparisonRepository(comparisonRepository: DefaultComparisonRepository): ComparisonRepository

    @Binds
    @Singleton
    abstract fun bindFavoriteRepository(favoriteRepository: DefaultFavoriteRepository): FavoriteRepository

    @Binds
    @Singleton
    abstract fun bindFlowerRepository(flowerRepository: DefaultFlowerRepository): FlowerRepository

    @Binds
    @Singleton
    abstract fun bindObservationRepository(observationRepository: DefaultObservationRepository): ObservationRepository
}