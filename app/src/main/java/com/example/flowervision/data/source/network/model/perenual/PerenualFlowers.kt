package com.example.flowervision.data.source.network.model.perenual

data class PerenualFlowers(
    val data: List<Data>?,
    val to: Int?,
    val per_page: Int?,
    val current_page: Int?,
    val from: Int?,
    val last_page: Int?,
    val total: Int?
)