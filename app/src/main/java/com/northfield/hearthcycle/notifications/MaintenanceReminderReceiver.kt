package com.northfield.hearthcycle.notifications

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.northfield.hearthcycle.data.repository.HomeRepository
import com.northfield.hearthcycle.widget.HearthCycleWidget
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class MaintenanceReminderReceiver : BroadcastReceiver() {
    override fun onReceive(
        context: Context,
        intent: Intent,
    ) {
        val taskId = intent.getStringExtra(MaintenanceNotifier.EXTRA_TASK_ID) ?: return
        val notifId = intent.getIntExtra(MaintenanceNotifier.EXTRA_NOTIFICATION_ID, 0)
        val pendingResult = goAsync()
        val appContext = context.applicationContext

        CoroutineScope(Dispatchers.IO).launch {
            try {
                val repo = HomeRepository(appContext)
                when (intent.action) {
                    MaintenanceNotifier.ACTION_MARK_DONE -> repo.completeTask(taskId)
                    MaintenanceNotifier.ACTION_SNOOZE_7D -> repo.snoozeTask(taskId, days = 7)
                }
                MaintenanceNotifier.cancelNotification(appContext, notifId)
                HearthCycleWidget.refreshAll(appContext)
            } finally {
                pendingResult.finish()
            }
        }
    }
}
