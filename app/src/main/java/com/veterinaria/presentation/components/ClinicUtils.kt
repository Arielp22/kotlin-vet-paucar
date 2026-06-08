package com.veterinaria.vetapp.presentation.components

import androidx.compose.ui.graphics.Color
import com.veterinaria.vetapp.domain.model.TicketStatus
import com.veterinaria.vetapp.domain.model.OrderStatus
import com.veterinaria.vetapp.theme.*

fun ticketStatusColor(status: TicketStatus): Color {
    return when (status) {
        TicketStatus.StatusPending -> Warning
        TicketStatus.StatusConfirmed -> Info
        TicketStatus.StatusDelivered -> Success
        TicketStatus.StatusCancelled -> StatusCancelled
        else -> TextSecondary
    }
}

fun orderStatusColor(status: OrderStatus): Color {
    return when (status) {
        OrderStatus.PENDING   -> Warning
        OrderStatus.CONFIRMED -> Info
        OrderStatus.SHIPPED   -> Info
        OrderStatus.DELIVERED -> Success
        OrderStatus.CANCELLED -> StatusCancelled
    }
}