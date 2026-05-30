package com.aquasmart.iot

import android.app.Application
import androidx.appcompat.app.AppCompatDelegate
import com.aquasmart.iot.utils.NotificationHelper

class AquaSmartApplication : Application() {

    override fun onCreate() {
        super.onCreate()
        NotificationHelper.createNotificationChannels(this)
    }
}
