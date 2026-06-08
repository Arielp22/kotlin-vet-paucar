package com.veterinaria.vetapp.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.veterinaria.vetapp.domain.model.TicketAtencion
import com.veterinaria.vetapp.domain.repository.TicketRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

sealed interface TicketDetailUiState {
    object Loading : TicketDetailUiState
    data class Error(val message: String) : TicketDetailUiState
    data class Success(val ticket: TicketAtencion) : TicketDetailUiState
}

@HiltViewModel
class TicketDetailViewModel @Inject constructor(
    private val repository: TicketRepository // O tu UseCase específico si usas Clean estricto
) : ViewModel() {

    private val _state = MutableStateFlow<TicketDetailUiState>(TicketDetailUiState.Loading)
    val state: StateFlow<TicketDetailUiState> = _state.asStateFlow()

    fun load(ticketId: Int) {
        viewModelScope.launch {
            _state.value = TicketDetailUiState.Loading
            // Aquí puedes llamar a un método de tu repositorio para traer un solo ticket por ID
            // Simulando o mapeando desde tu lógica de red:
            repository.getTickets(1, null).onSuccess { (lista, _) ->
                val ticket = lista.find { it.id == ticketId }
                if (ticket != null) {
                    _state.value = TicketDetailUiState.Success(ticket)
                } else {
                    _state.value = TicketDetailUiState.Error("No se encontró el turno médico.")
                }
            }.onFailure {
                _state.value = TicketDetailUiState.Error(it.message ?: "Error de conexión.")
            }
        }
    }
}