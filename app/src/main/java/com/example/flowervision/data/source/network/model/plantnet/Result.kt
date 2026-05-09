package com.example.flowervision.data.source.network.model.plantnet

data class Result(
    val score: Double?,
    val species: Species?,
    val images: List<Image>?,
    val gbif: Gbif?,
    val powo: Powo?,
)