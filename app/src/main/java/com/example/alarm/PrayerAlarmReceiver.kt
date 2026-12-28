package com.example.alarm

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.example.data.AdhanSoundMode
import com.example.data.AppLanguage
import com.example.data.PrayerKey
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

/**
 * Fires when AlarmManager triggers a scheduled prayer alarm, starts the short-lived Adhan service,
 * and schedules tomorrow's next occurrence.
 */
class PrayerAlarmReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        val prayerName = intent.getStringExtra(AdhanPlaybackService.EXTRA_PRAYER_KEY)
        val prayer = PrayerKey.entries.firstOrNull { it.name == prayerName }
        val isPreReminder = intent.getBooleanExtra(AdhanPlaybackService.EXTRA_IS_PRE_REMINDER, false)
        val shortOnly = intent.getBooleanExtra(AdhanPlaybackService.EXTRA_SHORT_REMINDER_ONLY, false)
        val soundMode = AdhanSoundMode.fromId(intent.getStringExtra(AdhanPlaybackService.EXTRA_SOUND_MODE))
        val lang = AppLanguage.fromCode(intent.getStringExtra(AdhanPlaybackService.EXTRA_LANG))

        AdhanPlaybackService.startAdhan(
            context = context.applicationContext,
            prayer = prayer,
            isPreReminder = isPreReminder,
            shortReminderOnly = shortOnly,
            soundMode = soundMode,
            lang = lang,
        )

        val pendingResult = goAsync()
        CoroutineScope(Dispatchers.IO).launch {
            try {
                PrayerAlarmScheduler.rescheduleFromStoredPrefs(context.applicationContext)
            } finally {
                pendingResult.finish()
            }
        }
    }
}

/**
 * Restores prayer alarms after device reboot or system time/timezone changes.
 */
class PrayerBootReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        val action = intent.action ?: return
        if (action != Intent.ACTION_BOOT_COMPLETED &&
            action != Intent.ACTION_TIME_CHANGED &&
            action != Intent.ACTION_TIMEZONE_CHANGED
        ) {
            return
        }
        val pendingResult = goAsync()
        CoroutineScope(Dispatchers.IO).launch {
            try {
                PrayerAlarmScheduler.rescheduleFromStoredPrefs(context.applicationContext)
            } finally {
                pendingResult.finish()
            }
        }
    }
}
