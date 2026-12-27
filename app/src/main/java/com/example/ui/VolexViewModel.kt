package com.example.ui

import android.annotation.SuppressLint
import android.app.Application
import android.location.Location
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.AdhkarPeriod
import com.example.data.AppLanguage
import com.example.data.AppPreferencesRepository
import com.example.data.AudioPlaybackState
import com.example.data.CalculationMethod
import com.example.data.DailyReminderItem
import com.example.data.DailyTab
import com.example.data.IslamicContent
import com.example.data.NextPrayerInfo
import com.example.data.PrayerKey
import com.example.data.PrayerLocation
import com.example.data.PrayerTimesCalculator
import com.example.data.QuranAndGeoRepository
import com.example.data.QuranAudioPlayer
import com.example.data.SurahDetail
import com.example.data.SurahSummary
import com.example.data.VolexStrings
import com.example.data.formatHijriAndGregorianDate
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import com.google.android.gms.tasks.CancellationTokenSource
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import java.util.Calendar
import java.util.concurrent.atomic.AtomicInteger
import kotlin.math.round

enum class VolexDestination { HOME, QURAN, ADHKAR, PRAYER }

sealed interface SurahDetailUiState {
    data object Loading : SurahDetailUiState
    data class Success(val detail: SurahDetail) : SurahDetailUiState
    data object Error : SurahDetailUiState
}

data class VolexUiState(
    val language: AppLanguage = AppLanguage.AR,
    val selectedDestination: VolexDestination = VolexDestination.HOME,
    val hijriGregDate: String = "",
    // Daily reminder
    val dailyTab: DailyTab = DailyTab.VERSE,
    val verseIndex: Int = 0,
    val hadithIndex: Int = 0,
    // Prayer times
    val location: PrayerLocation = PrayerLocation.MAKKAH_DEFAULT,
    val selectedMethodOverride: CalculationMethod? = null,
    val isLocating: Boolean = false,
    val todayPrayers: Map<PrayerKey, Double> = emptyMap(),
    val currentZonedHour: Double = 0.0,
    val nextPrayer: NextPrayerInfo? = null,
    // Adhkar
    val adhkarPeriod: AdhkarPeriod = AdhkarPeriod.MORNING,
    val morningCounts: Map<String, Int> = emptyMap(),
    val eveningCounts: Map<String, Int> = emptyMap(),
    // Quran
    val surahs: List<SurahSummary> = emptyList(),
    val isSurahListLoading: Boolean = true,
    val surahListError: Boolean = false,
    val surahSearchQuery: String = "",
    val currentSurahNumber: Int = 1,
    val isReaderOpenOnCompact: Boolean = false,
    val surahDetailState: SurahDetailUiState = SurahDetailUiState.Loading,
    val reciterId: String = "afs",
    val quranFontSizeSp: Int = 26,
    val audioState: AudioPlaybackState = AudioPlaybackState(),
) {
    val activeCalculationMethod: CalculationMethod
        get() = selectedMethodOverride ?: if (location.isDefault) CalculationMethod.UMM_AL_QURA else CalculationMethod.MWL

    val currentDailyItem: DailyReminderItem
        get() = when (dailyTab) {
            DailyTab.VERSE -> IslamicContent.dailyVerses[verseIndex % IslamicContent.dailyVerses.size]
            DailyTab.HADITH -> IslamicContent.dailyHadiths[hadithIndex % IslamicContent.dailyHadiths.size]
        }

    val currentAdhkarCounts: Map<String, Int>
        get() = if (adhkarPeriod == AdhkarPeriod.MORNING) morningCounts else eveningCounts

    val currentSurahSummary: SurahSummary?
        get() = surahs.firstOrNull { it.number == currentSurahNumber }
}

class VolexViewModel(application: Application) : AndroidViewModel(application) {

    private val prefsRepo = AppPreferencesRepository(application)
    private val quranRepo = QuranAndGeoRepository()
    private val audioPlayer = QuranAudioPlayer(viewModelScope)
    private val fusedLocationClient = LocationServices.getFusedLocationProviderClient(application)

    private val dayOfYear = Calendar.getInstance().get(Calendar.DAY_OF_YEAR)

    private val _uiState = MutableStateFlow(
        VolexUiState(
            verseIndex = dayOfYear % IslamicContent.dailyVerses.size,
            hadithIndex = dayOfYear % IslamicContent.dailyHadiths.size,
            hijriGregDate = formatHijriAndGregorianDate(AppLanguage.AR),
        ),
    )
    val uiState: StateFlow<VolexUiState> = _uiState.asStateFlow()

