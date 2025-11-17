package com.example.practico4.ui.theme

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

class DetalleRutaActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        val rutaId = intent.getIntExtra("ruta_id", -1)
        val rutaNombre = intent.getStringExtra("ruta_nombre") ?: "Ruta"
        val rutaUsername = intent.getStringExtra("ruta_username") ?: ""
        val currentUsername = intent.getStringExtra("current_username") ?: ""
        
        setContent {
            Practico4Theme {
                DetalleRutaScreen(
                    rutaId = rutaId,
                    rutaNombre = rutaNombre,
                    rutaUsername = rutaUsername,
                    currentUsername = currentUsername,
                    onBack = { finish() },
                    onVerMapa = {
                        val intent = Intent(this, MapaRutaActivity::class.java)
                        intent.putExtra("ruta_id", rutaId)
                        intent.putExtra("ruta_nombre", rutaNombre)
                        intent.putExtra("ruta_username", rutaUsername)
                        intent.putExtra("current_username", currentUsername)
                        startActivity(intent)
                    },
                    onEditarRuta = {
                        // TODO: Implementar edición de ruta
                    }
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DetalleRutaScreen(
    rutaId: Int,
    rutaNombre: String,
    rutaUsername: String,
    currentUsername: String,
    onBack: () -> Unit,
    onVerMapa: () -> Unit,
    onEditarRuta: () -> Unit
) {
    val esPropia = rutaUsername == currentUsername
    
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Detalle de Ruta", color = Color.White) },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = ColorPrimario
                ),
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Volver", tint = Color.White)
                    }
                },
                actions = {
                    if (esPropia) {
                        IconButton(onClick = onEditarRuta) {
                            Icon(Icons.Default.Edit, contentDescription = "Editar", tint = Color.White)
                        }
                    }
                }
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(24.dp)
        ) {
            // Información de la ruta
            Card(
                modifier = Modifier.fillMaxWidth(),
                elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = rutaNombre,
                        fontSize = 28.sp,
                        fontWeight = FontWeight.Bold,
                        color = ColorPrimario
                    )
                    
                    Divider()
                    
                    InfoItem(label = "ID", value = rutaId.toString())
                    InfoItem(label = "Creador", value = rutaUsername)
                    
                    if (esPropia) {
                        Text(
                            text = "✓ Esta ruta te pertenece",
                            fontSize = 14.sp,
                            color = ColorTransicion,
                            fontWeight = FontWeight.Medium,
                            modifier = Modifier.padding(top = 8.dp)
                        )
                    }
                }
            }
            
            // Botón para ver el mapa
            Button(
                onClick = onVerMapa,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = ColorPrimario
                )
            ) {
                Icon(Icons.Filled.LocationOn, contentDescription = null)
                Spacer(modifier = Modifier.width(8.dp))
                Text("Ver Mapa y Puntos", fontSize = 18.sp)
            }
        }
    }
}

@Composable
fun InfoItem(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = "$label:",
            fontSize = 16.sp,
            fontWeight = FontWeight.Medium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(
            text = value,
            fontSize = 16.sp,
            fontWeight = FontWeight.Normal
        )
    }
}
