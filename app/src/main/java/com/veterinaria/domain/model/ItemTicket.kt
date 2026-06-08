package com.veterinaria.vetapp.domain.model

data class ItemTicket(
    val id: Int,
    val servicioName: String,
    val quantity: Int,
    val price: Double
)