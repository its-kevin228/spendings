package com.spendings.worker

import android.content.Context
import androidx.work.ExistingWorkPolicy
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.workDataOf
import com.spendings.domain.cycle.SalaryCycle
import com.spendings.domain.cycle.planNextReminder
import java.time.Duration
import java.time.Instant
import java.time.ZonedDateTime
import java.util.concurrent.TimeUnit

object ReminderScheduler {
    private const val WORK_NAME = "cycle-reminder"

    fun schedule(
        context: Context,
        payday: Int = SalaryCycle.DEFAULT_PAYDAY,
        now: ZonedDateTime = ZonedDateTime.now(),
    ) {
        val plan = planNextReminder(now, payday)
        val delay = Duration.between(Instant.now(), plan.at.toInstant()).coerceAtLeast(Duration.ofSeconds(15))
        val request = OneTimeWorkRequestBuilder<CycleReminderWorker>()
            .setInitialDelay(delay.toMillis(), TimeUnit.MILLISECONDS)
            .setInputData(
                workDataOf(
                    CycleReminderWorker.KEY_KIND to plan.kind.name,
                    CycleReminderWorker.KEY_PAYDAY to payday,
                ),
            )
            .build()
        WorkManager.getInstance(context).enqueueUniqueWork(
            WORK_NAME,
            ExistingWorkPolicy.REPLACE,
            request,
        )
    }
}
