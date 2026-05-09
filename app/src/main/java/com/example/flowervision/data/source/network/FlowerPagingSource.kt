package com.example.flowervision.data.source.network

import android.util.Log
import androidx.paging.PagingSource
import androidx.paging.PagingState
import com.example.flowervision.BuildConfig
import com.example.flowervision.data.source.network.interfaces.PerenualDataSource
import com.example.flowervision.data.toFlowersList
import com.example.flowervision.domain.Flower
import com.example.flowervision.domain.util.Converter.toInt
import com.example.flowervision.presentation.util.Filter
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okio.IOException
import retrofit2.HttpException

// Inspired by an official Google Codelab project
// https://developer.android.com/codelabs/android-paging-basics#0
class FlowerPagingSource (
    private val perenual: PerenualDataSource,
    private val query: String? = null,
    private val filter: Filter? = null,
    private val order: String? = null,
    private val startingPage: Int = 1
) : PagingSource<Int, Flower>() {

    override suspend fun load(params: LoadParams<Int>): LoadResult<Int, Flower> {
        val start = params.key ?: startingPage
        try {
            val response = loadData(filter, query, order, start)
            return LoadResult.Page(
                data = response,
                prevKey = when (start) {
                    startingPage -> null
                    else -> start - 1
                },
                nextKey = if(response.isEmpty()) null else start + 1
            )
        } catch (ex: IOException) {
            Log.e(TAG, ex.message ?: "An unknown error has occurred.")
            return LoadResult.Error(ex)
        } catch (ex: HttpException) {
            Log.e(TAG, ex.message ?: "An unknown error has occurred.")
            return LoadResult.Error(ex)
        }
    }

    private suspend fun loadData(filter: Filter?, query: String?, order: String?, startingPage: Int = 1): List<Flower> =
        withContext(Dispatchers.IO){
            perenual.getFlowers(
                query = query,
                page = startingPage,
                edible = filter?.isEdible?.toInt(),
                poisonous = filter?.isPoisonous?.toInt(),
                indoor = filter?.isIndoor?.toInt(),
                perenualKey = BuildConfig.PERENUAL_KEY,
                order = order
            ).toFlowersList().filter {
                !it.defaultPicture.isNullOrEmpty() && it.id <= PERENUAL_LIMIT_ID
            }
        }

    override fun getRefreshKey(state: PagingState<Int, Flower>): Int? = null

    companion object {
        private const val TAG = "FlowerPagingSource"
        private const val PERENUAL_LIMIT_ID = 3000
        const val NETWORK_PAGE_SIZE = 30
    }
}