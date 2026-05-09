package com.example.flowervision.data.source.network

import com.example.flowervision.data.source.network.interfaces.FavoriteDataSource
import com.example.flowervision.domain.profile.Favorite
import com.example.flowervision.domain.interfaces.AuthService
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.toObject
import com.google.firebase.firestore.toObjects
import kotlinx.coroutines.tasks.await
import javax.inject.Inject

class RemoteFavoriteDataSource @Inject constructor(
    private val firestore: FirebaseFirestore,
    private val auth: AuthService
) : FavoriteDataSource {

    override val collection
        get() = firestore
            .collection(USER_COLLECTION)
            .document(auth.userId)
            .collection(FAVORITE_COLLECTION)

    override suspend fun create(item: Favorite) {
        firestore
            .collection(USER_COLLECTION)
            .document(auth.userId)
            .collection(FAVORITE_COLLECTION)
            .document(item.flowerId.toString())
            .set(item)
            .await()
    }

    override suspend fun contains(id: Int): Boolean {
        return firestore
            .collection(USER_COLLECTION)
            .document(auth.userId)
            .collection(FAVORITE_COLLECTION)
            .document(id.toString())
            .get()
            .await()
            .exists()
    }

    override suspend fun delete(id: Int) {
        firestore
            .collection(USER_COLLECTION)
            .document(auth.userId)
            .collection(FAVORITE_COLLECTION)
            .document(id.toString())
            .delete()
            .await()
    }

    override suspend fun get(id: Int): Favorite? {
        return firestore
            .collection(USER_COLLECTION)
            .document(auth.userId)
            .collection(FAVORITE_COLLECTION)
            .document(id.toString())
            .get()
            .await()
            .toObject<Favorite>()
    }

    override suspend fun getAll(): List<Favorite> {
        return firestore
            .collection(USER_COLLECTION)
            .document(auth.userId)
            .collection(FAVORITE_COLLECTION)
            .get()
            .await()
            .toObjects<Favorite>()
    }

    private companion object {
        const val USER_COLLECTION = "users"
        const val FAVORITE_COLLECTION = "favorites"
    }
}