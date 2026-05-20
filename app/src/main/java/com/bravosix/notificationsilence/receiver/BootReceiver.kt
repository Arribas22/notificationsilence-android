package com.bravosix.notificationsilence.receiver

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent

/**
 * Tras reinicio del dispositivo el sistema reconecta el NotificationListenerService
 * automáticamente si el permiso sigue activo. Este receptor existe por si en el futuro
 * se necesita ejecutar lógica post-boot (p.ej. recargar caché de horarios).
 */
class BootReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val action = intent.action ?: return
        if (action == Intent.ACTION_BOOT_COMPLETED ||
            action == Intent.ACTION_MY_PACKAGE_REPLACED
        ) {
            // El NLS se reconecta solo. Aquí podría iniciarse un Worker
            // para tareas adicionales de inicialización si fuera necesario.
        }
    }
}
