package com.example.flowervision.data

import android.util.Log
import androidx.lifecycle.LiveData
import com.example.flowervision.data.source.ObservationLiveData
import com.example.flowervision.data.source.network.interfaces.ObservationDataSource
import com.example.flowervision.domain.PredictedFlower
import com.example.flowervision.domain.profile.Observation
import com.example.flowervision.domain.interfaces.ObservationRepository
import com.example.flowervision.domain.interfaces.StorageService
import com.example.flowervision.domain.location.CurrentLocation
import com.example.flowervision.domain.util.Util
import java.io.File
import javax.inject.Inject

class DefaultObservationRepository @Inject constructor (
    private val storageService: StorageService,
    private val observationDataSource: ObservationDataSource
) : ObservationRepository {

    override suspend fun create(item: PredictedFlower, location: CurrentLocation?, imagePath: String): Boolean {
        try {
            val file = File(imagePath)
            val uri = storageService.addObservationPicture(file)
            val observation = Observation(
                id = file.nameWithoutExtension.toLong(),
                flowerId = item.id,
                defaultPicture = uri.toString(),
                commonName = item.commonName,
                scientificName = item.scientificName,
                flowerGenus = item.genus,
                flowerFamily = item.family,
                lat = location?.lat,
                long = location?.long,
                location = location?.name,
                date = Util.getLocalDate()
            )
            observationDataSource.create(observation)
        } catch (ex: Exception) {
            Log.e(TAG, ex.toString())
            return false
        }
        return true
    }

    override suspend fun read(id: Long): Observation? {
        try {
            return observationDataSource.read(id)
        } catch (ex: Exception) {
            Log.e(TAG, "Failed to get document: ${ex.toString()}")
        }
        return null
    }

    override suspend fun delete(id: Long): Boolean {
        try {
            storageService.deleteObservationPicture(id)
            observationDataSource.delete(id)
        } catch (ex: Exception) {
            Log.e(TAG, ex.toString())
            return false
        }
        return true
    }

    override fun getAll(): LiveData<List<Observation>> {
        return ObservationLiveData(observationDataSource.collection)
    }

    private companion object {
        const val TAG = "DefaultObservationRepository"
    }
}