package com.example.flowervision.domain

data class PredictedFlower(
    val id: String,
    val commonName: String,
    val scientificName: String,
    val probabilityScore: Int,
    val images: List<String>,
    val family: String,
    val genus: String
)