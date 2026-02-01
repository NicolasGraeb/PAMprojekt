package com.example.studiaprojekt.work

import android.content.Context
import android.content.SharedPreferences
import androidx.core.content.ContextCompat
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.example.studiaprojekt.data.database.WeatherDatabase
import com.example.studiaprojekt.data.repository.WeatherRepository
import com.example.studiaprojekt.util.LocationHelper
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class WeatherWorker(
    context: Context,
    params: WorkerParameters
) : CoroutineWorker(context, params) {
    
    override suspend fun doWork(): Result = withContext(Dispatchers.IO) {
        try {
            val prefs = applicationContext.getSharedPreferences("weather_settings", Context.MODE_PRIVATE)
            
            val database = WeatherDatabase.getDatabase(applicationContext)
            val repository = WeatherRepository(
                database.weatherDao(),
                com.example.studiaprojekt.data.api.RetrofitClient.api
            )
            
            val useLocation = prefs.getBoolean("use_location", true)
            val customLocation = prefs.getString("custom_location", "")
            
            if (useLocation) {
                val locationHelper = LocationHelper(applicationContext)
                if (locationHelper.hasLocationPermission()) {
                    val location = locationHelper.getCurrentLocation()
                    if (location != null) {
                        repository.fetchWeatherFromApi(location.latitude, location.longitude)
                            .onSuccess { response ->
                                repository.saveWeatherData(response, "", "")
                            }
                    }
                }
            } else if (!customLocation.isNullOrEmpty()) {
                Result.failure()
            } else {
                Result.success()
            }
            
            Result.success()
        } catch (e: Exception) {
            Result.retry()
        }
    }
}
