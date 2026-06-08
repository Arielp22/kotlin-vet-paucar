package com.veterinaria.vetapp.domain.model

enum class TicketStatus(val label: String) {
    StatusPending("En Espera"),
    StatusConfirmed("En Box / Triaje"),
    StatusDelivered("Atendido"),
    StatusCancelled("Cancelado")
}