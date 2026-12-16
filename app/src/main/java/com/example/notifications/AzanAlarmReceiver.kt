package com.example.notifications

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import androidx.core.app.NotificationManagerCompat
import com.example.data.local.IslamicContentRepository
import com.example.data.local.PreferencesRepository
import com.example.domain.fasting.FastingReminderEngine
import com.example.domain.prayer.AzanPrayer
import com.example.domain.prayer.LocationPrayerCalculator
import java.time.LocalDate
import java.time.ZoneId
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

class AzanAlarmReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent?) {
        val action = intent?.action ?: return
        val appContext = context.applicationContext

        if (action == ACTION_STOP_AZAN) {
            AzanPlaybackService.stopPlayback(appContext)
            AzanAudioController.stopPreview()
            return
        }

        val pendingResult: PendingResult? = goAsync()
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val repo = PreferencesRepository(appContext)
                val prefs = repo.userPreferencesFlow.first()

                when (action) {
                    ACTION_AZAN_ALARM -> {
                        val prayer = AzanPrayer.fromId(intent.getStringExtra(EXTRA_PRAYER_ID))
                        val occurrenceKey = intent.getStringExtra(EXTRA_OCCURRENCE_KEY)
                        if (prayer != null &&
                            occurrenceKey != null &&
                            prefs.isAzanEnabledFor(prayer) &&
                            repo.markPrayerTriggeredIfNew(occurrenceKey)
                        ) {
                            val location = LocationPrayerCalculator.resolveEffectiveLocation(prefs)
                            runCatching {
                                AzanPlaybackService.startPlayback(
                                    context = appContext,
                                    prayer = prayer,
                                    locationLabel = location.labelBengali,
                                    volume = prefs.azanVolume
                                )
                            }.onFailure {
                                if (NotificationHelper.hasNotificationPermission(appContext)) {
                                    val notification = NotificationHelper.buildAzanNotification(
                                        context = appContext,
                                        prayer = prayer,
                                        locationLabel = location.labelBengali,
                                        ongoing = false
                                    )
                                    runCatching {
                                        NotificationManagerCompat.from(appContext)
                                            .notify(NotificationHelper.NOTIFICATION_ID_AZAN, notification)
                                    }
                                }
                            }
                        }
                        PrayerAlarmScheduler.rescheduleAll(appContext, prefs)
                    }

                    ACTION_FASTING_ALARM -> {
                        val dateStr = intent.getStringExtra(EXTRA_FASTING_DATE)
                        val fastingKey = intent.getStringExtra(EXTRA_FASTING_KEY)
                        val fastDate = runCatching { LocalDate.parse(dateStr) }.getOrNull()
                        if (fastDate != null &&
                            fastingKey != null &&
                            prefs.fastingRemindersEnabled &&
                            repo.markFastingTriggeredIfNew(fastingKey)
                        ) {
                            val fastDay = FastingReminderEngine.evaluateFastingDay(
                                date = fastDate,
                                hijriAdjustmentDays = prefs.hijriAdjustmentDays,
                                includeAyyamAlBeed = prefs.ayyamAlBeedEnabled,
                                includeMondayThursday = prefs.mondayThursdayFastingEnabled
                            )
                            if (fastDay != null) {
                                NotificationHelper.showFastingNotification(
                                    context = appContext,
                                    title = FastingReminderEngine.buildNotificationTitle(fastDay),
                                    body = FastingReminderEngine.buildNotificationBody(fastDay)
                                )
                            }
                        }
                        PrayerAlarmScheduler.rescheduleAll(appContext, prefs)
                    }

                    ACTION_DAILY_QURAN -> {
                        val slot = DailyContentSlot.fromId(intent.getStringExtra(EXTRA_DAILY_SLOT_ID))
                        val today = LocalDate.now(ZoneId.systemDefault()).toString()
                        val slotKey = "${today}_${slot?.id ?: "quran"}"
                        if (prefs.quranNotificationsEnabled &&
                            repo.markDailySlotTriggeredIfNew(slotKey, today)
                        ) {
                            val contentRepo = IslamicContentRepository(appContext)
                            val entries = contentRepo.getQuranEntries()
                            val chosenId = repo.pickNextRandomIdForToday(
                                isQuran = true,
                                todayDateString = today,
                                allIds = entries.map { it.id }
                            )
                            val chosen = entries.firstOrNull { it.id == chosenId }
                            if (chosen != null) {
                                val offset = if (slot == DailyContentSlot.QURAN_NIGHT) 1 else 0
                                NotificationHelper.showDailyQuranNotification(appContext, chosen, offset)
                            }
                        }
                        DailyContentAlarmScheduler.rescheduleAll(appContext, prefs)
                    }

                    ACTION_DAILY_HADIS -> {
                        val slot = DailyContentSlot.fromId(intent.getStringExtra(EXTRA_DAILY_SLOT_ID))
                        val today = LocalDate.now(ZoneId.systemDefault()).toString()
                        val slotKey = "${today}_${slot?.id ?: "hadis"}"
                        if (prefs.hadisNotificationsEnabled &&
                            repo.markDailySlotTriggeredIfNew(slotKey, today)
                        ) {
                            val contentRepo = IslamicContentRepository(appContext)
                            val entries = contentRepo.getHadisEntries()
                            val chosenId = repo.pickNextRandomIdForToday(
                                isQuran = false,
                                todayDateString = today,
                                allIds = entries.map { it.id }
                            )
                            val chosen = entries.firstOrNull { it.id == chosenId }
                            if (chosen != null) {
                                val offset = if (slot == DailyContentSlot.HADIS_AFTERNOON) 1 else 0
                                NotificationHelper.showDailyHadisNotification(appContext, chosen, offset)
                            }
                        }
                        DailyContentAlarmScheduler.rescheduleAll(appContext, prefs)
                    }
                }
            } finally {
                pendingResult?.finish()
            }
        }
    }

    companion object {
        const val ACTION_AZAN_ALARM = "com.example.action.AZAN_ALARM"
        const val ACTION_FASTING_ALARM = "com.example.action.FASTING_ALARM"
        const val ACTION_STOP_AZAN = "com.example.action.STOP_AZAN"
        const val ACTION_DAILY_QURAN = "com.example.action.DAILY_QURAN"
        const val ACTION_DAILY_HADIS = "com.example.action.DAILY_HADIS"

        const val EXTRA_PRAYER_ID = "extra_prayer_id"
        const val EXTRA_OCCURRENCE_KEY = "extra_occurrence_key"
        const val EXTRA_FASTING_DATE = "extra_fasting_date"
        const val EXTRA_FASTING_KEY = "extra_fasting_key"
        const val EXTRA_DAILY_SLOT_ID = "extra_daily_slot_id"
    }
}
