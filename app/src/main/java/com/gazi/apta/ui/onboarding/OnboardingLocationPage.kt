package com.gazi.apta.ui.onboarding

import android.Manifest
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.gazi.apta.data.AppDataStore
import com.gazi.apta.services.LocationService
import kotlinx.coroutines.launch

@Composable
fun OnboardingLocationPage(dataStore: AppDataStore) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var loading       by remember { mutableStateOf(false) }
    var locationSaved by remember { mutableStateOf(false) }
    var locationError by remember { mutableStateOf(false) }
    var hasRequested  by remember { mutableStateOf(false) }

    val locationLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { permissions ->
        val granted = permissions[Manifest.permission.ACCESS_FINE_LOCATION] == true
                   || permissions[Manifest.permission.ACCESS_COARSE_LOCATION] == true
        if (granted) {
            loading = true
            locationError = false
            scope.launch {
                val service  = LocationService(context)
                val location = service.getCurrentLocation()
                if (location != null) {
                    val city = service.getCityName(location.latitude, location.longitude)
                    dataStore.saveLocation(location.latitude, location.longitude, city)
                    locationSaved = true
                } else {
                    locationError = true
                }
                loading = false
            }
        }
    }

    LaunchedEffect(Unit) {
        if (!hasRequested) {
            hasRequested = true
            locationLauncher.launch(
                arrayOf(
                    Manifest.permission.ACCESS_FINE_LOCATION,
                    Manifest.permission.ACCESS_COARSE_LOCATION
                )
            )
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 24.dp)
    ) {
        Spacer(Modifier.weight(1f))

        Text(
            text = "Location",
            style = MaterialTheme.typography.headlineLarge,
            fontWeight = FontWeight.Bold,
            color = Color.White
        )
        Spacer(Modifier.height(8.dp))
        Text(
            text = "Your location is used to calculate accurate prayer times. It never leaves your device.",
            style = MaterialTheme.typography.bodyMedium,
            color = Color.Gray
        )
        Spacer(Modifier.height(32.dp))

        when {
            loading -> CircularProgressIndicator(color = Color.White, modifier = Modifier.size(24.dp))

            locationSaved -> {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Filled.CheckCircle,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(Modifier.width(8.dp))
                    Text("Location received", color = Color.White)
                }
            }

            locationError -> {
                Text(
                    "Couldn't get location. Make sure location is enabled and try again.",
                    color = MaterialTheme.colorScheme.error
                )
                Spacer(Modifier.height(12.dp))
                TextButton(
                    onClick = {
                        locationLauncher.launch(
                            arrayOf(
                                Manifest.permission.ACCESS_FINE_LOCATION,
                                Manifest.permission.ACCESS_COARSE_LOCATION
                            )
                        )
                    }
                ) {
                    Text("Try again", color = Color.White)
                }
            }
        }

        Spacer(Modifier.height(32.dp))
    }
}
