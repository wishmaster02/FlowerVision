package com.example.flowervision.data.source.network.model.perenual

data class CareData(
    val id: Int,
    val species_id: Int,
    val common_name: String,
    val scientific_name: List<String>,
    val section: List<Section>
)