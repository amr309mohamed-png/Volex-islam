package com.example.data

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.doublePreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.util.Calendar

private val Context.volexDataStore by preferencesDataStore(name = "volex_islam_prefs")

data class StoredAppState(
    val language: AppLanguage = AppLanguage.AR,
    val themeMode: AppThemeMode = AppThemeMode.SYSTEM,
    val hapticsEnabled: Boolean = true,
    val keepScreenOn: Boolean = false,
    val lastSurah: Int = 1,
    val reciterId: String = "afs",
    val quranFontSizeSp: Int = 26,
    val methodId: String? = null,
    val hasCustomLocation: Boolean = false,
    val latitude: Double = PrayerLocation.MAKKAH_DEFAULT.latitude,
    val longitude: Double = PrayerLocation.MAKKAH_DEFAULT.longitude,
    val cityAr: String = "",
    val cityEn: String = "",
    val adhkarDateStamp: String = "",
    val morningCounts: Map<String, Int> = emptyMap(),
    val eveningCounts: Map<String, Int> = emptyMap(),
    val adhanAlarmSettings: AdhanAlarmSettings = AdhanAlarmSettings(),
)

class AppPreferencesRepository(private val context: Context) {

    private object Keys {
        val LANGUAGE = stringPreferencesKey("volex_lang")
        val THEME_MODE = stringPreferencesKey("volex_theme_mode")
        val HAPTICS_ENABLED = booleanPreferencesKey("volex_haptics_enabled")
        val KEEP_SCREEN_ON = booleanPreferencesKey("volex_keep_screen_on")
        val LAST_SURAH = intPreferencesKey("volex_surah")
        val RECITER = stringPreferencesKey("volex_reciter")
        val QURAN_FONT_SP = intPreferencesKey("volex_quran_font_sp")
        val METHOD_ID = stringPreferencesKey("volex_method")
        val HAS_CUSTOM_LOC = booleanPreferencesKey("volex_has_loc")
        val LOC_LAT = doublePreferencesKey("volex_loc_lat")
        val LOC_LNG = doublePreferencesKey("volex_loc_lng")
        val LOC_CITY_AR = stringPreferencesKey("volex_loc_city_ar")
        val LOC_CITY_EN = stringPreferencesKey("volex_loc_city_en")
        val ADHKAR_DATE = stringPreferencesKey("volex_adhkar_date")
        val ADHKAR_MORNING = stringPreferencesKey("volex_adhkar_morning")
        val ADHKAR_EVENING = stringPreferencesKey("volex_adhkar_evening")
        val ADHAN_ENABLED = booleanPreferencesKey("volex_adhan_enabled")
        val ADHAN_TIMING = stringPreferencesKey("volex_adhan_timing")
        val ADHAN_SOUND = stringPreferencesKey("volex_adhan_sound")
        val ADHAN_PRAYERS = stringPreferencesKey("volex_adhan_prayers")
    }

    val stateFlow: Flow<StoredAppState> = context.volexDataStore.data.map { prefs ->
        val today = currentDateStamp()
        val storedDate = prefs[Keys.ADHKAR_DATE].orEmpty()
        val sameDay = storedDate == today
        StoredAppState(
            language = AppLanguage.fromCode(prefs[Keys.LANGUAGE]),
            themeMode = AppThemeMode.fromId(prefs[Keys.THEME_MODE]),
            hapticsEnabled = prefs[Keys.HAPTICS_ENABLED] ?: true,
            keepScreenOn = prefs[Keys.KEEP_SCREEN_ON] ?: false,
            lastSurah = (prefs[Keys.LAST_SURAH] ?: 1).coerceIn(1, 114),
            reciterId = prefs[Keys.RECITER] ?: "afs",
            quranFontSizeSp = (prefs[Keys.QURAN_FONT_SP] ?: 26).coerceIn(20, 38),
            methodId = prefs[Keys.METHOD_ID],
            hasCustomLocation = prefs[Keys.HAS_CUSTOM_LOC] ?: false,
            latitude = prefs[Keys.LOC_LAT] ?: PrayerLocation.MAKKAH_DEFAULT.latitude,
            longitude = prefs[Keys.LOC_LNG] ?: PrayerLocation.MAKKAH_DEFAULT.longitude,
            cityAr = prefs[Keys.LOC_CITY_AR].orEmpty(),
            cityEn = prefs[Keys.LOC_CITY_EN].orEmpty(),
            adhkarDateStamp = if (sameDay) storedDate else today,
            morningCounts = if (sameDay) decodeCountMap(prefs[Keys.ADHKAR_MORNING]) else emptyMap(),
            eveningCounts = if (sameDay) decodeCountMap(prefs[Keys.ADHKAR_EVENING]) else emptyMap(),
            adhanAlarmSettings = AdhanAlarmSettings(
                enabled = prefs[Keys.ADHAN_ENABLED] ?: false,
                timingMode = AdhanTimingMode.fromId(prefs[Keys.ADHAN_TIMING]),
                soundMode = AdhanSoundMode.fromId(prefs[Keys.ADHAN_SOUND]),
                enabledPrayers = decodePrayerSet(prefs[Keys.ADHAN_PRAYERS]),
            ),
        )
    }

