package com.example.flowervision.data.source.network

import com.example.flowervision.data.source.network.interfaces.ObservationDataSource
import com.example.flowervision.domain.profile.Observation
import com.example.flowervision.domain.interfaces.AuthService
import com.google.firebase.firestore.CollectionReference
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.toObject
import com.google.firebase.firestore.toObjects
import kotlinx.coroutines.tasks.await
import javax.inject.Inject

class RemoteObservationDataSource @Inject constructor(
    private val firestore: FirebaseFirestore,
    private val auth: AuthService
) : ObservationDataSource {

    override val collection: CollectionReference
        get() = firestore
            .collection(USER_COLLECTION)
            .document(auth.userId)
            .collection(OBSERVATION_COLLECTION)

    override suspend fun create(item: Observation) {
        firestore
            .collection(USER_COLLECTION)
            .document(auth.userId)
            .collection(OBSERVATION_COLLECTION)
            .document(item.id.toString())
            .set(item)
            .await()
    }

    override suspend fun read(id: Long): Observation? {
        return firestore
            .collection(USER_COLLECTION)
            .document(auth.userId)
            .collection(OBSERVATION_COLLECTION)
            .document(id.toString())
            .get()
            .await()
            .toObject<Observation>()
    }

    override suspend fun contains(id: Long): Boolean {
        return firestore
            .collection(USER_COLLECTION)
            .document(auth.userId)
            .collection(OBSERVATION_COLLECTION)
            .document(id.toString())
            .get()
            .await()
            .exists()
    }

    override suspend fun delete(id: Long) {
        firestore
            .collection(USER_COLLECTION)
            .document(auth.userId)
            .collection(OBSERVATION_COLLECTION)
            .document(id.toString())
            .delete()
            .await()
    }

    override suspend fun getAll(): List<Observation> {
        return firestore
            .collection(USER_COLLECTION)
            .document(auth.userId)
            .collection(OBSERVATION_COLLECTION)
            .get()
            .await()
            .toObjects<Observation>()
    }

    private companion object {
        const val USER_COLLECTION = "users"
        const val OBSERVATION_COLLECTION = "observations"
    }
}