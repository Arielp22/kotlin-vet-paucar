package com.veterinaria.data.remote.dto

import com.google.gson.annotations.SerializedName
import com.veterinaria.vetapp.domain.model.Mascota
import com.veterinaria.vetapp.domain.model.MascotaPayload


data class MascotaDto(
    val id: Int, // El backend lo retorna en el GET
    val nombre: String,
    val especie: String,
    val raza: String,
    @SerializedName("fecha_nacimiento") val fechaNacimiento: String,
    @SerializedName("nombre_dueno") val nombreDueno: String,
    @SerializedName("telefono_dueno") val telefonoDueno: String
)

data class MascotaRequestDto(
    val nombre: String,
    val especie: String,
    val raza: String,
    @SerializedName("fecha_nacimiento") val fechaNacimiento: String,
    @SerializedName("nombre_dueno") val nombreDueno: String,
    @SerializedName("telefono_dueno") val telefonoDueno: String
)

// ── Mappers (Estilo del Profesor) ───────────────────────────────

fun MascotaDto.toDomain() = Mascota(
    id = id,
    nombre = nombre,
    especie = especie,
    raza = raza,
    fechaNacimiento = fechaNacimiento,
    nombreDueno = nombreDueno,
    telefonoDueno = telefonoDueno
)

fun MascotaPayload.toRequest() = MascotaRequestDto(
    nombre = nombre,
    especie = especie,
    raza = raza,
    fechaNacimiento = fechaNacimiento,
    nombreDueno = nombreDueno,
    telefonoDueno = telefonoDueno
)