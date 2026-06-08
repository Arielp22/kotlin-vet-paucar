// presentation/ui/admin/vacunas/VacunasFormScreen.kt
package com.veterinaria.vetapp.presentation.ui.admin.vacunas

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.veterinaria.vetapp.presentation.viewmodel.VacunasAdminViewModel
import com.veterinaria.vetapp.presentation.viewmodel.VacunaFormState
import com.veterinaria.vetapp.presentation.viewmodel.VacunaPayload
import com.veterinaria.vetapp.presentation.viewmodel.Vacuna
import com.veterinaria.vetapp.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun VacunasFormScreen(
    initialVacuna: Vacuna? = null,
    onNavigateBack: () -> Unit,
    viewModel: VacunasAdminViewModel = hiltViewModel()
) {
    val formState by viewModel.formState.collectAsState()
    val isEdit = initialVacuna != null

    // Estados de los campos del formulario
    var nombre by remember { mutableStateOf(initialVacuna?.nombre ?: "") }
    var laboratorio by remember { mutableStateOf(initialVacuna?.laboratorio ?: "") }
    var lote by remember { mutableStateOf(initialVacuna?.lote ?: "") }
    var dosis by remember { mutableStateOf(initialVacuna?.dosisRecomendada?.toString() ?: "") }
    var isActive by remember { mutableStateOf(initialVacuna?.isActive ?: true) }

    // Controlar el éxito del guardado para regresar de pantalla
    LaunchedEffect(formState) {
        if (formState is VacunaFormState.Success) {
            viewModel.resetFormState()
            onNavigateBack()
        }
    }

    val isSaving = formState is VacunaFormState.Saving
    val canSave = nombre.isNotBlank() && laboratorio.isNotBlank() && lote.isNotBlank() && 
                  (dosis.toDoubleOrNull() != null) && !isSaving

    Scaffold(
        topBar = {
            TopAppBar(
                title = { 
                    Text(
                        text = if (isEdit) "Editar Vacuna" else "Registrar Vacuna",
                        fontWeight = FontWeight.Bold
                    ) 
                },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack, enabled = !isSaving) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Regresar")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Surface)
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .background(Background)
                .verticalScroll(rememberScrollState())
                .padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Nombre Comercial / Científico
            OutlinedTextField(
                value = nombre,
                onValueChange = { nombre = it },
                label = { Text("Nombre de la Vacuna *") },
                enabled = !isSaving,
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
                colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = Accent)
            )

            // Laboratorio Distribuidor
            OutlinedTextField(
                value = laboratorio,
                onValueChange = { laboratorio = it },
                label = { Text("Laboratorio Fabricante *") },
                enabled = !isSaving,
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
                colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = Accent)
            )

            // Código de Lote (Crucial para trazabilidad en Django VetAPI)
            OutlinedTextField(
                value = lote,
                onValueChange = { lote = it },
                label = { Text("Código de Lote *") },
                enabled = !isSaving,
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
                colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = Accent)
            )

            // Dosis Recomendada en ml (Numérico)
            OutlinedTextField(
                value = dosis,
                onValueChange = { dosis = it },
                label = { Text("Dosis Recomendada (ml) *") },
                enabled = !isSaving,
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                modifier = Modifier.fillMaxWidth(),
                colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = Accent)
            )

            // Switch de disponibilidad en inventario
            Surface(
                color = Surface,
                shape = MaterialTheme.shapes.medium,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text("Disponibilidad", style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.Medium)
                        Text("Definir si está lista para aplicar", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                    }
                    Switch(
                        checked = isActive,
                        onCheckedChange = { isActive = it },
                        enabled = !isSaving,
                        colors = SwitchDefaults.colors(checkedTrackColor = Accent)
                    )
                }
            }

            Spacer(modifier = Modifier.weight(1f))

            // Mostrar error si la validación del backend falla
            if (formState is VacunaFormState.Error) {
                Text(
                    text = (formState as VacunaFormState.Error).message,
                    color = Error,
                    style = MaterialTheme.typography.bodySmall,
                    modifier = Modifier.align(Alignment.CenterHorizontally)
                )
            }

            // Botón de guardado definitivo
            Button(
                onClick = {
                    val payload = VacunaPayload(
                        nombre = nombre.trim(),
                        laboratorio = laboratorio.trim(),
                        lote = lote.trim(),
                        dosisRecomendada = dosis.toDoubleOrNull() ?: 0.0,
                        isActive = isActive
                    )
                    // Aquí mandas al viewmodel a procesar (POST / PUT)
                    // viewModel.saveVacuna(payload)
                },
                enabled = canSave,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Accent)
            ) {
                if (isSaving) {
                    CircularProgressIndicator(color = AccentOnDark, modifier = Modifier.size(24.dp))
                } else {
                    Text(if (isEdit) "Actualizar Biológico" else "Guardar en Inventario", fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}