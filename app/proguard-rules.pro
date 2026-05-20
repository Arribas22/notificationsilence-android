# Reglas ProGuard para Notification Silence

# Mantener modelos de Room
-keep class com.bravosix.notificationsilence.data.model.** { *; }

# Mantener el NotificationListenerService
-keep class com.bravosix.notificationsilence.service.** { *; }

# Google Play Billing
-keep class com.android.billingclient.** { *; }

# AdMob
-keep class com.google.android.gms.ads.** { *; }
