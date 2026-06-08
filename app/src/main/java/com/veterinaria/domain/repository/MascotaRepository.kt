package com.veterinaria.domain.repository


import com.veterinaria.vetapp.domain.model.Mascota
import com.veterinaria.vetapp.domain.model.MascotaFilters
import com.veterinaria.vetapp.domain.model.MascotaPayload

interface MascotaRepository {
    suspend fun getMascotas(filters: MascotaFilters): Result<Pair<List<Mascota>, Int>>
    suspend fun getMascota(id: Int): Result<Mascota>
    suspend fun createMascota(payload: MascotaPayload): Result<Mascota>
    suspend fun updateMascota(id: Int, payload: MascotaPayload): Result<Mascota>
    suspend fun deleteMascota(id: Int): Result<Unit>
}