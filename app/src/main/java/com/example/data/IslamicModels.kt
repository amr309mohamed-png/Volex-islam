package com.example.data

import android.icu.text.SimpleDateFormat as IcuSimpleDateFormat
import android.icu.util.IslamicCalendar
import android.icu.util.ULocale
import androidx.compose.runtime.Immutable
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

enum class AppLanguage(val code: String) {
    AR("ar"),
    EN("en");

    val isArabic: Boolean get() = this == AR

    companion object {
        fun fromCode(code: String?): AppLanguage = if (code == "en") EN else AR
    }
}

enum class AppThemeMode(val id: String) {
    SYSTEM("system"),
    LIGHT("light"),
    DARK("dark");

    companion object {
        fun fromId(id: String?): AppThemeMode =
            entries.firstOrNull { it.id == id } ?: SYSTEM
    }
}

enum class DailyTab { VERSE, HADITH }

enum class AdhkarPeriod { MORNING, EVENING }

@Immutable
data class DailyReminderItem(
    val ar: String,
    val en: String,
    val srcAr: String,
    val srcEn: String,
)

@Immutable
data class DhikrItem(
    val id: String,
    val count: Int,
    val ar: String,
    val en: String,
    val srcAr: String,
    val srcEn: String,
)

@Immutable
data class Reciter(
    val id: String,
    val server: String,
    val nameAr: String,
    val nameEn: String,
) {
    fun audioUrl(surahNumber: Int): String {
        val padded = surahNumber.toString().padStart(3, '0')
        return "$server$padded.mp3"
    }

    fun localizedName(lang: AppLanguage): String = if (lang.isArabic) nameAr else nameEn
}

enum class PrayerKey(val isFard: Boolean) {
    FAJR(true),
    SUNRISE(false),
    DHUHR(true),
    ASR(true),
    MAGHRIB(true),
    ISHA(true);

    companion object {
        val FARD_PRAYERS: List<PrayerKey> = listOf(FAJR, DHUHR, ASR, MAGHRIB, ISHA)
        val FARD_SET: Set<PrayerKey> = FARD_PRAYERS.toSet()
    }
}

enum class AdhanTimingMode(val id: String) {
    BEFORE_5_MIN("before_5"),
    AT_PRAYER_TIME("at_time"),
    BOTH("both");

    companion object {
        fun fromId(id: String?): AdhanTimingMode =
            entries.firstOrNull { it.id == id } ?: AT_PRAYER_TIME
    }
}

enum class AdhanSoundMode(val id: String) {
    MUEZZIN_STREAM("muezzin"),
    OFFLINE_TTS("tts");

    companion object {
        fun fromId(id: String?): AdhanSoundMode =
            entries.firstOrNull { it.id == id } ?: MUEZZIN_STREAM
    }
}

@Immutable
data class AdhanAlarmSettings(
    val enabled: Boolean = false,
    val timingMode: AdhanTimingMode = AdhanTimingMode.AT_PRAYER_TIME,
    val soundMode: AdhanSoundMode = AdhanSoundMode.MUEZZIN_STREAM,
    val enabledPrayers: Set<PrayerKey> = PrayerKey.FARD_SET,
)

@Immutable
data class AdhanPlaybackStatus(
    val isPlaying: Boolean = false,
    val activePrayer: PrayerKey? = null,
    val isPreReminder: Boolean = false,
    val currentLineAr: String = "",
)

enum class CalculationMethod(
    val id: String,
    val fajrAngle: Double,
    val ishaAngle: Double?,
    val ishaMinutesAfterMaghrib: Int?,
    val nameAr: String,
    val nameEn: String,
) {
    UMM_AL_QURA(
        id = "umm",
        fajrAngle = 18.5,
        ishaAngle = null,
        ishaMinutesAfterMaghrib = 90,
        nameAr = "أم القرى — مكة المكرمة",
        nameEn = "Umm al-Qura — Makkah",
    ),
    MWL(
        id = "mwl",
        fajrAngle = 18.0,
        ishaAngle = 17.0,
        ishaMinutesAfterMaghrib = null,
        nameAr = "رابطة العالم الإسلامي",
        nameEn = "Muslim World League",
    ),
    EGYPT(
        id = "egypt",
        fajrAngle = 19.5,
        ishaAngle = 17.5,
        ishaMinutesAfterMaghrib = null,
        nameAr = "الهيئة المصرية العامة للمساحة",
        nameEn = "Egyptian General Authority",
    ),
    KARACHI(
        id = "karachi",
        fajrAngle = 18.0,
        ishaAngle = 18.0,
        ishaMinutesAfterMaghrib = null,
        nameAr = "جامعة العلوم الإسلامية — كراتشي",
        nameEn = "Univ. of Islamic Sciences, Karachi",
    ),
    ISNA(
        id = "isna",
        fajrAngle = 15.0,
        ishaAngle = 15.0,
        ishaMinutesAfterMaghrib = null,
        nameAr = "الجمعية الإسلامية لأمريكا الشمالية",
        nameEn = "ISNA — North America",
    );

    fun localizedName(lang: AppLanguage): String = if (lang.isArabic) nameAr else nameEn

    companion object {
        fun fromId(id: String?): CalculationMethod? = entries.firstOrNull { it.id == id }
    }
}

