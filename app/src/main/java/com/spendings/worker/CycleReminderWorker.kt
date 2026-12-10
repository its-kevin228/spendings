package com.spendings.worker

import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.spendings.R
import com.spendings.domain.cycle.ReminderKind
import com.spendings.domain.cycle.SalaryCycle

class CycleReminderWorker(
    context: Context,
    params: WorkerParameters,
) : CoroutineWorker(context, params) {
    override suspend fun doWork(): Result {
        show(applicationContext, inputData.getString(KEY_KIND))
        val payday = inputData.getInt(KEY_PAYDAY, SalaryCycle.DEFAULT_PAYDAY)
        ReminderScheduler.schedule(applicationContext, payday)
        return Result.success()
    }

    companion object {
        const val KEY_KIND = "kind"
        const val KEY_PAYDAY = "payday"
        private const val CHANNEL_ID = "cycle_reminders"

        fun show(context: Context, kindName: String?) {
            val manager = NotificationManagerCompat.from(context)
            if (!manager.areNotificationsEnabled()) return
            val systemManager = context.getSystemService(NotificationManager::class.java)
            systemManager.createNotificationChannel(
                NotificationChannel(
                    CHANNEL_ID,
                    context.getString(R.string.notification_channel),
                    NotificationManager.IMPORTANCE_DEFAULT,
                ).apply {
                    description = context.getString(R.string.notification_channel_desc)
                },
            )
            val payday = kindName == ReminderKind.PAYDAY.name
            val title = context.getString(
                if (payday) R.string.reminder_payday_title else R.string.reminder_cycle_end_title,
            )
            val body = context.getString(
                if (payday) R.string.reminder_payday_body else R.string.reminder_cycle_end_body,
            )
            val notification = NotificationCompat.Builder(context, CHANNEL_ID)
                .setSmallIcon(R.drawable.ic_notification)
                .setContentTitle(title)
                .setContentText(body)
                .setStyle(NotificationCompat.BigTextStyle().bigText(body))
                .setColor(android.graphics.Color.parseColor("#20E887"))
                .setAutoCancel(true)
                .build()
            try {
                manager.notify(if (payday) 15 else 13, notification)
            } catch (_: SecurityException) {
                // The user has not granted notification permission.
            }
        }
    }
}
