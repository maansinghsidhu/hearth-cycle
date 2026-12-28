package com.northfield.hearthcycle.notifications

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import androidx.work.CoroutineWorker
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import com.northfield.hearthcycle.MainActivity
import com.northfield.hearthcycle.R
import com.northfield.hearthcycle.data.local.PreferencesRepository
import com.northfield.hearthcycle.data.repository.HomeRepository
import com.northfield.hearthcycle.domain.model.MaintenanceTask
import java.time.LocalDate
import java.util.concurrent.TimeUnit

object MaintenanceNotifier {
    const val CHANNEL_ID = "hearthcycle_maintenance_reminders"
    const val ACTION_MARK_DONE = "com.northfield.hearthcycle.ACTION_MARK_DONE"
    const val ACTION_SNOOZE_7D = "com.northfield.hearthcycle.ACTION_SNOOZE_7D"
    const val EXTRA_TASK_ID = "extra_task_id"
    const val EXTRA_NOTIFICATION_ID = "extra_notification_id"
    private const val WORK_NAME = "hearthcycle_daily_reminder_check"

    fun ensureChannel(context: Context) {
        val manager = context.getSystemService(NotificationManager::class.java) ?: return
        val existing = manager.getNotificationChannel(CHANNEL_ID)
        if (existing == null) {
            val channel =
                NotificationChannel(
                    CHANNEL_ID,
                    context.getString(R.string.notif_channel_name),
                    NotificationManager.IMPORTANCE_DEFAULT,
                ).apply {
                    description = context.getString(R.string.notif_channel_desc)
                }
            manager.createNotificationChannel(channel)
        }
    }

    fun scheduleDailyChecks(context: Context) {
        runCatching {
            val request =
                PeriodicWorkRequestBuilder<ReminderCheckWorker>(24, TimeUnit.HOURS)
                    .build()
            WorkManager.getInstance(context.applicationContext).enqueueUniquePeriodicWork(
                WORK_NAME,
                ExistingPeriodicWorkPolicy.KEEP,
                request,
            )
        }
    }

    fun postTaskReminder(
        context: Context,
        task: MaintenanceTask,
    ): Boolean {
        ensureChannel(context)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val granted =
                ContextCompat.checkSelfPermission(
                    context,
                    Manifest.permission.POST_NOTIFICATIONS,
                ) == PackageManager.PERMISSION_GRANTED
            if (!granted) return false
        }

        val notifId = task.id.hashCode() and 0x7FFFFFFF
        val launchIntent =
            Intent(context, MainActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
                putExtra(EXTRA_TASK_ID, task.id)
            }
        val contentPi =
            PendingIntent.getActivity(
                context,
                notifId,
                launchIntent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
            )

        val doneIntent =
            Intent(context, MaintenanceReminderReceiver::class.java).apply {
                action = ACTION_MARK_DONE
                putExtra(EXTRA_TASK_ID, task.id)
                putExtra(EXTRA_NOTIFICATION_ID, notifId)
            }
        val donePi =
            PendingIntent.getBroadcast(
                context,
                notifId + 1,
                doneIntent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
            )

        val snoozeIntent =
            Intent(context, MaintenanceReminderReceiver::class.java).apply {
                action = ACTION_SNOOZE_7D
                putExtra(EXTRA_TASK_ID, task.id)
                putExtra(EXTRA_NOTIFICATION_ID, notifId)
            }
        val snoozePi =
            PendingIntent.getBroadcast(
                context,
                notifId + 2,
                snoozeIntent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
            )

        val specText =
            if (task.consumableSpec.isNotBlank()) {
                context.getString(R.string.notif_body_spec, task.consumableSpec)
            } else {
                task.zone.name
            }

        val notification =
            NotificationCompat.Builder(context, CHANNEL_ID)
                .setSmallIcon(android.R.drawable.ic_menu_today)
                .setContentTitle(context.getString(R.string.notif_title_due, task.title))
                .setContentText(specText)
                .setStyle(NotificationCompat.BigTextStyle().bigText(specText))
                .setContentIntent(contentPi)
                .setAutoCancel(true)
                .addAction(0, context.getString(R.string.task_mark_done), donePi)
                .addAction(0, context.getString(R.string.task_snooze_7d), snoozePi)
                .build()

        NotificationManagerCompat.from(context).notify(notifId, notification)
        return true
    }

    fun cancelNotification(
        context: Context,
        notificationId: Int,
    ) {
        if (notificationId != 0) {
            NotificationManagerCompat.from(context).cancel(notificationId)
        }
    }
}

class ReminderCheckWorker(
    appContext: Context,
    params: WorkerParameters,
) : CoroutineWorker(appContext, params) {
    override suspend fun doWork(): Result {
        val prefs = PreferencesRepository(applicationContext).snapshot()
        if (!prefs.notificationsEnabled) return Result.success()

        val repo = HomeRepository(applicationContext)
        repo.ensureSeeded()
        val todayEpoch = LocalDate.now().toEpochDay()
        val dueSoon =
            repo.getAllTasksSnapshot()
                .filter { it.reminderEnabled && it.nextDueEpochDay <= todayEpoch + 3L }
                .take(2)
        dueSoon.forEach { task ->
            MaintenanceNotifier.postTaskReminder(applicationContext, task)
        }
        return Result.success()
    }
}