    private val _snackbarMessages = MutableSharedFlow<String>(extraBufferCapacity = 8)
    val snackbarMessages: SharedFlow<String> = _snackbarMessages.asSharedFlow()

    private var adhkarPeriodUserPinned = false
    private var cachedScheduleKey: String = ""
    private var cachedToday: Map<PrayerKey, Double> = emptyMap()
    private var cachedTomorrow: Map<PrayerKey, Double> = emptyMap()
    private val surahReqSeq = AtomicInteger(0)

    init {
        viewModelScope.launch {
            audioPlayer.state.collect { audio ->
                _uiState.update { it.copy(audioState = audio) }
            }
        }

        viewModelScope.launch {
            val stored = prefsRepo.stateFlow.first()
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

            _uiState.update {
                it.copy(
                    language = stored.language,
                    hijriGregDate = formatHijriAndGregorianDate(stored.language),
                    currentSurahNumber = stored.lastSurah,
                    reciterId = stored.reciterId,
                    quranFontSizeSp = stored.quranFontSizeSp,
                    selectedMethodOverride = CalculationMethod.fromId(stored.methodId),
                    location = loc,
                    morningCounts = stored.morningCounts,
                    eveningCounts = stored.eveningCounts,
                )
            }
            recomputePrayerState(force = true, updateDefaultAdhkarPeriod = true)
            audioPlayer.syncTrack(stored.lastSurah, stored.reciterId, preservePlayback = false)
            loadQuranInitial()
        }

        // Live 1-second prayer countdown ticker
        viewModelScope.launch {
            while (isActive) {
                recomputePrayerState(force = false, updateDefaultAdhkarPeriod = false)
                delay(1000L)
            }
        }
    }

    fun selectDestination(destination: VolexDestination, openQuranReader: Boolean = false) {
        _uiState.update {
            it.copy(
                selectedDestination = destination,
                isReaderOpenOnCompact = if (destination == VolexDestination.QURAN) {
                    openQuranReader || it.isReaderOpenOnCompact
                } else {
                    it.isReaderOpenOnCompact
                },
            )
        }
    }

    fun toggleLanguage() {
        val nextLang = if (_uiState.value.language == AppLanguage.AR) AppLanguage.EN else AppLanguage.AR
        _uiState.update {
            it.copy(
                language = nextLang,
                hijriGregDate = formatHijriAndGregorianDate(nextLang),
            )
        }
        viewModelScope.launch { prefsRepo.setLanguage(nextLang) }
    }

    // ---- Daily Reminder ----

    fun selectDailyTab(tab: DailyTab) {
        _uiState.update { it.copy(dailyTab = tab) }
    }

    fun nextDailyReminder() {
        _uiState.update { state ->
            when (state.dailyTab) {
                DailyTab.VERSE -> state.copy(verseIndex = (state.verseIndex + 1) % IslamicContent.dailyVerses.size)
                DailyTab.HADITH -> state.copy(hadithIndex = (state.hadithIndex + 1) % IslamicContent.dailyHadiths.size)
            }
        }
    }

    fun notifyCopied() {
        emitToast(VolexStrings.dailyCopied(_uiState.value.language))
    }

    // ---- Quran ----

    fun loadQuranInitial() {
        viewModelScope.launch {
            _uiState.update { it.copy(isSurahListLoading = true, surahListError = false) }
            val result = quranRepo.getSurahs()
            result.onSuccess { list ->
                _uiState.update {
                    it.copy(
                        surahs = list,
                        isSurahListLoading = false,
                        surahListError = false,
                    )
                }
                loadSurah(_uiState.value.currentSurahNumber, openReader = _uiState.value.isReaderOpenOnCompact)
            }.onFailure {
                _uiState.update {
                    it.copy(
                        isSurahListLoading = false,
                        surahListError = true,
                        surahDetailState = SurahDetailUiState.Error,
                    )
                }
            }
        }
    }

    fun updateSurahSearch(query: String) {
        _uiState.update { it.copy(surahSearchQuery = query) }
    }

    fun openSurah(number: Int) {
        loadSurah(number, openReader = true)
    }

    fun closeReaderOnCompact() {
        _uiState.update { it.copy(isReaderOpenOnCompact = false) }
    }

