package com.example.studiaprojekt.util

import android.content.Context
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import com.example.studiaprojekt.work.WeatherWorker
import java.util.concurrent.TimeUnit

object WorkManagerHelper {
    private const val WORK_NAME = "weather_periodic_work"
    
    fun scheduleWeatherUpdates(context: Context, intervalMinutes: Int) {
        val workRequest = PeriodicWorkRequestBuilder<WeatherWorker>(
            intervalMinutes.toLong(),
            TimeUnit.MINUTES,
            15,
            TimeUnit.MINUTES
        ).build()
        
        WorkManager.getInstance(context).enqueueUniquePeriodicWork(
            WORK_NAME,
            ExistingPeriodicWorkPolicy.UPDATE,
            workRequest
        )
    }
    
    fun cancelWeatherUpdates(context: Context) {
        WorkManager.getInstance(context).cancelUniqueWork(WORK_NAME)
    }
}
