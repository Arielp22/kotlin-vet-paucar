package com.veterinaria.vetapp.presentation.ui.client.orders

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.veterinaria.vetapp.domain.model.TicketAtencion
import com.veterinaria.vetapp.domain.model.TicketStatus
import com.veterinaria.vetapp.presentation.components.*
import com.veterinaria.vetapp.presentation.viewmodel.OrdersViewModel
import com.veterinaria.vetapp.theme.*

// Usamos los nombres reales de tu Enum
private val STATUS_FILTERS = listOf(
    "" to "Historial",
    TicketStatus.StatusPending.name   to "Pendientes",
    TicketStatus.StatusConfirmed.name to "En Box / Triaje",
    TicketStatus.StatusDelivered.name to "Atendidos",
    TicketStatus.StatusCancelled.name to "Cancelados",
)

@Composable
fun OrdersScreen(onOrderClick: (Int) -> Unit, viewModel: OrdersViewModel = hiltViewModel()) {
    val state by viewModel.state.collectAsState()

    Column(modifier = Modifier.fillMaxSize().background(Background)) {
        // ... (Tu UI de header se mantiene igual)

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            items(state.tickets, key = { it.id }) { ticket ->
                TicketCard(ticket = ticket, onClick = { onOrderClick(ticket.id) })
            }
        }
    }
}

@Composable
fun TicketCard(ticket: TicketAtencion, onClick: () -> Unit) {
    Surface(
        onClick = onClick,
        shape = MaterialTheme.shapes.large,
        color = Surface,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Column {
                    Text("Ticket #${ticket.numeroTicket}", fontWeight = FontWeight.Bold, color = TextPrimary)
                    Text(ticket.mascotaNombre, style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                }
                // Asegúrate de que StatusBadge acepte un TicketStatus
                StatusBadge(status = ticket.estado)
            }

            Spacer(Modifier.height(12.dp))
            Text("Motivo: ${ticket.motivoConsulta}", style = MaterialTheme.typography.bodySmall)

            Spacer(Modifier.height(12.dp))
            HorizontalDivider(color = BorderLight)

            Text("Total: $${"%.2f".format(ticket.total)}", fontWeight = FontWeight.ExtraBold, color = Accent)
        }
    }
}