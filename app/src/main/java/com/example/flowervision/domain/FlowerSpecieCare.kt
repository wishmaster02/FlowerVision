package com.example.flowervision.domain

data class FlowerSpecieCare(
    val id: Int = -1,
    val careLevel: String = "",
    val sunlight: String = "",
    val watering: String = "",
    val wateringPeriod: String = "",
    val soilTexture: String = "",
    val minSoilPh: String = "",
    val maxSoilPh: String = "",
    val soilNutrimentsScore: String = "",
    val soilSalinityScore: String = "",
    val pestSusceptibility: String = "",
    val attracts: String = "",
    val pruningMonths: String = "",
    val pruningCount: String = ""
)
