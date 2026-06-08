package com.veterinaria.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.veterinaria.vetapp.domain.model.Mascota
import com.veterinaria.vetapp.domain.model.MascotaFilters
import com.veterinaria.vetapp.domain.model.MascotaPayload
import com.veterinaria.domain.repository.MascotaRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

data class MascotaUiState(
    val mascotas:  List<Mascota> = emptyList(),
    val isLoading: Boolean       = false,
    val error:     String?       = null,
    val total:     Int           = 0,
    val search:    String        = ""
)

sealed interface MascotaFormState {
    data object Idle                       : MascotaFormState
    data object Saving                     : MascotaFormState
    data class  Success(val msg: String)   : MascotaFormState
    data class  Error(val message: String) : MascotaFormState
}

@HiltViewModel
class MascotaViewModel @Inject constructor(
    private val repository: MascotaRepository
) : ViewModel() {

    private val _state = MutableStateFlow(MascotaUiState())
    val state: StateFlow<MascotaUiState> = _state.asStateFlow()

    private val _formState = MutableStateFlow<MascotaFormState>(MascotaFormState.Idle)
    val formState: StateFlow<MascotaFormState> = _formState.asStateFlow()

    // Filtrado local por nombre
    val filtered: StateFlow<List<Mascota>> = _state
        .map { s ->
            s.mascotas.filter {
                s.search.isBlank() || it.nombre.contains(s.search, ignoreCase = true)
            }
        }
        .stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    init {
        load()
    }

    fun load() {
        viewModelScope.launch {
            _state.update { it.copy(isLoading = true, error = null) }
            repository.getMascotas(MascotaFilters(pageSize = 100))
                .onSuccess { (mascotas, total) ->
                    _state.update { it.copy(mascotas = mascotas, total = total, isLoading = false) }
                }
                .onFailure { e ->
                    _state.update { it.copy(isLoading = false, error = e.message) }
                }
        }
    }

    fun setSearch(query: String) = _state.update { it.copy(search = query) }

    fun createMascota(payload: MascotaPayload) {
        _formState.value = MascotaFormState.Saving
        viewModelScope.launch {
            repository.createMascota(payload)
                .onSuccess { created ->
                    _state.update { s ->
                        s.copy(mascotas = listOf(created) + s.mascotas, total = s.total + 1)
                    }
                    _formState.value = MascotaFormState.Success("Mascota registrada con éxito")
                }
                .onFailure { e ->
                    _formState.value = MascotaFormState.Error(e.message ?: "Error al registrar")
                }
        }
    }

    fun deleteMascota(id: Int) {
        viewModelScope.launch {
            repository.deleteMascota(id)
                .onSuccess {
                    _state.update { s ->
                        s.copy(
                            mascotas = s.mascotas.filter { it.id != id },
                            total    = s.total - 1
                        )
                    }
                }
        }
    }

    fun resetFormState() { _formState.value = MascotaFormState.Idle }
}