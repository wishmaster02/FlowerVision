package com.example.flowervision.data.source.network.interfaces

import com.example.flowervision.data.source.network.model.trefle.TrefleFlower
import com.example.flowervision.data.source.network.model.trefle.TrefleFlowers
import retrofit2.http.GET
import retrofit2.http.Path
import retrofit2.http.Query

interface TrefleDataSource {

    @GET("api/v1/plants/search")
    suspend fun getFlowerData(@Query("token") trefleKey: String, @Query("q") plantName: String, @Query("page") page: Int): TrefleFlowers

    @GET("api/v1/species/{slug}")
    suspend fun getFlowerSpecie(@Path("slug") slugName: String, @Query("token") trefleKey: String): TrefleFlower
}