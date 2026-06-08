package com.veterinaria.vetapp.domain.model

data class DetalleAtencion(
    val id: Int,
    val servicioName: String,
    val quantity: Int,
    val unitPrice: Double,
    val subtotal: Double
)