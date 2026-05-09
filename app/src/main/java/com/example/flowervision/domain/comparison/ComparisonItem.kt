package com.example.flowervision.domain.comparison

import com.example.flowervision.domain.FlowerSpecieCare
import com.example.flowervision.domain.FlowerSpecieDetails

data class ComparisonItem(
    val defaultImage: String? = null,
    val data: FlowerSpecieDetails? = null,
    val care: FlowerSpecieCare? = null
)