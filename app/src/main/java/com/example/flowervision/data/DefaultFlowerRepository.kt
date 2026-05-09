package com.example.flowervision.data

import android.util.Log
import androidx.paging.Pager
import androidx.paging.PagingConfig
import androidx.paging.PagingData
import com.example.flowervision.BuildConfig
import com.example.flowervision.data.source.network.FlowerPagingSource
import com.example.flowervision.data.source.network.FlowerSpecieResult
import com.example.flowervision.data.source.network.interfaces.PerenualDataSource
import com.example.flowervision.data.source.network.interfaces.PlantNetDataSource
import com.example.flowervision.data.source.network.interfaces.TrefleDataSource
import com.example.flowervision.domain.Flower
import com.example.flowervision.domain.FlowerSpecie
import com.example.flowervision.domain.FlowerSpecieCareGuide
import com.example.flowervision.domain.PredictedFlower
import com.example.flowervision.domain.interfaces.FlowerRepository
import com.example.flowervision.domain.util.Converter.toInt
import com.example.flowervision.domain.util.Query
import com.example.flowervision.presentation.util.Filter
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.Flow
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.asRequestBody
import okhttp3.RequestBody.Companion.toRequestBody
import java.io.File
import javax.inject.Inject

class DefaultFlowerRepository @Inject constructor(
    private val trefleAPI: TrefleDataSource,
    private val perenualAPI: PerenualDataSource,
    private val plantNetAPI: PlantNetDataSource
) : FlowerRepository {

    override fun getFlowerPagingSource(query: String?, filter: Filter?, order: String?, initialPage: Int): Flow<PagingData<Flower>> {
        return Pager(
            config = PagingConfig(
                prefetchDistance = 1,
                pageSize = FlowerPagingSource.NETWORK_PAGE_SIZE
            ),
            pagingSourceFactory = {
                FlowerPagingSource(
                    perenual = perenualAPI,
                    query = query,
                    filter = filter,
                    order = order,
                    startingPage = initialPage
                )
            }
        ).flow
    }

    override suspend fun getFlowers(): Query<List<Flower>> {
        try {
            Log.d(TAG, "Calling getFlowers()")
            val result = perenualAPI.getFlowers(BuildConfig.PERENUAL_KEY)
            return Query.Success(data = result.toFlowersList())
        } catch (ex: Exception) {
            return Query.Failed(ex.message ?: "An internal error has occurred.")
        }
    }

    override suspend fun getFlowers(flowerPicture: File): Query<List<PredictedFlower>> {
        try {
            Log.d(TAG, "Calling getFlowers()")
            val requestImageBody = flowerPicture
                .asRequestBody("image/jpeg".toMediaType())
            val requestOrganBody = "auto"
                .toRequestBody("text/plain".toMediaType())
            val multipartImageBody = MultipartBody.Part
                .createFormData(
                    name = "images",
                    filename = flowerPicture.name,
                    body = requestImageBody
                )
            val results = plantNetAPI.sendPlantData(
                images = multipartImageBody,
                organs = requestOrganBody,
                plantNetKey = BuildConfig.PLANTNET_KEY
            )
            return Query.Success(data = results.toPredicatedFlowersList())
        } catch (ex: Exception) {
            return Query.Failed(ex.message ?: "An internal error has occurred.")
        }
    }

    override suspend fun getFlowers(
        name: String?,
        edible: Boolean?,
        poisonous: Boolean?,
        indoor: Boolean?,
        page: Int,
        order: String?
    ): Query<List<Flower>> {
        try {
            Log.d(TAG, "Calling getFlowers()")
            val result = perenualAPI.getFlowers(
                perenualKey = BuildConfig.PERENUAL_KEY,
                query = name,
                edible = edible?.toInt(),
                poisonous = poisonous?.toInt(),
                indoor = indoor?.toInt(),
                page = page
            )
            return Query.Success(data = result.toFlowersList())
        } catch (ex: Exception) {
            return Query.Failed(ex.message ?: "An internal error has occurred.")
        }
    }

    override suspend fun getFlowerSpecieCareGuide(id: Int): Query<FlowerSpecieCareGuide> {
        try {
            Log.d(TAG, "Calling getFlowerSpecieCareGuide()")
            val result = perenualAPI.getFlowerCareGuideById(BuildConfig.PERENUAL_KEY, id)
            return Query.Success(data = result.toFlowerSpecieCareGuide())
        } catch (ex: Exception) {
            return Query.Failed(ex.message ?: "An internal error has occurred.")
        }
    }

    override suspend fun getFlowersByGenus(genus: String): Query<List<Flower>> {
        try {
            Log.d(TAG, "Calling getFlowersByGenus()")
            val result = perenualAPI.getFlowers(BuildConfig.PERENUAL_KEY, genus)
            return Query.Success(data = result.toFlowersList())
        } catch (ex: Exception) {
            return Query.Failed(ex.message ?: "An internal error has occurred.")
        }
    }

    override suspend fun getFlowersByFamily(family: String): Query<List<Flower>> {
        try {
            Log.d(TAG, "Calling getFlowersByFamily()")
            val result = perenualAPI.getFlowers(family)
            return Query.Success(data = result.toFlowersList())
        } catch (ex: Exception) {
            return Query.Failed(ex.message ?: "An internal error has occurred.")
        }
    }

    private suspend fun getFlower(id: Int, slug: String): FlowerSpecieResult = coroutineScope {
        val perenualResult = async {
            runCatching {
                perenualAPI.getFlowerDetailsById(id, BuildConfig.PERENUAL_KEY)
            }
        }
        val trefleResult = async {
            runCatching {
                trefleAPI.getFlowerSpecie(slug, BuildConfig.TREFLE_KEY)
            }
        }
        FlowerSpecieResult(
            trefle = trefleResult.await(),
            perenual = perenualResult.await()
        )
    }

    override suspend fun getFlowerSpecie(id: Int, slug: String): Query<FlowerSpecie> {
        return coroutineScope {
            val flowerResult = getFlower(id, slug)
            val flowerSpecie = FlowerWrapper(
                trefleFlower = flowerResult.trefle.getOrNull(),
                perenualFlower = flowerResult.perenual.getOrNull()
            )
            when (flowerResult.perenual.isSuccess) {
                true -> {
                    Query.Success(
                        data = FlowerSpecie(
                            data = flowerSpecie.toFlowerSpecieDetails(),
                            bibliography = flowerSpecie.toFlowerSpecieSource(),
                            pictures = flowerSpecie.toFlowerSpeciePictures(),
                            care = flowerSpecie.toFlowerSpecieCare()
                        )
                    )
                }
                false -> Query.Failed(flowerResult.perenual.exceptionOrNull()?.message.toString())
            }
        }
    }


    private companion object {
        const val TAG = "DefaultFlowerRepository"
    }
}