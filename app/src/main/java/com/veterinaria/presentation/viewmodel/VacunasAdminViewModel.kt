package com.veterinaria.vetapp.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

data class Vacuna(
    val id: Int,
    val nombre: String,
    val laboratorio: String,
    val lote: String,
    val dosisRecomendada: Double,
    val isActive: Boolean
)

data class VacunaPayload(
    val nombre: String,
    val laboratorio: String,
    val lote: String,
    val dosisRecomendada: Double,
    val isActive: Boolean
)

data class VacunasAdminUiState(
    val vacunas: List<Vacuna> = emptyList(),
    val isLoading: Boolean = false,
    val error: String? = null,
    val search: String = ""
)

sealed interface VacunaFormState {
    data object Idle : VacunaFormState
    data object Saving : VacunaFormState
    data class Success(val msg: String) : VacunaFormState
    data class Error(val message: String) : VacunaFormState
}

@HiltViewModel
class VacunasAdminViewModel @Inject constructor() : ViewModel() {
    private val _state = MutableStateFlow(VacunasAdminUiState())
    val state: StateFlow<VacunasAdminUiState> = _state.asStateFlow()

    private val _formState = MutableStateFlow<VacunaFormState>(VacunaFormState.Idle)
    val formState: StateFlow<VacunaFormState> = _formState.asStateFlow()

    val filtered: StateFlow<List<Vacuna>> = _state
        .map { s ->
            if (s.search.isBlank()) s.vacunas
            else s.vacunas.filter { it.nombre.contains(s.search, ignoreCase = true) }
        }
        .stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    fun setSearch(query: String) { _state.update { it.copy(search = query) } }
    fun resetFormState() { _formState.value = VacunaFormState.Idle }
}