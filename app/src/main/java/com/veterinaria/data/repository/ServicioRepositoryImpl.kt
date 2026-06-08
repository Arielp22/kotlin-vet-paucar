package com.veterinaria.vetapp.data.repository

import com.veterinaria.vetapp.domain.model.Servicio
import com.veterinaria.vetapp.domain.model.ServicioPayload
import com.veterinaria.vetapp.domain.repository.ServicioRepository
import javax.inject.Inject
import javax.inject.Singleton


class ServicioRepositoryImpl @Inject constructor() : ServicioRepository {

    override suspend fun getServicios(): Result<List<Servicio>> = runCatching {
        emptyList()
    }

    override suspend fun createServicio(payload: ServicioPayload): Result<Servicio> = runCatching {
        throw NotImplementedError("Implementa la llamada a la API aquí")
    }

    override suspend fun updateServicio(id: Int, payload: ServicioPayload): Result<Servicio> = runCatching {
        throw NotImplementedError("Implementa la llamada a la API aquí")
    }

    override suspend fun deleteServicio(id: Int): Result<Unit> = runCatching {
        // Implementación
    }
}