package com.example.flowervision.data

import android.util.Log
import androidx.lifecycle.LiveData
import com.example.flowervision.data.source.FavoriteLiveData
import com.example.flowervision.data.source.network.interfaces.FavoriteDataSource
import com.example.flowervision.domain.profile.Favorite
import com.example.flowervision.domain.Flower
import com.example.flowervision.domain.interfaces.FavoriteRepository
import com.example.flowervision.domain.interfaces.StorageService
import javax.inject.Inject

class DefaultFavoriteRepository @Inject constructor(
    private val storage: StorageService,
    private val remoteFavoriteDataSource: FavoriteDataSource
) : FavoriteRepository {

    override suspend fun create(item: Flower, image: ByteArray): Boolean {
        try {
            val uri = storage.addFavoritePicture(item.id, image)
            val favorite = Favorite(
                flowerId = item.id,
                defaultPicture = uri.toString(),
                commonName = item.commonName,
                scientificName = item.scientificName,
                flowerGenus = item.genus,
                flowerFamily = item.family,
                timestamp = System.currentTimeMillis().toInt()
            )
            remoteFavoriteDataSource.create(favorite)
        } catch (ex: Exception) {
            Log.e(TAG, ex.toString())
            return false
        }
        return true
    }

    override suspend fun read(id: Int): Favorite? {
        try {
            return remoteFavoriteDataSource.get(id)
        } catch (ex: Exception) {
            Log.e(TAG, "Failed to read document: ${ex.toString()}")
        }
        return null
    }

    override suspend fun delete(id: Int): Boolean {
        try {
            storage.deleteFavoritePicture(id)
            remoteFavoriteDataSource.delete(id)
        } catch (ex: Exception) {
            Log.e(TAG, "Failed to delete document: ${ex.toString()}")
            return false
        }
        return true
    }

    override fun getAll(): LiveData<List<Favorite>> {
        return FavoriteLiveData(remoteFavoriteDataSource.collection)
    }

    override fun getReference(): Any {
        return remoteFavoriteDataSource.collection
    }

    private companion object {
        const val TAG = "DefaultFavoriteRepository"
    }
}