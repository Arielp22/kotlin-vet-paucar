package com.veterinaria.presentation.ui.uipublic.mascota


import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.veterinaria.vetapp.domain.model.Mascota
import com.veterinaria.vetapp.domain.model.MascotaPayload
import com.veterinaria.presentation.viewmodel.MascotaViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MascotaScreen(
    viewModel: MascotaViewModel,
    modifier: Modifier = Modifier
) {
    // Observamos los estados del ViewModel
    val state by viewModel.state.collectAsState()
    val mascotasFiltradas by viewModel.filtered.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Mis Pacientes (Mascotas)") },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer
                )
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = {
                    // Simulación rápida para agregar una mascota y probar el POST
                    val nuevaMascota = MascotaPayload(
                        nombre = "Clifford",
                        especie = "CANINO",
                        raza = "San Bernardo",
                        fechaNacimiento = "2024-01-15",
                        nombreDueno = "Juan Pérez",
                        telefonoDueno = "0987654321"
                    )
                    viewModel.createMascota(nuevaMascota)
                },
                containerColor = MaterialTheme.colorScheme.primaryContainer
            ) {
                Icon(Icons.Default.Add, contentDescription = "Agregar Mascota")
            }
        },
        modifier = modifier
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(16.dp)
        ) {
            // 1. Barra de Búsqueda
            OutlinedTextField(
                value = state.search,
                onValueChange = { viewModel.setSearch(it) },
                label = { Text("Buscar mascota por nombre...") },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 16.dp)
            )

            // 2. Manejo de Estados de Carga y Error
            if (state.isLoading) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator()
                }
            } else if (state.error != null) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text(text = "Error: ${state.error}", color = MaterialTheme.colorScheme.error)
                }
            } else if (mascotasFiltradas.isEmpty()) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text(text = "No se encontraron mascotas.")
                }
            } else {
                // 3. Lista de Mascotas
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxSize()
                ) {
                    items(mascotasFiltradas) { mascota ->
                        MascotaItem(
                            mascota = mascota,
                            onDelete = { viewModel.deleteMascota(mascota.id) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun MascotaItem(
    mascota: Mascota,
    onDelete: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant
        )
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
                    text = mascota.nombre,
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(text = "${mascota.especie} • ${mascota.raza}", style = MaterialTheme.typography.bodyMedium)
                Spacer(modifier = Modifier.height(4.dp))
                Text(text = "Dueño: ${mascota.nombreDueno}", style = MaterialTheme.typography.bodySmall)
                Text(text = "Tel: ${mascota.telefonoDueno}", style = MaterialTheme.typography.bodySmall)
            }
            IconButton(onClick = onDelete) {
                Icon(
                    imageVector = Icons.Default.Delete,
                    contentDescription = "Eliminar mascota",
                    tint = MaterialTheme.colorScheme.error
                )
            }
        }
    }
}