package com.example.studiaprojekt.util

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.location.Geocoder
import android.location.Location
import android.os.Build
import androidx.core.content.ContextCompat
import com.google.android.gms.location.FusedLocationProviderClient
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import com.google.android.gms.tasks.CancellationTokenSource
import kotlinx.coroutines.tasks.await
import java.util.Locale

class LocationHelper(private val context: Context) {
    private val fusedLocationClient: FusedLocationProviderClient =
        LocationServices.getFusedLocationProviderClient(context)
    
    fun hasLocationPermission(): Boolean {
        return ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.ACCESS_FINE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED ||
        ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.ACCESS_COARSE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED
    }
    
    suspend fun getCurrentLocation(): Location? {
        if (!hasLocationPermission()) {
            return null
        }
        
        return try {
            val lastLocation = fusedLocationClient.lastLocation.await()
            if (lastLocation != null && lastLocation.time > System.currentTimeMillis() - 60000) {
                return lastLocation
            }
            
            val priority = Priority.PRIORITY_HIGH_ACCURACY
            
            try {
                val currentLocation = fusedLocationClient.getCurrentLocation(
                    priority,
                    CancellationTokenSource().token
                ).await()
                
                if (currentLocation != null) {
                    return currentLocation
                }
            } catch (e: Exception) {
            }
            
            lastLocation
        } catch (e: Exception) {
            null
        }
    }
    
    fun getLocationName(latitude: Double, longitude: Double): String {
        return try {
            val geocoder = Geocoder(context, Locale.getDefault())
            val addresses = geocoder.getFromLocation(latitude, longitude, 1)
            addresses?.firstOrNull()?.getAddressLine(0) ?: "$latitude, $longitude"
        } catch (e: Exception) {
            "$latitude, $longitude"
        }
    }
}
