package com.veterinaria.data.repository


import com.veterinaria.data.remote.api.MascotaApi
import com.veterinaria.data.remote.dto.toDomain
import com.veterinaria.data.remote.dto.toRequest
import com.veterinaria.vetapp.domain.model.Mascota
import com.veterinaria.vetapp.domain.model.MascotaFilters
import com.veterinaria.vetapp.domain.model.MascotaPayload
import com.veterinaria.domain.repository.MascotaRepository
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class MascotaRepositoryImpl @Inject constructor(
    private val api: MascotaApi
) : MascotaRepository {

    override suspend fun getMascotas(filters: MascotaFilters): Result<Pair<List<Mascota>, Int>> =
        runCatching {
            val params = buildMap<String, String> {
                filters.search?.let { put("search", it) }
                filters.especie?.let { put("especie", it) }
                put("page", filters.page.toString())
                put("page_size", filters.pageSize.toString())
            }
            val response = api.getMascotas(params)
            if (response.isSuccessful) {
                val body = response.body()!!
                // Si tu backend no es paginado, aquí cambiaría según cómo responda tu API
                Pair(body.results.map { it.toDomain() }, body.count)
            } else error("Error ${response.code()}")
        }

    override suspend fun getMascota(id: Int): Result<Mascota> = runCatching {
        val response = api.getMascota(id)
        if (response.isSuccessful) response.body()!!.toDomain()
        else error("Error ${response.code()}")
    }

    override suspend fun createMascota(payload: MascotaPayload): Result<Mascota> = runCatching {
        val response = api.createMascota(payload.toRequest())
        if (response.isSuccessful) response.body()!!.toDomain()
        else error("Error ${response.code()}: ${response.errorBody()?.string()}")
    }

    override suspend fun updateMascota(id: Int, payload: MascotaPayload): Result<Mascota> =
        runCatching {
            val response = api.updateMascota(id, payload.toRequest())
            if (response.isSuccessful) response.body()!!.toDomain()
            else error("Error ${response.code()}: ${response.errorBody()?.string()}")
        }

    override suspend fun deleteMascota(id: Int): Result<Unit> = runCatching {
        val response = api.deleteMascota(id)
        if (!response.isSuccessful) error("Error ${response.code()}")
    }
}