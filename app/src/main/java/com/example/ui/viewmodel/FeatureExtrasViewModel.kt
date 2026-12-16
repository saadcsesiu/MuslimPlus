package com.example.ui.viewmodel

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.local.PreferencesRepository
import com.example.data.local.UserPreferences
import com.example.domain.fasting.FastingDayInfo
import com.example.domain.fasting.FastingReminderEngine
import com.example.domain.fasting.FastingReminderTiming
import com.example.domain.fasting.ScheduledFastingReminder
import com.example.domain.prayer.AsrJuristicMethod
import com.example.domain.prayer.AzanPrayer
import com.example.domain.prayer.GeoLocation
import com.example.domain.prayer.GlobalCityPreset
import com.example.domain.prayer.LocationMode
import com.example.domain.prayer.LocationPrayerCalculator
import com.example.domain.prayer.LocationPrayerTimes
import com.example.domain.prayer.PrayerCalculationMethod
import com.example.domain.qibla.QiblaCalculator
import com.example.notifications.AzanAudioController
import com.example.notifications.DailyContentAlarmScheduler
import com.example.notifications.NotificationHelper
import com.example.notifications.PrayerAlarmScheduler
import com.example.sensors.OneShotLocationHelper
import java.time.ZoneId
import java.time.ZonedDateTime
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class FeatureExtrasUiState(
    val preferences: UserPreferences = UserPreferences(),
    val effectiveLocation: GeoLocation = LocationPrayerCalculator.resolveEffectiveLocation(UserPreferences()),
    val todayPrayerTimes: LocationPrayerTimes = LocationPrayerCalculator.calculateForLocation(
        date = ZonedDateTime.now().toLocalDate(),
        location = LocationPrayerCalculator.resolveEffectiveLocation(UserPreferences())
    ),
    val nextPrayerOccurrences: Map<AzanPrayer, ZonedDateTime> = emptyMap(),
    val upcomingFastingDays: List<FastingDayInfo> = emptyList(),
    val nextFastingReminder: ScheduledFastingReminder? = null,
    val qiblaBearingDegrees: Double = QiblaCalculator.calculateQiblaBearingDegrees(
        LocationPrayerCalculator.resolveEffectiveLocation(UserPreferences()).latitude,
        LocationPrayerCalculator.resolveEffectiveLocation(UserPreferences()).longitude
    ),
    val distanceToKaabaKm: Double = QiblaCalculator.calculateDistanceKm(
        LocationPrayerCalculator.resolveEffectiveLocation(UserPreferences()).latitude,
        LocationPrayerCalculator.resolveEffectiveLocation(UserPreferences()).longitude
    ),
    val qiblaCardinalBengali: String = QiblaCalculator.cardinalDirectionBengali(
        QiblaCalculator.calculateQiblaBearingDegrees(
            LocationPrayerCalculator.resolveEffectiveLocation(UserPreferences()).latitude,
            LocationPrayerCalculator.resolveEffectiveLocation(UserPreferences()).longitude
        )
    ),
    val isFetchingGps: Boolean = false,
    val gpsStatusMessage: String? = null,
    val playingPreviewPrayer: AzanPrayer? = null
)

