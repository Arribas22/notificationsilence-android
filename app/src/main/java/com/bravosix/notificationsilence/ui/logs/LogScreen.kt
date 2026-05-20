package com.bravosix.notificationsilence.ui.logs

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.DeleteSweep
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.bravosix.notificationsilence.data.model.BlockLog
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LogScreen(
    innerPadding: PaddingValues = PaddingValues(),
    isPremium: Boolean = false,
    onRequestPremium: () -> Unit = {},
    vm: LogViewModel = viewModel()
) {
    val logs by vm.logs.collectAsStateWithLifecycle()
    val stats by vm.stats.collectAsStateWithLifecycle()
    var showConfirm by remember { mutableStateOf(false) }

    if (showConfirm) {
        AlertDialog(
            onDismissRequest = { showConfirm = false },
            title   = { Text("Borrar registro") },
            text    = { Text("¿Eliminar todos los registros de bloqueo?") },
            confirmButton = {
                TextButton(onClick = { vm.clearAll(); showConfirm = false }) { Text("Borrar") }
            },
            dismissButton = { TextButton(onClick = { showConfirm = false }) { Text("Cancelar") } }
        )
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Registro de bloqueos") },
                actions = {
                    if (logs.isNotEmpty()) {
                        IconButton(onClick = { showConfirm = true }) {
                            Icon(Icons.Rounded.DeleteSweep, contentDescription = "Borrar registro")
                        }
                    }
                }
            )
        },
        contentWindowInsets = WindowInsets(0.dp)
    ) { scaffoldPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(scaffoldPadding)
                .padding(innerPadding)
        ) {
            if (isPremium) {
                StatsPanel(stats = stats)
            } else {
                Surface(
                    color = MaterialTheme.colorScheme.surfaceVariant,
                    shape = MaterialTheme.shapes.medium,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 8.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(Icons.Rounded.Lock, contentDescription = null)
                        Text(
                            "Estadísticas avanzadas disponibles en Pro",
                            modifier = Modifier.weight(1f),
                            style = MaterialTheme.typography.bodyMedium
                        )
                        TextButton(onClick = onRequestPremium) { Text("Ver Pro") }
                    }
                }
            }

            Box(
                modifier = Modifier.fillMaxSize()
            ) {
                if (logs.isEmpty()) {
                    Text(
                        "Todavía no se ha bloqueado ninguna notificación.",
                        modifier = Modifier.align(Alignment.Center),
                        style    = MaterialTheme.typography.bodyLarge,
                        color    = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                } else {
                    LazyColumn {
                        items(logs, key = { it.id }) { log ->
                            LogItem(log)
                            HorizontalDivider(thickness = 0.5.dp)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun StatsPanel(stats: LogStats) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        StatCard(title = "Hoy", value = stats.today.toString(), modifier = Modifier.weight(1f))
        StatCard(title = "Semana", value = stats.thisWeek.toString(), modifier = Modifier.weight(1f))
        StatCard(title = "Total", value = stats.total.toString(), modifier = Modifier.weight(1f))
    }

    Surface(
        color = MaterialTheme.colorScheme.secondaryContainer,
        shape = MaterialTheme.shapes.medium,
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp)
    ) {
        Text(
            text = "App más bloqueada: ${stats.topAppLabel}",
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSecondaryContainer
        )
    }
}

@Composable
private fun StatCard(title: String, value: String, modifier: Modifier = Modifier) {
    Surface(
        color = MaterialTheme.colorScheme.surfaceVariant,
        shape = MaterialTheme.shapes.medium,
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Text(title, style = MaterialTheme.typography.labelSmall)
            Text(value, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
        }
    }
}

private val sdf = SimpleDateFormat("dd MMM  HH:mm:ss", Locale.getDefault())

@Composable
private fun LogItem(log: BlockLog) {
    ListItem(
        headlineContent   = { Text(log.appLabel) },
        supportingContent = { Text("Bloqueada a las ${sdf.format(Date(log.cancelledAt))}") },
        leadingContent    = {
            Surface(
                shape = MaterialTheme.shapes.small,
                color = MaterialTheme.colorScheme.errorContainer
            ) {
                Text(
                    text     = "✕",
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                    color    = MaterialTheme.colorScheme.onErrorContainer
                )
            }
        }
    )
}