    fun loadSurah(number: Int, openReader: Boolean = true) {
        val clamped = number.coerceIn(1, 114)
        val reciter = _uiState.value.reciterId
        _uiState.update {
            it.copy(
                currentSurahNumber = clamped,
                isReaderOpenOnCompact = openReader,
                surahDetailState = SurahDetailUiState.Loading,
            )
        }
        audioPlayer.syncTrack(clamped, reciter, preservePlayback = false)
        viewModelScope.launch { prefsRepo.setLastSurah(clamped) }

        val seq = surahReqSeq.incrementAndGet()
        viewModelScope.launch {
            val res = quranRepo.getSurahDetail(clamped)
            if (seq != surahReqSeq.get()) return@launch
            res.onSuccess { detail ->
                _uiState.update { it.copy(surahDetailState = SurahDetailUiState.Success(detail)) }
            }.onFailure {
                _uiState.update { it.copy(surahDetailState = SurahDetailUiState.Error) }
            }
        }
    }

    fun selectReciter(reciterId: String) {
        val valid = IslamicContent.reciterById(reciterId).id
        _uiState.update { it.copy(reciterId = valid) }
        audioPlayer.syncTrack(_uiState.value.currentSurahNumber, valid, preservePlayback = true)
        viewModelScope.launch { prefsRepo.setReciter(valid) }
    }

    fun toggleAudioPlayPause() {
        val st = _uiState.value
        audioPlayer.togglePlayPause(st.currentSurahNumber, st.reciterId)
    }

    fun seekAudio(positionMs: Int) {
        audioPlayer.seekTo(positionMs)
    }

    fun adjustQuranFontSize(deltaSp: Int) {
        val updated = (_uiState.value.quranFontSizeSp + deltaSp).coerceIn(20, 38)
        _uiState.update { it.copy(quranFontSizeSp = updated) }
        viewModelScope.launch { prefsRepo.setQuranFontSize(updated) }
    }

    // ---- Adhkar ----

    fun selectAdhkarPeriod(period: AdhkarPeriod) {
        adhkarPeriodUserPinned = true
        _uiState.update { it.copy(adhkarPeriod = period) }
    }

    /**
     * Increments a dhikr counter. Returns true if this tap completed that specific dhikr.
     */
    fun incrementDhikr(dhikrId: String): Boolean {
        val state = _uiState.value
        val period = state.adhkarPeriod
        val list = IslamicContent.adhkarFor(period)
        val item = list.firstOrNull { it.id == dhikrId } ?: return false
        val currentMap = state.currentAdhkarCounts
        val prev = currentMap[dhikrId] ?: 0
        if (prev >= item.count) return false

        val nextCount = prev + 1
        val updatedMap = currentMap + (dhikrId to nextCount)

        _uiState.update {
            if (period == AdhkarPeriod.MORNING) it.copy(morningCounts = updatedMap)
            else it.copy(eveningCounts = updatedMap)
        }
        viewModelScope.launch { prefsRepo.saveAdhkarCounts(period, updatedMap) }

        val itemCompleted = nextCount >= item.count
        if (itemCompleted) {
            val allCompleted = list.all { (updatedMap[it.id] ?: 0) >= it.count }
            if (allCompleted) {
                emitToast(VolexStrings.adhkarComplete(state.language))
            }
        }
        return itemCompleted
    }

    fun resetCurrentAdhkar() {
        val period = _uiState.value.adhkarPeriod
        _uiState.update {
            if (period == AdhkarPeriod.MORNING) it.copy(morningCounts = emptyMap())
            else it.copy(eveningCounts = emptyMap())
        }
        viewModelScope.launch { prefsRepo.saveAdhkarCounts(period, emptyMap()) }
        emitToast(VolexStrings.adhkarResetDone(_uiState.value.language))
    }

    // ---- Prayer Times & Location ----

    fun selectCalculationMethod(method: CalculationMethod) {
        _uiState.update { it.copy(selectedMethodOverride = method) }
        recomputePrayerState(force = true, updateDefaultAdhkarPeriod = false)
        viewModelScope.launch { prefsRepo.setPrayerMethod(method.id) }
    }

    fun onLocationPermissionDenied() {
        _uiState.update { it.copy(isLocating = false) }
        emitToast(VolexStrings.locDenied(_uiState.value.language))
    }

