package com.example.flowervision.data.source.network.model.trefle

data class Data(
    val id: Int,
    val author: String?,
    val bibliography: String?,
    val common_name: String?,
    val family: String?,
    val family_common_name: String?,
    val genus: String?,
    val genus_id: Int,
    val image_url: String?,
    val rank: String?,
    val scientific_name: String?,
    val slug: String?,
    val status: String?,
    val synonyms: List<String?>,
    val year: Int?
)