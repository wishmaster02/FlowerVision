package com.example.flowervision.presentation.util

data class PagerArgs(
    val query: String? = null,
    val filter: Filter? = null,
    val order: String? = null,
    val initialPage: Int = 1
)
