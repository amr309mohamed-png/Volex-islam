package com.example.data

import java.util.Calendar
import java.util.Locale
import java.util.TimeZone
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.acos
import kotlin.math.asin
import kotlin.math.atan
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.floor
import kotlin.math.roundToLong
import kotlin.math.sin
import kotlin.math.tan

/**
 * Astronomical prayer time calculator (PrayTimes.org algorithm) supporting 5 calculation methods,
 * two-pass solar refinement, and high-latitude angle-based night fallback.
 */
object PrayerTimesCalculator {

    private fun dtr(deg: Double): Double = deg * PI / 180.0
    private fun rtd(rad: Double): Double = rad * 180.0 / PI
    private fun dSin(deg: Double): Double = sin(dtr(deg))
    private fun dCos(deg: Double): Double = cos(dtr(deg))
    private fun dTan(deg: Double): Double = tan(dtr(deg))
    private fun dAsin(x: Double): Double = rtd(asin(x))
    private fun dAcos(x: Double): Double = rtd(acos(x))
    private fun dAtan2(y: Double, x: Double): Double = rtd(atan2(y, x))
    private fun dAcot(x: Double): Double = rtd(atan(1.0 / x))
    private fun fix(a: Double, b: Double): Double {
        val v = a - b * floor(a / b)
        return if (v < 0.0) v + b else v
    }

    private fun julianDay(year: Int, month: Int, day: Int): Double {
        var y = year
        var m = month
        if (m <= 2) {
            y -= 1
            m += 12
        }
        val a = floor(y / 100.0)
        val b = 2.0 - a + floor(a / 4.0)
        return floor(365.25 * (y + 4716)) + floor(30.6001 * (m + 1)) + day + b - 1524.5
    }

    private data class SunPosition(val decl: Double, val eqt: Double)

    private fun sunPosition(jd: Double): SunPosition {
        val d = jd - 2451545.0
        val g = fix(357.529 + 0.98560028 * d, 360.0)
        val q = fix(280.459 + 0.98564736 * d, 360.0)
        val l = fix(q + 1.915 * dSin(g) + 0.020 * dSin(2.0 * g), 360.0)
        val e = 23.439 - 0.00000036 * d
        val ra = dAtan2(dCos(e) * dSin(l), dCos(l)) / 15.0
        return SunPosition(
            decl = dAsin(dSin(e) * dSin(l)),
            eqt = q / 15.0 - fix(ra, 24.0),
        )
    }

    data class ZonedDateTime(
        val year: Int,
        val month: Int,
        val day: Int,
        val decimalHour: Double,
    )

    fun zonedNow(tzHours: Double, nowMillis: Long = System.currentTimeMillis()): ZonedDateTime {
        val shiftedMillis = nowMillis + (tzHours * 3_600_000.0).roundToLong()
        val cal = Calendar.getInstance(TimeZone.getTimeZone("UTC")).apply {
            timeInMillis = shiftedMillis
        }
        val h = cal.get(Calendar.HOUR_OF_DAY) +
            cal.get(Calendar.MINUTE) / 60.0 +
            cal.get(Calendar.SECOND) / 3600.0
        return ZonedDateTime(
            year = cal.get(Calendar.YEAR),
            month = cal.get(Calendar.MONTH) + 1,
            day = cal.get(Calendar.DAY_OF_MONTH),
            decimalHour = h,
        )
    }

    fun deviceTimezoneHours(): Double =
        TimeZone.getDefault().getOffset(System.currentTimeMillis()) / 3_600_000.0

    fun compute(
        year: Int,
        month: Int,
        day: Int,
        lat: Double,
        lng: Double,
        tzHours: Double,
        method: CalculationMethod,
    ): Map<PrayerKey, Double> {
        val jDate = julianDay(year, month, day) - lng / (15.0 * 24.0)

        fun midDay(t: Double): Double = fix(12.0 - sunPosition(jDate + t).eqt, 24.0)

        fun angleTime(angle: Double, t: Double, ccw: Boolean): Double {
            val decl = sunPosition(jDate + t).decl
            val v = (-dSin(angle) - dSin(decl) * dSin(lat)) / (dCos(decl) * dCos(lat))
            if (v < -1.0 || v > 1.0) return Double.NaN
            val delta = dAcos(v) / 15.0
            return midDay(t) + if (ccw) -delta else delta
        }

        fun asrTime(factor: Double, t: Double): Double {
            val decl = sunPosition(jDate + t).decl
            val angle = -dAcot(factor + dTan(abs(lat - decl)))
            return angleTime(angle, t, ccw = false)
        }

        var fajr = 5.0
        var sunrise = 6.0
        var dhuhr = 12.0
        var asr = 13.0
        var maghrib = 18.0
        var isha = 18.0

        repeat(2) {
            val pFajr = (if (fajr.isNaN()) 12.0 else fajr) / 24.0
            val pSunrise = (if (sunrise.isNaN()) 12.0 else sunrise) / 24.0
            val pDhuhr = (if (dhuhr.isNaN()) 12.0 else dhuhr) / 24.0
            val pAsr = (if (asr.isNaN()) 12.0 else asr) / 24.0
            val pMaghrib = (if (maghrib.isNaN()) 12.0 else maghrib) / 24.0
            val pIsha = (if (isha.isNaN()) 12.0 else isha) / 24.0

            fajr = angleTime(method.fajrAngle, pFajr, ccw = true)
            sunrise = angleTime(0.833, pSunrise, ccw = true)
            dhuhr = midDay(pDhuhr)
            asr = asrTime(1.0, pAsr)
            maghrib = angleTime(0.833, pMaghrib, ccw = false)
            isha = if (method.ishaMinutesAfterMaghrib != null) {
                maghrib + method.ishaMinutesAfterMaghrib / 60.0
            } else {
                angleTime(method.ishaAngle ?: 17.0, pIsha, ccw = false)
            }
        }

        val night = fix(sunrise - maghrib, 24.0)
        if (fajr.isNaN()) fajr = sunrise - (method.fajrAngle / 60.0) * night
        if (isha.isNaN()) isha = maghrib + ((method.ishaAngle ?: 18.0) / 60.0) * night

        val offset = tzHours - lng / 15.0
        return mapOf(
            PrayerKey.FAJR to (fajr + offset),
            PrayerKey.SUNRISE to (sunrise + offset),
            PrayerKey.DHUHR to (dhuhr + offset),
            PrayerKey.ASR to (asr + offset),
            PrayerKey.MAGHRIB to (maghrib + offset),
            PrayerKey.ISHA to (isha + offset),
        )
    }

