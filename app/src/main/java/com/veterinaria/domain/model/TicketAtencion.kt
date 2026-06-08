package com.veterinaria.vetapp.domain.model

data class TicketAtencion(
    val id: Int,
    val numeroTicket: String,
    val mascotaNombre: String,
    val horaEmision: String,
    val motivoConsulta: String,
    val estado: TicketStatus,
    val total: Double = 0.0,
    val items: List<ItemTicket> = emptyList()
)