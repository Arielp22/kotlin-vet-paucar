package com.veterinaria.vetapp.presentation.ui.admin.categories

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
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.veterinaria.vetapp.domain.model.Servicio
import com.veterinaria.vetapp.presentation.components.LoadingScreen
import com.veterinaria.vetapp.presentation.components.ErrorScreen
import com.veterinaria.vetapp.presentation.viewmodel.ServiciosAdminViewModel
import com.veterinaria.vetapp.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ServiciosAdminScreen(
    viewModel: ServiciosAdminViewModel = hiltViewModel(),
) {
    val state     by viewModel.state.collectAsState()
    val filtered  by viewModel.filtered.collectAsState()
    val formState by viewModel.formState.collectAsState()

    var showForm     by remember { mutableStateOf(false) }
    var editTarget   by remember { mutableStateOf<Servicio?>(null) }
    var deleteTarget by remember { mutableStateOf<Servicio?>(null) }

    Column(
        modifier = Modifier.fillMaxSize().background(Background),
    ) {
        // ── Header Clínico ────────────────────────────────────
        Surface(color = Surface) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(
                    modifier              = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment     = Alignment.CenterVertically,
                ) {
                    Column {
                        Text(
                            text       = "Áreas Médicas",
                            style      = MaterialTheme.typography.headlineMedium,
                            fontWeight = FontWeight.Bold,
                            color      = TextPrimary,
                        )
                        Text(
                            text  = "${state.servicios.size} especialidades configuradas",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary,
                        )
                    }
                    Button(
                        onClick = { editTarget = null; showForm = true },
                        colors  = ButtonDefaults.buttonColors(containerColor = Accent, contentColor = AccentOnDark),
                        shape    = MaterialTheme.shapes.medium,
                    ) {
                        Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Nueva", fontWeight = FontWeight.Bold)
                    }
                }

                Spacer(Modifier.height(12.dp))

                OutlinedTextField(
                    value         = state.search,
                    onValueChange = viewModel::setSearch,
                    placeholder   = { Text("Buscar área o especialidad...", color = TextFaint) },
                    leadingIcon   = { Icon(Icons.Default.Search, null, tint = TextSecondary) },
                    singleLine    = true,
                    modifier      = Modifier.fillMaxWidth(),
                    shape         = MaterialTheme.shapes.medium,
                    colors        = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor   = Accent,
                        unfocusedBorderColor = Border,
                    ),
                )
            }
        }

        // ── Contenido Dinámico ────────────────────────────────
        when {
            state.isLoading -> LoadingScreen("Sincronizando catálogo...")
            state.error != null -> ErrorScreen(state.error!!, onRetry = viewModel::load)
            filtered.isEmpty() -> {
                Box(Modifier.fillMaxSize(), Alignment.Center) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("🩺", fontSize = 48.sp)
                        Spacer(Modifier.height(12.dp))
                        Text(
                            if (state.search.isBlank()) "Sin áreas registradas" else "No se encontraron especialidades",
                            style      = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color      = TextPrimary,
                        )
                    }
                }
            }
            else -> {
                LazyColumn(
                    modifier       = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    items(filtered, key = { it.id }) { servicio ->
                        ServicioAdminCard(
                            servicio = servicio,
                            onToggle  = { viewModel.toggleActive(servicio.id, !servicio.isActive) },
                            onEdit    = { editTarget = servicio; showForm = true },
                            onDelete  = { deleteTarget = servicio },
                        )
                    }
                }
            }
        }
    }

    if (showForm) {
        ServicioFormSheet(
            initial   = editTarget,
            formState = formState,
            onSave    = { payload ->
                if (editTarget != null) viewModel.updateServicio(editTarget!!.id, payload)
                else viewModel.createServicio(payload)
            },
            onDismiss = {
                showForm   = false
                editTarget = null
                viewModel.resetFormState()
            },
        )
    }

    // ── Diálogo de Confirmación e Integridad Referencial ──
    deleteTarget?.let { serv ->
        val tieneItems = serv.totalProductos > 0 // O la propiedad correspondiente de tu DTO
        AlertDialog(
            onDismissRequest = { deleteTarget = null },
            title            = {
                Text(
                    if (tieneItems) "¿Desactivar área médica?" else "¿Eliminar área médica?",
                    color = TextPrimary
                )
            },
            text             = {
                Text(
                    if (tieneItems)
                        "\"${serv.nombre}\" posee ${serv.totalProductos} ítems clínicos enlazados. Se desactivará para no romper el historial de citas."
                    else
                        "\"${serv.nombre}\" se eliminará de forma permanente de la suite.",
                    color = TextSecondary
                )
            },
            confirmButton    = {
                TextButton(onClick = {
                    if (tieneItems) viewModel.toggleActive(serv.id, false)
                    else viewModel.deleteServicio(serv.id)
                    deleteTarget = null
                }) {
                    Text(
                        if (tieneItems) "Desactivar" else "Eliminar",
                        color      = Error,
                        fontWeight = FontWeight.Bold,
                    )
                }
            },
            dismissButton    = {
                TextButton(onClick = { deleteTarget = null }) {
                    Text("Cancelar", color = TextSecondary)
                }
            },
            containerColor   = Surface,
            shape            = MaterialTheme.shapes.large,
        )
    }
}

@Composable
private fun ServicioAdminCard(
    servicio: Servicio,
    onToggle: () -> Unit,
    onEdit:   () -> Unit,
    onDelete: () -> Unit,
) {
    Surface(
        shape  = MaterialTheme.shapes.large,
        color  = Surface,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Row(
            modifier          = Modifier.fillMaxWidth().padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Switch(
                checked         = servicio.isActive,
                onCheckedChange = { onToggle() },
                colors          = SwitchDefaults.colors(
                    checkedThumbColor    = AccentOnDark,
                    checkedTrackColor    = Accent,
                    uncheckedTrackColor  = Surface2,
                    uncheckedBorderColor = Border,
                ),
            )

            Spacer(Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Text(
                        text       = servicio.nombre,
                        style      = MaterialTheme.typography.bodyLarge,
                        fontWeight = FontWeight.SemiBold,
                        color      = TextPrimary,
                    )
                    if (!servicio.isActive) {
                        Surface(
                            color  = Error.copy(alpha = 0.12f),
                            shape  = MaterialTheme.shapes.extraSmall,
                        ) {
                            Text(
                                "Inactiva",
                                color    = Error,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                            )
                        }
                    }
                }
                Text(
                    text  = "/${servicio.slug}",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextFaint,
                )
                Text(
                    text  = "${servicio.totalProductos} prestaciones",
                    style = MaterialTheme.typography.bodySmall,
                    color = Accent,
                    fontWeight = FontWeight.SemiBold,
                )
            }

            Row {
                IconButton(onClick = onEdit) {
                    Icon(Icons.Default.Edit, contentDescription = "Editar", tint = TextSecondary, modifier = Modifier.size(20.dp))
                }
                IconButton(onClick = onDelete) {
                    Icon(Icons.Default.Delete, contentDescription = "Eliminar", tint = Error, modifier = Modifier.size(20.dp))
                }
            }
        }
    }
}