package com.veterinaria.vetapp.presentation.components

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.veterinaria.vetapp.domain.model.TicketStatus

@Composable
fun StatusBadge(status: TicketStatus) {
    Surface(color = MaterialTheme.colorScheme.primaryContainer) {
        Text(
            text = status.name,
            modifier = Modifier.padding(8.dp)
        )
    }
}