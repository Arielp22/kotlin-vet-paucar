package com.veterinaria.vetapp.presentation.ui.admin.tickets

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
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
import com.veterinaria.vetapp.domain.model.TicketAtencion
import com.veterinaria.vetapp.domain.model.TicketStatus
import com.veterinaria.vetapp.presentation.components.LoadingScreen
import com.veterinaria.vetapp.presentation.components.ErrorScreen
import com.veterinaria.vetapp.presentation.viewmodel.TicketsAdminViewModel
import com.veterinaria.vetapp.theme.*

private val CLINIC_FILTERS = listOf(
    "" to "Todos",
    TicketStatus.StatusPending.name     to "En Espera",
    TicketStatus.StatusConfirmed.name   to "En Triaje/Box",
    TicketStatus.StatusDelivered.name   to "Atendidos",
    TicketStatus.StatusCancelled.name   to "Cancelados",
)

@Composable
fun TicketsAdminScreen(
    onTicketDetail: (Int) -> Unit,
    viewModel:      TicketsAdminViewModel = hiltViewModel(),
) {
    val state     by viewModel.state.collectAsState()
    val listState  = rememberLazyListState()

    val shouldLoadMore by remember {
        derivedStateOf {
            val lastVisible = listState.layoutInfo.visibleItemsInfo.lastOrNull()?.index ?: 0
            val total       = listState.layoutInfo.totalItemsCount
            lastVisible >= total - 2 && !state.isLoadingMore && state.hasMore
        }
    }
    LaunchedEffect(shouldLoadMore) { if (shouldLoadMore) viewModel.loadMore() }

    Column(modifier = Modifier.fillMaxSize().background(Background)) {
        Surface(color = Surface) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(
                    modifier              = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment     = Alignment.CenterVertically,
                ) {
                    Column {
                        Text("Monitoreo de Turnos", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
                        Text("${state.total} pacientes en flujo hoy", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                    }
                    IconButton(onClick = viewModel::refresh) {
                        Icon(Icons.Default.Refresh, null, tint = TextSecondary)
                    }
                }

                Spacer(Modifier.height(12.dp))

                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(CLINIC_FILTERS) { (value, label) ->
                        FilterChip(
                            selected = state.statusFilter == value,
                            onClick  = { viewModel.setStatusFilter(value) },
                            label    = { Text(label, style = MaterialTheme.typography.labelSmall) },
                        )
                    }
                }
            }
        }

        when {
            state.isLoading && state.tickets.isEmpty() -> LoadingScreen("Sincronizando flujo clínico...")
            state.error != null && state.tickets.isEmpty() -> ErrorScreen(state.error!!, onRetry = viewModel::refresh)
            state.tickets.isEmpty() -> {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("🎟️", fontSize = 52.sp)
                        Spacer(Modifier.height(12.dp))
                        Text("Sala de espera despejada", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    }
                }
            }
            else -> {
                LazyColumn(
                    state          = listState,
                    modifier       = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    items(state.tickets, key = { it.id }) { ticket ->
                        TicketAdminCard(
                            ticket   = ticket,
                            onStatus = { newStatus -> viewModel.changeStatus(ticket.id, newStatus) },
                            onClick  = { onTicketDetail(ticket.id) },
                        )
                    }
                    if (state.isLoadingMore) {
                        item {
                            Box(Modifier.fillMaxWidth().padding(16.dp), contentAlignment = Alignment.Center) {
                                CircularProgressIndicator(color = Accent, modifier = Modifier.size(28.dp))
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun TicketAdminCard(
    ticket:   TicketAtencion,
    onStatus: (TicketStatus) -> Unit,
    onClick:  () -> Unit,
) {
    Surface(onClick = onClick, shape = MaterialTheme.shapes.large, color = Surface) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Column {
                    Text("Turno: ${ticket.numeroTicket}", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = Accent)
                    Text("Paciente: ${ticket.mascotaNombre} • Reg: ${ticket.horaEmision.take(5)}", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                }
                StatusDropdown(current = ticket.estado, onChange = onStatus)
            }
            Spacer(Modifier.height(8.dp))
            Text("Motivo: ${ticket.motivoConsulta}", style = MaterialTheme.typography.bodyMedium, maxLines = 1, color = TextPrimary)
        }
    }
}

