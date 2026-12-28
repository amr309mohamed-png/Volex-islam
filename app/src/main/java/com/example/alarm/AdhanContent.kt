package com.example.alarm

import com.example.data.AppLanguage
import com.example.data.PrayerKey
import com.example.data.VolexStrings

/**
 * Authentic full Adhan text (including the Fajr addition "الصلاة خير من النوم")
 * and verified Makkah Muezzin audio URL for lightweight Adhan playback.
 */
object AdhanContent {

    const val MAKKAH_ADHAN_URL = "https://www.islamcan.com/audio/adhan/azan1.mp3"

    fun fullAdhanPhrases(prayer: PrayerKey?): List<String> {
        val phrases = mutableListOf(
            "اللهُ أَكْبَرُ، اللهُ أَكْبَرُ",
            "اللهُ أَكْبَرُ، اللهُ أَكْبَرُ",
            "أَشْهَدُ أَنْ لَا إِلَٰهَ إِلَّا اللهُ",
            "أَشْهَدُ أَنْ لَا إِلَٰهَ إِلَّا اللهُ",
            "أَشْهَدُ أَنَّ مُحَمَّدًا رَسُولُ اللهِ",
            "أَشْهَدُ أَنَّ مُحَمَّدًا رَسُولُ اللهِ",
            "حَيَّ عَلَى الصَّلَاةِ",
            "حَيَّ عَلَى الصَّلَاةِ",
            "حَيَّ عَلَى الْفَلَاحِ",
            "حَيَّ عَلَى الْفَلَاحِ",
        )
        if (prayer == PrayerKey.FAJR) {
            phrases.add("الصَّلَاةُ خَيْرٌ مِنَ النَّوْمِ")
            phrases.add("الصَّلَاةُ خَيْرٌ مِنَ النَّوْمِ")
        }
        phrases.add("اللهُ أَكْبَرُ، اللهُ أَكْبَرُ")
        phrases.add("لَا إِلَٰهَ إِلَّا اللهُ")
        return phrases
    }

    fun preReminderLeadInAr(prayer: PrayerKey?): String {
        val name = prayer?.let { VolexStrings.prayerName(it, AppLanguage.AR) } ?: "الصلاة"
        return "تَنبِيهٌ، بَقِيَ خَمسُ دَقَائِقَ عَلَى صَلَاةِ $name"
    }

    fun shortPreReminderPhrases(prayer: PrayerKey?): List<String> = listOf(
        "اللهُ أَكْبَرُ، اللهُ أَكْبَرُ",
        preReminderLeadInAr(prayer),
    )

    fun notificationTitle(
        prayer: PrayerKey?,
        isPreReminder: Boolean,
        lang: AppLanguage,
    ): String {
        val prayerName = prayer?.let { VolexStrings.prayerName(it, lang) }
            ?: if (lang.isArabic) "الصلاة" else "Prayer"
        return if (isPreReminder) {
            if (lang.isArabic) "بقي ٥ دقائق على صلاة $prayerName"
            else "5 minutes until $prayerName prayer"
        } else {
            if (lang.isArabic) "حان الآن موعد أذان $prayerName"
            else "Time for $prayerName Adhan"
        }
    }

    fun notificationBody(lang: AppLanguage): String = if (lang.isArabic) {
        "الله أكبر، الله أكبر، أشهد أن لا إله إلا الله، أشهد أن محمدًا رسول الله…"
    } else {
        "Allahu Akbar, Allahu Akbar, Ashhadu an la ilaha illa Allah…"
    }
}
