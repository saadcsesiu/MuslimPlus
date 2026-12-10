package com.example.notifications

import android.Manifest
import android.app.AlarmManager
import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.PowerManager
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.example.MainActivity
import com.example.R
import com.example.domain.prayer.AzanPrayer

object NotificationHelper {

    const val CHANNEL_AZAN = "muslim_plus_azan_channel"
    const val CHANNEL_FASTING = "muslim_plus_fasting_channel"
    const val NOTIFICATION_ID_AZAN = 3001
    const val NOTIFICATION_ID_FASTING = 4001

    fun ensureChannels(context: Context) {
        val manager = context.getSystemService(NotificationManager::class.java) ?: return

        val azanChannel = NotificationChannel(
            CHANNEL_AZAN,
            "আযান নোটিফিকেশন (Azan Alerts)",
            NotificationManager.IMPORTANCE_HIGH
        ).apply {
            description = "নামাজের ওয়াক্ত হলে আযান অডিও ও নোটিফিকেশন প্রদর্শন করে"
            // Sound is played by AzanPlaybackService using user's selected volume & MP3 file
            setSound(null, null)
            enableVibration(true)
            lockscreenVisibility = Notification.VISIBILITY_PUBLIC
        }

        val fastingChannel = NotificationChannel(
            CHANNEL_FASTING,
            "রোযার রিমাইন্ডার (Fasting Reminders)",
            NotificationManager.IMPORTANCE_HIGH
        ).apply {
            description = "আইয়ামে বীজ এবং সোম-বৃহস্পতিবারের নফল রোযার অগ্রিম রিমাইন্ডার"
            enableVibration(true)
            lockscreenVisibility = Notification.VISIBILITY_PUBLIC
        }

        manager.createNotificationChannel(azanChannel)
        manager.createNotificationChannel(fastingChannel)
    }

    fun buildAzanNotification(
        context: Context,
        prayer: AzanPrayer,
        locationLabel: String,
        ongoing: Boolean
    ): Notification {
        ensureChannels(context)
        val openAppIntent = PendingIntent.getActivity(
            context,
            10,
            Intent(context, MainActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            },
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val stopIntent = PendingIntent.getBroadcast(
            context,
            20,
            Intent(context, AzanAlarmReceiver::class.java).apply {
                action = AzanAlarmReceiver.ACTION_STOP_AZAN
            },
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val builder = NotificationCompat.Builder(context, CHANNEL_AZAN)
            .setSmallIcon(R.drawable.app_logo)
            .setContentTitle("🕌 ${prayer.nameBengali} নামাজের ওয়াক্ত হয়েছে (${prayer.nameEnglish})")
            .setContentText("অবস্থান: $locationLabel • আযান চলছে")
            .setStyle(
                NotificationCompat.BigTextStyle()
                    .bigText("অবস্থান: $locationLabel\n${prayer.nameBengali} (${prayer.nameEnglish}) নামাজের সময় শুরু হয়েছে।")
            )
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setCategory(NotificationCompat.CATEGORY_ALARM)
            .setVisibility(NotificationCompat.VISIBILITY_PUBLIC)
            .setContentIntent(openAppIntent)
            .setOngoing(ongoing)
            .setAutoCancel(!ongoing)

        if (ongoing) {
            builder.addAction(
                0,
                context.getString(R.string.cd_stop_azan),
                stopIntent
            )
        } else {
            builder.setContentText("অবস্থান: $locationLabel • ${prayer.nameBengali} ওয়াক্ত")
        }

        return builder.build()
    }

    fun showFastingNotification(
        context: Context,
        title: String,
        body: String
    ) {
        if (!hasNotificationPermission(context)) return
        ensureChannels(context)

        val openAppIntent = PendingIntent.getActivity(
            context,
            30,
            Intent(context, MainActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            },
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val notification = NotificationCompat.Builder(context, CHANNEL_FASTING)
            .setSmallIcon(R.drawable.app_logo)
            .setContentTitle(title)
            .setContentText(body)
            .setStyle(NotificationCompat.BigTextStyle().bigText(body))
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setCategory(NotificationCompat.CATEGORY_REMINDER)
            .setVisibility(NotificationCompat.VISIBILITY_PUBLIC)
            .setContentIntent(openAppIntent)
            .setAutoCancel(true)
            .build()

        runCatching {
            NotificationManagerCompat.from(context).notify(NOTIFICATION_ID_FASTING, notification)
        }
    }

    fun hasNotificationPermission(context: Context): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
        } else {
            NotificationManagerCompat.from(context).areNotificationsEnabled()
        }
    }

    fun canScheduleExactAlarms(context: Context): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            val alarmManager = context.getSystemService(AlarmManager::class.java)
            alarmManager?.canScheduleExactAlarms() == true
        } else {
            true
        }
    }

    fun isIgnoringBatteryOptimizations(context: Context): Boolean {
        val powerManager = context.getSystemService(PowerManager::class.java) ?: return true
        return powerManager.isIgnoringBatteryOptimizations(context.packageName)
    }

    fun hasLocationPermission(context: Context): Boolean {
        val coarse = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.ACCESS_COARSE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED
        val fine = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.ACCESS_FINE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED
        return coarse || fine
    }
}
