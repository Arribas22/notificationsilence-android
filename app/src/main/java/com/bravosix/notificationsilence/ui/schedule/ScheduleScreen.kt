package com.bravosix.notificationsilence.ui.schedule

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.bravosix.notificationsilence.data.model.Schedule
import com.bravosix.notificationsilence.data.model.Schedule.Companion.ALL_DAYS
import com.bravosix.notificationsilence.data.model.daysLabel
import com.bravosix.notificationsilence.data.model.timeRangeLabel

// Nombres de los días (0=Dom … 6=Sáb, orden de Calendar.DAY_OF_WEEK - 1)
private val DAY_NAMES = listOf("D", "L", "M", "X", "J", "V", "S")
private val DAY_BITS  = listOf(1, 2, 4, 8, 16, 32, 64)   // 1 shl bitIndex

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ScheduleScreen(
    innerPadding: PaddingValues  = PaddingValues(),
    isPremium: Boolean = false,
    onRequestPremium: () -> Unit = {},
    vm: ScheduleViewModel        = viewModel()
) {
    val schedules by vm.schedules.collectAsStateWithLifecycle()

    // Dialog state
    var showDialog     by remember { mutableStateOf(false) }
    var showPremiumLimit by remember { mutableStateOf(false) }
    var editingSchedule by remember { mutableStateOf<Schedule?>(null) }

    if (showPremiumLimit) {
        AlertDialog(
            onDismissRequest = { showPremiumLimit = false },
            title = { Text("Función Premium") },
            text = { Text("La versión gratis permite 1 horario. Con Pro puedes crear horarios múltiples.") },
            confirmButton = {
                TextButton(onClick = { showPremiumLimit = false; onRequestPremium() }) { Text("Ver Pro") }
            },
            dismissButton = {
                TextButton(onClick = { showPremiumLimit = false }) { Text("Ahora no") }
            }
        )
    }

    Scaffold(
        topBar = { TopAppBar(title = { Text("Horarios de bloqueo") }) },
        floatingActionButton = {
            FloatingActionButton(
                onClick   = {
                    if (!isPremium && schedules.size >= 1) {
                        showPremiumLimit = true
                    } else {
                        editingSchedule = null
                        showDialog = true
                    }
                },
                modifier  = Modifier.padding(bottom = innerPadding.calculateBottomPadding())
            ) {
                Icon(Icons.Rounded.Add, contentDescription = "Añadir horario")
            }
        },
        contentWindowInsets = WindowInsets(0.dp)
    ) { scaffoldPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(scaffoldPadding)
                .padding(innerPadding)
        ) {
            if (schedules.isEmpty()) {
                Column(
                    modifier            = Modifier.align(Alignment.Center),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text("Sin horarios configurados.", style = MaterialTheme.typography.bodyLarge)
                    Text(
                        "Pulsa + para añadir uno.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            } else {
                LazyColumn(
                    contentPadding    = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(schedules, key = { it.id }) { schedule ->
                        ScheduleCard(
                            schedule  = schedule,
                            onToggle  = { vm.toggle(schedule) },
                            onDelete  = { vm.delete(schedule) },
                            onEdit    = { editingSchedule = schedule; showDialog = true }
                        )
                    }
                }
            }
        }
    }

    if (showDialog) {
        ScheduleDialog(
            initial  = editingSchedule,
            onSave   = { schedule -> vm.save(schedule); showDialog = false },
            onDismiss = { showDialog = false }
        )
    }
}

// ---- Card ---------------------------------------------------------------

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ScheduleCard(
    schedule: Schedule,
    onToggle: () -> Unit,
    onDelete:  () -> Unit,
    onEdit:    () -> Unit
) {
    Card(
        onClick  = onEdit,
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier            = Modifier.padding(16.dp),
            verticalAlignment   = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                if (schedule.label.isNotBlank()) {
                    Text(schedule.label, fontWeight = FontWeight.SemiBold)
                }
                Text(
                    schedule.timeRangeLabel(),
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.primary
                )
                Text(
                    schedule.daysLabel(),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            IconButton(onClick = onDelete) {
                Icon(Icons.Rounded.Delete, contentDescription = "Eliminar", tint = MaterialTheme.colorScheme.error)
            }
            Switch(checked = schedule.isEnabled, onCheckedChange = { onToggle() })
        }
    }
}

// ---- Dialog -------------------------------------------------------------

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ScheduleDialog(
    initial: Schedule?,
    onSave:  (Schedule) -> Unit,
    onDismiss: () -> Unit
) {
    var label       by remember { mutableStateOf(initial?.label ?: "") }
    var startHour   by remember { mutableIntStateOf(initial?.startHour ?: 22) }
    var startMinute by remember { mutableIntStateOf(initial?.startMinute ?: 0) }
    var endHour     by remember { mutableIntStateOf(initial?.endHour ?: 8) }
    var endMinute   by remember { mutableIntStateOf(initial?.endMinute ?: 0) }
    var days        by remember { mutableIntStateOf(initial?.days ?: ALL_DAYS) }

    var pickingStart by remember { mutableStateOf(false) }
    var pickingEnd   by remember { mutableStateOf(false) }

    // Time picker for start
    if (pickingStart) {
        val state = rememberTimePickerState(startHour, startMinute, is24Hour = true)
        AlertDialog(
            onDismissRequest = { pickingStart = false },
            confirmButton    = {
                TextButton(onClick = { startHour = state.hour; startMinute = state.minute; pickingStart = false }) {
                    Text("OK")
                }
            },
            dismissButton = { TextButton(onClick = { pickingStart = false }) { Text("Cancelar") } },
            text = { TimePicker(state = state) }
        )
    }

    // Time picker for end
    if (pickingEnd) {
        val state = rememberTimePickerState(endHour, endMinute, is24Hour = true)
        AlertDialog(
            onDismissRequest = { pickingEnd = false },
            confirmButton    = {
                TextButton(onClick = { endHour = state.hour; endMinute = state.minute; pickingEnd = false }) {
                    Text("OK")
                }
            },
            dismissButton = { TextButton(onClick = { pickingEnd = false }) { Text("Cancelar") } },
            text = { TimePicker(state = state) }
        )
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (initial == null) "Nuevo horario" else "Editar horario") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                // Nombre
                OutlinedTextField(
                    value         = label,
                    onValueChange = { label = it },
                    label         = { Text("Nombre (ej. Noche, Trabajo…)") },
                    singleLine    = true,
                    modifier      = Modifier.fillMaxWidth()
                )

                // Rango de horas
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    OutlinedButton(
                        onClick  = { pickingStart = true },
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("Inicio: %02d:%02d".format(startHour, startMinute))
                    }
                    OutlinedButton(
                        onClick  = { pickingEnd = true },
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("Fin: %02d:%02d".format(endHour, endMinute))
                    }
                }

                // Días
                Text("Días:", style = MaterialTheme.typography.labelLarge)
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    DAY_NAMES.forEachIndexed { idx, name ->
                        val bit     = DAY_BITS[idx]
                        val active  = (days and bit) != 0
                        FilterChip(
                            selected = active,
                            onClick  = { days = if (active) days and bit.inv() else days or bit },
                            label    = { Text(name) }
                        )
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = {
                onSave(
                    Schedule(
                        id          = initial?.id ?: 0,
                        label       = label,
                        startHour   = startHour,
                        startMinute = startMinute,
                        endHour     = endHour,
                        endMinute   = endMinute,
                        days        = days.coerceAtLeast(1), // al menos un día
                        isEnabled   = initial?.isEnabled ?: true
                    )
                )
            }) { Text("Guardar") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancelar") } }
    )
}
