package com.example.notifications

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioFocusRequest
import android.media.AudioManager
import android.media.MediaPlayer
import android.net.Uri
import com.example.domain.prayer.AzanAudioMapper
import com.example.domain.prayer.AzanPrayer
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * Manages offline Azan playback preview in-app with per-player volume scaling
 * (never alters device system volume) and clean AudioFocus + MediaPlayer release.
 */
object AzanAudioController {

    private var mediaPlayer: MediaPlayer? = null
    private var audioManager: AudioManager? = null
    private var focusRequest: AudioFocusRequest? = null

    private val _playingPrayerFlow = MutableStateFlow<AzanPrayer?>(null)
    val playingPrayerFlow: StateFlow<AzanPrayer?> = _playingPrayerFlow.asStateFlow()

    @Synchronized
    fun playPreview(
        context: Context,
        prayer: AzanPrayer,
        volume: Float
    ) {
        stopPreview()
        val appContext = context.applicationContext
        val am = appContext.getSystemService(AudioManager::class.java)
        audioManager = am

        val attrs = AudioAttributes.Builder()
            .setUsage(AudioAttributes.USAGE_MEDIA)
            .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
            .build()

        val req = AudioFocusRequest.Builder(AudioManager.AUDIOFOCUS_GAIN_TRANSIENT_MAY_DUCK)
            .setAudioAttributes(attrs)
            .setOnAudioFocusChangeListener { change ->
                if (change == AudioManager.AUDIOFOCUS_LOSS ||
                    change == AudioManager.AUDIOFOCUS_LOSS_TRANSIENT
                ) {
                    stopPreview()
                }
            }
            .build()
        focusRequest = req
        am?.requestAudioFocus(req)

        val rawRes = AzanAudioMapper.rawResForPrayer(prayer)
        val clampedVolume = volume.coerceIn(0f, 1f)

        val player = MediaPlayer().apply {
            setAudioAttributes(attrs)
            setDataSource(
                appContext,
                Uri.parse("android.resource://${appContext.packageName}/$rawRes")
            )
            setVolume(clampedVolume, clampedVolume)
            setOnCompletionListener {
                stopPreview()
            }
            setOnErrorListener { _, _, _ ->
                stopPreview()
                true
            }
            prepare()
            start()
        }
        mediaPlayer = player
        _playingPrayerFlow.value = prayer
    }

    @Synchronized
    fun updateVolume(volume: Float) {
        val clamped = volume.coerceIn(0f, 1f)
        runCatching {
            mediaPlayer?.setVolume(clamped, clamped)
        }
    }

    @Synchronized
    fun stopPreview() {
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
        _playingPrayerFlow.value = null
    }
}
