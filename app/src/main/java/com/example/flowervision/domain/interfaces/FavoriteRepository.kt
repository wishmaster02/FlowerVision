package com.example.flowervision.domain.interfaces

import androidx.lifecycle.LiveData
import com.example.flowervision.domain.profile.Favorite
import com.example.flowervision.domain.Flower

interface FavoriteRepository {
    suspend fun create(item: Flower, image: ByteArray): Boolean
    suspend fun read(id: Int): Favorite?
    suspend fun delete(id: Int): Boolean
    fun getAll(): LiveData<List<Favorite>>
    fun getReference(): Any
}