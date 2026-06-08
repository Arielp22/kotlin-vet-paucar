// presentation/ui/admin/tickets/TicketsFormScreen.kt
package com.veterinaria.vetapp.presentation.ui.admin.tickets

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.veterinaria.vetapp.presentation.viewmodel.TicketsAdminViewModel
import com.veterinaria.vetapp.domain.model.TicketStatus
import com.veterinaria.vetapp.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TicketsFormScreen(
    onNavigateBack: () -> Unit,
    viewModel: TicketsAdminViewModel = hiltViewModel()
) {
    // Estados locales para simular el payload del TicketAtencion
    var numeroTicket by remember { mutableStateOf("") }
    var mascotaNombre by remember { mutableStateOf("") }
    var motivoConsulta by remember { mutableStateOf("") }
    var estadoSeleccionado by remember { mutableStateOf(TicketStatus.StatusPending) }
    
    var isSaving by remember { mutableStateOf(false) }
    var menuExpanded by remember { mutableStateOf(false) }

    val canSave = numeroTicket.isNotBlank() && mascotaNombre.isNotBlank() && 
                  motivoConsulta.isNotBlank() && !isSaving

    Scaffold(
        topBar = {
            TopAppBar(
                title = { 
                    Text(
                        text = "Emitir Ticket de Turno", 
                        fontWeight = FontWeight.Bold
                    ) 
                },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack, enabled = !isSaving) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Regresar")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Surface)
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .background(Background)
                .verticalScroll(rememberScrollState())
                .padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            
            // Código identificador del Ticket (ej: T-001)
            OutlinedTextField(
                value = numeroTicket,
                onValueChange = { numeroTicket = it },
                label = { Text("Número de Ticket / Turno *") },
                placeholder = { Text("Ej: T-042") },
                enabled = !isSaving,
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
                colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = Accent)
            )

            // Nombre de la mascota vinculada al turno
            OutlinedTextField(
                value = mascotaNombre,
                onValueChange = { mascotaNombre = it },
                label = { Text("Nombre del Paciente (Mascota) *") },
                enabled = !isSaving,
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
                colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = Accent)
            )

            // Motivo detallado de la consulta clínica
            OutlinedTextField(
                value = motivoConsulta,
                onValueChange = { motivoConsulta = it },
                label = { Text("Motivo de la Consulta *") },
                placeholder = { Text("Ej: Control posoperatorio o vacuna quíntuple") },
                enabled = !isSaving,
                minLines = 3,
                modifier = Modifier.fillMaxWidth(),
                colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = Accent)
            )

            // Dropdown Selector para definir el Estado clínico inicial en la sala
            ExposedDropdownMenuBox(
                expanded = menuExpanded,
                onExpandedChange = { if (!isSaving) menuExpanded = !menuExpanded }
            ) {
                OutlinedTextField(
                    value = estadoSeleccionado.name,
                    onValueChange = {},
                    readOnly = true,
                    label = { Text("Estado Inicial de Cola *") },
                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = menuExpanded) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .menuAnchor(),
                    colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = Accent)
                )
                
                ExposedDropdownMenu(
                    expanded = menuExpanded,
                    onDismissRequest = { menuExpanded = false },
                    modifier = Modifier.background(Surface)
                ) {
                    TicketStatus.values().forEach { estado ->
                        DropdownMenuItem(
                            text = { Text(estado.name) },
                            onClick = {
                                estadoSeleccionado = estado
                                menuExpanded = false
                            }
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.weight(1f))

            // Botón de confirmación para inserción del turno
            Button(
                onClick = {
                    isSaving = true
                    // Aquí despachas la creación hacia tu capa de datos/ViewModel
                    // viewModel.crearTicket(numeroTicket, mascotaNombre, motivoConsulta, estadoSeleccionado)
                    isSaving = false
                    onNavigateBack()
                },
                enabled = canSave,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Accent)
            ) {
                if (isSaving) {
                    CircularProgressIndicator(color = AccentOnDark, modifier = Modifier.size(24.dp))
                } else {
                    Text("Ingresar a Sala de Espera", fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}