    suspend fun setLanguage(lang: AppLanguage) {
        context.volexDataStore.edit { it[Keys.LANGUAGE] = lang.code }
    }

    suspend fun setThemeMode(mode: AppThemeMode) {
        context.volexDataStore.edit { it[Keys.THEME_MODE] = mode.id }
    }

    suspend fun setHapticsEnabled(enabled: Boolean) {
        context.volexDataStore.edit { it[Keys.HAPTICS_ENABLED] = enabled }
    }

    suspend fun setKeepScreenOn(enabled: Boolean) {
        context.volexDataStore.edit { it[Keys.KEEP_SCREEN_ON] = enabled }
    }

    suspend fun setLastSurah(surahNumber: Int) {
        context.volexDataStore.edit { it[Keys.LAST_SURAH] = surahNumber.coerceIn(1, 114) }
    }

    suspend fun setReciter(reciterId: String) {
        context.volexDataStore.edit { it[Keys.RECITER] = reciterId }
    }

    suspend fun setQuranFontSize(sizeSp: Int) {
        context.volexDataStore.edit { it[Keys.QURAN_FONT_SP] = sizeSp.coerceIn(20, 38) }
    }

    suspend fun setPrayerMethod(methodId: String) {
        context.volexDataStore.edit { it[Keys.METHOD_ID] = methodId }
    }

    suspend fun setLocation(lat: Double, lng: Double, cityAr: String, cityEn: String) {
        context.volexDataStore.edit {
            it[Keys.HAS_CUSTOM_LOC] = true
            it[Keys.LOC_LAT] = lat
            it[Keys.LOC_LNG] = lng
            it[Keys.LOC_CITY_AR] = cityAr
            it[Keys.LOC_CITY_EN] = cityEn
        }
    }

    suspend fun saveAdhanSettings(settings: AdhanAlarmSettings) {
        context.volexDataStore.edit {
            it[Keys.ADHAN_ENABLED] = settings.enabled
            it[Keys.ADHAN_TIMING] = settings.timingMode.id
            it[Keys.ADHAN_SOUND] = settings.soundMode.id
            it[Keys.ADHAN_PRAYERS] = encodePrayerSet(settings.enabledPrayers)
        }
    }

    suspend fun saveAdhkarCounts(
        period: AdhkarPeriod,
        counts: Map<String, Int>,
    ) {
        val today = currentDateStamp()
        context.volexDataStore.edit { prefs ->
            if (prefs[Keys.ADHKAR_DATE] != today) {
                prefs[Keys.ADHKAR_DATE] = today
                prefs[Keys.ADHKAR_MORNING] = ""
                prefs[Keys.ADHKAR_EVENING] = ""
            }
            val key = if (period == AdhkarPeriod.MORNING) Keys.ADHKAR_MORNING else Keys.ADHKAR_EVENING
            prefs[key] = encodeCountMap(counts)
        }
    }

    companion object {
        fun currentDateStamp(): String {
            val cal = Calendar.getInstance()
            return "${cal.get(Calendar.YEAR)}-${cal.get(Calendar.MONTH) + 1}-${cal.get(Calendar.DAY_OF_MONTH)}"
        }

        private fun encodeCountMap(map: Map<String, Int>): String =
            map.entries.joinToString(",") { "${it.key}:${it.value}" }

        private fun decodeCountMap(raw: String?): Map<String, Int> {
            if (raw.isNullOrBlank()) return emptyMap()
            return raw.split(",").mapNotNull { entry ->
                val parts = entry.split(":")
                if (parts.size == 2) {
                    val v = parts[1].toIntOrNull() ?: return@mapNotNull null
                    parts[0] to v
                } else null
            }.toMap()
        }

        private fun encodePrayerSet(prayers: Set<PrayerKey>): String =
            prayers.filter { it.isFard }.joinToString(",") { it.name }

        private fun decodePrayerSet(raw: String?): Set<PrayerKey> {
            if (raw == null) return PrayerKey.FARD_SET
            if (raw.isBlank()) return emptySet()
            return raw.split(",")
                .mapNotNull { name -> PrayerKey.entries.firstOrNull { it.name == name && it.isFard } }
                .toSet()
        }
    }
}
