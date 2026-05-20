package com.bravosix.notificationsilence

import android.app.Application
import com.bravosix.notificationsilence.data.db.AppDatabase
import com.bravosix.notificationsilence.data.repository.SilenceRepository
import com.google.android.gms.ads.MobileAds

class App : Application() {

    val database: AppDatabase by lazy { AppDatabase.getInstance(this) }
    val repository: SilenceRepository by lazy { SilenceRepository(database) }

    override fun onCreate() {
        super.onCreate()
        // Inicializar AdMob de forma diferida para no bloquear el arranque
        MobileAds.initialize(this)
    }
}
