package com.veterinaria.vetapp.presentation.ui.client.orders

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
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
import com.veterinaria.vetapp.domain.model.ItemTicket
import com.veterinaria.vetapp.domain.model.TicketAtencion
import com.veterinaria.vetapp.domain.model.TicketStatus
import com.veterinaria.vetapp.presentation.components.ErrorScreen
import com.veterinaria.vetapp.presentation.components.LoadingScreen
import com.veterinaria.vetapp.presentation.components.StatusBadge
import com.veterinaria.vetapp.presentation.viewmodel.OrderDetailUiState
import com.veterinaria.vetapp.presentation.viewmodel.OrderDetailViewModel
import com.veterinaria.vetapp.theme.*

private val PROGRESS_STEPS = listOf(
    TicketStatus.StatusPending,
    TicketStatus.StatusConfirmed,
    TicketStatus.StatusDelivered
)

@Composable
fun OrderDetailScreen(
    orderId: Int,
    onBack: () -> Unit,
    viewModel: OrderDetailViewModel = hiltViewModel(),
) {
    val state by viewModel.state.collectAsState()
    LaunchedEffect(orderId) { viewModel.load(orderId) }

    when (val s = state) {
        is OrderDetailUiState.Loading -> LoadingScreen("Cargando detalles...")
        is OrderDetailUiState.Error -> ErrorScreen(s.message, onRetry = { viewModel.load(orderId) })
        is OrderDetailUiState.Success -> OrderDetailContent(ticket = s.ticket, onBack = onBack)
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun OrderDetailContent(ticket: TicketAtencion, onBack: () -> Unit) {
    val isCancelled = ticket.estado == TicketStatus.StatusCancelled
    val currentStep = PROGRESS_STEPS.indexOf(ticket.estado).coerceAtLeast(0)
    val subtotal = ticket.total / 1.12
    val taxAmount = ticket.total - subtotal

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text("Consulta #${ticket.numeroTicket}", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        Text(ticket.horaEmision, style = MaterialTheme.typography.bodySmall)
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onBack) { Icon(Icons.Default.ArrowBack, contentDescription = "Volver") }
                },
                actions = { StatusBadge(ticket.estado) }
            )
        }
    ) { padding ->
        Column(modifier = Modifier.padding(padding).verticalScroll(rememberScrollState()).padding(16.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
            if (!isCancelled) {
                OrderProgressBar(PROGRESS_STEPS, currentStep)
            }
            SectionCard("Servicios Médicos (${ticket.items.size})") {
                ticket.items.forEach { item -> OrderItemRow(item) }
            }
            SectionCard("Presupuesto") {
                TotalLine("Subtotal", subtotal, false)
                TotalLine("IVA (12%)", taxAmount, false)
                TotalLine("Total", ticket.total, true)
            }
        }
    }
}

@Composable
fun OrderProgressBar(steps: List<TicketStatus>, currentStep: Int) {
    // Implementación del componente aquí...
    Row(modifier = Modifier.fillMaxWidth()) { steps.forEachIndexed { i, step -> Text(step.label) } }
}

@Composable
fun SectionCard(title: String, content: @Composable ColumnScope.() -> Unit) {
    Surface(color = Surface, shape = MaterialTheme.shapes.medium) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(title, style = MaterialTheme.typography.labelSmall)
            content()
        }
    }
}

@Composable
fun OrderItemRow(item: ItemTicket) {
    Text("${item.quantity}x ${item.servicioName}")
}

@Composable
fun TotalLine(label: String, value: Double, isFinal: Boolean) {
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(label)
        Text("$${"%.2f".format(value)}")
    }
}