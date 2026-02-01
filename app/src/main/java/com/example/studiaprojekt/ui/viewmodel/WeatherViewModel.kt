package com.example.studiaprojekt.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.studiaprojekt.data.model.WeatherRecord
import com.example.studiaprojekt.data.repository.WeatherRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class WeatherUiState(
    val records: List<WeatherRecord> = emptyList(),
    val isLoading: Boolean = false,
    val errorMessage: String? = null
)

class WeatherViewModel(
    val repository: WeatherRepository
) : ViewModel() {
    
    private val _uiState = MutableStateFlow(WeatherUiState())
    val uiState: StateFlow<WeatherUiState> = _uiState.asStateFlow()
    
    init {
        loadRecords()
    }
    
    private fun loadRecords() {
        viewModelScope.launch {
            repository.getAllRecords().collect { records ->
                _uiState.value = _uiState.value.copy(records = records)
            }
        }
    }
    
    fun fetchWeather(latitude: Double, longitude: Double, locationName: String = "", note: String = "") {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, errorMessage = null)
            repository.fetchWeatherFromApi(latitude, longitude)
                .onSuccess { response ->
                    repository.saveWeatherData(response, locationName, note)
                    _uiState.value = _uiState.value.copy(isLoading = false)
                }
                .onFailure { e ->
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        errorMessage = "Błąd pobierania danych: ${e.message}"
                    )
                }
        }
    }
    
    fun fetchWeatherByCity(cityName: String, note: String = "") {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, errorMessage = null)
            repository.fetchWeatherByCity(cityName)
                .onSuccess { response ->
                    repository.saveWeatherData(response, cityName, note)
                    _uiState.value = _uiState.value.copy(isLoading = false)
                }
                .onFailure { e ->
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        errorMessage = "Błąd pobierania danych: ${e.message}"
                    )
                }
        }
    }
    
    fun updateRecord(record: WeatherRecord) {
        viewModelScope.launch {
            repository.updateRecord(record)
        }
    }
    
    fun deleteRecord(record: WeatherRecord) {
        viewModelScope.launch {
            repository.deleteRecord(record)
        }
    }
    
    fun clearError() {
        _uiState.value = _uiState.value.copy(errorMessage = null)
    }
}
