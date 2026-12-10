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
import com.example.domain.fasting.FastingReminderEngine
import com.example.domain.prayer.AzanPrayer
import com.example.domain.prayer.LocationPrayerCalculator
import java.time.ZonedDateTime
import java.util.concurrent.TimeUnit
import kotlinx.coroutines.flow.first

object PrayerAlarmScheduler {

    private const val FASTING_REQUEST_CODE = 2001
    private const val WORK_MAINTENANCE_NAME = "muslim_plus_alarm_maintenance"

    suspend fun rescheduleAllFromStorage(context: Context) {
        val prefs = PreferencesRepository(context.applicationContext).userPreferencesFlow.first()
        rescheduleAll(context.applicationContext, prefs)
    }

    fun rescheduleAll(
        context: Context,
        prefs: UserPreferences,
        now: ZonedDateTime = ZonedDateTime.now()
    ) {
        val appContext = context.applicationContext
        val alarmManager = appContext.getSystemService(AlarmManager::class.java) ?: return
        val location = LocationPrayerCalculator.resolveEffectiveLocation(prefs)

        // 1. Azan Alarms (each prayer independent + master switch)
        if (prefs.masterAzanEnabled) {
            val nextOccurrences = LocationPrayerCalculator.nextPrayerOccurrences(
                now = now,
                location = location,
                method = prefs.calculationMethod,
                asrMethod = prefs.asrJuristicMethod
            )
            AzanPrayer.entries.forEach { prayer ->
                val targetTime = nextOccurrences[prayer]
                if (prefs.isAzanEnabledFor(prayer) && targetTime != null) {
                    val occurrenceKey = "${targetTime.toLocalDate()}_${prayer.id}"
                    val intent = Intent(appContext, AzanAlarmReceiver::class.java).apply {
                        action = AzanAlarmReceiver.ACTION_AZAN_ALARM
                        putExtra(AzanAlarmReceiver.EXTRA_PRAYER_ID, prayer.id)
                        putExtra(AzanAlarmReceiver.EXTRA_OCCURRENCE_KEY, occurrenceKey)
                    }
                    val pi = PendingIntent.getBroadcast(
                        appContext,
                        prayer.requestCode,
                        intent,
                        PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
                    )
                    scheduleAlarmCompat(appContext, alarmManager, targetTime.toInstant().toEpochMilli(), pi)
                } else {
                    cancelPrayerAlarm(appContext, alarmManager, prayer)
                }
            }
        } else {
            AzanPrayer.entries.forEach { prayer ->
                cancelPrayerAlarm(appContext, alarmManager, prayer)
            }
        }

        // 2. Fasting Reminder Alarm (Ayyam al-Beed + Monday/Thursday)
        val scheduledFasting = if (prefs.fastingRemindersEnabled) {
            FastingReminderEngine.nextReminderTrigger(
                now = now,
                location = location,
                method = prefs.calculationMethod,
                asrMethod = prefs.asrJuristicMethod,
                hijriAdjustmentDays = prefs.hijriAdjustmentDays,
                includeAyyamAlBeed = prefs.ayyamAlBeedEnabled,
                includeMondayThursday = prefs.mondayThursdayFastingEnabled,
                timing = prefs.fastingReminderTiming,
                eveningHour = prefs.fastingReminderEveningHour,
                eveningMinute = prefs.fastingReminderEveningMinute,
                beforeSuhoorMinutes = prefs.fastingReminderBeforeSuhoorMinutes
            )
        } else {
            null
        }

        if (scheduledFasting != null) {
            val intent = Intent(appContext, AzanAlarmReceiver::class.java).apply {
                action = AzanAlarmReceiver.ACTION_FASTING_ALARM
                putExtra(AzanAlarmReceiver.EXTRA_FASTING_DATE, scheduledFasting.fastDay.fastDate.toString())
                putExtra(AzanAlarmReceiver.EXTRA_FASTING_KEY, scheduledFasting.fastDay.uniqueKey())
            }
            val pi = PendingIntent.getBroadcast(
                appContext,
                FASTING_REQUEST_CODE,
                intent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            scheduleAlarmCompat(
                appContext,
                alarmManager,
                scheduledFasting.triggerAt.toInstant().toEpochMilli(),
                pi
            )
        } else {
            cancelFastingAlarm(appContext, alarmManager)
        }

        // 3. Lightweight WorkManager maintenance only while reminders are enabled
        syncMaintenanceWorker(appContext, prefs.masterAzanEnabled || prefs.fastingRemindersEnabled)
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

    private fun cancelPrayerAlarm(
        context: Context,
        alarmManager: AlarmManager,
        prayer: AzanPrayer
    ) {
        val intent = Intent(context, AzanAlarmReceiver::class.java).apply {
            action = AzanAlarmReceiver.ACTION_AZAN_ALARM
        }
        val pi = PendingIntent.getBroadcast(
            context,
            prayer.requestCode,
            intent,
            PendingIntent.FLAG_NO_CREATE or PendingIntent.FLAG_IMMUTABLE
        )
        if (pi != null) {
            alarmManager.cancel(pi)
            pi.cancel()
        }
    }

    private fun cancelFastingAlarm(
        context: Context,
        alarmManager: AlarmManager
    ) {
        val intent = Intent(context, AzanAlarmReceiver::class.java).apply {
            action = AzanAlarmReceiver.ACTION_FASTING_ALARM
        }
        val pi = PendingIntent.getBroadcast(
            context,
            FASTING_REQUEST_CODE,
            intent,
            PendingIntent.FLAG_NO_CREATE or PendingIntent.FLAG_IMMUTABLE
        )
        if (pi != null) {
            alarmManager.cancel(pi)
            pi.cancel()
        }
    }

    private fun syncMaintenanceWorker(context: Context, enabled: Boolean) {
        runCatching {
            val wm = WorkManager.getInstance(context)
            if (enabled) {
                val request = PeriodicWorkRequestBuilder<ReminderMaintenanceWorker>(
                    24, TimeUnit.HOURS
                ).build()
                wm.enqueueUniquePeriodicWork(
                    WORK_MAINTENANCE_NAME,
                    ExistingPeriodicWorkPolicy.KEEP,
                    request
                )
            } else {
                wm.cancelUniqueWork(WORK_MAINTENANCE_NAME)
            }
        }
    }
}
