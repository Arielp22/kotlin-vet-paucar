package com.veterinaria.vetapp.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.veterinaria.vetapp.domain.model.TicketAtencion
import com.veterinaria.vetapp.domain.repository.TicketRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

sealed interface OrderDetailUiState {
    data object Loading                          : OrderDetailUiState
    data class  Success(val ticket: TicketAtencion) : OrderDetailUiState
    data class  Error(val message: String)       : OrderDetailUiState
}

@HiltViewModel
class OrderDetailViewModel @Inject constructor(
    private val repository: TicketRepository,
) : ViewModel() {

    private val _state = MutableStateFlow<OrderDetailUiState>(OrderDetailUiState.Loading)
    val state: StateFlow<OrderDetailUiState> = _state.asStateFlow()

    fun load(id: Int) {
        viewModelScope.launch {
            _state.value = OrderDetailUiState.Loading
            repository.getTicket(id)
                .onSuccess { _state.value = OrderDetailUiState.Success(it) }
                .onFailure { _state.value = OrderDetailUiState.Error(it.message ?: "Error de conexión") }
        }
    }
}