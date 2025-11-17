package com.example.practico4.ui.theme

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.example.practico4.ViewModels.PuntosViewModel
import com.google.android.gms.maps.model.CameraPosition
import com.google.android.gms.maps.model.LatLng
import com.google.maps.android.compose.*
import com.google.android.gms.maps.model.BitmapDescriptorFactory
import androidx.compose.ui.Alignment

class MapaRutaActivity : ComponentActivity() {
    private val viewModel: PuntosViewModel by viewModels()
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        val rutaId = intent.getIntExtra("ruta_id", -1)
        val rutaNombre = intent.getStringExtra("ruta_nombre") ?: "Ruta"
        val rutaUsername = intent.getStringExtra("ruta_username") ?: ""
        val currentUsername = intent.getStringExtra("current_username") ?: ""
        
        setContent {
            Practico4Theme {
                MapaRutaScreen(
                    rutaId = rutaId,
                    rutaNombre = rutaNombre,
                    rutaUsername = rutaUsername,
                    currentUsername = currentUsername,
                    viewModel = viewModel,
                    onBack = { finish() }
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MapaRutaScreen(
    rutaId: Int,
    rutaNombre: String,
    rutaUsername: String,
    currentUsername: String,
    viewModel: PuntosViewModel,
    onBack: () -> Unit
) {
    val puntos by viewModel.puntos.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()
    val esPropia = rutaUsername == currentUsername
    
    var showAgregarDialog by remember { mutableStateOf(false) }
    var selectedLatLng by remember { mutableStateOf<LatLng?>(null) }
    
    // Centro por defecto: Santa Cruz, Bolivia
    val defaultLocation = LatLng(-17.783333, -63.182222)
    
    // Calcular el centro del mapa basado en los puntos
    val centerPosition = remember(puntos) {
        if (puntos.isNotEmpty()) {
            val firstPunto = puntos.first()
            val lat = firstPunto.latitude.toDoubleOrNull() ?: -17.783333
            val lng = firstPunto.longitude.toDoubleOrNull() ?: -63.182222
            LatLng(lat, lng)
        } else {
            defaultLocation
        }
    }
    
    val cameraPositionState = rememberCameraPositionState {
        position = CameraPosition.fromLatLngZoom(centerPosition, 13f)
    }
    
    LaunchedEffect(rutaId) {
        viewModel.cargarPuntosPorRuta(rutaId)
    }
    
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(rutaNombre, color = Color.White) },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = ColorPrimario
                ),
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Volver", tint = Color.White)
                    }
                }
            )
        },
        floatingActionButton = {
            if (esPropia) {
                FloatingActionButton(
                    onClick = { 
                        // Usar la posición actual de la cámara
                        selectedLatLng = cameraPositionState.position.target
                        showAgregarDialog = true
                    },
                    containerColor = ColorPrimario
                ) {
                    Icon(Icons.Default.Add, contentDescription = "Agregar Punto", tint = Color.White)
                }
            }
        }
    ) { paddingValues ->
        
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            GoogleMap(
                modifier = Modifier.fillMaxSize(),
                cameraPositionState = cameraPositionState,
                properties = MapProperties(
                    isMyLocationEnabled = false
                ),
                uiSettings = MapUiSettings(
                    zoomControlsEnabled = true,
                    myLocationButtonEnabled = false
                ),
                onMapClick = { latLng ->
                    if (esPropia) {
                        selectedLatLng = latLng
                        showAgregarDialog = true
                    }
                }
            ) {
                // Marcadores para cada punto
                puntos.forEachIndexed { index, punto ->
                    val lat = punto.latitude.toDoubleOrNull()
                    val lng = punto.longitude.toDoubleOrNull()
                    
                    if (lat != null && lng != null) {
                        val position = LatLng(lat, lng)
                        val color = when (index) {
                            0 -> BitmapDescriptorFactory.HUE_AZURE  // Azul para el primer punto
                            puntos.lastIndex -> BitmapDescriptorFactory.HUE_RED  // Rojo para el último punto
                            else -> BitmapDescriptorFactory.HUE_YELLOW  // Amarillo para puntos intermedios
                        }
                        
                        Marker(
                            state = MarkerState(position = position),
                            title = when (index) {
                                0 -> "Inicio"
                                puntos.lastIndex -> "Destino"
                                else -> "Punto ${index + 1}"
                            },
                            icon = BitmapDescriptorFactory.defaultMarker(color)
                        )
                    }
                }
            }
            
            if (isLoading) {
                CircularProgressIndicator(
                    modifier = Modifier.padding(16.dp),
                    color = ColorPrimario
                )
            }
        }
    }
    
    if (showAgregarDialog && selectedLatLng != null) {
        AgregarPuntoDialog(
            latLng = selectedLatLng!!,
            onDismiss = { 
                showAgregarDialog = false
                selectedLatLng = null
            },
            onConfirm = { lat, lng ->
                viewModel.agregarPunto(lat, lng, rutaId) {
                    showAgregarDialog = false
                    selectedLatLng = null
                }
            }
        )
    }
}

@Composable
fun AgregarPuntoDialog(
    latLng: LatLng,
    onDismiss: () -> Unit,
    onConfirm: (String, String) -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Agregar Punto a la Ruta") },
        text = {
            Column {
                Text("¿Deseas agregar este punto a tu ruta?")
                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    text = "📍 Ubicación seleccionada:",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.primary
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Lat: ${String.format("%.6f", latLng.latitude)}",
                    style = MaterialTheme.typography.bodySmall
                )
                Text(
                    text = "Lng: ${String.format("%.6f", latLng.longitude)}",
                    style = MaterialTheme.typography.bodySmall
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    onConfirm(latLng.latitude.toString(), latLng.longitude.toString())
                },
                colors = ButtonDefaults.buttonColors(
                    containerColor = ColorPrimario
                )
            ) {
                Text("Agregar")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancelar")
            }
        }
    )
}
