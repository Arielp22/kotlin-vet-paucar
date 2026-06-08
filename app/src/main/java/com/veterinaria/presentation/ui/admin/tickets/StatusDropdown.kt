package com.veterinaria.vetapp.presentation.ui.admin.tickets

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.veterinaria.vetapp.domain.model.TicketStatus
import com.veterinaria.vetapp.presentation.components.ticketStatusColor // Helper de colores que asumo posees
import com.veterinaria.vetapp.theme.*

@Composable
fun StatusDropdown(
    current:   TicketStatus,
    onChange:  (TicketStatus) -> Unit,
    modifier:  Modifier = Modifier,
) {
    var expanded by remember { mutableStateOf(false) }
    val color    = ticketStatusColor(current)

    Box(modifier = modifier) {
        Surface(
            onClick = { expanded = true },
            shape   = RoundedCornerShape(999.dp),
            color   = color.copy(alpha = 0.12f),
            border  = androidx.compose.foundation.BorderStroke(1.dp, color.copy(alpha = 0.4f)),
        ) {
            Row(
                modifier          = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(5.dp),
            ) {
                Box(modifier = Modifier.size(7.dp).background(color, RoundedCornerShape(50)))
                Text(
                    text       = current.name,
                    color      = color,
                    fontSize   = 12.sp,
                    fontWeight = FontWeight.Bold,
                )
                Icon(Icons.Default.ArrowDropDown, null, tint = color, modifier = Modifier.size(14.dp))
            }
        }

        DropdownMenu(
            expanded         = expanded,
            onDismissRequest = { expanded = false },
            modifier         = Modifier.background(Surface),
        ) {
            TicketStatus.entries.forEach { estado ->
                val statusColor = ticketStatusColor(estado)
                val isSelected  = estado == current

                DropdownMenuItem(
                    text = {
                        Row(
                            verticalAlignment     = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Box(modifier = Modifier.size(8.dp).background(statusColor, RoundedCornerShape(50)))
                            Text(
                                text       = estado.name,
                                color      = if (isSelected) statusColor else TextSecondary,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                fontSize   = 13.sp,
                            )
                        }
                    },
                    trailingIcon = if (isSelected) {
                        { Icon(Icons.Default.Check, null, tint = statusColor, modifier = Modifier.size(14.dp)) }
                    } else null,
                    onClick = {
                        expanded = false
                        if (estado != current) onChange(estado)
                    },
                    colors = MenuDefaults.itemColors(textColor = if (isSelected) statusColor else TextSecondary),
                )
            }
        }
    }
}