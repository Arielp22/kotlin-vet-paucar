package com.veterinaria.vetapp.presentation.navigation

sealed class Screen(val route: String) {
    // Auth
    data object Login    : Screen("login")
    data object Register : Screen("register")

    // Public / Client (Sección del dueño de la mascota)
    data object Home     : Screen("home")
    data object Catalog  : Screen("catalog") // Este lo usamos para la lista de Mascotas

    // Client (Mis Tickets / Mis Citas)
    data object Orders   : Screen("tickets")
    data object Profile  : Screen("profile")

    // Admin / Staff (Rutas fijas que recorre el forEach en tu NavGraph)
    data object AdminDashboard : Screen("admin/dashboard")
    data object AdminMascotas  : Screen("admin/mascotas")
    data object AdminVacunas   : Screen("admin/vacunas")
    data object AdminTickets   : Screen("admin/tickets")
}