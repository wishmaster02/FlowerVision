package com.example.flowervision.data.source.network.model.perenual

data class Data(
    val id: Int,
    val common_name: String?,
    val scientific_name: List<String>?,
    val other_name: List<String>?,
    val family: String?,
    val hybrid: String?,
    val authority: String?,
    val subspecies: String?,
    val cultivar: String?,
    val variety: String?,
    val species_epithet: String?,
    val genus: String?,
    val default_image: DefaultImage?
)