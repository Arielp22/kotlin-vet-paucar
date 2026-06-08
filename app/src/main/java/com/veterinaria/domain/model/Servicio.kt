package com.veterinaria.vetapp.domain.model

data class Servicio(
    val id: Int,
    val nombre: String,
    val slug: String,
    val description: String,
    val isActive: Boolean,
    val totalProductos: Int
)

data class ServicioPayload(
    val nombre: String,
    val slug: String,
    val description: String,
    val isActive: Boolean
)