    @SuppressLint("MissingPermission")
    fun fetchCurrentLocation() {
        _uiState.update { it.copy(isLocating = true) }
        val cts = CancellationTokenSource()
        fusedLocationClient
            .getCurrentLocation(Priority.PRIORITY_BALANCED_POWER_ACCURACY, cts.token)
            .addOnSuccessListener { location: Location? ->
                if (location != null) {
                    applyDetectedLocation(location.latitude, location.longitude)
                } else {
                    fusedLocationClient.lastLocation
                        .addOnSuccessListener { lastLoc: Location? ->
                            if (lastLoc != null) {
                                applyDetectedLocation(lastLoc.latitude, lastLoc.longitude)
                            } else {
                                _uiState.update { it.copy(isLocating = false) }
                                emitToast(VolexStrings.locDenied(_uiState.value.language))
                            }
                        }
                        .addOnFailureListener {
                            _uiState.update { it.copy(isLocating = false) }
                            emitToast(VolexStrings.locDenied(_uiState.value.language))
                        }
                }
            }
            .addOnFailureListener {
                _uiState.update { it.copy(isLocating = false) }
                emitToast(VolexStrings.locDenied(_uiState.value.language))
            }
    }

    private fun applyDetectedLocation(rawLat: Double, rawLng: Double) {
        val lat = round(rawLat * 10000.0) / 10000.0
        val lng = round(rawLng * 10000.0) / 10000.0
        val tz = PrayerTimesCalculator.deviceTimezoneHours()
        val newLoc = PrayerLocation(
            latitude = lat,
            longitude = lng,
            timezoneHours = tz,
            isDefault = false,
            cityAr = "",
            cityEn = "",
        )
        _uiState.update { it.copy(location = newLoc, isLocating = false) }
        recomputePrayerState(force = true, updateDefaultAdhkarPeriod = true)
        emitToast(VolexStrings.locUpdated(_uiState.value.language))

        viewModelScope.launch {
            prefsRepo.setLocation(lat, lng, "", "")
            val (cityAr, cityEn) = quranRepo.reverseGeocodeBilingual(lat, lng)
            if (cityAr.isNotBlank() || cityEn.isNotBlank()) {
                _uiState.update { state ->
                    if (state.location.latitude == lat && state.location.longitude == lng) {
                        state.copy(location = state.location.copy(cityAr = cityAr, cityEn = cityEn))
                    } else {
                        state
                    }
                }
                prefsRepo.setLocation(lat, lng, cityAr, cityEn)
            }
        }
    }

    private fun recomputePrayerState(force: Boolean, updateDefaultAdhkarPeriod: Boolean) {
        val state = _uiState.value
        val loc = state.location
        val method = state.activeCalculationMethod
        val now = PrayerTimesCalculator.zonedNow(loc.timezoneHours)
        val key = "${now.year}-${now.month}-${now.day}|${loc.latitude}|${loc.longitude}|${loc.timezoneHours}|${method.id}"

        if (force || key != cachedScheduleKey) {
            cachedToday = PrayerTimesCalculator.compute(
                year = now.year,
                month = now.month,
                day = now.day,
                lat = loc.latitude,
                lng = loc.longitude,
                tzHours = loc.timezoneHours,
                method = method,
            )
            cachedTomorrow = PrayerTimesCalculator.computeTomorrow(
                now = now,
                lat = loc.latitude,
                lng = loc.longitude,
                tzHours = loc.timezoneHours,
                method = method,
            )
            cachedScheduleKey = key
        }

        val next = PrayerTimesCalculator.computeNextPrayer(now.decimalHour, cachedToday, cachedTomorrow)
        val autoPeriod = if (updateDefaultAdhkarPeriod && !adhkarPeriodUserPinned) {
            val asr = cachedToday[PrayerKey.ASR] ?: 15.5
            val fajr = cachedToday[PrayerKey.FAJR] ?: 5.0
            if (now.decimalHour >= asr || now.decimalHour < fajr) AdhkarPeriod.EVENING else AdhkarPeriod.MORNING
        } else {
            state.adhkarPeriod
        }

        _uiState.update {
            it.copy(
                todayPrayers = cachedToday,
                currentZonedHour = now.decimalHour,
                nextPrayer = next,
                adhkarPeriod = autoPeriod,
            )
        }
    }

    private fun emitToast(message: String) {
        _snackbarMessages.tryEmit(message)
    }

    override fun onCleared() {
        super.onCleared()
        audioPlayer.release()
    }
}
