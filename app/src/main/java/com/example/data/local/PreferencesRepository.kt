package com.example.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.data.model.BangladeshDistricts
import com.example.domain.prayer.AsrJuristicMethod
import com.example.domain.prayer.PrayerCalculationMethod
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "muslim_plus_prefs")

data class UserPreferences(
    val selectedDistrictId: String = BangladeshDistricts.defaultDistrict.id,
    val calculationMethod: PrayerCalculationMethod = PrayerCalculationMethod.KARACHI,
    val asrJuristicMethod: AsrJuristicMethod = AsrJuristicMethod.HANAFI,
    val use24HourFormat: Boolean = false,
    val showBengaliDate: Boolean = true,
    val showHijriDate: Boolean = true,
    val hijriAdjustmentDays: Int = 0
)

class PreferencesRepository(private val context: Context) {

    private object Keys {
        val DISTRICT_ID = stringPreferencesKey("selected_district_id")
        val CALCULATION_METHOD = stringPreferencesKey("calculation_method")
        val ASR_METHOD = stringPreferencesKey("asr_juristic_method")
        val USE_24_HOUR = booleanPreferencesKey("use_24_hour_format")
        val SHOW_BENGALI_DATE = booleanPreferencesKey("show_bengali_date")
        val SHOW_HIJRI_DATE = booleanPreferencesKey("show_hijri_date")
        val HIJRI_ADJUSTMENT = intPreferencesKey("hijri_adjustment_days")
    }

    val userPreferencesFlow: Flow<UserPreferences> = context.dataStore.data.map { prefs ->
        val districtId = prefs[Keys.DISTRICT_ID] ?: BangladeshDistricts.defaultDistrict.id
        val calcMethod = prefs[Keys.CALCULATION_METHOD]?.let { name ->
            runCatching { PrayerCalculationMethod.valueOf(name) }.getOrNull()
        } ?: PrayerCalculationMethod.KARACHI
        val asrMethod = prefs[Keys.ASR_METHOD]?.let { name ->
            runCatching { AsrJuristicMethod.valueOf(name) }.getOrNull()
        } ?: AsrJuristicMethod.HANAFI
        val use24h = prefs[Keys.USE_24_HOUR] ?: false
        val showBengali = prefs[Keys.SHOW_BENGALI_DATE] ?: true
        val showHijri = prefs[Keys.SHOW_HIJRI_DATE] ?: true
        val hijriAdj = (prefs[Keys.HIJRI_ADJUSTMENT] ?: 0).coerceIn(-2, 2)

        UserPreferences(
            selectedDistrictId = districtId,
            calculationMethod = calcMethod,
            asrJuristicMethod = asrMethod,
            use24HourFormat = use24h,
            showBengaliDate = showBengali,
            showHijriDate = showHijri,
            hijriAdjustmentDays = hijriAdj
        )
    }

    suspend fun updateDistrict(districtId: String) {
        context.dataStore.edit { it[Keys.DISTRICT_ID] = districtId }
    }

    suspend fun updateCalculationMethod(method: PrayerCalculationMethod) {
        context.dataStore.edit { it[Keys.CALCULATION_METHOD] = method.name }
    }

    suspend fun updateAsrJuristicMethod(method: AsrJuristicMethod) {
        context.dataStore.edit { it[Keys.ASR_METHOD] = method.name }
    }

    suspend fun updateUse24HourFormat(use24Hour: Boolean) {
        context.dataStore.edit { it[Keys.USE_24_HOUR] = use24Hour }
    }

    suspend fun updateShowBengaliDate(show: Boolean) {
        context.dataStore.edit { it[Keys.SHOW_BENGALI_DATE] = show }
    }

    suspend fun updateShowHijriDate(show: Boolean) {
        context.dataStore.edit { it[Keys.SHOW_HIJRI_DATE] = show }
    }

    suspend fun updateHijriAdjustment(days: Int) {
        context.dataStore.edit { it[Keys.HIJRI_ADJUSTMENT] = days.coerceIn(-2, 2) }
    }
}
