package com.example.flowervision.data.source.network.model.trefle

data class Native(
    val id: Int,
    val links: NativeLinks,
    val name: String,
    val slug: String,
    val species_count: Int,
    val tdwg_code: String,
    val tdwg_level: Int
)