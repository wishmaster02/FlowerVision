package com.example.flowervision.data.source

import androidx.lifecycle.LiveData
import com.example.flowervision.domain.comparison.ComparisonItem
import com.google.firebase.firestore.CollectionReference
import com.google.firebase.firestore.EventListener
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.ListenerRegistration
import com.google.firebase.firestore.QuerySnapshot
import com.google.firebase.firestore.toObjects

class ComparisonLiveData(private val reference: CollectionReference) : LiveData<List<ComparisonItem>>(), EventListener<QuerySnapshot> {

    private var _listenerRegistration: ListenerRegistration? = null

    override fun onActive() {
        super.onActive()
        _listenerRegistration = reference.addSnapshotListener(this)
    }

    override fun onInactive() {
        super.onInactive()
        _listenerRegistration!!.remove()
    }

    override fun onEvent(value: QuerySnapshot?, error: FirebaseFirestoreException?) {
        value?.let { snapshots ->
            this.value = snapshots.toObjects<ComparisonItem>()
        }
    }
}