    fun computeTomorrow(
        now: ZonedDateTime,
        lat: Double,
        lng: Double,
        tzHours: Double,
        method: CalculationMethod,
    ): Map<PrayerKey, Double> {
        val cal = Calendar.getInstance(TimeZone.getTimeZone("UTC")).apply {
            set(now.year, now.month - 1, now.day, 12, 0, 0)
            add(Calendar.DAY_OF_MONTH, 1)
        }
        return compute(
            year = cal.get(Calendar.YEAR),
            month = cal.get(Calendar.MONTH) + 1,
            day = cal.get(Calendar.DAY_OF_MONTH),
            lat = lat,
            lng = lng,
            tzHours = tzHours,
            method = method,
        )
    }

    fun computeNextPrayer(
        nowHour: Double,
        today: Map<PrayerKey, Double>,
        tomorrow: Map<PrayerKey, Double>,
    ): NextPrayerInfo {
        val fardKeys = PrayerKey.entries.filter { it.isFard }
        for (i in fardKeys.indices) {
            val k = fardKeys[i]
            val target = today[k] ?: continue
            if (target > nowHour) {
                val prev = if (i == 0) (today[PrayerKey.ISHA] ?: 19.0) - 24.0 else (today[fardKeys[i - 1]] ?: 0.0)
                val secs = ((target - nowHour) * 3600.0).roundToLong().coerceAtLeast(0L)
                val span = (target - prev).coerceAtLeast(0.01)
                val progress = ((nowHour - prev) / span).toFloat().coerceIn(0f, 1f)
                return NextPrayerInfo(
                    key = k,
                    targetHour = target,
                    previousHour = prev,
                    isTomorrow = false,
                    remainingSeconds = secs,
                    progressFraction = progress,
                )
            }
        }
        val tomorrowFajr = (tomorrow[PrayerKey.FAJR] ?: 5.0) + 24.0
        val prevIsha = today[PrayerKey.ISHA] ?: 19.0
        val secs = ((tomorrowFajr - nowHour) * 3600.0).roundToLong().coerceAtLeast(0L)
        val span = (tomorrowFajr - prevIsha).coerceAtLeast(0.01)
        val progress = ((nowHour - prevIsha) / span).toFloat().coerceIn(0f, 1f)
        return NextPrayerInfo(
            key = PrayerKey.FAJR,
            targetHour = tomorrowFajr,
            previousHour = prevIsha,
            isTomorrow = true,
            remainingSeconds = secs,
            progressFraction = progress,
        )
    }

    fun formatPrayerTime(decimalHour: Double?, lang: AppLanguage): String {
        if (decimalHour == null || !decimalHour.isFinite()) return "--:--"
        val normalized = (((decimalHour + 0.5 / 60.0) % 24.0) + 24.0) % 24.0
        val h24 = floor(normalized).toInt()
        val m = floor((normalized - h24) * 60.0).toInt()
        val h12 = if (h24 % 12 == 0) 12 else h24 % 12
        val suffix = if (lang.isArabic) {
            if (h24 < 12) "ص" else "م"
        } else {
            if (h24 < 12) "AM" else "PM"
        }
        val base = String.format(Locale.US, "%d:%02d", h12, m)
        return "${formatLocalizedDigits(base, lang)} $suffix"
    }

    fun formatCountdown(totalSeconds: Long, lang: AppLanguage): String {
        val clamped = totalSeconds.coerceAtLeast(0L)
        val h = clamped / 3600
        val m = (clamped % 3600) / 60
        val s = clamped % 60
        val raw = String.format(Locale.US, "%02d:%02d:%02d", h, m, s)
        return formatLocalizedDigits(raw, lang)
    }
}
