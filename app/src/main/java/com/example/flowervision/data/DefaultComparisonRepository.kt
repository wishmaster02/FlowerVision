package com.example.flowervision.data

import android.util.Log
import androidx.lifecycle.LiveData
import com.example.flowervision.data.source.ComparisonLiveData
import com.example.flowervision.data.source.network.interfaces.ComparisonDataSource
import com.example.flowervision.domain.FlowerSpecie
import com.example.flowervision.domain.comparison.ComparisonItem
import com.example.flowervision.domain.interfaces.ComparisonRepository
import com.example.flowervision.domain.interfaces.StorageService
import javax.inject.Inject

class DefaultComparisonRepository @Inject constructor (
    private val storageService: StorageService,
    private val remoteDataSource: ComparisonDataSource,
) : ComparisonRepository {

    override suspend fun add(flower: FlowerSpecie, image: ByteArray): Boolean {
        try {
            val url = storageService.addComparisonPicture(flower.data.id, image)
            val comparisonItem = ComparisonItem(
                defaultImage = url.toString(),
                data = flower.data,
                care = flower.care
            )
            remoteDataSource.add(comparisonItem)
        } catch (ex: Exception){
            Log.e(TAG, "Failed to create document: ${ex.toString()}")
            return false
        }
        return true
    }

    override suspend fun remove(flower: ComparisonItem): Boolean {
        try {
            storageService.deleteComparisonPicture(flower.data!!.id)
            remoteDataSource.remove(flower)
        } catch (ex: Exception) {
            Log.e(TAG, "Failed to remove document: ${ex.toString()}")
            return false
        }
        return true
    }

    override fun getAll(): LiveData<List<ComparisonItem>> {
        return ComparisonLiveData(remoteDataSource.collection)
    }

    private companion object {
        const val TAG = "DefaultComparisonRepository"
    }
}