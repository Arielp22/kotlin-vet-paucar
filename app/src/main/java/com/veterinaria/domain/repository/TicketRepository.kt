package com.veterinaria.vetapp.domain.repository

import com.veterinaria.vetapp.domain.model.TicketAtencion
import com.veterinaria.vetapp.domain.model.TicketStatus

interface TicketRepository {
    suspend fun getTickets(page: Int, estado: String?): Result<Pair<List<TicketAtencion>, Int>>
    suspend fun updateEstado(ticketId: Int, nuevoEstado: TicketStatus): Result<Unit>
    suspend fun getTicket(id: Int): Result<TicketAtencion>

}