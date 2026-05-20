package com.bravosix.notificationsilence.service

import android.service.notification.NotificationListenerService
import android.service.notification.StatusBarNotification
import com.bravosix.notificationsilence.App
import com.bravosix.notificationsilence.data.model.BlockLog
import com.bravosix.notificationsilence.data.model.appCategoryToKey
import com.bravosix.notificationsilence.data.model.isActiveNow
import com.bravosix.notificationsilence.data.repository.SilenceRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch

/**
 * Servicio principal de bloqueo.
 *
 * Android lo conecta automáticamente cuando el usuario concede "Acceso a
 * notificaciones" en Ajustes. No hace falta iniciarlo manualmente.
 *
 * Lógica:
 *   1. Llega una notificación → onNotificationPosted.
 *   2. ¿La app está en la lista de bloqueadas y tiene isEnabled = true?
 *   3. ¿Hay algún horario activo en este momento?
 *   4. Si ambas → cancelNotification(key) + registro en BD.
 */
class SilenceListenerService : NotificationListenerService() {

    private val serviceScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private lateinit var repository: SilenceRepository

    override fun onCreate() {
        super.onCreate()
        repository = (application as App).repository
    }

    override fun onDestroy() {
        super.onDestroy()
        serviceScope.cancel()
    }

    override fun onNotificationPosted(sbn: StatusBarNotification) {
        val pkg = sbn.packageName

        // Ignorar notificaciones propias para evitar bucles
        if (pkg == applicationContext.packageName) return

        serviceScope.launch {
            val blockedApp = repository.getBlockedApp(pkg)
            val appBlocked = blockedApp?.isEnabled == true

            val categoryKey = runCatching {
                val appInfo = packageManager.getApplicationInfo(pkg, 0)
                appCategoryToKey(appInfo.category)
            }.getOrDefault("other")
            val categoryBlocked = repository.getEnabledBlockedCategoryKeys().contains(categoryKey)

            if (!appBlocked && !categoryBlocked) return@launch

            val shouldBlock = repository.getEnabledSchedules().any { it.isActiveNow() }
            if (!shouldBlock) return@launch

            // Cancela la notificación antes de que llegue al usuario
            cancelNotification(sbn.key)

            // Guarda en el registro
            repository.insertLog(
                BlockLog(
                    packageName = pkg,
                    appLabel = blockedApp?.label ?: sbn.packageName,
                    cancelledAt = System.currentTimeMillis()
                )
            )
        }
    }
}