class FeatureExtrasViewModel(
    private val appContext: Context,
    private val preferencesRepository: PreferencesRepository
) : ViewModel() {

    private val isFetchingGpsFlow = MutableStateFlow(false)
    private val gpsStatusMessageFlow = MutableStateFlow<String?>(null)

    init {
        NotificationHelper.ensureChannels(appContext)
        // Automatically keep AlarmManager + WorkManager synchronized whenever relevant prefs change
        viewModelScope.launch {
            preferencesRepository.userPreferencesFlow
                .distinctUntilChanged()
                .collect { prefs ->
                    PrayerAlarmScheduler.rescheduleAll(appContext, prefs)
                    DailyContentAlarmScheduler.rescheduleAll(appContext, prefs)
                }
        }
    }

    val uiState: StateFlow<FeatureExtrasUiState> = combine(
        preferencesRepository.userPreferencesFlow,
        isFetchingGpsFlow,
        gpsStatusMessageFlow,
        AzanAudioController.playingPrayerFlow
    ) { prefs, fetchingGps, gpsMsg, playingPreview ->
        val location = LocationPrayerCalculator.resolveEffectiveLocation(prefs)
        val now = ZonedDateTime.now(location.zoneId)
        val today = now.toLocalDate()
        val todayTimes = LocationPrayerCalculator.calculateForLocation(
            date = today,
            location = location,
            method = prefs.calculationMethod,
            asrMethod = prefs.asrJuristicMethod
        )
        val nextOccurrences = LocationPrayerCalculator.nextPrayerOccurrences(
            now = now,
            location = location,
            method = prefs.calculationMethod,
            asrMethod = prefs.asrJuristicMethod
        )
        val upcomingFasts = FastingReminderEngine.upcomingFastingDays(
            fromDate = today,
            daysAhead = 35,
            hijriAdjustmentDays = prefs.hijriAdjustmentDays,
            includeAyyamAlBeed = prefs.ayyamAlBeedEnabled,
            includeMondayThursday = prefs.mondayThursdayFastingEnabled
        )
        val nextFasting = if (prefs.fastingRemindersEnabled) {
            FastingReminderEngine.nextReminderTrigger(
                now = now,
                location = location,
                method = prefs.calculationMethod,
                asrMethod = prefs.asrJuristicMethod,
                hijriAdjustmentDays = prefs.hijriAdjustmentDays,
                includeAyyamAlBeed = prefs.ayyamAlBeedEnabled,
                includeMondayThursday = prefs.mondayThursdayFastingEnabled,
                timing = prefs.fastingReminderTiming,
                eveningHour = prefs.fastingReminderEveningHour,
                eveningMinute = prefs.fastingReminderEveningMinute,
                beforeSuhoorMinutes = prefs.fastingReminderBeforeSuhoorMinutes
            )
        } else {
            null
        }
        val bearing = QiblaCalculator.calculateQiblaBearingDegrees(location.latitude, location.longitude)
        val distanceKm = QiblaCalculator.calculateDistanceKm(location.latitude, location.longitude)

        FeatureExtrasUiState(
            preferences = prefs,
            effectiveLocation = location,
            todayPrayerTimes = todayTimes,
            nextPrayerOccurrences = nextOccurrences,
            upcomingFastingDays = upcomingFasts,
            nextFastingReminder = nextFasting,
            qiblaBearingDegrees = bearing,
            distanceToKaabaKm = distanceKm,
            qiblaCardinalBengali = QiblaCalculator.cardinalDirectionBengali(bearing),
            isFetchingGps = fetchingGps,
            gpsStatusMessage = gpsMsg,
            playingPreviewPrayer = playingPreview
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = FeatureExtrasUiState()
    )

    // --- Location Controls ---

    fun fetchGpsLocationOnce() {
        if (isFetchingGpsFlow.value) return
        viewModelScope.launch {
            isFetchingGpsFlow.value = true
            gpsStatusMessageFlow.value = "অবস্থান নির্ণয় করা হচ্ছে..."
            val result = OneShotLocationHelper.fetchCurrentLocation(appContext)
            result.onSuccess { loc ->
                preferencesRepository.updateGpsLocation(
                    latitude = loc.latitude,
                    longitude = loc.longitude,
                    label = loc.label,
                    zoneId = loc.zoneId
                )
                gpsStatusMessageFlow.value = "জিপিএস অবস্থান আপডেট হয়েছে: ${loc.label}"
            }.onFailure { err ->
                gpsStatusMessageFlow.value =
                    "জিপিএস অবস্থান পাওয়া যায়নি (${err.localizedMessage ?: "অনুমতি বা জিপিএস বন্ধ"})। ম্যানুয়াল অবস্থান ব্যবহার করুন।"
            }
            isFetchingGpsFlow.value = false
        }
    }

    fun selectDistrict(districtId: String) {
        viewModelScope.launch {
            preferencesRepository.updateDistrict(districtId)
            preferencesRepository.updateLocationMode(LocationMode.DISTRICT)
            gpsStatusMessageFlow.value = null
        }
    }

    fun selectGlobalCity(preset: GlobalCityPreset) {
        viewModelScope.launch {
            preferencesRepository.updateCustomLocation(
                latitude = preset.latitude,
                longitude = preset.longitude,
                label = "${preset.nameBengali} (${preset.nameEnglish})",
                zoneId = preset.zoneIdString
            )
            gpsStatusMessageFlow.value = null
        }
    }

    fun setCustomCoordinates(latitude: Double, longitude: Double, label: String, zoneId: String = ZoneId.systemDefault().id) {
        viewModelScope.launch {
            preferencesRepository.updateCustomLocation(
                latitude = latitude,
                longitude = longitude,
                label = label.ifBlank { "%.2f°, %.2f°".format(latitude, longitude) },
                zoneId = zoneId
            )
            gpsStatusMessageFlow.value = null
        }
    }

    fun onLocationPermissionDenied() {
        gpsStatusMessageFlow.value =
            "লোকেশন অনুমতি দেওয়া হয়নি। আপনি নিচ থেকে ম্যানুয়াল জেলা বা শহর নির্বাচন করতে পারেন।"
    }

    // --- Calculation Settings ---

    fun selectCalculationMethod(method: PrayerCalculationMethod) {
        viewModelScope.launch { preferencesRepository.updateCalculationMethod(method) }
    }

    fun selectAsrMethod(method: AsrJuristicMethod) {
        viewModelScope.launch { preferencesRepository.updateAsrJuristicMethod(method) }
    }

    // --- Azan Controls ---

    fun setMasterAzanEnabled(enabled: Boolean) {
        viewModelScope.launch { preferencesRepository.updateMasterAzanEnabled(enabled) }
    }

    fun setPrayerAzanEnabled(prayer: AzanPrayer, enabled: Boolean) {
        viewModelScope.launch { preferencesRepository.updatePrayerAzanEnabled(prayer, enabled) }
    }

    fun setAzanVolume(volume: Float) {
        AzanAudioController.updateVolume(volume)
        viewModelScope.launch { preferencesRepository.updateAzanVolume(volume) }
    }

    fun playTestAzan(prayer: AzanPrayer) {
        val currentVol = uiState.value.preferences.azanVolume
        AzanAudioController.playPreview(appContext, prayer, currentVol)
    }

    fun stopTestAzan() {
        AzanAudioController.stopPreview()
    }

    // --- Fasting Reminder Controls ---

    fun setFastingRemindersEnabled(enabled: Boolean) {
        viewModelScope.launch { preferencesRepository.updateFastingRemindersEnabled(enabled) }
    }

    fun setAyyamAlBeedEnabled(enabled: Boolean) {
        viewModelScope.launch { preferencesRepository.updateAyyamAlBeedEnabled(enabled) }
    }

    fun setMondayThursdayFastingEnabled(enabled: Boolean) {
        viewModelScope.launch { preferencesRepository.updateMondayThursdayFastingEnabled(enabled) }
    }

    fun setFastingReminderTiming(timing: FastingReminderTiming) {
        viewModelScope.launch { preferencesRepository.updateFastingReminderTiming(timing) }
    }

    fun setFastingEveningTime(hour: Int, minute: Int) {
        viewModelScope.launch { preferencesRepository.updateFastingEveningTime(hour, minute) }
    }

    fun setFastingBeforeSuhoorMinutes(minutes: Int) {
        viewModelScope.launch { preferencesRepository.updateFastingBeforeSuhoorMinutes(minutes) }
    }

    fun sendTestFastingNotification() {
        val upcoming = uiState.value.upcomingFastingDays.firstOrNull()
        if (upcoming != null) {
            NotificationHelper.showFastingNotification(
                context = appContext,
                title = FastingReminderEngine.buildNotificationTitle(upcoming),
                body = FastingReminderEngine.buildNotificationBody(upcoming)
            )
        } else {
            NotificationHelper.showFastingNotification(
                context = appContext,
                title = "🌙 রোযার রিমাইন্ডার সক্রিয়",
                body = "আসন্ন আইয়ামে বীজ এবং সোম-বৃহস্পতিবারের নফল রোযার আগে আপনাকে রিমাইন্ডার দেওয়া হবে।"
            )
        }
    }

    class Factory(
        private val appContext: Context,
        private val preferencesRepository: PreferencesRepository
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return FeatureExtrasViewModel(appContext, preferencesRepository) as T
        }
    }
}
