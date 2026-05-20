package com.bravosix.notificationsilence

import android.content.Intent
import android.os.Bundle
import android.provider.Settings
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.*
import androidx.core.app.NotificationManagerCompat
import com.bravosix.notificationsilence.ui.NavGraph

class MainActivity : ComponentActivity() {

    private lateinit var billingManager: BillingManager

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        billingManager = BillingManager(this)
        billingManager.connect()
        showContent()
    }

    override fun onResume() {
        super.onResume()
        showContent()
    }

    override fun onDestroy() {
        super.onDestroy()
        billingManager.disconnect()
    }

    private fun showContent() {
        setContent {
            NotificationSilenceTheme {
                var listenerGranted by remember { mutableStateOf(isListenerEnabled()) }

                if (!listenerGranted) {
                    PermissionDialog(
                        onGoToSettings = {
                            startActivity(Intent(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS))
                        },
                        onDismiss = { listenerGranted = true }
                    )
                } else {
                    NavGraph(billingManager = billingManager)
                }
            }
        }
    }

    private fun isListenerEnabled(): Boolean =
        NotificationManagerCompat.getEnabledListenerPackages(this).contains(packageName)
}

@Composable
private fun PermissionDialog(onGoToSettings: () -> Unit, onDismiss: () -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title   = { Text("Acceso a notificaciones requerido") },
        text    = {
            Text(
                "Notification Silence necesita leer tus notificaciones para bloquearlas " +
                "según el horario que configures. El contenido de las notificaciones " +
                "nunca se almacena ni se envía fuera del dispositivo."
            )
        },
        confirmButton = { TextButton(onClick = onGoToSettings) { Text("Ir a ajustes") } },
        dismissButton = { TextButton(onClick = onDismiss)      { Text("Ahora no")    } }
    )
}
