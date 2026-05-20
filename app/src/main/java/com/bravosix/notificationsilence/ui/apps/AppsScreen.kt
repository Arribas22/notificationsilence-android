package com.bravosix.notificationsilence.ui.apps

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.bravosix.notificationsilence.data.model.BlockedApp
import com.bravosix.notificationsilence.data.model.keyToCategoryLabel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AppsScreen(
    innerPadding: PaddingValues = PaddingValues(),
    isPremium: Boolean = false,
    onRequestPremium: () -> Unit = {},
    vm: AppsViewModel = viewModel()
) {
    val installed    by vm.filteredApps.collectAsStateWithLifecycle()
    val blocked      by vm.blockedApps.collectAsStateWithLifecycle()
    val blockedCategories by vm.blockedCategories.collectAsStateWithLifecycle()
    val availableCategories by vm.availableCategoryKeys.collectAsStateWithLifecycle()
    val query        by vm.searchQuery.collectAsStateWithLifecycle()

    val blockedMap = remember(blocked) { blocked.associateBy { it.packageName } }
    val blockedCategoryMap = remember(blockedCategories) { blockedCategories.associateBy { it.key } }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(innerPadding)
    ) {
        // Cabecera
        TopAppBar(
            title = { Text("Apps bloqueadas") },
        )

        // Buscador
        OutlinedTextField(
            value         = query,
            onValueChange = vm::setSearchQuery,
            modifier      = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp),
            placeholder   = { Text("Buscar app…") },
            leadingIcon   = { Icon(Icons.Rounded.Search, contentDescription = null) },
            singleLine    = true
        )

        // Resumen
        if (blocked.isNotEmpty()) {
            Text(
                text     = "${blocked.count { it.isEnabled }} app(s) en bloqueo activo",
                style    = MaterialTheme.typography.labelSmall,
                color    = MaterialTheme.colorScheme.primary,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp)
            )
        }

        if (availableCategories.isNotEmpty()) {
            Text(
                text = "Bloqueo por categorías",
                style = MaterialTheme.typography.labelLarge,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp)
            )

            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                contentPadding = PaddingValues(horizontal = 16.dp)
            ) {
                items(availableCategories, key = { it }) { categoryKey ->
                    val blockedEntry = blockedCategoryMap[categoryKey]
                    val isBlocked = blockedEntry?.isEnabled == true
                    FilterChip(
                        selected = isBlocked,
                        onClick = {
                            if (isPremium) {
                                vm.setBlockedCategory(categoryKey, !isBlocked)
                            } else {
                                onRequestPremium()
                            }
                        },
                        label = {
                            Text(
                                if (isPremium) keyToCategoryLabel(categoryKey)
                                else "${keyToCategoryLabel(categoryKey)} · Pro"
                            )
                        },
                        leadingIcon = if (!isPremium) {
                            { Icon(Icons.Rounded.Lock, contentDescription = null) }
                        } else null
                    )
                }
            }
        }

        if (installed.isEmpty()) {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator()
            }
            return@Column
        }

        // Lista de apps instaladas
        LazyColumn(
            contentPadding    = PaddingValues(vertical = 4.dp),
            verticalArrangement = Arrangement.spacedBy(0.dp)
        ) {
            items(installed, key = { it.packageName }) { app ->
                val blockedEntry = blockedMap[app.packageName]
                AppListItem(
                    app          = app,
                    blockedEntry = blockedEntry,
                    onToggle     = { checked -> vm.setBlocked(app, checked) }
                )
                HorizontalDivider(thickness = 0.5.dp)
            }
        }
    }
}

@Composable
private fun AppListItem(
    app: InstalledApp,
    blockedEntry: BlockedApp?,
    onToggle: (Boolean) -> Unit
) {
    val isBlocked = blockedEntry != null
    val isEnabled = blockedEntry?.isEnabled ?: false

    ListItem(
        leadingContent = {
            AppIcon(bitmap = app.icon)
        },
        headlineContent = {
            Text(app.label, maxLines = 1, overflow = TextOverflow.Ellipsis)
        },
        supportingContent = if (isBlocked && !isEnabled) {
            { Text("Bloqueada (inactiva)", style = MaterialTheme.typography.labelSmall) }
        } else null,
        trailingContent = {
            Switch(
                checked         = isBlocked,
                onCheckedChange = onToggle
            )
        }
    )
}

@Composable
private fun AppIcon(bitmap: ImageBitmap, modifier: Modifier = Modifier) {
    Image(
        bitmap             = bitmap,
        contentDescription = null,
        modifier           = modifier.size(40.dp)
    )
}
