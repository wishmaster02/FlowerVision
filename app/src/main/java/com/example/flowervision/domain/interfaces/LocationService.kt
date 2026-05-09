package com.example.flowervision.domain.interfaces

import android.location.Location

interface LocationService {
    suspend fun getCurrentLocation(): Location?
    suspend fun getLocationCommonName(location: Location?): String
    suspend fun getLocationCommonName(lat: Double?, long: Double?): String
    suspend fun isLocationEnabled(): Boolean
}