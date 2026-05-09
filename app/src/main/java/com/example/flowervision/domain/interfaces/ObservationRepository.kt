package com.example.flowervision.domain.interfaces

import androidx.lifecycle.LiveData
import com.example.flowervision.domain.PredictedFlower
import com.example.flowervision.domain.location.CurrentLocation
import com.example.flowervision.domain.profile.Observation

interface ObservationRepository {
    suspend fun create(item: PredictedFlower, location: CurrentLocation?, imagePath: String): Boolean
    suspend fun read(id: Long): Observation?
    suspend fun delete(id: Long): Boolean
    fun getAll(): LiveData<List<Observation>>
}