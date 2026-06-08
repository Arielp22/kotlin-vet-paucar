package com.veterinaria.vetapp.presentation.ui.admin.mascotas

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.veterinaria.vetapp.presentation.viewmodel.Mascota
import com.veterinaria.vetapp.presentation.viewmodel.MascotasAdminViewModel
import com.veterinaria.vetapp.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MascotasAdminScreen(
    viewModel: MascotasAdminViewModel = hiltViewModel(),
) {
    val state     by viewModel.state.collectAsState()
    val filtered  by viewModel.filtered.collectAsState()

    var showForm     by remember { mutableStateOf(false) }

    // Definiciones únicas usando exclusivamente el modelo de presentación
    var editTarget   by remember { mutableStateOf<Mascota?>(null) }
    var deleteTarget by remember { mutableStateOf<Mascota?>(null) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Background),
    ) {
        Surface(color = Surface) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(
                    modifier              = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment     = Alignment.CenterVertically,
                ) {
                    Column {
                        Text("Pacientes", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold, color = TextPrimary)
                        Text("${state.mascotas.size} registrados", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                    }
                    Button(
                        onClick = { editTarget = null; showForm = true },
                        colors  = ButtonDefaults.buttonColors(containerColor = Accent, contentColor = AccentOnDark),
                    ) {
                        Icon(Icons.Default.Add, null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Nuevo", fontWeight = FontWeight.Bold)
                    }
                }

                Spacer(Modifier.height(12.dp))

                OutlinedTextField(
                    value         = state.search,
                    onValueChange = viewModel::setSearch,
                    placeholder   = { Text("Buscar por nombre o especie...", color = TextFaint) },
                    leadingIcon   = { Icon(Icons.Default.Search, null, tint = TextSecondary) },
                    singleLine    = true,
                    modifier      = Modifier.fillMaxWidth(),
                    shape         = MaterialTheme.shapes.medium,
                )
            }
        }

        when {
            state.isLoading -> Box(Modifier.fillMaxSize(), Alignment.Center) { CircularProgressIndicator(color = Accent) }
            state.error != null -> Box(Modifier.fillMaxSize(), Alignment.Center) { Text(state.error!!, color = Error) }
            filtered.isEmpty() -> {
                Box(Modifier.fillMaxSize(), Alignment.Center) {
                    Text(if (state.search.isBlank()) "Sin pacientes registrados" else "Sin resultados", color = TextSecondary)
                }
            }
            else -> {
                LazyColumn(
                    modifier       = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    items(filtered, key = { it.id }) { mascota ->
                        MascotaAdminCard(
                            mascota   = mascota,
                            onToggle  = { viewModel.toggleActive(mascota.id, !mascota.isActive) },
                            onEdit    = { editTarget = mascota; showForm = true },
                            onDelete  = { deleteTarget = mascota },
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun MascotaAdminCard(
    mascota: Mascota, // Tipo corregido para coincidir con el ViewModel
    onToggle: () -> Unit,
    onEdit:   () -> Unit,
    onDelete: () -> Unit,
) {
    // Aquí iría el diseño de tu tarjeta
}