package com.veterinaria.vetapp.presentation.navigation

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.*
import androidx.navigation.compose.*
import com.veterinaria.presentation.ui.uipublic.mascota.MascotaScreen
import com.veterinaria.presentation.viewmodel.MascotaViewModel
import com.veterinaria.vetapp.presentation.components.LoadingScreen
import com.veterinaria.vetapp.presentation.ui.admin.AdminScaffold
import com.veterinaria.vetapp.presentation.ui.admin.dashboard.DashboardScreen
import com.veterinaria.vetapp.presentation.ui.admin.mascotas.MascotasAdminScreen
import com.veterinaria.vetapp.presentation.ui.admin.vacunas.VacunasAdminScreen
import com.veterinaria.vetapp.presentation.ui.admin.tickets.*
import com.veterinaria.vetapp.presentation.ui.auth.LoginScreen
import com.veterinaria.vetapp.presentation.ui.auth.RegisterScreen
import com.veterinaria.vetapp.presentation.ui.uipublic.home.HomeScreen
import com.veterinaria.vetapp.presentation.ui.client.profile.ProfileScreen
import com.veterinaria.vetapp.presentation.ui.client.orders.OrdersScreen
import com.veterinaria.vetapp.presentation.viewmodel.AuthViewModel
import com.veterinaria.vetapp.presentation.viewmodel.TicketsAdminViewModel
import com.veterinaria.vetapp.presentation.viewmodel.VacunasAdminViewModel
import com.veterinaria.vetapp.theme.Surface

@Composable
fun NavGraph(authViewModel: AuthViewModel) {
    val navController = rememberNavController()
    val isCheckingSession by authViewModel.isCheckingSession.collectAsState()
    val isAuthenticated by authViewModel.isAuthenticated.collectAsState()
    val isStaff by authViewModel.isStaff.collectAsState()
    val currentUser by authViewModel.currentUser.collectAsState()

    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    if (isCheckingSession) {
        LoadingScreen("Iniciando Veterinaria...")
        return
    }

    val showBottomBar = isAuthenticated && !isStaff && currentRoute in listOf(
        Screen.Home.route,
        Screen.Catalog.route,
        Screen.Orders.route,
        Screen.Profile.route
    )

    Scaffold(
        containerColor = Surface,
        bottomBar = {
            if (showBottomBar) {
                BottomNavBar(navController = navController)
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = if (!isAuthenticated) Screen.Login.route
            else (if (isStaff) Screen.AdminDashboard.route else Screen.Home.route),
            modifier = Modifier.padding(innerPadding)
        ) {
            // ── SECCIÓN AUTH ──────────────────────────────────
            composable(Screen.Login.route) {
                LoginScreen(
                    onLoginSuccess = { staff ->
                        val dest = if (staff) Screen.AdminDashboard.route else Screen.Home.route
                        navController.navigate(dest) { popUpTo(0) }
                    },
                    onNavigateToRegister = { navController.navigate(Screen.Register.route) },
                    viewModel = authViewModel
                )
            }
            composable(Screen.Register.route) {
                RegisterScreen(
                    onRegisterSuccess = { staff ->
                        val dest = if (staff) Screen.AdminDashboard.route else Screen.Home.route
                        navController.navigate(dest) { popUpTo(0) }
                    },
                    onNavigateToLogin = { navController.popBackStack() },
                    viewModel = authViewModel
                )
            }

            // ── SECCIÓN CLIENTE (PÚBLICO) ─────────────────────
            composable(Screen.Home.route) {
                HomeScreen(
                    onMascotaClick = { id -> navController.navigate("mascota/$id") },
                    onCatalogClick = { navController.navigate(Screen.Catalog.route) }
                )
            }

            composable(Screen.Catalog.route) {
                val mascotaViewModel: MascotaViewModel = hiltViewModel()
                MascotaScreen(viewModel = mascotaViewModel)
            }

            composable(Screen.Orders.route) {
                OrdersScreen(onOrderClick = { id -> navController.navigate("tickets/$id") })
            }

            composable(Screen.Profile.route) {
                ProfileScreen(
                    authViewModel = authViewModel,
                    onLogout = {
                        authViewModel.logout()
                        navController.navigate(Screen.Login.route) { popUpTo(0) }
                    }
                )
            }

            composable(
                route = "mascota/{id}",
                arguments = listOf(navArgument("id") { type = NavType.IntType })
            ) { backStackEntry ->
                val id = backStackEntry.arguments?.getInt("id") ?: 0
                Box(modifier = Modifier.fillMaxSize().padding(16.dp)) {
                    Text(text = "Historial Médico del Paciente ID: $id")
                }
            }

            // ── SECCIÓN ADMINISTRACIÓN (Staff) ────────────────
            val adminRoutes = listOf(
                Screen.AdminDashboard.route,
                Screen.AdminMascotas.route,
                Screen.AdminVacunas.route,
                Screen.AdminTickets.route,
            )

            adminRoutes.forEach { route ->
                composable(route) {
                    AdminScaffold(
                        currentRoute = route,
                        user = currentUser,
                        title = when(route) {
                            Screen.AdminDashboard.route -> "Panel Médico"
                            Screen.AdminMascotas.route -> "Pacientes"
                            Screen.AdminVacunas.route -> "Gestión Vacunas"
                            Screen.AdminTickets.route -> "Sala de Espera"
                            else -> "Administración"
                        },
                        onNavClick = { navRoute ->
                            navController.navigate(navRoute) { launchSingleTop = true }
                        },
                        onStoreClick = { navController.navigate(Screen.Home.route) },
                        onLogout = {
                            authViewModel.logout()
                            navController.navigate(Screen.Login.route) { popUpTo(0) }
                        }
                    ) { padding ->
                        Box(modifier = Modifier.padding(padding)) {
                            when(route) {
                                Screen.AdminDashboard.route -> DashboardScreen(onNavigate = { navController.navigate(it) })
                                Screen.AdminMascotas.route -> MascotasAdminScreen()
                                Screen.AdminVacunas.route -> {
                                    val vm: VacunasAdminViewModel = hiltViewModel()
                                    VacunasAdminScreen(viewModel = vm)
                                }
                                Screen.AdminTickets.route -> {
                                    val vm: TicketsAdminViewModel = hiltViewModel()
                                    TicketsAdminScreen(
                                        onTicketDetail = { id -> navController.navigate("admin/tickets/$id") },
                                        viewModel = vm
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // DETALLE TICKET (Ruta Admin)
            composable(
                route = "admin/tickets/{id}",
                arguments = listOf(navArgument("id") { type = NavType.IntType })
            ) { backStackEntry ->
                val id = backStackEntry.arguments?.getInt("id") ?: 0
                val ticketsViewModel: TicketsAdminViewModel = hiltViewModel()
                TicketAdminDetailScreen(
                    ticketId = id,
                    onBack = { navController.popBackStack() },
                    onStatusChange = { tid, status -> ticketsViewModel.changeStatus(tid, status) }
                )
            }
        }
    }
}