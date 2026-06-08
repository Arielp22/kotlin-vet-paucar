// presentation/ui/admin/tickets/TicketAdminDetailScreen.kt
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
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.veterinaria.vetapp.domain.model.TicketAtencion
import com.veterinaria.vetapp.domain.model.TicketStatus
import com.veterinaria.vetapp.presentation.components.LoadingScreen
import com.veterinaria.vetapp.presentation.components.ErrorScreen
import com.veterinaria.vetapp.presentation.viewmodel.TicketDetailUiState // Tu ui state para detalle
import com.veterinaria.vetapp.presentation.viewmodel.TicketDetailViewModel
import com.veterinaria.vetapp.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TicketAdminDetailScreen(
    ticketId:    Int,
    onBack:     () -> Unit,
    onStatusChange: (Int, TicketStatus) -> Unit,
    viewModel:  TicketDetailViewModel = hiltViewModel(),
) {
    val state by viewModel.state.collectAsState()
    LaunchedEffect(ticketId) { viewModel.load(ticketId) }

    when (val s = state) {
        is TicketDetailUiState.Loading -> LoadingScreen("Cargando Turno Médico #$ticketId...")
        is TicketDetailUiState.Error   -> ErrorScreen(s.message, onRetry = { viewModel.load(ticketId) })
        is TicketDetailUiState.Success -> {
            AdminTicketDetailContent(
                ticket         = s.ticket,
                onBack        = onBack,
                onStatusChange = { newStatus ->
                    onStatusChange(ticketId, newStatus)
                    viewModel.load(ticketId)
                },
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AdminTicketDetailContent(
    ticket:         TicketAtencion,
    onBack:        () -> Unit,
    onStatusChange:(TicketStatus) -> Unit,
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Turno Clínico #${ticket.numeroTicket}", fontWeight = FontWeight.Bold) },
                navigationIcon = { IconButton(onClick = onBack) { Icon(Icons.Default.ArrowBack, null) } },
                actions = { StatusDropdown(current = ticket.estado, onChange = onStatusChange, modifier = Modifier.padding(end = 12.dp)) }
            )
        },
        containerColor = Background,
    ) { padding ->
        Column(
            modifier = Modifier.fillMaxSize().padding(padding).verticalScroll(rememberScrollState()).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Surface(color = Surface, shape = MaterialTheme.shapes.large, modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("INFORMACIÓN DE INGRESO", style = MaterialTheme.typography.labelSmall, color = TextSecondary)
                    Spacer(Modifier.height(8.dp))
                    Text("Paciente: ${ticket.mascotaNombre}", style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.Bold)
                    Text("Hora Emisión: ${ticket.horaEmision}", style = MaterialTheme.typography.bodyMedium)
                    Spacer(Modifier.height(12.dp))
                    Text("SÍNTOMAS / MOTIVO DE CONSULTA", style = MaterialTheme.typography.labelSmall, color = TextSecondary)
                    Spacer(Modifier.height(4.dp))
                    Text(ticket.motivoConsulta, style = MaterialTheme.typography.bodyMedium, color = TextPrimary)
                }
            }
        }
    }
}