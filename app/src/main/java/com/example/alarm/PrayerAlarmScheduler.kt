package com.example.alarm

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import com.example.data.AdhanAlarmSettings
import com.example.data.AdhanTimingMode
import com.example.data.AppLanguage
import com.example.data.AppPreferencesRepository
import com.example.data.CalculationMethod
import com.example.data.PrayerKey
import com.example.data.PrayerLocation
import com.example.data.PrayerTimesCalculator
import kotlinx.coroutines.flow.first
import java.util.Calendar
import java.util.TimeZone
import kotlin.math.roundToLong

/**
 * Zero-overhead prayer alarm scheduler using native Android AlarmManager.
 * No background services or polling loops run while idle; the OS wakes the receiver only at alarm time.
 */
object PrayerAlarmScheduler {

    private const val FIVE_MINUTES_MS = 5 * 60_000L
    private const val MIN_FUTURE_LEAD_MS = 10_000L

    fun scheduleAll(
        context: Context,
        location: PrayerLocation,
        method: CalculationMethod,
        settings: AdhanAlarmSettings,
        lang: AppLanguage,
    ) {
        val alarmManager = context.getSystemService(AlarmManager::class.java) ?: return
        cancelAll(context, alarmManager)

        if (!settings.enabled || settings.enabledPrayers.isEmpty()) return

        val nowMs = System.currentTimeMillis()
        val zonedNow = PrayerTimesCalculator.zonedNow(location.timezoneHours, nowMs)
        val today = PrayerTimesCalculator.compute(
            year = zonedNow.year,
            month = zonedNow.month,
            day = zonedNow.day,
            lat = location.latitude,
            lng = location.longitude,
            tzHours = location.timezoneHours,
            method = method,
        )
        val tomorrow = PrayerTimesCalculator.computeTomorrow(
            now = zonedNow,
            lat = location.latitude,
            lng = location.longitude,
            tzHours = location.timezoneHours,
            method = method,
        )

        val todayMidnightUtc = utcMidnightMillis(zonedNow.year, zonedNow.month, zonedNow.day)
        val tomorrowMidnightUtc = todayMidnightUtc + 86_400_000L
        val tzOffsetMs = (location.timezoneHours * 3_600_000.0).roundToLong()

        val canExact = Build.VERSION.SDK_INT < Build.VERSION_CODES.S || alarmManager.canScheduleExactAlarms()

        for (prayer in PrayerKey.FARD_PRAYERS) {
            if (prayer !in settings.enabledPrayers) continue

            val todayHour = today[prayer]
            val tomorrowHour = tomorrow[prayer]

            val shouldSchedulePre5 = settings.timingMode == AdhanTimingMode.BEFORE_5_MIN ||
                settings.timingMode == AdhanTimingMode.BOTH
            val shouldScheduleAtTime = settings.timingMode == AdhanTimingMode.AT_PRAYER_TIME ||
                settings.timingMode == AdhanTimingMode.BOTH

            if (shouldSchedulePre5) {
                val triggerMs = resolveNextTriggerMillis(
                    todayHour = todayHour,
                    tomorrowHour = tomorrowHour,
                    todayMidnightUtc = todayMidnightUtc,
                    tomorrowMidnightUtc = tomorrowMidnightUtc,
                    tzOffsetMs = tzOffsetMs,
                    leadBeforeMs = FIVE_MINUTES_MS,
                    nowMs = nowMs,
                )
                if (triggerMs != null) {
                    scheduleSlot(
                        context = context,
                        alarmManager = alarmManager,
                        canExact = canExact,
                        prayer = prayer,
                        isPreReminder = true,
                        shortReminderOnly = settings.timingMode == AdhanTimingMode.BOTH,
                        settings = settings,
                        lang = lang,
                        triggerAtMillis = triggerMs,
                    )
                }
            }

            if (shouldScheduleAtTime) {
                val triggerMs = resolveNextTriggerMillis(
                    todayHour = todayHour,
                    tomorrowHour = tomorrowHour,
                    todayMidnightUtc = todayMidnightUtc,
                    tomorrowMidnightUtc = tomorrowMidnightUtc,
                    tzOffsetMs = tzOffsetMs,
                    leadBeforeMs = 0L,
                    nowMs = nowMs,
                )
                if (triggerMs != null) {
                    scheduleSlot(
                        context = context,
                        alarmManager = alarmManager,
                        canExact = canExact,
                        prayer = prayer,
                        isPreReminder = false,
                        shortReminderOnly = false,
                        settings = settings,
                        lang = lang,
                        triggerAtMillis = triggerMs,
                    )
                }
            }
        }
    }

