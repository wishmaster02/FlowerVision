package com.example.flowervision.data

import com.example.flowervision.data.source.network.model.perenual.PerenualFlower
import com.example.flowervision.data.source.network.model.trefle.TrefleFlower

data class FlowerWrapper (
    val trefleFlower: TrefleFlower?,
    val perenualFlower: PerenualFlower?
)