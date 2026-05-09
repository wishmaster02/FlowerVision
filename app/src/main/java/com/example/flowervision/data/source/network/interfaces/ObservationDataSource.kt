package com.example.flowervision.data.source.network.interfaces

import com.example.flowervision.domain.profile.Observation
import com.google.firebase.firestore.CollectionReference

interface ObservationDataSource {
    val collection: CollectionReference
    suspend fun create(item: Observation)
    suspend fun read(id: Long): Observation?
    suspend fun contains(id: Long): Boolean
    suspend fun delete(id: Long)
    suspend fun getAll(): List<Observation>
}