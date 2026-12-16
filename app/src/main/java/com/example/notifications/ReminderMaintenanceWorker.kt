package com.example.notifications

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters

/**
 * Lightweight 24-hour maintenance worker to ensure upcoming Azan and Fasting alarms
 * remain scheduled after OS restarts or Doze/App Standby windows without polling.
 */
class ReminderMaintenanceWorker(
    appContext: Context,
    params: WorkerParameters
) : CoroutineWorker(appContext, params) {

    override suspend fun doWork(): Result {
        return runCatching {
            PrayerAlarmScheduler.rescheduleAllFromStorage(applicationContext)
            DailyContentAlarmScheduler.rescheduleAllFromStorage(applicationContext)
            Result.success()
        }.getOrElse {
            Result.retry()
        }
    }
}
