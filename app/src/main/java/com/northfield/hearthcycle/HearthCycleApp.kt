package com.northfield.hearthcycle

import android.app.Application
import com.google.firebase.FirebaseApp
import com.northfield.hearthcycle.notifications.MaintenanceNotifier

class HearthCycleApp : Application() {
    override fun onCreate() {
        super.onCreate()
        runCatching {
            if (FirebaseApp.getApps(this).isEmpty()) {
                FirebaseApp.initializeApp(this)
            }
        }
        MaintenanceNotifier.ensureChannel(this)
        MaintenanceNotifier.scheduleDailyChecks(this)
    }
}
