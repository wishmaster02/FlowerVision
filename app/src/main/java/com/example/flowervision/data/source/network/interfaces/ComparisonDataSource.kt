package com.example.flowervision.data.source.network.interfaces

import com.example.flowervision.domain.comparison.ComparisonItem
import com.google.firebase.firestore.CollectionReference

interface ComparisonDataSource {
    val collection: CollectionReference
    suspend fun add(item: ComparisonItem)
    suspend fun remove(item: ComparisonItem)
    suspend fun contains(id: Int): Boolean
    suspend fun listItems(): List<ComparisonItem>
}