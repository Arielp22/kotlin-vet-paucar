package com.veterinaria.vetapp.presentation.ui.admin.categories

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.veterinaria.vetapp.domain.model.Servicio
import com.veterinaria.vetapp.domain.model.ServicioPayload

import com.veterinaria.vetapp.presentation.components.VetButton
import com.veterinaria.vetapp.presentation.components.VetTextField
import com.veterinaria.vetapp.presentation.viewmodel.ServicioFormState
import com.veterinaria.vetapp.theme.*

fun String.toSlug(): String = this
    .lowercase()
    .replace(Regex("[áàäâã]"), "a")
    .replace(Regex("[éèëê]"), "e")
    .replace(Regex("[íìïî]"), "i")
    .replace(Regex("[óòöôõ]"), "o")
    .replace(Regex("[úùüû]"), "u")
    .replace(Regex("[ñ]"), "n")
    .replace(Regex("[^a-z0-9\\s-]"), "")
    .trim()
    .replace(Regex("\\s+"), "-")

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ServicioFormSheet(
    initial:    Servicio?,
    formState:  ServicioFormState,
    onSave:     (ServicioPayload) -> Unit,
    onDismiss:  () -> Unit,
) {
    val isEdit = initial != null

    var nombre      by remember { mutableStateOf(initial?.nombre      ?: "") }
    var slug        by remember { mutableStateOf(initial?.slug        ?: "") }
    var description by remember { mutableStateOf(initial?.description ?: "") }
    var isActive    by remember { mutableStateOf(initial?.isActive    ?: true) }
    var slugEdited  by remember { mutableStateOf(isEdit) }

    LaunchedEffect(nombre) {
        if (!slugEdited) slug = nombre.toSlug()
    }

    LaunchedEffect(formState) {
        if (formState is ServicioFormState.Success) onDismiss()
    }

    val isSaving = formState is ServicioFormState.Saving
    val nameError = nombre.isNotEmpty() && nombre.length < 2
    val slugError = slug.isNotEmpty() && !slug.matches(Regex("[a-z0-9-]+"))
    val canSave   = nombre.length >= 2 && slug.isNotEmpty() && !nameError && !slugError && !isSaving

    ModalBottomSheet(
        onDismissRequest = { if (!isSaving) onDismiss() },
        containerColor   = Surface,
        dragHandle       = {
            Box(
                modifier         = Modifier.padding(vertical = 12.dp).size(40.dp, 4.dp),
                contentAlignment = Alignment.Center,
            ) {
                Surface(
                    modifier = Modifier.size(40.dp, 4.dp),
                    color    = Border,
                    shape    = MaterialTheme.shapes.extraSmall,
                ) {}
            }
        },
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
                text       = if (isEdit) "Editar Área: ${initial?.nombre}" else "Nueva Área Médica",
                style      = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color      = TextPrimary,
            )

            if (formState is ServicioFormState.Error) {
                Surface(
                    color  = Error.copy(alpha = 0.1f),
                    shape  = MaterialTheme.shapes.small,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text(
                        text     = formState.message,
                        color    = Error,
                        style    = MaterialTheme.typography.bodySmall,
                        modifier = Modifier.padding(12.dp),
                    )
                }
            }

            VetTextField(
                value         = nombre,
                onValueChange = { nombre = it },
                label         = "Nombre de Especialidad / Área *",
                placeholder   = "ej. Cirugía Quirúrgica",
                isError       = nameError,
                errorMessage  = "Mínimo 2 caracteres",
                enabled       = !isSaving,
            )

            VetTextField(
                value         = slug,
                onValueChange = { slug = it; slugEdited = true },
                label         = "Identificador Único (Slug URL) *",
                placeholder   = "ej. cirugia-quirurgica",
                isError       = slugError,
                errorMessage  = "Solo minúsculas, números y guiones",
                enabled       = !isSaving,
            )
            Text(
                text  = "Enlace clínico: /catalog?servicio=$slug",
                style = MaterialTheme.typography.bodySmall,
                color = TextFaint,
            )

            OutlinedTextField(
                value         = description,
                onValueChange = { description = it },
                label         = { Text("Detalles e Indicaciones del Área") },
                placeholder   = { Text("ej. Requiere ayuno previo de 8 horas...", color = TextFaint) },
                minLines      = 3,
                maxLines      = 5,
                enabled       = !isSaving,
                modifier      = Modifier.fillMaxWidth(),
                colors        = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor   = Accent,
                    focusedLabelColor    = Accent,
                    unfocusedBorderColor = Border,
                    unfocusedLabelColor  = TextSecondary,
                ),
            )

            Surface(
                color  = Surface2,
                shape  = MaterialTheme.shapes.medium,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Row(
                    modifier          = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column {
                        Text(
                            "Especialidad Activa",
                            style      = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.SemiBold,
                            color      = TextPrimary,
                        )
                        Text(
                            "Visible para agendamiento público",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary,
                        )
                    }
                    Switch(
                        checked         = isActive,
                        onCheckedChange = { isActive = it },
                        enabled         = !isSaving,
                        colors          = SwitchDefaults.colors(
                            checkedThumbColor       = AccentOnDark,
                            checkedTrackColor       = Accent,
                            uncheckedThumbColor     = TextSecondary,
                            uncheckedTrackColor     = Surface,
                            uncheckedBorderColor    = Border,
                        ),
                    )
                }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedButton(
                    onClick  = { if (!isSaving) onDismiss() },
                    enabled  = !isSaving,
                    modifier = Modifier.weight(1f).height(52.dp),
                    colors   = ButtonDefaults.outlinedButtonColors(contentColor = TextSecondary),
                    shape    = MaterialTheme.shapes.medium,
                ) {
                    Text("Cancelar")
                }
                Button(
                    onClick  = {
                        onSave(ServicioPayload(nombre.trim(), slug.trim(), description.trim(), isActive))
                    },
                    enabled  = canSave,
                    modifier = Modifier.weight(1f).height(52.dp),
                    colors   = ButtonDefaults.buttonColors(containerColor = Accent, contentColor = AccentOnDark),
                    shape    = MaterialTheme.shapes.medium,
                ) {
                    if (isSaving) {
                        CircularProgressIndicator(color = AccentOnDark, modifier = Modifier.size(16.dp), strokeWidth = 2.dp)
                        Spacer(Modifier.width(8.dp))
                    }
                    Text(
                        if (isSaving) "Guardando..."
                        else if (isEdit) "Actualizar Área"
                        else "Registrar Área",
                        fontWeight = FontWeight.Bold,
                    )
                }
            }
        }
    }
}