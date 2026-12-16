package com.example.notifications

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import com.example.data.local.PreferencesRepository
import com.example.data.local.UserPreferences
import java.time.LocalTime
import java.time.ZoneId
import java.time.ZonedDateTime
import java.util.concurrent.TimeUnit
import kotlinx.coroutines.flow.first

enum class DailyContentSlot(
    val id: String,
    val isQuran: Boolean,
    val triggerTime: LocalTime,
    val requestCode: Int
) {
    HADIS_MORNING(
        id = "hadis_morning",
        isQuran = false,
        triggerTime = LocalTime.of(10, 30),
        requestCode = 2101
    ),
    HADIS_AFTERNOON(
        id = "hadis_afternoon",
        isQuran = false,
        triggerTime = LocalTime.of(14, 0),
        requestCode = 2102
    ),
    QURAN_EVENING(
        id = "quran_evening",
        isQuran = true,
        triggerTime = LocalTime.of(19, 0),
        requestCode = 2103
    ),
    QURAN_NIGHT(
        id = "quran_night",
        isQuran = true,
        triggerTime = LocalTime.of(22, 30),
        requestCode = 2104
    );

    companion object {
        fun fromId(id: String?): DailyContentSlot? = entries.firstOrNull { it.id == id }
    }
}

object DailyContentAlarmScheduler {

    private const val WORK_DAILY_CONTENT_MAINTENANCE = "muslim_plus_daily_content_maintenance"

    suspend fun rescheduleAllFromStorage(
        context: Context,
        now: ZonedDateTime = ZonedDateTime.now(ZoneId.systemDefault())
    ) {
        val prefs = PreferencesRepository(context.applicationContext).userPreferencesFlow.first()
        rescheduleAll(context.applicationContext, prefs, now)
    }

    fun rescheduleAll(
        context: Context,
        prefs: UserPreferences,
        now: ZonedDateTime = ZonedDateTime.now(ZoneId.systemDefault())
    ) {
        val appContext = context.applicationContext
        val alarmManager = appContext.getSystemService(AlarmManager::class.java) ?: return
        val localNow = now.withZoneSameInstant(now.zone)

        DailyContentSlot.entries.forEach { slot ->
            val enabled = if (slot.isQuran) {
                prefs.quranNotificationsEnabled
            } else {
                prefs.hadisNotificationsEnabled
            }
            if (enabled) {
                val triggerAt = nextOccurrence(slot.triggerTime, localNow)
                val action = if (slot.isQuran) {
                    AzanAlarmReceiver.ACTION_DAILY_QURAN
                } else {
                    AzanAlarmReceiver.ACTION_DAILY_HADIS
                }
                val intent = Intent(appContext, AzanAlarmReceiver::class.java).apply {
                    this.action = action
                    putExtra(AzanAlarmReceiver.EXTRA_DAILY_SLOT_ID, slot.id)
                }
                val pi = PendingIntent.getBroadcast(
                    appContext,
                    slot.requestCode,
                    intent,
                    PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
                )
                scheduleAlarmCompat(appContext, alarmManager, triggerAt.toInstant().toEpochMilli(), pi)
            } else {
                cancelSlotAlarm(appContext, alarmManager, slot)
            }
        }

        syncDailyMaintenanceWorker(
            appContext,
            prefs.quranNotificationsEnabled || prefs.hadisNotificationsEnabled
        )
    }

    fun nextOccurrence(triggerTime: LocalTime, now: ZonedDateTime): ZonedDateTime {
        val todayCandidate = now.toLocalDate().atTime(triggerTime).atZone(now.zone)
        return if (todayCandidate.isAfter(now)) {
            todayCandidate
        } else {
            now.toLocalDate().plusDays(1).atTime(triggerTime).atZone(now.zone)
        }
    }

    private fun scheduleAlarmCompat(
        context: Context,
        alarmManager: AlarmManager,
        triggerAtMillis: Long,
        pendingIntent: PendingIntent
    ) {
        runCatching {
            if (NotificationHelper.canScheduleExactAlarms(context)) {
                alarmManager.setExactAndAllowWhileIdle(
                    AlarmManager.RTC_WAKEUP,
                    triggerAtMillis,
                    pendingIntent
                )
            } else {
                alarmManager.setAndAllowWhileIdle(
                    AlarmManager.RTC_WAKEUP,
                    triggerAtMillis,
                    pendingIntent
                )
            }
        }
    }

    private fun cancelSlotAlarm(
        context: Context,
        alarmManager: AlarmManager,
        slot: DailyContentSlot
    ) {
        val action = if (slot.isQuran) {
            AzanAlarmReceiver.ACTION_DAILY_QURAN
        } else {
            AzanAlarmReceiver.ACTION_DAILY_HADIS
        }
        val intent = Intent(context, AzanAlarmReceiver::class.java).apply {
            this.action = action
        }
        val pi = PendingIntent.getBroadcast(
            context,
            slot.requestCode,
            intent,
            PendingIntent.FLAG_NO_CREATE or PendingIntent.FLAG_IMMUTABLE
        )
        if (pi != null) {
            alarmManager.cancel(pi)
            pi.cancel()
        }
    }

    private fun syncDailyMaintenanceWorker(context: Context, enabled: Boolean) {
        runCatching {
            val wm = WorkManager.getInstance(context)
            if (enabled) {
                val request = PeriodicWorkRequestBuilder<ReminderMaintenanceWorker>(
                    24, TimeUnit.HOURS
                ).build()
                wm.enqueueUniquePeriodicWork(
                    WORK_DAILY_CONTENT_MAINTENANCE,
                    ExistingPeriodicWorkPolicy.KEEP,
                    request
                )
            } else {
                wm.cancelUniqueWork(WORK_DAILY_CONTENT_MAINTENANCE)
            }
        }
    }
}
