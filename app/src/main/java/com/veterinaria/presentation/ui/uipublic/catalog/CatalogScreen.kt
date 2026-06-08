package com.veterinaria.vetapp.presentation.ui.uipublic.catalog

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.veterinaria.vetapp.domain.model.Mascota
// CORREGIDO: Import con el paquete oficial .vetapp.
import com.veterinaria.presentation.viewmodel.MascotaViewModel
import com.veterinaria.vetapp.theme.*

@Composable
fun MascotaScreen(
    viewModel: MascotaViewModel
) {
    val mascotas by viewModel.filtered.collectAsState()
    val state by viewModel.state.collectAsState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Background)
    ) {
        // Cabecera de la pantalla
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(Surface2)
                .padding(horizontal = 24.dp, vertical = 24.dp)
        ) {
            Column {
                Text(
                    text = "Catálogo de Pacientes 🐾",
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextPrimary
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = "Busca y gestiona la información de tus mascotas registradas.",
                    fontSize = 14.sp,
                    color = TextSecondary
                )
            }
        }

        // Barra de búsqueda interactiva
        OutlinedTextField(
            value = state.search,
            onValueChange = { viewModel.setSearch(it) },
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            placeholder = { Text("Buscar mascota por nombre...") },
            singleLine = true,
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = Accent,
                unfocusedBorderColor = Surface2
            )
        )

        // Lista de Mascotas o indicador de carga
        if (state.isLoading) {
            Box(Modifier.fillMaxSize(), Alignment.Center) {
                CircularProgressIndicator(color = Accent)
            }
        } else if (mascotas.isEmpty()) {
            Box(Modifier.fillMaxSize().padding(24.dp), Alignment.Center) {
                Text("No se encontraron mascotas con ese nombre.", color = TextSecondary)
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                // CORREGIDO: Padding de manera válida para Compose usando horizontal y vertical
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(mascotas) { mascota ->
                    MascotaSimpleCard(mascota = mascota)
                }
            }
        }
    }
}

@Composable
fun MascotaSimpleCard(mascota: Mascota) {
    Surface(
        shape = MaterialTheme.shapes.large,
        color = Surface,
        tonalElevation = 1.dp,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = mascota.nombre,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextPrimary
                )
                Text(
                    text = mascota.especie.replaceFirstChar { it.uppercase() },
                    style = MaterialTheme.typography.labelSmall,
                    color = Accent,
                    modifier = Modifier
                        .background(Surface2, MaterialTheme.shapes.small)
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                )
            }
            Spacer(Modifier.height(8.dp))
            Text(
                text = "Raza: ${mascota.raza}",
                style = MaterialTheme.typography.bodyMedium,
                color = TextSecondary
            )
            Text(
                text = "Dueño: ${mascota.nombreDueno}",
                style = MaterialTheme.typography.bodySmall,
                color = TextSecondary
            )
        }
    }
}