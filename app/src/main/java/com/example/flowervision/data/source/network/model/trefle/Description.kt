package com.example.flowervision.data.source.network.model.trefle

data class Description(
    val id: Int,
    val common_name: String?,
    val scientific_name: String?,
    val year: Int?,
    val bibliography: String?,
    val author: String?,
    val status: String?,
    val rank: String?,
    val family_common_name: String?,
    val observations: String?,
    val vegetable: Boolean?,
    val image_url: String?,
    val genus: String?,
    val family: String?,
    val duration: String?,
    val edible: Boolean?,
    val distribution: Distribution?,
    val distributions: Distributions?,
    val specifications: Specifications?,
    val growth: Growth?,
    val synonyms: List<Synonym>?,
    val images: Images?
)