package com.example.flowervision.presentation.util

data class Filter(
    val isEdible: Boolean? = null,
    val isPoisonous: Boolean? = null,
    val isIndoor: Boolean? = null,
    val query: String? = null
)
