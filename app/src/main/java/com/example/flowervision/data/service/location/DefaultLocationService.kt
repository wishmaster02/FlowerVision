package com.example.flowervision.data.service.location

import android.Manifest
import android.app.Application
import android.content.Context
import android.location.Geocoder
import android.location.Location
import android.location.LocationManager
import androidx.annotation.RequiresPermission
import com.example.flowervision.domain.interfaces.LocationService
import com.google.android.gms.location.FusedLocationProviderClient
import com.google.android.gms.location.Priority
import com.google.android.gms.tasks.CancellationTokenSource
import kotlinx.coroutines.tasks.await
import javax.inject.Inject

class DefaultLocationService @Inject constructor (
    private val locationClient: FusedLocationProviderClient,
    private val geocoder: Geocoder,
    private val context: Application
): LocationService {

    @RequiresPermission(allOf = [Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION])
    override suspend fun getCurrentLocation(): Location? {
        return locationClient
            .getCurrentLocation(Priority.PRIORITY_BALANCED_POWER_ACCURACY, CancellationTokenSource().token)
            .await()
    }

    override suspend fun getLocationCommonName(location: Location?): String {
        location?.let { it ->
            val addresses = geocoder
                .getFromLocation(it.latitude, it.longitude, 1)
            if (!addresses.isNullOrEmpty()) {
                val country = addresses[0].countryCode
                val city = addresses[0].locality

                return "$city, $country"
            }
        }
        return "-"
    }

    override suspend fun getLocationCommonName(lat: Double?, long: Double?): String {
        if(lat != null && long != null){
            val addresses = geocoder.getFromLocation(lat, long, 1)
            if (!addresses.isNullOrEmpty()) {
                val country = addresses[0].countryName
                val city = addresses[0].locality
                return "$city, $country"
            }
        }
        return "-"
    }

    override suspend fun isLocationEnabled(): Boolean {
        val locationManager = context.getSystemService(Context.LOCATION_SERVICE) as LocationManager
        val isGPSEnabled = locationManager.isProviderEnabled(LocationManager.GPS_PROVIDER)
        val isNetworkEnabled = locationManager.isProviderEnabled(LocationManager.NETWORK_PROVIDER)

        return isGPSEnabled || isNetworkEnabled
    }
}