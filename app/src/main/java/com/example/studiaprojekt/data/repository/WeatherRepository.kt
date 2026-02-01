package com.example.studiaprojekt.data.repository

import com.example.studiaprojekt.data.api.WeatherApi
import com.example.studiaprojekt.data.api.WeatherResponse
import com.example.studiaprojekt.data.api.getWeatherDescription
import com.example.studiaprojekt.data.database.WeatherDao
import com.example.studiaprojekt.data.model.WeatherRecord
import kotlinx.coroutines.flow.Flow

class WeatherRepository(
    private val weatherDao: WeatherDao,
    private val api: WeatherApi
) {
    fun getAllRecords(): Flow<List<WeatherRecord>> = weatherDao.getAllRecords()
    
    suspend fun getRecordById(id: Long): WeatherRecord? = weatherDao.getRecordById(id)
    
    suspend fun insertRecord(record: WeatherRecord): Long = weatherDao.insertRecord(record)
    
    suspend fun updateRecord(record: WeatherRecord) = weatherDao.updateRecord(record)
    
    suspend fun deleteRecord(record: WeatherRecord) = weatherDao.deleteRecord(record)
    
    suspend fun fetchWeatherFromApi(
        latitude: Double,
        longitude: Double
    ): Result<WeatherResponse> {
        return try {
            val response = api.getCurrentWeather(latitude, longitude)
            Result.success(response)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    suspend fun fetchWeatherByCity(cityName: String): Result<WeatherResponse> {
        return Result.failure(Exception("Wyszukiwanie po nazwie miasta nie jest dostępne. Użyj współrzędnych GPS."))
    }
    
    suspend fun saveWeatherData(
        response: WeatherResponse,
        locationName: String = "",
        note: String = ""
    ): Long {
        val record = WeatherRecord(
            temperature = response.current.temperature_2m,
            locationName = locationName.ifEmpty { 
                "${String.format("%.2f", response.latitude)}, ${String.format("%.2f", response.longitude)}"
            },
            latitude = response.latitude,
            longitude = response.longitude,
            note = note,
            description = getWeatherDescription(response.current.weather_code),
            humidity = response.current.relative_humidity_2m,
            pressure = response.current.surface_pressure.toInt()
        )
        return insertRecord(record)
    }
}
