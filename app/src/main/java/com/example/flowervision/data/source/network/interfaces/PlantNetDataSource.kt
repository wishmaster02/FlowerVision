package com.example.flowervision.data.source.network.interfaces

import com.example.flowervision.data.source.network.model.plantnet.Prediction
import okhttp3.MultipartBody
import okhttp3.RequestBody
import retrofit2.http.Multipart
import retrofit2.http.POST
import retrofit2.http.Part
import retrofit2.http.Query

interface PlantNetDataSource {

    @Multipart
    @POST("v2/identify/all")
    suspend fun sendPlantData(
        @Part images: MultipartBody.Part,
        @Part("organs") organs: RequestBody,
        @Query("include-related-images") includeImages: Boolean? = true,
        @Query("no-reject") rejectInvalidPictures: Boolean? = false,
        @Query("nb-results") resultsCount: Int? = 10,
        @Query("lang") languageCode: String? = "hu",
        @Query("detailed") detailedInformation: Boolean? = true,
        @Query("api-key") plantNetKey: String
    ): Prediction
}