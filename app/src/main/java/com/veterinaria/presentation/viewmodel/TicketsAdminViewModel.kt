package com.veterinaria.vetapp.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.veterinaria.vetapp.domain.model.TicketAtencion // Reemplazar por tu ruta de dominio real
import com.veterinaria.vetapp.domain.model.TicketStatus
import com.veterinaria.vetapp.domain.repository.TicketRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

data class TicketsAdminUiState(
    val tickets:       List<TicketAtencion> = emptyList(),
    val isLoading:    Boolean     = false,
    val isLoadingMore:Boolean     = false,
    val error:        String?     = null,
    val total:        Int         = 0,
    val hasMore:      Boolean     = false,
    val statusFilter: String      = "",
    val page:         Int         = 1,
)

@HiltViewModel
class TicketsAdminViewModel @Inject constructor(
    private val repository: TicketRepository,
) : ViewModel() {

    private val _state = MutableStateFlow(TicketsAdminUiState())
    val state: StateFlow<TicketsAdminUiState> = _state.asStateFlow()

    init { load() }

    fun load(reset: Boolean = true) {
        val current = _state.value
        val page    = if (reset) 1 else current.page

        if (reset) {
            _state.update { it.copy(isLoading = true, error = null, page = 1) }
        } else {
            if (current.isLoadingMore || !current.hasMore) return
            _state.update { it.copy(isLoadingMore = true) }
        }

        viewModelScope.launch {
            repository.getTickets(
                page   = page,
                estado = current.statusFilter.ifBlank { null },
            ).onSuccess { (tickets, total) ->
                _state.update { s ->
                    s.copy(
                        tickets       = if (reset) tickets else s.tickets + tickets,
                        total         = total,
                        hasMore       = (if (reset) tickets else s.tickets + tickets).size < total,
                        isLoading     = false,
                        isLoadingMore = false,
                        page          = page + 1,
                        error         = null,
                    )
                }
            }.onFailure { e ->
                _state.update { it.copy(isLoading = false, isLoadingMore = false, error = e.message) }
            }
        }
    }

    fun setStatusFilter(status: String) {
        _state.update { it.copy(statusFilter = status) }
        load(reset = true)
    }

    fun loadMore() = load(reset = false)
    fun refresh()  = load(reset = true)

    // Cambio de estado con actualización optimista clínica inline
    fun changeStatus(ticketId: Int, newStatus: TicketStatus) {
        val prevStatus = _state.value.tickets.find { it.id == ticketId }?.estado ?: return

        // Mutación visual inmediata (Cambio rápido en recepción)
        _state.update { s ->
            s.copy(tickets = s.tickets.map { t ->
                if (t.id == ticketId) t.copy(estado = newStatus) else t
            })
        }

        viewModelScope.launch {
            repository.updateEstado(ticketId, newStatus)
                .onFailure {
                    // Reversión atómica si la API de Django falla o hay pérdida de conexión
                    _state.update { s ->
                        s.copy(tickets = s.tickets.map { t ->
                            if (t.id == ticketId) t.copy(estado = prevStatus) else t
                        })
                    }
                }
        }
    }
}