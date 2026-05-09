package com.example.flowervision.data.service.storage

import android.net.Uri
import com.example.flowervision.domain.interfaces.AuthService
import com.example.flowervision.domain.interfaces.StorageService
import com.google.firebase.storage.FirebaseStorage
import com.google.firebase.storage.storageMetadata
import kotlinx.coroutines.tasks.await
import java.io.File
import javax.inject.Inject

class FirebaseStorageService @Inject constructor(
    private val storage: FirebaseStorage,
    private val auth: AuthService
) : StorageService {

    override suspend fun addFavoritePicture(favoriteId: Int, picture: ByteArray): Uri {
        val storageRef = storage
            .reference
            .child("${auth.userId}/favorites/${favoriteId}.jpg")

        val metadata = storageMetadata {
            contentType = "image/jpg"
        }

        storageRef.putBytes(picture, metadata).await()
        return storageRef.downloadUrl.await()
    }

    override suspend fun deleteFavoritePicture(favoriteId: Int) {
        val storageRef = storage.reference
            .child("${auth.userId}/favorites/${favoriteId}.jpg")

        storageRef.delete().await()
    }

    override suspend fun addObservationPicture(file: File): Uri {
        val file = Uri.fromFile(file)
        val storageRef = storage.reference
            .child("${auth.userId}/observations/${file.lastPathSegment}")

        val metadata = storageMetadata {
            contentType = "image/jpg"
        }

        storageRef.putFile(file, metadata).await()
        return storageRef.downloadUrl.await()
    }

    override suspend fun deleteObservationPicture(observationId: Long) {
        val storageRef = storage.reference
            .child("${auth.userId}/observations/${observationId}.jpg")

        storageRef.delete().await()
    }

    override suspend fun addComparisonPicture(flowerId: Int, image: ByteArray): Uri {
        val storageRef = storage.reference
            .child("${auth.userId}/comparisons/${flowerId}.jpg")

        val metadata = storageMetadata {
            contentType = "image/jpg"
        }

        storageRef.putBytes(image, metadata).await()
        return storageRef.downloadUrl.await()
    }

    override suspend fun deleteComparisonPicture(flowerId: Int) {
        val storageRef = storage.reference
            .child("${auth.userId}/comparisons/${flowerId}.jpg")

        storageRef.delete().await()
    }
}
