package com.example.studiaprojekt

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.studiaprojekt.data.api.RetrofitClient
import com.example.studiaprojekt.data.database.WeatherDatabase
import com.example.studiaprojekt.data.repository.WeatherRepository
import com.example.studiaprojekt.ui.navigation.Screen
import com.example.studiaprojekt.ui.screens.AddEditWeatherScreen
import com.example.studiaprojekt.ui.screens.SettingsScreen
import com.example.studiaprojekt.ui.screens.WeatherListScreen
import com.example.studiaprojekt.ui.theme.StudiaprojektTheme
import com.example.studiaprojekt.ui.viewmodel.SettingsViewModel
import com.example.studiaprojekt.ui.viewmodel.WeatherViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        
        val database = WeatherDatabase.getDatabase(this)
        val repository = WeatherRepository(
            database.weatherDao(),
            RetrofitClient.api
        )
        val weatherViewModel = WeatherViewModel(repository)
        val settingsViewModel = SettingsViewModel(this)
        
        setContent {
            StudiaprojektTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    val navController = rememberNavController()
                    
                    NavHost(
                        navController = navController,
                        startDestination = Screen.WeatherList.route
                    ) {
                        composable(Screen.WeatherList.route) {
                            WeatherListScreen(
                                viewModel = weatherViewModel,
                                onNavigateToAddEdit = { recordId ->
                                    navController.navigate(Screen.AddEditWeather.createRoute(recordId))
                                },
                                onNavigateToSettings = {
                                    navController.navigate(Screen.Settings.route)
                                }
                            )
                        }
                        
                        composable(Screen.AddEditWeather.route) { backStackEntry ->
                            val recordId = backStackEntry.arguments?.getString("recordId")?.toLongOrNull() ?: -1L
                            AddEditWeatherScreen(
                                recordId = recordId,
                                viewModel = weatherViewModel,
                                onNavigateBack = { navController.popBackStack() }
                            )
                        }
                        
                        composable(Screen.Settings.route) {
                            SettingsScreen(
                                viewModel = settingsViewModel,
                                repository = repository,
                                onNavigateBack = { navController.popBackStack() }
                            )
                        }
                    }
                }
            }
        }
    }
}
