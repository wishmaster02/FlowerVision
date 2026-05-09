package com.example.flowervision.di

import android.app.Application
import android.location.Geocoder
import com.example.flowervision.data.source.network.interfaces.PerenualDataSource
import com.example.flowervision.data.source.network.interfaces.PlantNetDataSource
import com.example.flowervision.data.source.network.interfaces.TrefleDataSource
import com.google.android.gms.location.FusedLocationProviderClient
import com.google.android.gms.location.LocationServices
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import retrofit2.create
import java.util.Locale
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object AppModule {

    private val moshi = Moshi.Builder().add(KotlinJsonAdapterFactory()).build()
    private const val TREFLE_BASE_URL = "https://trefle.io/"
    private const val PERENUAL_BASE_URL = "https://perenual.com/"
    private const val PLANTNET_BASE_URL = "https://my-api.plantnet.org/"

    @Provides
    @Singleton
    fun provideTrefleApi() : TrefleDataSource {
        return Retrofit.Builder()
            .baseUrl(TREFLE_BASE_URL)
            .addConverterFactory(MoshiConverterFactory.create(moshi))
            .build()
            .create()
    }

    @Provides
    @Singleton
    fun providePerenualApi() : PerenualDataSource {
        return Retrofit.Builder()
            .baseUrl(PERENUAL_BASE_URL)
            .addConverterFactory(MoshiConverterFactory.create(moshi))
            .build()
            .create()
    }

    @Provides
    @Singleton
    fun providePlantNetApi(): PlantNetDataSource {
        return Retrofit.Builder()
            .baseUrl(PLANTNET_BASE_URL)
            .addConverterFactory(MoshiConverterFactory.create(moshi))
            .build()
            .create()
    }

    @Provides
    @Singleton
    fun provideFusedLocationProviderClient(app: Application): FusedLocationProviderClient {
        return LocationServices.getFusedLocationProviderClient(app)
    }

    @Provides
    @Singleton
    fun provideGeocoder(app: Application): Geocoder {
        return Geocoder(app, Locale.getDefault())
    }
}