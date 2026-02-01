package com.example.studiaprojekt.ui.viewmodel

import android.content.Context
import android.content.SharedPreferences
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

data class SettingsState(
    val updateIntervalMinutes: Int = 60,
    val useLocation: Boolean = true,
    val customLocation: String = ""
)

class SettingsViewModel(context: Context) : ViewModel() {
    private val prefs: SharedPreferences = context.getSharedPreferences("weather_settings", Context.MODE_PRIVATE)
    
    private val _settingsState = MutableStateFlow(loadSettings())
    val settingsState: StateFlow<SettingsState> = _settingsState.asStateFlow()
    
    private fun loadSettings(): SettingsState {
        return SettingsState(
            updateIntervalMinutes = prefs.getInt("update_interval_minutes", 60),
            useLocation = prefs.getBoolean("use_location", true),
            customLocation = prefs.getString("custom_location", "") ?: ""
        )
    }
    
    fun updateInterval(minutes: Int) {
        prefs.edit().putInt("update_interval_minutes", minutes).apply()
        _settingsState.value = _settingsState.value.copy(updateIntervalMinutes = minutes)
    }
    
    fun setUseLocation(use: Boolean) {
        prefs.edit().putBoolean("use_location", use).apply()
        _settingsState.value = _settingsState.value.copy(useLocation = use)
    }
    
    fun setCustomLocation(location: String) {
        prefs.edit().putString("custom_location", location).apply()
        _settingsState.value = _settingsState.value.copy(customLocation = location)
    }
    
}
