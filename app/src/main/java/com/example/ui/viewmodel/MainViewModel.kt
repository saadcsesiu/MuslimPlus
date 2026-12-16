package com.example.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.local.PreferencesRepository
import com.example.data.local.UserPreferences
import com.example.data.model.BangladeshDistricts
import com.example.data.model.District
import com.example.domain.calendar.BengaliCalendar
import com.example.domain.calendar.BengaliDate
import com.example.domain.calendar.HijriCalendar
import com.example.domain.calendar.HijriDate
import com.example.domain.prayer.AsrJuristicMethod
import com.example.domain.prayer.CurrentPrayerStatus
import com.example.domain.prayer.DailyPrayerSchedule
import com.example.domain.prayer.PrayerCalculationEngine
import com.example.domain.prayer.PrayerCalculationMethod
import java.time.Clock
import java.time.LocalDate
import java.time.ZonedDateTime
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class PrayerUiState(
    val preferences: UserPreferences = UserPreferences(),
    val district: District = BangladeshDistricts.defaultDistrict,
    val nowInDhaka: ZonedDateTime = ZonedDateTime.now(PrayerCalculationEngine.DHAKA_ZONE),
    val currentStatus: CurrentPrayerStatus = PrayerCalculationEngine.resolveCurrentStatus(
        ZonedDateTime.now(PrayerCalculationEngine.DHAKA_ZONE),
        BangladeshDistricts.defaultDistrict
    ),
    val homeBengaliDate: BengaliDate = BengaliCalendar.fromGregorian(
        ZonedDateTime.now(PrayerCalculationEngine.DHAKA_ZONE).toLocalDate()
    ),
    val homeHijriDate: HijriDate = HijriCalendar.fromGregorian(
        ZonedDateTime.now(PrayerCalculationEngine.DHAKA_ZONE).toLocalDate()
    ),
    val selectedScheduleDate: LocalDate = ZonedDateTime.now(PrayerCalculationEngine.DHAKA_ZONE).toLocalDate(),
    val selectedSchedule: DailyPrayerSchedule = PrayerCalculationEngine.calculateSchedule(
        ZonedDateTime.now(PrayerCalculationEngine.DHAKA_ZONE).toLocalDate(),
        BangladeshDistricts.defaultDistrict
    ),
    val selectedScheduleBengaliDate: BengaliDate = BengaliCalendar.fromGregorian(
        ZonedDateTime.now(PrayerCalculationEngine.DHAKA_ZONE).toLocalDate()
    ),
    val selectedScheduleHijriDate: HijriDate = HijriCalendar.fromGregorian(
        ZonedDateTime.now(PrayerCalculationEngine.DHAKA_ZONE).toLocalDate()
    )
)

class MainViewModel(
    private val preferencesRepository: PreferencesRepository,
    private val clock: Clock = Clock.system(PrayerCalculationEngine.DHAKA_ZONE)
) : ViewModel() {

    private val dhakaClock: Clock = clock.withZone(PrayerCalculationEngine.DHAKA_ZONE)
    private val nowFlow = MutableStateFlow(ZonedDateTime.now(dhakaClock))
    private val selectedScheduleDateFlow = MutableStateFlow(ZonedDateTime.now(dhakaClock).toLocalDate())

    val uiState: StateFlow<PrayerUiState> = combine(
        preferencesRepository.userPreferencesFlow,
        nowFlow,
        selectedScheduleDateFlow
    ) { prefs, nowInDhaka, scheduleDate ->
        val district = BangladeshDistricts.findById(prefs.selectedDistrictId)
        val status = PrayerCalculationEngine.resolveCurrentStatus(
            nowInDhaka = nowInDhaka,
            district = district,
            method = prefs.calculationMethod,
            asrMethod = prefs.asrJuristicMethod
        )
        val todayDate = nowInDhaka.toLocalDate()
        val selectedSchedule = PrayerCalculationEngine.calculateSchedule(
            date = scheduleDate,
            district = district,
            method = prefs.calculationMethod,
            asrMethod = prefs.asrJuristicMethod
        )
        PrayerUiState(
            preferences = prefs,
            district = district,
            nowInDhaka = nowInDhaka,
            currentStatus = status,
            homeBengaliDate = BengaliCalendar.fromGregorian(todayDate),
            homeHijriDate = HijriCalendar.fromGregorian(todayDate, prefs.hijriAdjustmentDays),
            selectedScheduleDate = scheduleDate,
            selectedSchedule = selectedSchedule,
            selectedScheduleBengaliDate = BengaliCalendar.fromGregorian(scheduleDate),
            selectedScheduleHijriDate = HijriCalendar.fromGregorian(scheduleDate, prefs.hijriAdjustmentDays)
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = PrayerUiState()
    )

    fun refreshNow() {
        val prevDate = nowFlow.value.toLocalDate()
        val updated = ZonedDateTime.now(dhakaClock)
        nowFlow.value = updated
        // If midnight rolled over while user was viewing "today", keep selected schedule synced to new today
        if (selectedScheduleDateFlow.value == prevDate && updated.toLocalDate() != prevDate) {
            selectedScheduleDateFlow.value = updated.toLocalDate()
        }
    }

    fun previousDaySchedule() {
        selectedScheduleDateFlow.value = selectedScheduleDateFlow.value.minusDays(1)
    }

    fun nextDaySchedule() {
        selectedScheduleDateFlow.value = selectedScheduleDateFlow.value.plusDays(1)
    }

    fun resetScheduleToToday() {
        selectedScheduleDateFlow.value = ZonedDateTime.now(dhakaClock).toLocalDate()
    }

    fun selectDistrict(districtId: String) {
        viewModelScope.launch {
            preferencesRepository.updateDistrict(districtId)
        }
    }

    fun selectCalculationMethod(method: PrayerCalculationMethod) {
        viewModelScope.launch {
            preferencesRepository.updateCalculationMethod(method)
        }
    }

    fun selectAsrMethod(method: AsrJuristicMethod) {
        viewModelScope.launch {
            preferencesRepository.updateAsrJuristicMethod(method)
        }
    }

    fun setUse24HourFormat(use24Hour: Boolean) {
        viewModelScope.launch {
            preferencesRepository.updateUse24HourFormat(use24Hour)
        }
    }

    fun setShowBengaliDate(show: Boolean) {
        viewModelScope.launch {
            preferencesRepository.updateShowBengaliDate(show)
        }
    }

    fun setShowHijriDate(show: Boolean) {
        viewModelScope.launch {
            preferencesRepository.updateShowHijriDate(show)
        }
    }

    fun setHijriAdjustment(days: Int) {
        viewModelScope.launch {
            preferencesRepository.updateHijriAdjustment(days)
        }
    }

    fun setQuranNotificationsEnabled(enabled: Boolean) {
        viewModelScope.launch {
            preferencesRepository.updateQuranNotificationsEnabled(enabled)
        }
    }

    fun setHadisNotificationsEnabled(enabled: Boolean) {
        viewModelScope.launch {
            preferencesRepository.updateHadisNotificationsEnabled(enabled)
        }
    }

    fun togglePinnedDua(duaId: Int) {
        viewModelScope.launch {
            preferencesRepository.togglePinnedDua(duaId)
        }
    }

    fun setDuaPinned(duaId: Int, pinned: Boolean) {
        viewModelScope.launch {
            preferencesRepository.setDuaPinned(duaId, pinned)
        }
    }

    class Factory(
        private val preferencesRepository: PreferencesRepository
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return MainViewModel(preferencesRepository) as T
        }
    }
}
