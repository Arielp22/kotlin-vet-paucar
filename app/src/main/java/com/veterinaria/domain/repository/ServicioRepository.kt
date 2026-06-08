package com.veterinaria.vetapp.domain.repository

import com.veterinaria.vetapp.domain.model.Servicio
import com.veterinaria.vetapp.domain.model.ServicioPayload

interface ServicioRepository {
    suspend fun getServicios(): Result<List<Servicio>>
    suspend fun createServicio(payload: ServicioPayload): Result<Servicio>
    suspend fun updateServicio(id: Int, payload: ServicioPayload): Result<Servicio>
    suspend fun deleteServicio(id: Int): Result<Unit>
}