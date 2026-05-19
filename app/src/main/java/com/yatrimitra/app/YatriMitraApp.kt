package com.yatrimitra.app

import android.app.Application
import android.app.NotificationChannel
import android.app.NotificationManager
import android.os.Build
import com.google.firebase.FirebaseApp
import com.google.firebase.database.ktx.database
import com.google.firebase.ktx.Firebase
import com.yatrimitra.app.util.ConfigValidator
import dagger.hilt.android.HiltAndroidApp

@HiltAndroidApp
class YatriMitraApp : Application() {
    override fun onCreate() {
        super.onCreate()
        ConfigValidator.logFirebaseConfig(runCatching { FirebaseApp.getInstance() }.getOrNull())
        ConfigValidator.logOptionalFeatureConfig()
        runCatching { Firebase.database.setPersistenceEnabled(true) }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            getSystemService(NotificationManager::class.java).createNotificationChannel(
                NotificationChannel(CHANNEL_ID, "YatriMitra alerts", NotificationManager.IMPORTANCE_HIGH)
            )
        }
    }
    companion object { const val CHANNEL_ID = "yatri_alerts" }
}
