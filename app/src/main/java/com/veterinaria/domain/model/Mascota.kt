package com.veterinaria.vetapp.domain.model

data class Mascota(
    val id: Int,
    val nombre: String,
    val especie: String,
    val raza: String,
    val fechaNacimiento: String,
    val nombreDueno: String,
    val telefonoDueno: String
)

data class MascotaPayload(
    val nombre: String,
    val especie: String,
    val raza: String,
    val fechaNacimiento: String,
    val nombreDueno: String,
    val telefonoDueno: String
)

// Para cuando necesites filtrar en la pantalla de mascotas
data class MascotaFilters(
    val search: String? = null,
    val especie: String? = null,
    val page: Int = 1,
    val pageSize: Int = 50
)