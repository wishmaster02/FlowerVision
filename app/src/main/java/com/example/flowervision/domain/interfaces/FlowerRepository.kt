package com.example.flowervision.domain.interfaces

import androidx.paging.PagingData
import com.example.flowervision.domain.Flower
import com.example.flowervision.domain.FlowerSpecie
import com.example.flowervision.domain.FlowerSpecieCareGuide
import com.example.flowervision.domain.PredictedFlower
import com.example.flowervision.domain.util.Query
import com.example.flowervision.presentation.util.Filter
import kotlinx.coroutines.flow.Flow
import java.io.File

interface FlowerRepository {
    suspend fun getFlowers(): Query<List<Flower>>
    fun getFlowerPagingSource(
        query: String? = null,
        filter: Filter? = null,
        order: String? = null,
        initialPage: Int = 1
    ): Flow<PagingData<Flower>>
    suspend fun getFlowers(flowerPicture: File): Query<List<PredictedFlower>>
    suspend fun getFlowers(
        name: String? = null,
        edible: Boolean? = null,
        poisonous: Boolean? = null,
        indoor: Boolean? = null,
        page: Int = 1,
        order: String? = null
    ): Query<List<Flower>>
    suspend fun getFlowersByGenus(genus: String): Query<List<Flower>>
    suspend fun getFlowersByFamily(family: String): Query<List<Flower>>
    suspend fun getFlowerSpecie(id: Int, slug: String): Query<FlowerSpecie>
    suspend fun getFlowerSpecieCareGuide(id: Int): Query<FlowerSpecieCareGuide>
}