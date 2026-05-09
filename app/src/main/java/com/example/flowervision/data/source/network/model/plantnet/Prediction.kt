package com.example.flowervision.data.source.network.model.plantnet

data class Prediction(
    val language: String?,
    val bestMatch: String?,
    val results: List<Result>?,
)