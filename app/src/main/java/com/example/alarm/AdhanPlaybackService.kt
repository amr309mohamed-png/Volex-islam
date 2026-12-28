package com.example.alarm

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.content.pm.ServiceInfo
import android.media.AudioAttributes
import android.media.MediaPlayer
import android.media.Ringtone
import android.media.RingtoneManager
import android.os.Build
import android.os.Bundle
import android.os.IBinder
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import androidx.core.app.NotificationCompat
import androidx.core.content.ContextCompat
import com.example.MainActivity
import com.example.R
import com.example.data.AdhanPlaybackStatus
import com.example.data.AdhanSoundMode
import com.example.data.AppLanguage
import com.example.data.PrayerKey
import com.example.data.VolexStrings
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import java.util.Locale

/**
 * Lightweight, short-lived foreground service that plays the full Adhan
 * (Makkah Muezzin stream with automatic offline Arabic TTS fallback, or offline Arabic TTS directly)
 * and terminates itself immediately on completion or user stop.
 */
class AdhanPlaybackService : Service() {

    private val serviceScope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)

    private var mediaPlayer: MediaPlayer? = null
    private var textToSpeech: TextToSpeech? = null
    private var fallbackRingtone: Ringtone? = null
    private var helperJob: Job? = null
    private var currentPrayer: PrayerKey? = null
    private var isPreReminder: Boolean = false
    private var currentLang: AppLanguage = AppLanguage.AR

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        if (intent?.action == ACTION_STOP) {
            stopAndRelease()
            stopSelf()
            return START_NOT_STICKY
        }

        val prayerName = intent?.getStringExtra(EXTRA_PRAYER_KEY)
        val prayer = PrayerKey.entries.firstOrNull { it.name == prayerName }
        val preReminder = intent?.getBooleanExtra(EXTRA_IS_PRE_REMINDER, false) ?: false
        val shortOnly = intent?.getBooleanExtra(EXTRA_SHORT_REMINDER_ONLY, false) ?: false
        val soundMode = AdhanSoundMode.fromId(intent?.getStringExtra(EXTRA_SOUND_MODE))
        val lang = AppLanguage.fromCode(intent?.getStringExtra(EXTRA_LANG))

        stopAndRelease()

        currentPrayer = prayer
        isPreReminder = preReminder
        currentLang = lang

        ensureNotificationChannel()
        val notification = buildNotification(prayer, preReminder, lang)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            startForeground(
                NOTIFICATION_ID,
                notification,
                ServiceInfo.FOREGROUND_SERVICE_TYPE_MEDIA_PLAYBACK,
            )
        } else {
            startForeground(NOTIFICATION_ID, notification)
        }

        val phrases = when {
            shortOnly -> AdhanContent.shortPreReminderPhrases(prayer)
            preReminder -> listOf(AdhanContent.preReminderLeadInAr(prayer)) + AdhanContent.fullAdhanPhrases(prayer)
            else -> AdhanContent.fullAdhanPhrases(prayer)
        }

        _playbackStatus.value = AdhanPlaybackStatus(
            isPlaying = true,
            activePrayer = prayer,
            isPreReminder = preReminder,
            currentLineAr = phrases.firstOrNull().orEmpty(),
        )

        if (shortOnly || soundMode == AdhanSoundMode.OFFLINE_TTS) {
            playWithArabicTts(phrases)
        } else {
            playMuezzinStreamWithFallback(phrases)
        }

        return START_NOT_STICKY
    }

    private fun playMuezzinStreamWithFallback(fallbackPhrases: List<String>) {
        var fellBack = false

        fun triggerFallback() {
            if (fellBack) return
            fellBack = true
            helperJob?.cancel()
            releaseMediaPlayer()
            playWithArabicTts(fallbackPhrases)
        }

        try {
            val mp = MediaPlayer().apply {
                setAudioAttributes(
                    AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_ALARM)
                        .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                        .build(),
                )
                setDataSource(AdhanContent.MAKKAH_ADHAN_URL)
                setOnPreparedListener { player ->
                    if (fellBack) {
                        runCatching { player.release() }
                        return@setOnPreparedListener
                    }
                    helperJob?.cancel()
                    player.start()
                    // Rotate authentic Adhan lines gently while the Muezzin recites
                    helperJob = serviceScope.launch {
                        val displayLines = AdhanContent.fullAdhanPhrases(currentPrayer)
                        val totalMs = player.duration.takeIf { it > 10_000 } ?: 120_000
                        val stepMs = (totalMs / displayLines.size.coerceAtLeast(1)).toLong().coerceIn(3500L, 12_000L)
                        for (line in displayLines) {
                            if (!isActive) break
                            _playbackStatus.value = _playbackStatus.value.copy(currentLineAr = line)
                            delay(stepMs)
                        }
                    }
                }
                setOnCompletionListener {
                    stopAndRelease()
                    stopSelf()
                }
                setOnErrorListener { _, _, _ ->
                    triggerFallback()
                    true
                }
                prepareAsync()
            }
            mediaPlayer = mp

            // Fast 4.5-second prepare timeout so offline devices immediately hear the full Arabic TTS Adhan
            helperJob = serviceScope.launch {
                delay(4_500L)
                val stillPreparing = mediaPlayer?.let { !it.isPlaying } ?: true
                if (stillPreparing) {
                    triggerFallback()
                }
            }
        } catch (_: Exception) {
            triggerFallback()
        }
    }

    private fun playWithArabicTts(phrases: List<String>) {
        if (phrases.isEmpty()) {
            stopSelf()
            return
        }

        var ttsRef: TextToSpeech? = null
        ttsRef = TextToSpeech(applicationContext) { status ->
            val engine = ttsRef ?: return@TextToSpeech
            if (status != TextToSpeech.SUCCESS) {
                playAlarmToneFallback()
                return@TextToSpeech
            }

            val audioAttrs = AudioAttributes.Builder()
                .setUsage(AudioAttributes.USAGE_ALARM)
                .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
                .build()
            engine.setAudioAttributes(audioAttrs)
            engine.setSpeechRate(0.76f)
            engine.setPitch(0.92f)

            val langResult = engine.setLanguage(Locale.forLanguageTag("ar-SA")).let { primary ->
                if (primary == TextToSpeech.LANG_MISSING_DATA || primary == TextToSpeech.LANG_NOT_SUPPORTED) {
                    engine.setLanguage(Locale.forLanguageTag("ar"))
                } else {
                    primary
                }
            }

            if (langResult == TextToSpeech.LANG_MISSING_DATA || langResult == TextToSpeech.LANG_NOT_SUPPORTED) {
                playAlarmToneFallback()
                return@TextToSpeech
            }

            val lastUtteranceId = "adhan_${phrases.lastIndex}"
            engine.setOnUtteranceProgressListener(
                object : UtteranceProgressListener() {
                    override fun onStart(utteranceId: String?) {
                        val idx = utteranceId?.removePrefix("adhan_")?.toIntOrNull() ?: return
                        val line = phrases.getOrNull(idx) ?: return
                        _playbackStatus.value = _playbackStatus.value.copy(currentLineAr = line)
                    }

                    override fun onDone(utteranceId: String?) {
                        if (utteranceId == lastUtteranceId) {
                            serviceScope.launch {
                                stopAndRelease()
                                stopSelf()
                            }
                        }
                    }

                    @Deprecated("Deprecated in Java")
                    override fun onError(utteranceId: String?) {
                        if (utteranceId == lastUtteranceId) {
                            serviceScope.launch {
                                stopAndRelease()
                                stopSelf()
                            }
                        }
                    }

                    override fun onError(utteranceId: String?, errorCode: Int) {
                        if (utteranceId == lastUtteranceId) {
                            serviceScope.launch {
                                stopAndRelease()
                                stopSelf()
                            }
                        }
                    }
                },
            )

            val params = Bundle().apply {
                putFloat(TextToSpeech.Engine.KEY_PARAM_VOLUME, 1.0f)
            }
            phrases.forEachIndexed { index, phrase ->
                val queueMode = if (index == 0) TextToSpeech.QUEUE_FLUSH else TextToSpeech.QUEUE_ADD
                engine.speak(phrase, queueMode, params, "adhan_$index")
                if (index < phrases.lastIndex) {
                    engine.playSilentUtterance(550L, TextToSpeech.QUEUE_ADD, "pause_$index")
                }
            }
        }
        textToSpeech = ttsRef
    }

    private fun playAlarmToneFallback() {
        try {
            val uri = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_ALARM)
                ?: RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION)
            val ringtone = RingtoneManager.getRingtone(applicationContext, uri)
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                ringtone.audioAttributes = AudioAttributes.Builder()
                    .setUsage(AudioAttributes.USAGE_ALARM)
                    .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                    .build()
            }
            fallbackRingtone = ringtone
            ringtone.play()
            helperJob = serviceScope.launch {
                delay(8_000L)
                stopAndRelease()
                stopSelf()
            }
        } catch (_: Exception) {
            stopAndRelease()
            stopSelf()
        }
    }

    private fun ensureNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val manager = getSystemService(NotificationManager::class.java)
            if (manager.getNotificationChannel(CHANNEL_ID) == null) {
                val channel = NotificationChannel(
                    CHANNEL_ID,
                    getString(R.string.adhan_channel_name),
                    NotificationManager.IMPORTANCE_HIGH,
                ).apply {
                    description = getString(R.string.adhan_channel_desc)
                    setSound(null, null) // Service handles Adhan voice audio directly
                    enableVibration(true)
                    lockscreenVisibility = Notification.VISIBILITY_PUBLIC
                }
                manager.createNotificationChannel(channel)
            }
        }
    }

    private fun buildNotification(
        prayer: PrayerKey?,
        preReminder: Boolean,
        lang: AppLanguage,
    ): Notification {
        val openAppIntent = Intent(this, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val openAppPending = PendingIntent.getActivity(
            this,
            REQ_OPEN_APP,
            openAppIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )

        val stopIntent = Intent(this, AdhanPlaybackService::class.java).apply {
            action = ACTION_STOP
        }
        val stopPending = PendingIntent.getService(
            this,
            REQ_STOP_SERVICE,
            stopIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )

        return NotificationCompat.Builder(this, CHANNEL_ID)
            .setSmallIcon(R.mipmap.ic_launcher)
            .setContentTitle(AdhanContent.notificationTitle(prayer, preReminder, lang))
            .setContentText(AdhanContent.notificationBody(lang))
            .setStyle(NotificationCompat.BigTextStyle().bigText(AdhanContent.notificationBody(lang)))
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setCategory(NotificationCompat.CATEGORY_ALARM)
            .setVisibility(NotificationCompat.VISIBILITY_PUBLIC)
            .setOngoing(true)
            .setContentIntent(openAppPending)
            .addAction(0, VolexStrings.adhanStopButton(lang), stopPending)
            .build()
    }

    private fun releaseMediaPlayer() {
        mediaPlayer?.let { player ->
            runCatching {
                if (player.isPlaying) player.stop()
                player.release()
            }
        }
        mediaPlayer = null
    }

    private fun stopAndRelease() {
        helperJob?.cancel()
        helperJob = null
        releaseMediaPlayer()
        textToSpeech?.let { tts ->
            runCatching {
                tts.stop()
                tts.shutdown()
            }
        }
        textToSpeech = null
        fallbackRingtone?.let { r ->
            runCatching { if (r.isPlaying) r.stop() }
        }
        fallbackRingtone = null
        _playbackStatus.value = AdhanPlaybackStatus()
    }

    override fun onDestroy() {
        stopAndRelease()
        serviceScope.cancel()
        super.onDestroy()
    }

    companion object {
        private const val CHANNEL_ID = "volex_adhan_alarm_channel"
        private const val NOTIFICATION_ID = 4401
        private const val REQ_OPEN_APP = 4402
        private const val REQ_STOP_SERVICE = 4403

        const val ACTION_PLAY = "com.example.alarm.ACTION_PLAY_ADHAN"
        const val ACTION_STOP = "com.example.alarm.ACTION_STOP_ADHAN"
        const val EXTRA_PRAYER_KEY = "extra_prayer_key"
        const val EXTRA_IS_PRE_REMINDER = "extra_is_pre_reminder"
        const val EXTRA_SHORT_REMINDER_ONLY = "extra_short_reminder_only"
        const val EXTRA_SOUND_MODE = "extra_sound_mode"
        const val EXTRA_LANG = "extra_lang"

        private val _playbackStatus = MutableStateFlow(AdhanPlaybackStatus())
        val playbackStatus: StateFlow<AdhanPlaybackStatus> = _playbackStatus.asStateFlow()

        fun startAdhan(
            context: Context,
            prayer: PrayerKey?,
            isPreReminder: Boolean,
            shortReminderOnly: Boolean,
            soundMode: AdhanSoundMode,
            lang: AppLanguage,
        ) {
            val intent = Intent(context, AdhanPlaybackService::class.java).apply {
                action = ACTION_PLAY
                putExtra(EXTRA_PRAYER_KEY, prayer?.name)
                putExtra(EXTRA_IS_PRE_REMINDER, isPreReminder)
                putExtra(EXTRA_SHORT_REMINDER_ONLY, shortReminderOnly)
                putExtra(EXTRA_SOUND_MODE, soundMode.id)
                putExtra(EXTRA_LANG, lang.code)
            }
            ContextCompat.startForegroundService(context, intent)
        }

        fun stopAdhan(context: Context) {
            val intent = Intent(context, AdhanPlaybackService::class.java).apply {
                action = ACTION_STOP
            }
            runCatching { context.stopService(intent) }
            _playbackStatus.value = AdhanPlaybackStatus()
        }
    }
}
