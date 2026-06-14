package com.example.tadaapp.presentation.booking

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.google.android.gms.maps.model.CameraPosition
import com.google.android.gms.maps.model.LatLng
import com.google.maps.android.compose.*

@Composable
fun BookingScreen(
    viewModel: BookingViewModel
) {
    val state by viewModel.state.collectAsState()
    
    val initialPos = LatLng(
        state.pickupLat.toDoubleOrNull() ?: 37.7749,
        state.pickupLng.toDoubleOrNull() ?: -122.4194
    )
    val cameraPositionState = rememberCameraPositionState {
        position = CameraPosition.fromLatLngZoom(initialPos, 12f)
    }

    // Sync camera moves to Store
    LaunchedEffect(cameraPositionState.isMoving) {
        if (!cameraPositionState.isMoving) {
            val target = cameraPositionState.position.target
            viewModel.dispatch(BookingAction.MapMoved(target.latitude, target.longitude))
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        GoogleMap(
            modifier = Modifier.fillMaxSize(),
            cameraPositionState = cameraPositionState,
            properties = MapProperties(isMyLocationEnabled = false),
            uiSettings = MapUiSettings(zoomControlsEnabled = true)
        ) {
            Marker(
                state = MarkerState(position = cameraPositionState.position.target),
                title = "Pickup Location",
                snippet = state.pickupAddress
            )
        }

        // Overlay UI
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.TopCenter)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            AQICard(state)
            AddressCard(state)
            PriceCard(state)
        }

        // Bottom Booking Controls
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.BottomCenter),
            shape = RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp),
            tonalElevation = 8.dp
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Text(text = "Confirm Booking", style = MaterialTheme.typography.titleLarge)
                
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = state.dropoffLat,
                        onValueChange = { viewModel.dispatch(BookingAction.DropoffLatChanged(it)) },
                        label = { Text("Dropoff Lat") },
                        modifier = Modifier.weight(1f),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                    )
                    OutlinedTextField(
                        value = state.dropoffLng,
                        onValueChange = { viewModel.dispatch(BookingAction.DropoffLngChanged(it)) },
                        label = { Text("Dropoff Lng") },
                        modifier = Modifier.weight(1f),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                    )
                }

                Button(
                    onClick = { viewModel.dispatch(BookingAction.CreateBooking) },
                    enabled = state.priceInfo != null && !state.isLoading,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    if (state.isLoading) {
                        CircularProgressIndicator(modifier = Modifier.size(24.dp))
                    } else {
                        Text("Book Now")
                    }
                }

                state.bookingResult?.let {
                    Text(
                        "Booking Confirmed! ID: ${it.id.take(8)}",
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.Bold
                    )
                }
                
                state.error?.let {
                    Text(it, color = MaterialTheme.colorScheme.error)
                }

                if (state.bookingHistory.isNotEmpty()) {
                    HorizontalDivider()
                    Text("Recent Bookings", style = MaterialTheme.typography.titleMedium)
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        state.bookingHistory.take(3).forEach { booking ->
                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
                            ) {
                                Row(
                                    modifier = Modifier.padding(8.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text("Booking #${booking.id.take(4)}", style = MaterialTheme.typography.bodySmall)
                                    Text(
                                        "${"%.2f".format(booking.price.amount)} ${booking.price.currency}",
                                        style = MaterialTheme.typography.bodyMedium,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun AddressCard(state: BookingState) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = Color.White.copy(alpha = 0.9f))
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Text("Pickup Address", style = MaterialTheme.typography.labelSmall)
            Text(state.pickupAddress, style = MaterialTheme.typography.bodyMedium)
        }
    }
}

@Composable
fun AQICard(state: BookingState) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = Color.White.copy(alpha = 0.9f)
        )
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column {
                Text("Air Quality Index", style = MaterialTheme.typography.labelMedium)
                if (state.isAqiLoading) {
                    LinearProgressIndicator(modifier = Modifier.width(100.dp))
                } else {
                    Text(
                        text = state.aqiData?.value?.toString() ?: "N/A",
                        style = MaterialTheme.typography.headlineSmall,
                        color = getAqiColor(state.aqiData?.value ?: 0)
                    )
                }
            }
            Text(
                text = getAqiStatus(state.aqiData?.value ?: 0),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
fun PriceCard(state: BookingState) {
    if (state.priceInfo != null) {
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.9f)
            )
        ) {
            Row(
                modifier = Modifier.padding(12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text("Estimated Fare", style = MaterialTheme.typography.labelMedium)
                    Text(
                        "${"%.2f".format(state.priceInfo.amount)} ${state.priceInfo.currency}",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )
                }
                Text("${"%.1f".format(state.priceInfo.distanceKm)} km")
            }
        }
    }
}

fun getAqiColor(aqi: Int): Color {
    return when {
        aqi <= 50 -> Color(0xFF4CAF50)
        aqi <= 100 -> Color(0xFFFFEB3B)
        aqi <= 150 -> Color(0xFFFF9800)
        else -> Color(0xFFF44336)
    }
}

fun getAqiStatus(aqi: Int): String {
    return when {
        aqi == 0 -> "Unknown"
        aqi <= 50 -> "Good"
        aqi <= 100 -> "Moderate"
        aqi <= 150 -> "Unhealthy for Sensitive Groups"
        else -> "Unhealthy"
    }
}