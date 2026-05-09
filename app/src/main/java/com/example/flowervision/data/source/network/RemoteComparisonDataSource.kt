package com.example.flowervision.data.source.network

import com.example.flowervision.data.source.network.interfaces.ComparisonDataSource
import com.example.flowervision.domain.comparison.ComparisonItem
import com.example.flowervision.domain.interfaces.AuthService
import com.google.firebase.firestore.CollectionReference
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.toObjects
import kotlinx.coroutines.tasks.await
import javax.inject.Inject

class RemoteComparisonDataSource @Inject constructor (
    private val firestore: FirebaseFirestore,
    private val auth: AuthService
) : ComparisonDataSource {

    override val collection: CollectionReference get() =
        firestore
            .collection(USER_COLLECTION)
            .document(auth.userId)
            .collection(COMPARISON_COLLECTION)

    override suspend fun add(item: ComparisonItem) {
        firestore
            .collection(USER_COLLECTION)
            .document(auth.userId)
            .collection(COMPARISON_COLLECTION)
            .document(item.data!!.id.toString())
            .set(item)
            .await()
    }

    override suspend fun remove(item: ComparisonItem) {
        firestore
            .collection(USER_COLLECTION)
            .document(auth.userId)
            .collection(COMPARISON_COLLECTION)
            .document(item.data!!.id.toString())
            .delete()
            .await()
    }

    override suspend fun contains(id: Int): Boolean {
        return firestore
            .collection(USER_COLLECTION)
            .document(auth.userId)
            .collection(COMPARISON_COLLECTION)
            .document(id.toString())
            .get()
            .await()
            .exists()
    }

    override suspend fun listItems(): List<ComparisonItem> {
        return firestore
            .collection(USER_COLLECTION)
            .document(auth.userId)
            .collection(COMPARISON_COLLECTION)
            .get()
            .await()
            .toObjects<ComparisonItem>()
    }

    private companion object{
        const val USER_COLLECTION = "users"
        const val COMPARISON_COLLECTION = "comparisons"
    }
}