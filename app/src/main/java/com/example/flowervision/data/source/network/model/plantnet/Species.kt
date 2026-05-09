package com.example.flowervision.data.source.network.model.plantnet

data class Species(
    val scientificNameWithoutAuthor: String?,
    val scientificNameAuthorship: String?,
    val genus: Genus?,
    val family: Family?,
    val commonNames: List<String>?,
    val scientificName: String?,
)