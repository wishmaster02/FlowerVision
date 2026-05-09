package com.example.flowervision.domain.interfaces

import androidx.lifecycle.LiveData
import com.example.flowervision.domain.FlowerSpecie
import com.example.flowervision.domain.comparison.ComparisonItem

interface ComparisonRepository {
    suspend fun add(flower: FlowerSpecie, image: ByteArray): Boolean
    suspend fun remove(flower: ComparisonItem): Boolean
    fun getAll(): LiveData<List<ComparisonItem>>
}