package com.veterinaria.vetapp.presentation.ui.admin

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.veterinaria.vetapp.domain.model.LoggedUser
import com.veterinaria.vetapp.theme.*
import kotlinx.coroutines.launch

data class AdminNavItem(
    val label: String,
    val icon: ImageVector,
    val route: String,
)

// RUTAS SINCRONIZADAS con NavGraph.kt
val ADMIN_NAV_ITEMS = listOf(
    AdminNavItem("Dashboard Clínico", Icons.Default.Dashboard, "admin"),
    AdminNavItem("Pacientes",         Icons.Default.Pets,      "admin/mascotas"),
    AdminNavItem("Vacunas",           Icons.Default.Vaccines,  "admin/vacunas"),
    AdminNavItem("Sala de Espera",    Icons.Default.ReceiptLong, "admin/tickets"),
    AdminNavItem("Áreas Médicas",     Icons.Default.Category,  "admin/areas"),
    AdminNavItem("Historiales",       Icons.Default.History,   "admin/historiales"),
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminScaffold(
    currentRoute: String,
    user: LoggedUser?,
    onNavClick: (String) -> Unit,
    onStoreClick: () -> Unit,
    onLogout: () -> Unit,
    title: String,
    content: @Composable (PaddingValues) -> Unit,
) {
    val drawerState = rememberDrawerState(DrawerValue.Closed)
    val scope = rememberCoroutineScope()

    ModalNavigationDrawer(
        drawerState = drawerState,
        drawerContent = {
            AdminDrawerContent(
                currentRoute = currentRoute,
                user = user,
                onNavClick = { route ->
                    scope.launch { drawerState.close() }
                    onNavClick(route)
                },
                onStoreClick = {
                    scope.launch { drawerState.close() }
                    onStoreClick()
                },
                onLogout = {
                    scope.launch { drawerState.close() }
                    onLogout()
                },
            )
        },
    ) {
        Scaffold(
            topBar = {
                TopAppBar(
                    title = {
                        Text(
                            text = title,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = TextPrimary,
                        )
                    },
                    navigationIcon = {
                        IconButton(onClick = { scope.launch { drawerState.open() } }) {
                            Icon(Icons.Default.Menu, contentDescription = "Menú Hospital", tint = TextPrimary)
                        }
                    },
                    actions = {
                        TextButton(onClick = onStoreClick) {
                            Text(
                                "← Vista Pública",
                                color = Accent,
                                style = MaterialTheme.typography.bodySmall,
                                fontWeight = FontWeight.SemiBold,
                            )
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(containerColor = Surface),
                )
            },
            containerColor = Background,
            content = content,
        )
    }
}

@Composable
private fun AdminDrawerContent(
    currentRoute: String,
    user: LoggedUser?,
    onNavClick: (String) -> Unit,
    onStoreClick: () -> Unit,
    onLogout: () -> Unit,
) {
    ModalDrawerSheet(
        drawerContainerColor = Surface,
        modifier = Modifier.width(280.dp),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(Surface2)
                .padding(24.dp),
        ) {
            Text(text = "VetAPI Admin", fontSize = 22.sp, fontWeight = FontWeight.Bold, color = Accent)
            Text(text = "Sistema de Gestión Hospitalaria", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
        }

        HorizontalDivider(color = Border, thickness = 0.5.dp)

        // Usuario info...
        if (user != null) {
            Row(modifier = Modifier.fillMaxWidth().padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                Box(modifier = Modifier.size(40.dp).background(Accent.copy(alpha = 0.2f), CircleShape), contentAlignment = Alignment.Center) {
                    Text(text = user.username.firstOrNull()?.uppercaseChar()?.toString() ?: "V", color = Accent, fontWeight = FontWeight.Bold)
                }
                Spacer(Modifier.width(12.dp))
                Column {
                    Text(text = user.username, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
                    Text(text = "STAFF MÉDICO", color = Accent, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                }
            }
        }

        HorizontalDivider(color = Border, thickness = 0.5.dp)
        Spacer(Modifier.height(8.dp))

        ADMIN_NAV_ITEMS.forEach { item ->
            val isSelected = currentRoute == item.route
            NavigationDrawerItem(
                icon = { Icon(item.icon, contentDescription = null, tint = if (isSelected) Accent else TextSecondary) },
                label = { Text(text = item.label, color = if (isSelected) Accent else TextSecondary) },
                selected = isSelected,
                onClick = { onNavClick(item.route) },
                colors = NavigationDrawerItemDefaults.colors(
                    selectedContainerColor = Accent.copy(alpha = 0.12f),
                    unselectedContainerColor = androidx.compose.ui.graphics.Color.Transparent,
                ),
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 2.dp),
            )
        }

        Spacer(Modifier.weight(1f))
        HorizontalDivider(color = Border, thickness = 0.5.dp)

        NavigationDrawerItem(
            icon = { Icon(Icons.Default.Logout, contentDescription = null, tint = Error) },
            label = { Text("Cerrar Sesión", color = Error, fontWeight = FontWeight.SemiBold) },
            selected = false,
            onClick = onLogout,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
        )
    }
}