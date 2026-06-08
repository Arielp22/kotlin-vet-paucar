// presentation/ui/admin/mascotas/MascotaFormSheet.kt
package com.veterinaria.vetapp.presentation.ui.admin.mascotas

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.veterinaria.vetapp.presentation.viewmodel.Mascota
import com.veterinaria.vetapp.presentation.viewmodel.MascotaFormState
import com.veterinaria.vetapp.presentation.viewmodel.MascotaPayload
import com.veterinaria.vetapp.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MascotaFormSheet(
    initial:    Mascota?,
    formState:  MascotaFormState,
    onSave:     (MascotaPayload) -> Unit,
    onDismiss:  () -> Unit,
) {
    val isEdit = initial != null

    var nombre   by remember { mutableStateOf(initial?.nombre   ?: "") }
    var especie  by remember { mutableStateOf(initial?.especie  ?: "") }
    var raza     by remember { mutableStateOf(initial?.raza     ?: "") }
    var edad     by remember { mutableStateOf(initial?.edad?.toString() ?: "") }
    var isActive by remember { mutableStateOf(initial?.isActive ?: true) }

    LaunchedEffect(formState) {
        if (formState is MascotaFormState.Success) onDismiss()
    }

    val isSaving = formState is MascotaFormState.Saving
    val canSave   = nombre.isNotBlank() && especie.isNotBlank() && edad.toIntOrNull() != null && !isSaving

    ModalBottomSheet(
        onDismissRequest = { if (!isSaving) onDismiss() },
        containerColor   = Surface,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp)
                .padding(bottom = 32.dp)
                .navigationBarsPadding(),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Text(
                text       = if (isEdit) "Editar Historial: ${initial?.nombre}" else "Registrar Paciente",
                style      = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color      = TextPrimary,
            )

            OutlinedTextField(
                value         = nombre,
                onValueChange = { nombre = it },
                label         = { Text("Nombre de la mascota *") },
                enabled       = !isSaving,
                modifier      = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value         = especie,
                onValueChange = { especie = it },
                label         = { Text("Especie * (ej. Canino, Felino)") },
                enabled       = !isSaving,
                modifier      = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value         = raza,
                onValueChange = { raza = it },
                label         = { Text("Raza") },
                enabled       = !isSaving,
                modifier      = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value         = edad,
                onValueChange = { edad = it },
                label         = { Text("Edad (Años) *") },
                enabled       = !isSaving,
                modifier      = Modifier.fillMaxWidth()
            )

            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedButton(
                    onClick  = onDismiss,
                    modifier = Modifier.weight(1f).height(52.dp)
                ) { Text("Cancelar") }
                
                Button(
                    onClick  = { onSave(MascotaPayload(nombre.trim(), especie.trim(), raza.trim(), edad.toIntOrNull() ?: 0, isActive)) },
                    enabled  = canSave,
                    modifier = Modifier.weight(1f).height(52.dp)
                ) { Text("Guardar") }
            }
        }
    }
}