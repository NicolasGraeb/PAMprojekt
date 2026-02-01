package com.example.studiaprojekt.data.api

import retrofit2.http.GET
import retrofit2.http.Query

interface WeatherApi {
    @GET("forecast")
    suspend fun getCurrentWeather(
        @Query("latitude") latitude: Double,
        @Query("longitude") longitude: Double,
        @Query("current") current: String = "temperature_2m,relative_humidity_2m,surface_pressure,weather_code",
        @Query("timezone") timezone: String = "auto"
    ): WeatherResponse
}

data class WeatherResponse(
    val current: Current,
    val latitude: Double,
    val longitude: Double
)

data class Current(
    val temperature_2m: Double,
    val relative_humidity_2m: Int,
    val surface_pressure: Double,
    val weather_code: Int
)

fun getWeatherDescription(code: Int): String {
    return when (code) {
        0 -> "Czyste niebo"
        1, 2, 3 -> "Częściowo zachmurzone"
        45, 48 -> "Mgła"
        51, 53, 55 -> "Mżawka"
        56, 57 -> "Zamarzająca mżawka"
        61, 63, 65 -> "Deszcz"
        66, 67 -> "Zamarzający deszcz"
        71, 73, 75 -> "Śnieg"
        77 -> "Śnieżne ziarna"
        80, 81, 82 -> "Przelotne opady deszczu"
        85, 86 -> "Przelotne opady śniegu"
        95 -> "Burza"
        96, 99 -> "Burza z gradem"
        else -> "Nieznana pogoda"
    }
}
