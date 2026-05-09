package com.example.flowervision.data.source.network.model.plantnet

data class Image(
    val organ: String,
    val author: String,
    val license: String,
    val date: Date,
    val url: Url,
    val citation: String,
)