@Immutable
data class PrayerLocation(
    val latitude: Double,
    val longitude: Double,
    val timezoneHours: Double,
    val isDefault: Boolean,
    val cityAr: String = "",
    val cityEn: String = "",
) {
    companion object {
        val MAKKAH_DEFAULT = PrayerLocation(
            latitude = 21.4225,
            longitude = 39.8262,
            timezoneHours = 3.0,
            isDefault = true,
            cityAr = "",
            cityEn = "",
        )
    }
}

@Immutable
data class NextPrayerInfo(
    val key: PrayerKey,
    val targetHour: Double,
    val previousHour: Double,
    val isTomorrow: Boolean,
    val remainingSeconds: Long,
    val progressFraction: Float,
)

@Immutable
data class SurahSummary(
    val number: Int,
    val name: String,
    val englishName: String,
    val englishNameTranslation: String,
    val numberOfAyahs: Int,
    val revelationType: String,
    val shortArabicName: String = name.replace(Regex("^سُورَةُ\\s*"), ""),
    val searchIndex: String = "$number ${toArabicDigits(number)} ${normalizeArabic(name)} ${englishName.lowercase(Locale.ROOT)} ${englishNameTranslation.lowercase(Locale.ROOT)}",
) {
    val isMeccan: Boolean
        get() = revelationType.equals("Meccan", ignoreCase = true)
}

@Immutable
data class AyahItem(
    val numberInSurah: Int,
    val arabicText: String,
    val englishText: String,
)

@Immutable
data class SurahDetail(
    val summary: SurahSummary,
    val showBasmala: Boolean,
    val ayahs: List<AyahItem>,
)

@Immutable
data class AudioPlaybackState(
    val surahNumber: Int = 1,
    val reciterId: String = "afs",
    val isLoading: Boolean = false,
    val isPlaying: Boolean = false,
    val currentPositionMs: Int = 0,
    val durationMs: Int = 0,
    val hasError: Boolean = false,
)

private const val ARABIC_DIGITS = "٠١٢٣٤٥٦٧٨٩"

fun toArabicDigits(value: Any): String {
    val raw = value.toString()
    val sb = StringBuilder(raw.length)
    for (ch in raw) {
        if (ch in '0'..'9') sb.append(ARABIC_DIGITS[ch - '0']) else sb.append(ch)
    }
    return sb.toString()
}

fun formatLocalizedDigits(value: Any, lang: AppLanguage): String =
    if (lang.isArabic) toArabicDigits(value) else value.toString()

fun normalizeArabic(input: String): String {
    return input
        .replace(Regex("[\\u064B-\\u065F\\u0670\\u06D6-\\u06ED\\u0640]"), "")
        .replace(Regex("[أإآٱ]"), "ا")
        .replace('ة', 'ه')
        .replace('ى', 'ي')
        .lowercase(Locale.ROOT)
}

fun formatDurationMs(ms: Int, lang: AppLanguage): String {
    val totalSec = (ms / 1000).coerceAtLeast(0)
    val h = totalSec / 3600
    val m = (totalSec % 3600) / 60
    val s = totalSec % 60
    val formatted = if (h > 0) {
        String.format(Locale.US, "%d:%02d:%02d", h, m, s)
    } else {
        String.format(Locale.US, "%02d:%02d", m, s)
    }
    return formatLocalizedDigits(formatted, lang)
}

fun formatHijriAndGregorianDate(lang: AppLanguage, now: Date = Date()): String {
    val hijri = runCatching {
        val uLocale = if (lang.isArabic) {
            ULocale("ar_SA@calendar=islamic-umalqura;numbers=arab")
        } else {
            ULocale("en_GB@calendar=islamic-umalqura")
        }
        val cal = IslamicCalendar(uLocale)
        cal.time = now
        val formatter = IcuSimpleDateFormat("d MMMM yyyy", uLocale)
        formatter.calendar = cal
        formatter.format(now)
    }.getOrDefault("")

    val greg = runCatching {
        val locale = if (lang.isArabic) Locale.forLanguageTag("ar-EG") else Locale.US
        val raw = SimpleDateFormat("EEEE, d MMMM yyyy", locale).format(now)
        if (lang.isArabic) toArabicDigits(raw) else raw
    }.getOrDefault("")

    return if (hijri.isNotBlank() && greg.isNotBlank()) "$hijri  ·  $greg" else greg.ifBlank { hijri }
}
