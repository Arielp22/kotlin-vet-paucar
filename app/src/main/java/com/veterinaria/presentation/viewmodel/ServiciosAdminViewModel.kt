package com.veterinaria.vetapp.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.veterinaria.vetapp.domain.model.Servicio
import com.veterinaria.vetapp.domain.model.ServicioPayload
import com.veterinaria.vetapp.domain.repository.ServicioRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

data class ServiciosAdminUiState(
    val servicios: List<Servicio> = emptyList(),
    val isLoading: Boolean        = false,
    val error:     String?        = null,
    val search:    String         = "",
)

sealed interface ServicioFormState {
    data object Idle                       : ServicioFormState
    data object Saving                     : ServicioFormState
    data class  Success(val msg: String)   : ServicioFormState
    data class  Error(val message: String) : ServicioFormState
}

@HiltViewModel
class ServiciosAdminViewModel @Inject constructor(
    private val repository: ServicioRepository,
) : ViewModel() {

    private val _state = MutableStateFlow(ServiciosAdminUiState())
    val state: StateFlow<ServiciosAdminUiState> = _state.asStateFlow()

    private val _formState = MutableStateFlow<ServicioFormState>(ServicioFormState.Idle)
    val formState: StateFlow<ServicioFormState> = _formState.asStateFlow()

    val filtered: StateFlow<List<Servicio>> = _state
        .map { s ->
            if (s.search.isBlank()) s.servicios
            else s.servicios.filter {
                it.nombre.contains(s.search, ignoreCase = true)
            }
        }
        .stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    init { load() }

    fun load() {
        viewModelScope.launch {
            _state.update { it.copy(isLoading = true, error = null) }
            // Asegúrate de que repository.getServicios() retorne un Result<List<Servicio>>
            val result = repository.getServicios()
            result.onSuccess { datos ->
                _state.update { it.copy(servicios = datos, isLoading = false) }
            }.onFailure { e ->
                _state.update { it.copy(isLoading = false, error = e.message) }
            }
        }
    }

    fun setSearch(query: String) {
        _state.update { it.copy(search = query) }
    }

    fun toggleActive(id: Int, isActive: Boolean) {
        // Estado anterior para posible reversión
        val oldState = _state.value.servicios

        _state.update { s ->
            s.copy(servicios = s.servicios.map {
                if (it.id == id) it.copy(isActive = isActive) else it
            })
        }

        viewModelScope.launch {
            val payload = getServicioPayload(id, isActive)
            if (payload != null) {
                repository.updateServicio(id, payload).onFailure {
                    // Reversión: restauramos el estado anterior si falla
                    _state.update { s -> s.copy(servicios = oldState) }
                }
            }
        }
    }

    private fun getServicioPayload(id: Int, isActive: Boolean): ServicioPayload? {
        val serv = _state.value.servicios.find { it.id == id } ?: return null
        return ServicioPayload(serv.nombre, serv.slug, serv.description, isActive)
    }

    fun createServicio(payload: ServicioPayload) {
        _formState.value = ServicioFormState.Saving
        viewModelScope.launch {
            repository.createServicio(payload)
                .onSuccess { created ->
                    _state.update { s -> s.copy(servicios = listOf(created) + s.servicios) }
                    _formState.value = ServicioFormState.Success("Área médica creada")
                }
                .onFailure { e ->
                    _formState.value = ServicioFormState.Error(e.message ?: "Error al registrar")
                }
        }
    }

    fun updateServicio(id: Int, payload: ServicioPayload) {
        _formState.value = ServicioFormState.Saving
        viewModelScope.launch {
            repository.updateServicio(id, payload)
                .onSuccess { updated ->
                    _state.update { s ->
                        s.copy(servicios = s.servicios.map { if (it.id == id) updated else it })
                    }
                    _formState.value = ServicioFormState.Success("Área médica actualizada")
                }
                .onFailure { e ->
                    _formState.value = ServicioFormState.Error(e.message ?: "Error al actualizar")
                }
        }
    }

    fun deleteServicio(id: Int) {
        viewModelScope.launch {
            repository.deleteServicio(id)
                .onSuccess {
                    _state.update { s -> s.copy(servicios = s.servicios.filter { it.id != id }) }
                }
                .onFailure { e ->
                    _state.update { it.copy(error = e.message) }
                }
        }
    }

    fun resetFormState() { _formState.value = ServicioFormState.Idle }
}