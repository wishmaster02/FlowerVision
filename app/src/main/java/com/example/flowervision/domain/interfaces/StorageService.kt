package com.example.flowervision.domain.interfaces

import android.net.Uri
import java.io.File

interface StorageService {
    suspend fun addFavoritePicture(favoriteId: Int, picture: ByteArray): Uri
    suspend fun deleteFavoritePicture(favoriteId: Int)
    suspend fun addObservationPicture(file: File): Uri
    suspend fun deleteObservationPicture(observationId: Long)
    suspend fun addComparisonPicture(flowerId: Int, image: ByteArray): Uri
    suspend fun deleteComparisonPicture(flowerId: Int)
}
