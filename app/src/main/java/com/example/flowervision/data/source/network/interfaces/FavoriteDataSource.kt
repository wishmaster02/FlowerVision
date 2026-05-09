package com.example.flowervision.data.source.network.interfaces

import com.example.flowervision.domain.profile.Favorite
import com.google.firebase.firestore.CollectionReference

interface FavoriteDataSource {
    val collection: CollectionReference
    suspend fun create(item: Favorite)
    suspend fun contains(id: Int): Boolean
    suspend fun delete(id: Int)
    suspend fun get(id: Int): Favorite?
    suspend fun getAll(): List<Favorite>
}