package com.example.flowervision.data.source.network

import com.example.flowervision.data.source.network.model.perenual.PerenualFlower
import com.example.flowervision.data.source.network.model.trefle.TrefleFlower

data class FlowerSpecieResult (
    val trefle: Result<TrefleFlower>,
    val perenual: Result<PerenualFlower>
)