    suspend fun rescheduleFromStoredPrefs(context: Context) {
        val repo = AppPreferencesRepository(context.applicationContext)
        val stored = repo.stateFlow.first()
        val loc = if (stored.hasCustomLocation) {
            PrayerLocation(
                latitude = stored.latitude,
                longitude = stored.longitude,
                timezoneHours = PrayerTimesCalculator.deviceTimezoneHours(),
                isDefault = false,
                cityAr = stored.cityAr,
                cityEn = stored.cityEn,
            )
        } else {
            PrayerLocation.MAKKAH_DEFAULT
        }
        val method = CalculationMethod.fromId(stored.methodId)
            ?: if (loc.isDefault) CalculationMethod.UMM_AL_QURA else CalculationMethod.MWL

        scheduleAll(
            context = context.applicationContext,
            location = loc,
            method = method,
            settings = stored.adhanAlarmSettings,
            lang = stored.language,
        )
    }

    fun cancelAll(context: Context, alarmManager: AlarmManager? = context.getSystemService(AlarmManager::class.java)) {
        val am = alarmManager ?: return
        for (prayer in PrayerKey.FARD_PRAYERS) {
            cancelSlot(context, am, requestCodeFor(prayer, isPreReminder = true))
            cancelSlot(context, am, requestCodeFor(prayer, isPreReminder = false))
        }
    }

    private fun cancelSlot(context: Context, alarmManager: AlarmManager, reqCode: Int) {
        val intent = Intent(context, PrayerAlarmReceiver::class.java)
        val existing = PendingIntent.getBroadcast(
            context,
            reqCode,
            intent,
            PendingIntent.FLAG_NO_CREATE or PendingIntent.FLAG_IMMUTABLE,
        )
        if (existing != null) {
            alarmManager.cancel(existing)
            existing.cancel()
        }
    }

    private fun scheduleSlot(
        context: Context,
        alarmManager: AlarmManager,
        canExact: Boolean,
        prayer: PrayerKey,
        isPreReminder: Boolean,
        shortReminderOnly: Boolean,
        settings: AdhanAlarmSettings,
        lang: AppLanguage,
        triggerAtMillis: Long,
    ) {
        val intent = Intent(context, PrayerAlarmReceiver::class.java).apply {
            putExtra(AdhanPlaybackService.EXTRA_PRAYER_KEY, prayer.name)
            putExtra(AdhanPlaybackService.EXTRA_IS_PRE_REMINDER, isPreReminder)
            putExtra(AdhanPlaybackService.EXTRA_SHORT_REMINDER_ONLY, shortReminderOnly)
            putExtra(AdhanPlaybackService.EXTRA_SOUND_MODE, settings.soundMode.id)
            putExtra(AdhanPlaybackService.EXTRA_LANG, lang.code)
        }
        val pending = PendingIntent.getBroadcast(
            context,
            requestCodeFor(prayer, isPreReminder),
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )
        runCatching {
            if (canExact) {
                alarmManager.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAtMillis, pending)
            } else {
                alarmManager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAtMillis, pending)
            }
        }
    }

    private fun resolveNextTriggerMillis(
        todayHour: Double?,
        tomorrowHour: Double?,
        todayMidnightUtc: Long,
        tomorrowMidnightUtc: Long,
        tzOffsetMs: Long,
        leadBeforeMs: Long,
        nowMs: Long,
    ): Long? {
        if (todayHour != null && todayHour.isFinite()) {
            val todayTrigger = todayMidnightUtc + (todayHour * 3_600_000.0).roundToLong() - tzOffsetMs - leadBeforeMs
            if (todayTrigger > nowMs + MIN_FUTURE_LEAD_MS) {
                return todayTrigger
            }
        }
        if (tomorrowHour != null && tomorrowHour.isFinite()) {
            val tomorrowTrigger = tomorrowMidnightUtc + (tomorrowHour * 3_600_000.0).roundToLong() - tzOffsetMs - leadBeforeMs
            if (tomorrowTrigger > nowMs + MIN_FUTURE_LEAD_MS) {
                return tomorrowTrigger
            }
        }
        return null
    }

    private fun utcMidnightMillis(year: Int, month: Int, day: Int): Long {
        return Calendar.getInstance(TimeZone.getTimeZone("UTC")).apply {
            set(Calendar.YEAR, year)
            set(Calendar.MONTH, month - 1)
            set(Calendar.DAY_OF_MONTH, day)
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }.timeInMillis
    }

    private fun requestCodeFor(prayer: PrayerKey, isPreReminder: Boolean): Int =
        7100 + prayer.ordinal * 2 + if (isPreReminder) 1 else 0
}
