package com.veterinaria.vetapp.presentation.ui.uipublic.home

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowForward
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.veterinaria.presentation.viewmodel.MascotaViewModel
import com.veterinaria.vetapp.theme.*

@Composable
fun HomeScreen(
    onMascotaClick: (Int) -> Unit,
    onCatalogClick: () -> Unit,
    viewModel:      MascotaViewModel = hiltViewModel(),
) {
    val state by viewModel.state.collectAsState()

    LazyColumn(
        modifier            = Modifier
            .fillMaxSize()
            .background(Background),
        contentPadding      = PaddingValues(bottom = 24.dp),
    ) {
        // ── Hero de la Veterinaria ──────────────────────────────────────────────
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        brush = androidx.compose.ui.graphics.Brush.verticalGradient(
                            listOf(Surface2, Background),
                        ),
                    )
                    .padding(horizontal = 24.dp, vertical = 48.dp),
            ) {
                Column {
                    Text(
                        text       = "Cuidamos lo que",
                        fontSize   = 32.sp,
                        fontWeight = FontWeight.Normal,
                        color      = TextSecondary,
                    )
                    Text(
                        text       = "más amas 🐾",
                        fontSize   = 34.sp,
                        fontWeight = FontWeight.Bold,
                        color      = Accent,
                    )
                    Spacer(Modifier.height(16.dp))
                    Text(
                        text  = "Accede al historial clínico de tus peluditos, control de vacunas y turnos de atención médica.",
                        color = TextSecondary,
                        style = MaterialTheme.typography.bodyMedium,
                    )
                    Spacer(Modifier.height(24.dp))
                    Button(
                        onClick = onCatalogClick,
                        colors  = ButtonDefaults.buttonColors(
                            containerColor = Accent,
                            contentColor   = AccentOnDark,
                        ),
                        shape = MaterialTheme.shapes.medium,
                    ) {
                        Text("Ver mis mascotas", fontWeight = FontWeight.Bold)
                        Spacer(Modifier.width(8.dp))
                        Icon(Icons.Default.ArrowForward, contentDescription = null, modifier = Modifier.size(16.dp))
                    }
                }
            }
        }

        // ── Cabecera de la Sección ─────────────────────────────────────────
        item {
            Row(
                modifier              = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp, vertical = 16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment     = Alignment.CenterVertically,
            ) {
                Text(
                    text       = "Mis Mascotas Registradas",
                    style      = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color      = TextPrimary,
                )
            }
        }

        // ── Estado de Carga o Lista de Mascotas ────────────────────────────
        if (state.isLoading) {
            item {
                Box(Modifier.fillMaxWidth().height(200.dp), Alignment.Center) {
                    CircularProgressIndicator(color = Accent)
                }
            }
        } else if (state.mascotas.isEmpty()) {
            item {
                Box(Modifier.fillMaxWidth().padding(horizontal = 24.dp, vertical = 32.dp), Alignment.Center) {
                    Text(
                        text = "No posees mascotas registradas actualmente.",
                        color = TextSecondary,
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
            }
        } else {
            // Dividimos tus mascotas en filas de dos columnas
            val chunkedMascotas = state.mascotas.take(4).chunked(2)

            items(chunkedMascotas) { row ->
                Row(
                    modifier              = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    row.forEach { mascota ->
                        Surface(
                            onClick        = { onMascotaClick(mascota.id) },
                            shape          = MaterialTheme.shapes.large,
                            color          = Surface,
                            modifier       = Modifier.weight(1f),
                        ) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Text(
                                    text  = "🐾 Especie: ${mascota.especie.replaceFirstChar { it.uppercase() }}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Accent,
                                )
                                Spacer(Modifier.height(4.dp))
                                Text(
                                    text       = mascota.nombre,
                                    style      = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color      = TextPrimary,
                                )
                                Spacer(Modifier.height(2.dp))
                                Text(
                                    text       = "Raza: ${mascota.raza}",
                                    style      = MaterialTheme.typography.bodySmall,
                                    color      = TextSecondary,
                                )
                            }
                        }
                    }
                    if (row.size == 1) Spacer(Modifier.weight(1f))
                }
                Spacer(Modifier.height(12.dp))
            }
        }
    }
}