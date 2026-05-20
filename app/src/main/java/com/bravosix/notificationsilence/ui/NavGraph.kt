package com.bravosix.notificationsilence.ui

import android.app.Activity
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Apps
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.PlayCircle
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.bravosix.notificationsilence.BillingManager
import com.bravosix.notificationsilence.RewardedAdManager
import com.bravosix.notificationsilence.ui.apps.AppsScreen
import com.bravosix.notificationsilence.ui.logs.LogScreen
import com.bravosix.notificationsilence.ui.schedule.ScheduleScreen
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private data class NavItem(
    val route: String,
    val icon: ImageVector,
    val label: String
)

private val bottomNavItems = listOf(
    NavItem("apps",     Icons.Rounded.Apps,     "Apps"),
    NavItem("schedule", Icons.Rounded.Schedule, "Horarios"),
    NavItem("log",      Icons.Rounded.History,  "Registro"),
)

@Composable
fun NavGraph(
    navController: NavHostController = rememberNavController(),
    billingManager: BillingManager
) {
    val isPremium by billingManager.isPremium.collectAsStateWithLifecycle()
    val isPurchased by billingManager.isPurchased.collectAsStateWithLifecycle()
    val tempPremiumUntil by billingManager.tempPremiumUntil.collectAsStateWithLifecycle()
    val rewardedCountToday by billingManager.rewardedCountToday.collectAsStateWithLifecycle()
    var showPremiumDialog by remember { mutableStateOf(false) }
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(Unit) {
        RewardedAdManager.preload(context)
    }

    val remainingRewardedToday = (BillingManager.MAX_REWARDED_ADS_PER_DAY - rewardedCountToday).coerceAtLeast(0)

    if (showPremiumDialog) {
        PremiumDialog(
            isPurchased = isPurchased,
            tempPremiumUntil = tempPremiumUntil,
            rewardedRemainingToday = remainingRewardedToday,
            onPurchase = {
                (context as? Activity)?.let { billingManager.launchBillingFlow(it) }
                showPremiumDialog = false
            },
            onWatchRewarded = {
                val activity = context as? Activity ?: return@PremiumDialog
                if (!billingManager.canWatchRewardedNow()) {
                    scope.launch {
                        snackbarHostState.showSnackbar("Límite diario alcanzado (${BillingManager.MAX_REWARDED_ADS_PER_DAY}/${BillingManager.MAX_REWARDED_ADS_PER_DAY}).")
                    }
                    return@PremiumDialog
                }

                RewardedAdManager.show(
                    activity = activity,
                    onRewardEarned = {
                        scope.launch {
                            val result = billingManager.grantRewardedPremium()
                            if (result.granted) {
                                val time = SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date(result.premiumUntilMs))
                                snackbarHostState.showSnackbar("Premium activo hasta las $time. (${result.rewardedCountToday}/${result.maxAdsPerDay} anuncios hoy)")
                            } else {
                                snackbarHostState.showSnackbar("Ya alcanzaste el límite diario de anuncios.")
                            }
                        }
                    },
                    onUnavailable = {
                        scope.launch {
                            snackbarHostState.showSnackbar("No hay vídeo disponible ahora. Intenta en unos segundos.")
                        }
                    }
                )
            },
            onRestore  = {
                billingManager.restorePurchases()
                showPremiumDialog = false
            },
            onDismiss  = { showPremiumDialog = false }
        )
    }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            if (!isPremium) {
                Surface(
                    color    = MaterialTheme.colorScheme.primaryContainer,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { showPremiumDialog = true }
                ) {
                    Row(
                        modifier            = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
                        verticalAlignment   = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Star,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                "Desbloquear Pro",
                                style      = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.SemiBold,
                                color      = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                            Text(
                                "Sin anuncios + categorías + estadísticas",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.75f)
                            )
                        }
                        Text(
                            "1,99 €",
                            style      = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color      = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    }
                }
            }
        },
        bottomBar = {
            val currentRoute = navController.currentBackStackEntryAsState().value
                ?.destination?.route

            NavigationBar {
                bottomNavItems.forEach { item ->
                    NavigationBarItem(
                        selected = currentRoute == item.route,
                        onClick  = {
                            navController.navigate(item.route) {
                                popUpTo(navController.graph.startDestinationId) {
                                    saveState = true
                                }
                                launchSingleTop = true
                                restoreState    = true
                            }
                        },
                        icon  = { Icon(item.icon, contentDescription = item.label) },
                        label = { Text(item.label) }
                    )
                }
            }
        }
    ) { innerPadding ->
        NavHost(
            navController    = navController,
            startDestination = "apps",
            modifier         = Modifier.padding(innerPadding),
            contentAlignment = androidx.compose.ui.Alignment.TopStart,
        ) {
            composable("apps") {
                AppsScreen(
                    isPremium = isPremium,
                    onRequestPremium = { showPremiumDialog = true }
                )
            }
            composable("schedule") {
                ScheduleScreen(
                    isPremium = isPremium,
                    onRequestPremium = { showPremiumDialog = true }
                )
            }
            composable("log") {
                LogScreen(
                    isPremium = isPremium,
                    onRequestPremium = { showPremiumDialog = true }
                )
            }
        }
    }
}

