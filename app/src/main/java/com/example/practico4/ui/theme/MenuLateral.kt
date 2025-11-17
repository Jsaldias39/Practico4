package com.example.practico4.ui.theme

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ExitToApp
import androidx.compose.material.icons.filled.List
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

// Contenido del menú lateral reutilizable
@Composable
fun MenuLateralContent(
    username: String,
    onOpcionSeleccionada: (String) -> Unit,
    onCerrarSesion: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        // Encabezado con nombre de usuario
        Text(
            text = "¡Hola, $username!",
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(vertical = 16.dp)
        )
        
        Divider()
        
        Spacer(modifier = Modifier.height(16.dp))
        
        // Opciones del menú
        OpcionMenu(
            icono = Icons.Default.Add,
            texto = "Crear Ruta",
            onClick = { onOpcionSeleccionada("crear") }
        )
        
        Divider(modifier = Modifier.padding(vertical = 8.dp))
        
        Text(
            text = "Filtros",
            fontSize = 16.sp,
            fontWeight = FontWeight.Medium,
            modifier = Modifier.padding(vertical = 8.dp)
        )
        
        OpcionMenu(
            icono = Icons.Default.List,
            texto = "Todas las rutas",
            onClick = { onOpcionSeleccionada("todas") }
        )
        
        OpcionMenu(
            icono = Icons.Default.Person,
            texto = "Mis rutas",
            onClick = { onOpcionSeleccionada("misrutas") }
        )
        
        Spacer(modifier = Modifier.weight(1f))
        
        Divider()
        
        // Opción de cerrar sesión al final
        OpcionMenu(
            icono = Icons.Default.ExitToApp,
            texto = "Cerrar sesión",
            onClick = onCerrarSesion
        )
    }
}

// Componente reutilizable para cada opción del menú
@Composable
fun OpcionMenu(
    icono: ImageVector,
    texto: String,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = icono,
            contentDescription = texto,
            modifier = Modifier.size(24.dp)
        )
        Spacer(modifier = Modifier.width(16.dp))
        Text(
            text = texto,
            fontSize = 16.sp
        )
    }
}
