package com.veterinaria.vetapp.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

// 1. Modelo para la UI
data class Mascota(
    val id: Int,
    val nombre: String,
    val especie: String,
    val raza: String,
    val edad: Int,
    val isActive: Boolean,
    val totalAtenciones: Int = 0
)

// 2. Modelo de datos para creación/edición
data class MascotaPayload(
    val nombre: String,
    val especie: String,
    val raza: String,
    val edad: Int,
    val isActive: Boolean
)

// 3. Estado de la interfaz
data class MascotasAdminUiState(
    val mascotas: List<Mascota> = emptyList(),
    val isLoading: Boolean = false,
    val error: String? = null,
    val search: String = "",
)

// 4. Estados del formulario
sealed interface MascotaFormState {
    data object Idle                       : MascotaFormState
    data object Saving                     : MascotaFormState
    data class  Success(val msg: String)   : MascotaFormState
    data class  Error(val message: String) : MascotaFormState
}

@HiltViewModel
class MascotasAdminViewModel @Inject constructor() : ViewModel() {

    private val _state = MutableStateFlow(MascotasAdminUiState())
    val state: StateFlow<MascotasAdminUiState> = _state.asStateFlow()

    private val _formState = MutableStateFlow<MascotaFormState>(MascotaFormState.Idle)
    val formState: StateFlow<MascotaFormState> = _formState.asStateFlow()

    // Filtro reactivo para la búsqueda
    val filtered: StateFlow<List<Mascota>> = _state
        .map { s ->
            if (s.search.isBlank()) s.mascotas
            else s.mascotas.filter {
                it.nombre.contains(s.search, ignoreCase = true) ||
                        it.especie.contains(s.search, ignoreCase = true)
            }
        }
        .stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    fun setSearch(query: String) {
        _state.update { it.copy(search = query) }
    }

    fun toggleActive(id: Int, isActive: Boolean) {
        _state.update { s ->
            s.copy(mascotas = s.mascotas.map {
                if (it.id == id) it.copy(isActive = isActive) else it
            })
        }
    }

    fun createMascota(payload: MascotaPayload) {
        _formState.value = MascotaFormState.Saving
        viewModelScope.launch {
            // Aquí iría tu lógica de repositorio
            _formState.value = MascotaFormState.Success("Paciente registrado con éxito")
        }
    }

    fun resetFormState() {
        _formState.value = MascotaFormState.Idle
    }
}