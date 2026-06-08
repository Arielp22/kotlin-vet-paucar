package com.veterinaria.vetapp.presentation.ui.admin.vacunas

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.veterinaria.vetapp.presentation.viewmodel.VacunasAdminViewModel
import com.veterinaria.vetapp.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun VacunasAdminScreen(viewModel: VacunasAdminViewModel) {
    val state by viewModel.state.collectAsState()
    val filtered by viewModel.filtered.collectAsState()

    Column(modifier = Modifier.fillMaxSize().background(Background)) {
        Surface(color = Surface) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text("Inventario de Vacunas", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
                        Text("${state.vacunas.size} lotes médicos", style = MaterialTheme.typography.bodySmall)
                    }
                    Button(onClick = { }) {
                        Icon(Icons.Default.Add, contentDescription = null)
                        Spacer(Modifier.width(4.dp))
                        Text("Nueva")
                    }
                }
                Spacer(Modifier.height(12.dp))
                OutlinedTextField(
                    value = state.search,
                    onValueChange = viewModel::setSearch,
                    placeholder = { Text("Buscar vacuna...") },
                    leadingIcon = { Icon(Icons.Default.Search, null) },
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            items(filtered, key = { it.id }) { vacuna ->
                Surface(shape = MaterialTheme.shapes.large, color = Surface, modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(vacuna.nombre, style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.Bold)
                        Text("Laboratorio: ${vacuna.laboratorio} | Lote: ${vacuna.lote}", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                        Text("Dosis: ${vacuna.dosisRecomendada} ml", style = MaterialTheme.typography.bodyMedium, color = Accent, fontWeight = FontWeight.SemiBold)
                    }
                }
            }
        }
    }
}