package com.example.notifications

import android.app.Service
import android.content.Context
import android.content.Intent
import android.content.pm.ServiceInfo
import android.media.AudioAttributes
import android.media.AudioFocusRequest
import android.media.AudioManager
import android.media.MediaPlayer
import android.net.Uri
import android.os.Build
import android.os.IBinder
import androidx.core.app.NotificationManagerCompat
import com.example.domain.prayer.AzanAudioMapper
import com.example.domain.prayer.AzanPrayer

/**
 * On-demand foreground service started ONLY when a scheduled Azan triggers.
 * Ensures uninterrupted MP3 playback when the app is closed or screen is locked,
 * scales playback volume independently without changing system volume,
 * and stops itself immediately on completion or user Stop action.
 */
class AzanPlaybackService : Service() {

    private var mediaPlayer: MediaPlayer? = null
    private var audioManager: AudioManager? = null
    private var focusRequest: AudioFocusRequest? = null
    private var activePrayer: AzanPrayer = AzanPrayer.DHUHR
    private var activeLocationLabel: String = "Bangladesh"

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        if (intent?.action == ACTION_STOP) {
            stopPlaybackAndService(keepAlertNotification = false)
            return START_NOT_STICKY
        }

        val prayer = AzanPrayer.fromId(intent?.getStringExtra(EXTRA_PRAYER_ID)) ?: AzanPrayer.DHUHR
        val locationLabel = intent?.getStringExtra(EXTRA_LOCATION_LABEL) ?: "Bangladesh"
        val volume = (intent?.getFloatExtra(EXTRA_VOLUME, 0.85f) ?: 0.85f).coerceIn(0f, 1f)

        activePrayer = prayer
        activeLocationLabel = locationLabel

        // Stop any in-app preview before starting scheduled Azan
        AzanAudioController.stopPreview()

        val notification = NotificationHelper.buildAzanNotification(
            context = this,
            prayer = prayer,
            locationLabel = locationLabel,
            ongoing = true
        )

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            startForeground(
                NotificationHelper.NOTIFICATION_ID_AZAN,
                notification,
                ServiceInfo.FOREGROUND_SERVICE_TYPE_MEDIA_PLAYBACK
            )
        } else {
            startForeground(NotificationHelper.NOTIFICATION_ID_AZAN, notification)
        }

        startAudioPlayback(prayer, volume)
        return START_NOT_STICKY
    }

    private fun startAudioPlayback(prayer: AzanPrayer, volume: Float) {
        releasePlayerOnly()

        val am = getSystemService(AudioManager::class.java)
        audioManager = am

        val attrs = AudioAttributes.Builder()
            .setUsage(AudioAttributes.USAGE_ALARM)
            .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
            .build()

        val req = AudioFocusRequest.Builder(AudioManager.AUDIOFOCUS_GAIN_TRANSIENT_MAY_DUCK)
            .setAudioAttributes(attrs)
            .setOnAudioFocusChangeListener { change ->
                if (change == AudioManager.AUDIOFOCUS_LOSS) {
                    stopPlaybackAndService(keepAlertNotification = true)
                }
            }
            .build()
        focusRequest = req
        am?.requestAudioFocus(req)

        val rawRes = AzanAudioMapper.rawResForPrayer(prayer)
        runCatching {
            mediaPlayer = MediaPlayer().apply {
                setAudioAttributes(attrs)
                setDataSource(
                    applicationContext,
                    Uri.parse("android.resource://$packageName/$rawRes")
                )
                setVolume(volume, volume)
                setOnCompletionListener {
                    stopPlaybackAndService(keepAlertNotification = true)
                }
                setOnErrorListener { _, _, _ ->
                    stopPlaybackAndService(keepAlertNotification = true)
                    true
                }
                prepare()
                start()
            }
        }.onFailure {
            stopPlaybackAndService(keepAlertNotification = true)
        }
    }

    private fun releasePlayerOnly() {
        runCatching {
            mediaPlayer?.apply {
                if (isPlaying) stop()
                reset()
                release()
            }
        }
        mediaPlayer = null
        focusRequest?.let { req ->
            runCatching { audioManager?.abandonAudioFocusRequest(req) }
        }
        focusRequest = null
    }

    private fun stopPlaybackAndService(keepAlertNotification: Boolean) {
        releasePlayerOnly()
        if (keepAlertNotification && NotificationHelper.hasNotificationPermission(this)) {
            val completedNotification = NotificationHelper.buildAzanNotification(
                context = this,
                prayer = activePrayer,
                locationLabel = activeLocationLabel,
                ongoing = false
            )
            stopForeground(STOP_FOREGROUND_DETACH)
            runCatching {
                NotificationManagerCompat.from(this)
                    .notify(NotificationHelper.NOTIFICATION_ID_AZAN, completedNotification)
            }
        } else {
            stopForeground(STOP_FOREGROUND_REMOVE)
        }
        stopSelf()
    }

    override fun onDestroy() {
        releasePlayerOnly()
        super.onDestroy()
    }

    companion object {
        const val ACTION_PLAY = "com.example.action.PLAY_AZAN"
        const val ACTION_STOP = "com.example.action.STOP_AZAN_SERVICE"
        const val EXTRA_PRAYER_ID = "extra_prayer_id"
        const val EXTRA_LOCATION_LABEL = "extra_location_label"
        const val EXTRA_VOLUME = "extra_volume"

        fun startPlayback(
            context: Context,
            prayer: AzanPrayer,
            locationLabel: String,
            volume: Float
        ) {
            val intent = Intent(context, AzanPlaybackService::class.java).apply {
                action = ACTION_PLAY
                putExtra(EXTRA_PRAYER_ID, prayer.id)
                putExtra(EXTRA_LOCATION_LABEL, locationLabel)
                putExtra(EXTRA_VOLUME, volume)
            }
            context.startForegroundService(intent)
        }

        fun stopPlayback(context: Context) {
            context.stopService(Intent(context, AzanPlaybackService::class.java))
        }
    }
}
