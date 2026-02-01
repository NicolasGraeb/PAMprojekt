package com.example.studiaprojekt.ui.screens

import android.Manifest
import android.widget.Toast
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.studiaprojekt.data.model.WeatherRecord
import com.example.studiaprojekt.ui.viewmodel.WeatherViewModel
import com.example.studiaprojekt.util.LocationHelper
import com.google.accompanist.permissions.ExperimentalPermissionsApi
import com.google.accompanist.permissions.PermissionStatus
import com.google.accompanist.permissions.rememberPermissionState
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class, ExperimentalPermissionsApi::class)
@Composable
fun AddEditWeatherScreen(
    recordId: Long,
    viewModel: WeatherViewModel,
    onNavigateBack: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    
    var locationName by remember { mutableStateOf("") }
    var note by remember { mutableStateOf("") }
    var isLoadingLocation by remember { mutableStateOf(false) }
    var latitudeText by remember { mutableStateOf("") }
    var longitudeText by remember { mutableStateOf("") }
    var useCoordinates by remember { mutableStateOf(false) }
    
    val locationPermissionState = rememberPermissionState(Manifest.permission.ACCESS_FINE_LOCATION)
    val locationHelper = remember { LocationHelper(context) }
    
    LaunchedEffect(recordId) {
        if (recordId != -1L) {
            scope.launch {
                val record = viewModel.repository.getRecordById(recordId)
                record?.let {
                    locationName = it.locationName
                    note = it.note
                }
            }
        }
    }
    
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(if (recordId == -1L) "Dodaj rekord" else "Edytuj rekord") },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Text("Anuluj")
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
            if (recordId != -1L) {
                Text(
                    text = "Lokalizacja: $locationName",
                    style = MaterialTheme.typography.bodyLarge,
                    modifier = Modifier.padding(vertical = 8.dp)
                )
            } else {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("Użyj współrzędnych GPS")
                        Switch(
                            checked = useCoordinates,
                            onCheckedChange = { useCoordinates = it }
                        )
                    }
                    
                    if (useCoordinates) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            OutlinedTextField(
                                value = latitudeText,
                                onValueChange = { latitudeText = it },
                                label = { Text("Szerokość geogr.") },
                                modifier = Modifier.weight(1f),
                                placeholder = { Text("np. 52.23") }
                            )
                            OutlinedTextField(
                                value = longitudeText,
                                onValueChange = { longitudeText = it },
                                label = { Text("Długość geogr.") },
                                modifier = Modifier.weight(1f),
                                placeholder = { Text("np. 21.01") }
                            )
                        }
                        Button(
                            onClick = {
                                val lat = latitudeText.toDoubleOrNull()
                                val lon = longitudeText.toDoubleOrNull()
                                if (lat != null && lon != null && lat >= -90 && lat <= 90 && lon >= -180 && lon <= 180) {
                                    scope.launch {
                                        viewModel.fetchWeather(lat, lon, locationName, note)
                                        onNavigateBack()
                                    }
                                } else {
                                    Toast.makeText(context, "Podaj prawidłowe współrzędne", Toast.LENGTH_SHORT).show()
                                }
                            },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("Pobierz pogodę dla współrzędnych")
                        }
                    } else {
                        OutlinedTextField(
                            value = locationName,
                            onValueChange = { locationName = it },
                            label = { Text("Nazwa miasta (opcjonalnie)") },
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true,
                            placeholder = { Text("Pozostaw puste, aby użyć GPS") }
                        )
                    }
                }
            }
            
            if (recordId == -1L) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    if (!useCoordinates) {
                        Button(
                            onClick = {
                                if (locationName.isNotEmpty()) {
                                    scope.launch {
                                        viewModel.fetchWeatherByCity(locationName, note)
                                        onNavigateBack()
                                    }
                                } else {
                                    Toast.makeText(context, "Podaj nazwę miasta", Toast.LENGTH_SHORT).show()
                                }
                            },
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("Pobierz z miasta")
                        }
                    }
                    
                    if (!useCoordinates) {
                        Button(
                            onClick = {
                                if (locationPermissionState.status is PermissionStatus.Granted) {
                                    isLoadingLocation = true
                                    scope.launch {
                                        val location = locationHelper.getCurrentLocation()
                                        if (location != null) {
                                            val locName = if (locationName.isNotEmpty()) {
                                                locationName
                                            } else {
                                                locationHelper.getLocationName(location.latitude, location.longitude)
                                            }
                                            viewModel.fetchWeather(location.latitude, location.longitude, locName, note)
                                            onNavigateBack()
                                        } else {
                                            Toast.makeText(
                                                context,
                                                "Nie można pobrać lokalizacji. Sprawdź czy GPS jest włączony lub użyj współrzędnych ręcznie.",
                                                Toast.LENGTH_LONG
                                            ).show()
                                        }
                                        isLoadingLocation = false
                                    }
                                } else {
                                    locationPermissionState.launchPermissionRequest()
                                }
                            },
                            modifier = Modifier.weight(1f),
                            enabled = !isLoadingLocation
                        ) {
                            if (isLoadingLocation) {
                                CircularProgressIndicator(modifier = Modifier.size(20.dp))
                            } else {
                                Icon(Icons.Default.LocationOn, contentDescription = null)
                            }
                        }
                    }
                }
            }
            
            OutlinedTextField(
                value = note,
                onValueChange = { note = it },
                label = { Text("Notatka (opcjonalnie)") },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(150.dp),
                maxLines = 5
            )
            
            if (recordId != -1L) {
                Button(
                    onClick = {
                        scope.launch {
                            val record = viewModel.repository.getRecordById(recordId)
                            record?.let {
                                val updated = it.copy(note = note)
                                viewModel.updateRecord(updated)
                                onNavigateBack()
                            }
                        }
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Zapisz zmiany")
                }
            }
            
            if (uiState.isLoading) {
                Box(
                    modifier = Modifier.fillMaxWidth(),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator()
                }
            }
            
            val snackbarHostState = remember { SnackbarHostState() }
            
            uiState.errorMessage?.let { error ->
                LaunchedEffect(error) {
                    snackbarHostState.showSnackbar(error)
                    viewModel.clearError()
                }
            }
            
            SnackbarHost(
                hostState = snackbarHostState,
                modifier = Modifier.padding(padding)
            )
        }
    }
}
