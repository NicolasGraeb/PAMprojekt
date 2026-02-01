package com.example.studiaprojekt.ui.navigation

sealed class Screen(val route: String) {
    object WeatherList : Screen("weather_list")
    object AddEditWeather : Screen("add_edit_weather/{recordId}") {
        fun createRoute(recordId: Long = -1) = "add_edit_weather/$recordId"
    }
    object Settings : Screen("settings")
}
