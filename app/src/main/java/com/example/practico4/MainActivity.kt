package com.example.practico4

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.practico4.Data.Ruta
import com.example.practico4.ViewModels.RutasViewModel
import com.example.practico4.ui.theme.ColorPrimario
import com.example.practico4.ui.theme.MenuLateralContent
import com.example.practico4.ui.theme.Practico4Theme
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    private val viewModel: RutasViewModel by viewModels()
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val username = intent.getStringExtra("username") ?: "Usuario"
        
        setContent {
            Practico4Theme {
                MainScreen(username, viewModel)
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainScreen(username: String, viewModel: RutasViewModel) {
    val rutas by viewModel.rutas.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()
    val error by viewModel.error.collectAsState()
    val context = LocalContext.current
    
    var showDialog by remember { mutableStateOf(false) }
    var rutaEditando by remember { mutableStateOf<Ruta?>(null) }
    var mostrandoTodasLasRutas by remember { mutableStateOf(true) }
    
    val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
    val scope = rememberCoroutineScope()
    
    LaunchedEffect(Unit) {
        viewModel.cargarTodasLasRutas()
    }
    
    ModalNavigationDrawer(
        drawerState = drawerState,
        drawerContent = {
            ModalDrawerSheet {
                MenuLateralContent(
                    username = username,
                    onOpcionSeleccionada = { opcion ->
                        scope.launch { drawerState.close() }
                        when (opcion) {
                            "crear" -> {
                                rutaEditando = null
                                showDialog = true
                            }
                            "todas" -> {
                                mostrandoTodasLasRutas = true
                                viewModel.cargarTodasLasRutas()
                            }
                            "misrutas" -> {
                                mostrandoTodasLasRutas = false
                                viewModel.cargarRutasDeUsuario(username)
                            }
                        }
                    },
                    onCerrarSesion = {
                        scope.launch { drawerState.close() }
                        val activity = context as? Activity
                        activity?.let {
                            val intent = Intent(it, com.example.practico4.ui.theme.LoginActivity::class.java)
                            intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                            it.startActivity(intent)
                            it.finish()
                        }
                    }
                )
            }
        }
    ) {
        Scaffold(
            topBar = {
                TopAppBar(
                    title = { 
                        Text(
                            if (mostrandoTodasLasRutas) "Todas las Rutas" else "Mis Rutas - $username", 
                            color = Color.White
                        ) 
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = ColorPrimario
                    ),
                    navigationIcon = {
                        IconButton(onClick = { scope.launch { drawerState.open() } }) {
                            Icon(Icons.Default.Menu, contentDescription = "Menú", tint = Color.White)
                        }
                    }
                )
            }
        ) { paddingValues ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
            ) {
                when {
                    isLoading -> {
                        CircularProgressIndicator(
                            modifier = Modifier.align(Alignment.Center)
                        )
                    }
                    error != null -> {
                        Text(
                            text = error ?: "Error desconocido",
                            color = MaterialTheme.colorScheme.error,
                            modifier = Modifier
                                .align(Alignment.Center)
                                .padding(16.dp)
                        )
                    }
                    rutas.isEmpty() -> {
                        Column(
                            modifier = Modifier.align(Alignment.Center),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text("No hay rutas creadas")
                            Text(
                                "Presiona + para crear una",
                                fontSize = 14.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                    else -> {
                        LazyColumn(
                            modifier = Modifier.fillMaxSize(),
                            contentPadding = PaddingValues(16.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            items(rutas) { ruta ->
                                RutaItem(
                                    ruta = ruta,
                                    onEdit = {
                                        rutaEditando = ruta
                                        showDialog = true
                                    },
                                    onDelete = {
                                        ruta.id?.let { viewModel.eliminarRuta(it, username) }
                                    },
                                    onClick = {
                                        val activity = context as? Activity
                                        activity?.let {
                                            val intent = Intent(it, com.example.practico4.ui.theme.DetalleRutaActivity::class.java)
                                            intent.putExtra("ruta_id", ruta.id)
                                            intent.putExtra("ruta_nombre", ruta.name)
                                            intent.putExtra("ruta_username", ruta.username)
                                            intent.putExtra("current_username", username)
                                            it.startActivity(intent)
                                        }
                                    }
                                )
                            }
                        }
                    }
                }
            }
            
            if (showDialog) {
                RutaDialog(
                    ruta = rutaEditando,
                    onDismiss = { showDialog = false },
                    onConfirm = { nombre ->
                        if (rutaEditando == null) {
                            viewModel.crearRuta(nombre, username) {
                                showDialog = false
                            }
                        } else {
                            rutaEditando?.id?.let { id ->
                                viewModel.actualizarRuta(id, nombre, username) {
                                    showDialog = false
                                }
                            }
                        }
                    }
                )
            }
        }
    }
}

@Composable
fun RutaItem(
    ruta: Ruta,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = ruta.name,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "ID: ${ruta.id}",
                    fontSize = 14.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            
            Row {
                IconButton(onClick = onEdit) {
                    Icon(Icons.Default.Edit, contentDescription = "Editar")
                }
                IconButton(onClick = onDelete) {
                    Icon(
                        Icons.Default.Delete,
                        contentDescription = "Eliminar",
                        tint = MaterialTheme.colorScheme.error
                    )
                }
            }
        }
    }
}

@Composable
fun RutaDialog(
    ruta: Ruta?,
    onDismiss: () -> Unit,
    onConfirm: (String) -> Unit
) {
    var nombre by remember { mutableStateOf(ruta?.name ?: "") }
    
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (ruta == null) "Nueva Ruta" else "Editar Ruta") },
        text = {
            OutlinedTextField(
                value = nombre,
                onValueChange = { nombre = it },
                label = { Text("Nombre de la ruta") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
        },
        confirmButton = {
            Button(
                onClick = { if (nombre.isNotBlank()) onConfirm(nombre) },
                enabled = nombre.isNotBlank()
            ) {
                Text("Guardar")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancelar")
            }
        }
    )
}