@Composable
private fun PremiumDialog(
    isPurchased: Boolean,
    tempPremiumUntil: Long,
    rewardedRemainingToday: Int,
    onPurchase: () -> Unit,
    onWatchRewarded: () -> Unit,
    onRestore:  () -> Unit,
    onDismiss:  () -> Unit
) {
    val tempUntilLabel = if (tempPremiumUntil > System.currentTimeMillis()) {
        SimpleDateFormat("dd/MM HH:mm", Locale.getDefault()).format(Date(tempPremiumUntil))
    } else {
        null
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        icon    = { Icon(Icons.Rounded.Star, contentDescription = null) },
        title   = { Text("Notification Silence Pro") },
        text    = {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                BenefitRow("Sin anuncios en ninguna pantalla")
                BenefitRow("Horarios múltiples")
                BenefitRow("Bloqueo por categorías")
                BenefitRow("Estadísticas de bloqueos")
                BenefitRow("Apoya el desarrollo ❤️")
                if (!isPurchased) {
                    Spacer(Modifier.height(4.dp))
                    Text(
                        "Opción gratis: mira un vídeo y desbloquea Pro durante ${BillingManager.REWARDED_HOURS_PER_AD}h.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        "Quedan $rewardedRemainingToday de ${BillingManager.MAX_REWARDED_ADS_PER_DAY} anuncios hoy.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    if (tempUntilLabel != null) {
                        Text(
                            "Premium temporal activo hasta: $tempUntilLabel",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }
                Spacer(Modifier.height(4.dp))
                Text(
                    "Pago único de 1,99 € · Sin suscripciones",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        },
        confirmButton = {
            if (isPurchased) {
                Button(onClick = onDismiss) { Text("Ya eres Pro") }
            } else {
                Button(onClick = onPurchase) { Text("Comprar 1,99 €") }
            }
        },
        dismissButton = {
            Row {
                if (!isPurchased) {
                    TextButton(onClick = onWatchRewarded) {
                        Icon(Icons.Rounded.PlayCircle, contentDescription = null)
                        Spacer(Modifier.width(4.dp))
                        Text("Ver vídeo")
                    }
                }
                TextButton(onClick = onRestore) { Text("Restaurar") }
                TextButton(onClick = onDismiss) { Text("Ahora no") }
            }
        }
    )
}

@Composable
private fun BenefitRow(text: String) {
    Row(
        verticalAlignment    = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text("✓", color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
        Text(text, style = MaterialTheme.typography.bodyMedium)
    }
}

