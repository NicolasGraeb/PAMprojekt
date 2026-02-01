package com.example.studiaprojekt.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.studiaprojekt.data.repository.WeatherRepository
import com.example.studiaprojekt.ui.viewmodel.SettingsViewModel
import com.example.studiaprojekt.util.WorkManagerHelper

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    viewModel: SettingsViewModel,
    repository: WeatherRepository,
    onNavigateBack: () -> Unit
) {
    val settingsState by viewModel.settingsState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    
    var intervalText by remember { mutableStateOf(settingsState.updateIntervalMinutes.toString()) }
    var customLocationText by remember { mutableStateOf(settingsState.customLocation) }
    
    LaunchedEffect(settingsState) {
        intervalText = settingsState.updateIntervalMinutes.toString()
        customLocationText = settingsState.customLocation
    }
    
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Ustawienia") },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Text("Wstecz")
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Card(
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = "Automatyczne pobieranie",
                        style = MaterialTheme.typography.titleMedium
                    )
                    
                    OutlinedTextField(
                        value = intervalText,
                        onValueChange = { intervalText = it },
                        label = { Text("Interwał (minuty)") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true
                    )
                    
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("Użyj lokalizacji telefonu")
                        Switch(
                            checked = settingsState.useLocation,
                            onCheckedChange = { viewModel.setUseLocation(it) }
                        )
                    }
                    
                    if (!settingsState.useLocation) {
                        OutlinedTextField(
                            value = customLocationText,
                            onValueChange = { customLocationText = it },
                            label = { Text("Nazwa miasta") },
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true
                        )
                        
                        Button(
                            onClick = {
                                viewModel.setCustomLocation(customLocationText)
                            },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("Zapisz lokalizację")
                        }
                    }
                    
                    Button(
                        onClick = {
                            val interval = intervalText.toIntOrNull() ?: 60
                            viewModel.updateInterval(interval)
                            WorkManagerHelper.scheduleWeatherUpdates(context, interval)
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Zapisz ustawienia")
                    }
                }
            }
        }
    }
}
