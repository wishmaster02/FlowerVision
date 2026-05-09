package com.example.flowervision.data.source.network.model.trefle

data class Growth(
    val ph_maximum: Float?,
    val ph_minimum: Float?,
    val light: Int?,
    val atmospheric_humidity: Int?,
    val growth_months: List<String>?,
    val bloom_months: List<String>?,
    val fruit_months: List<String>?,
    val minimum_precipitation: MinimumPrecipitation?,
    val maximum_precipitation: MaximumPrecipitation?,
    val minimum_temperature: MinimumTemperature?,
    val maximum_temperature: MaximumTemperature?,
    val soil_nutriments: Int?,
    val soil_humidity: Int?,
    val soil_texture: String?,
    val soil_salinity: Int?
)