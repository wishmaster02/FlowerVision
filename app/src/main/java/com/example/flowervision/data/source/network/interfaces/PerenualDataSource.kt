package com.example.flowervision.data.source.network.interfaces

import com.example.flowervision.data.source.network.model.perenual.PerenualFlower
import com.example.flowervision.data.source.network.model.perenual.FlowerCare
import com.example.flowervision.data.source.network.model.perenual.PerenualFlowers
import retrofit2.http.GET
import retrofit2.http.Path
import retrofit2.http.Query

interface PerenualDataSource {

    @GET("api/v2/species/details/{id}")
    suspend fun getFlowerDetailsById(@Path("id") id: Int, @Query("key") perenualKey: String): PerenualFlower

    @GET("api/species-care-guide-list")
    suspend fun getFlowerCareGuideById(@Query("key") perenualKey: String, @Query("species_id") id: Int): FlowerCare

    @GET("api/v2/species-list")
    suspend fun getFlowers(
        @Query("key") perenualKey: String,
        @Query("q") query: String? = null,
        @Query("edible") edible: Int? = null,
        @Query("poisonous") poisonous: Int? = null,
        @Query("indoor") indoor: Int? = null,
        @Query("page") page: Int = 1,
        @Query("order") order: String? = null
    ): PerenualFlowers

    @GET("api/v2/species-list")
    suspend fun getFlowers(@Query("key") perenualKey: String): PerenualFlowers
}