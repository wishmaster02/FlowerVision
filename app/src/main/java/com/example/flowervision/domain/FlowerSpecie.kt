package com.example.flowervision.domain

data class FlowerSpecie(
    val data: FlowerSpecieDetails,
    val bibliography: FlowerSpecieSource,
    val pictures: FlowerSpeciePictures,
    val care: FlowerSpecieCare
)