package com.example.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.doublePreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.data.model.BangladeshDistricts
import com.example.domain.fasting.FastingReminderTiming
import com.example.domain.prayer.AsrJuristicMethod
import com.example.domain.prayer.AzanPrayer
import com.example.domain.prayer.LocationMode
import com.example.domain.prayer.PrayerCalculationMethod
import java.time.ZoneId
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
    val hijriAdjustmentDays: Int = 0,
    // Location (GPS / Manual fallback)
    val locationMode: LocationMode = LocationMode.DISTRICT,
    val gpsLatitude: Double? = null,
    val gpsLongitude: Double? = null,
    val gpsLocationLabel: String = "",
    val customLatitude: Double = BangladeshDistricts.defaultDistrict.latitude,
    val customLongitude: Double = BangladeshDistricts.defaultDistrict.longitude,
    val customLocationLabel: String = "Dhaka, Bangladesh",
    val customZoneId: String = "Asia/Dhaka",
    // Azan notifications & individual controls
    val masterAzanEnabled: Boolean = false,
    val fajrAzanEnabled: Boolean = true,
    val dhuhrAzanEnabled: Boolean = true,
    val asrAzanEnabled: Boolean = true,
    val maghribAzanEnabled: Boolean = true,
    val ishaAzanEnabled: Boolean = true,
    val azanVolume: Float = 0.85f,
    // Fasting reminders (Ayyam al-Beed + Monday/Thursday)
    val fastingRemindersEnabled: Boolean = false,
    val ayyamAlBeedEnabled: Boolean = true,
    val mondayThursdayFastingEnabled: Boolean = true,
    val fastingReminderTiming: FastingReminderTiming = FastingReminderTiming.EVENING_BEFORE,
    val fastingReminderEveningHour: Int = 20,
    val fastingReminderEveningMinute: Int = 0,
    val fastingReminderBeforeSuhoorMinutes: Int = 45
) {
    fun isAzanEnabledFor(prayer: AzanPrayer): Boolean {
        if (!masterAzanEnabled) return false
        return isIndividualPrayerEnabled(prayer)
    }

    fun isIndividualPrayerEnabled(prayer: AzanPrayer): Boolean = when (prayer) {
        AzanPrayer.FAJR -> fajrAzanEnabled
        AzanPrayer.DHUHR -> dhuhrAzanEnabled
        AzanPrayer.ASR -> asrAzanEnabled
        AzanPrayer.MAGHRIB -> maghribAzanEnabled
        AzanPrayer.ISHA -> ishaAzanEnabled
    }
}

class PreferencesRepository(private val context: Context) {

    private object Keys {
        val DISTRICT_ID = stringPreferencesKey("selected_district_id")
        val CALCULATION_METHOD = stringPreferencesKey("calculation_method")
        val ASR_METHOD = stringPreferencesKey("asr_juristic_method")
        val USE_24_HOUR = booleanPreferencesKey("use_24_hour_format")
        val SHOW_BENGALI_DATE = booleanPreferencesKey("show_bengali_date")
        val SHOW_HIJRI_DATE = booleanPreferencesKey("show_hijri_date")
        val HIJRI_ADJUSTMENT = intPreferencesKey("hijri_adjustment_days")

        // Location keys
        val LOCATION_MODE = stringPreferencesKey("location_mode")
        val GPS_LATITUDE = doublePreferencesKey("gps_latitude")
        val GPS_LONGITUDE = doublePreferencesKey("gps_longitude")
        val GPS_LOCATION_LABEL = stringPreferencesKey("gps_location_label")
        val CUSTOM_LATITUDE = doublePreferencesKey("custom_latitude")
        val CUSTOM_LONGITUDE = doublePreferencesKey("custom_longitude")
        val CUSTOM_LOCATION_LABEL = stringPreferencesKey("custom_location_label")
        val CUSTOM_ZONE_ID = stringPreferencesKey("custom_zone_id")

        // Azan keys
        val MASTER_AZAN_ENABLED = booleanPreferencesKey("master_azan_enabled")
        val FAJR_AZAN_ENABLED = booleanPreferencesKey("fajr_azan_enabled")
        val DHUHR_AZAN_ENABLED = booleanPreferencesKey("dhuhr_azan_enabled")
        val ASR_AZAN_ENABLED = booleanPreferencesKey("asr_azan_enabled")
        val MAGHRIB_AZAN_ENABLED = booleanPreferencesKey("maghrib_azan_enabled")
        val ISHA_AZAN_ENABLED = booleanPreferencesKey("isha_azan_enabled")
        val AZAN_VOLUME = floatPreferencesKey("azan_volume")

        // Fasting reminder keys
        val FASTING_REMINDERS_ENABLED = booleanPreferencesKey("fasting_reminders_enabled")
        val AYYAM_AL_BEED_ENABLED = booleanPreferencesKey("ayyam_al_beed_enabled")
        val MON_THU_FASTING_ENABLED = booleanPreferencesKey("monday_thursday_fasting_enabled")
        val FASTING_REMINDER_TIMING = stringPreferencesKey("fasting_reminder_timing")
        val FASTING_EVENING_HOUR = intPreferencesKey("fasting_evening_hour")
        val FASTING_EVENING_MINUTE = intPreferencesKey("fasting_evening_minute")
        val FASTING_BEFORE_SUHOOR_MINUTES = intPreferencesKey("fasting_before_suhoor_minutes")

        // Deduplication keys
        val LAST_TRIGGERED_PRAYER_KEY = stringPreferencesKey("last_triggered_prayer_key")
        val LAST_TRIGGERED_FASTING_KEY = stringPreferencesKey("last_triggered_fasting_key")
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

        val locationMode = prefs[Keys.LOCATION_MODE]?.let {
            runCatching { LocationMode.valueOf(it) }.getOrNull()
        } ?: LocationMode.DISTRICT

        val fastingTiming = prefs[Keys.FASTING_REMINDER_TIMING]?.let {
            runCatching { FastingReminderTiming.valueOf(it) }.getOrNull()
        } ?: FastingReminderTiming.EVENING_BEFORE

        UserPreferences(
            selectedDistrictId = districtId,
            calculationMethod = calcMethod,
            asrJuristicMethod = asrMethod,
            use24HourFormat = use24h,
            showBengaliDate = showBengali,
            showHijriDate = showHijri,
            hijriAdjustmentDays = hijriAdj,
            locationMode = locationMode,
            gpsLatitude = prefs[Keys.GPS_LATITUDE],
            gpsLongitude = prefs[Keys.GPS_LONGITUDE],
            gpsLocationLabel = prefs[Keys.GPS_LOCATION_LABEL] ?: "",
            customLatitude = prefs[Keys.CUSTOM_LATITUDE] ?: BangladeshDistricts.defaultDistrict.latitude,
            customLongitude = prefs[Keys.CUSTOM_LONGITUDE] ?: BangladeshDistricts.defaultDistrict.longitude,
            customLocationLabel = prefs[Keys.CUSTOM_LOCATION_LABEL] ?: "Dhaka, Bangladesh",
            customZoneId = prefs[Keys.CUSTOM_ZONE_ID] ?: ZoneId.of("Asia/Dhaka").id,
            masterAzanEnabled = prefs[Keys.MASTER_AZAN_ENABLED] ?: false,
            fajrAzanEnabled = prefs[Keys.FAJR_AZAN_ENABLED] ?: true,
            dhuhrAzanEnabled = prefs[Keys.DHUHR_AZAN_ENABLED] ?: true,
            asrAzanEnabled = prefs[Keys.ASR_AZAN_ENABLED] ?: true,
            maghribAzanEnabled = prefs[Keys.MAGHRIB_AZAN_ENABLED] ?: true,
            ishaAzanEnabled = prefs[Keys.ISHA_AZAN_ENABLED] ?: true,
            azanVolume = (prefs[Keys.AZAN_VOLUME] ?: 0.85f).coerceIn(0f, 1f),
            fastingRemindersEnabled = prefs[Keys.FASTING_REMINDERS_ENABLED] ?: false,
            ayyamAlBeedEnabled = prefs[Keys.AYYAM_AL_BEED_ENABLED] ?: true,
            mondayThursdayFastingEnabled = prefs[Keys.MON_THU_FASTING_ENABLED] ?: true,
            fastingReminderTiming = fastingTiming,
            fastingReminderEveningHour = (prefs[Keys.FASTING_EVENING_HOUR] ?: 20).coerceIn(0, 23),
            fastingReminderEveningMinute = (prefs[Keys.FASTING_EVENING_MINUTE] ?: 0).coerceIn(0, 59),
            fastingReminderBeforeSuhoorMinutes = (prefs[Keys.FASTING_BEFORE_SUHOOR_MINUTES] ?: 45).coerceIn(10, 120)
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

    suspend fun updateLocationMode(mode: LocationMode) {
        context.dataStore.edit { it[Keys.LOCATION_MODE] = mode.name }
    }

    suspend fun updateGpsLocation(latitude: Double, longitude: Double, label: String, zoneId: String) {
        context.dataStore.edit {
            it[Keys.LOCATION_MODE] = LocationMode.GPS.name
            it[Keys.GPS_LATITUDE] = latitude
            it[Keys.GPS_LONGITUDE] = longitude
            it[Keys.GPS_LOCATION_LABEL] = label
            it[Keys.CUSTOM_ZONE_ID] = zoneId
        }
    }

    suspend fun updateCustomLocation(latitude: Double, longitude: Double, label: String, zoneId: String) {
        context.dataStore.edit {
            it[Keys.LOCATION_MODE] = LocationMode.CUSTOM_COORDINATES.name
            it[Keys.CUSTOM_LATITUDE] = latitude.coerceIn(-65.0, 65.0)
            it[Keys.CUSTOM_LONGITUDE] = longitude.coerceIn(-180.0, 180.0)
            it[Keys.CUSTOM_LOCATION_LABEL] = label
            it[Keys.CUSTOM_ZONE_ID] = zoneId
        }
    }

    suspend fun updateMasterAzanEnabled(enabled: Boolean) {
        context.dataStore.edit { it[Keys.MASTER_AZAN_ENABLED] = enabled }
    }

    suspend fun updatePrayerAzanEnabled(prayer: AzanPrayer, enabled: Boolean) {
        context.dataStore.edit { prefs ->
            when (prayer) {
                AzanPrayer.FAJR -> prefs[Keys.FAJR_AZAN_ENABLED] = enabled
                AzanPrayer.DHUHR -> prefs[Keys.DHUHR_AZAN_ENABLED] = enabled
                AzanPrayer.ASR -> prefs[Keys.ASR_AZAN_ENABLED] = enabled
                AzanPrayer.MAGHRIB -> prefs[Keys.MAGHRIB_AZAN_ENABLED] = enabled
                AzanPrayer.ISHA -> prefs[Keys.ISHA_AZAN_ENABLED] = enabled
            }
        }
    }

    suspend fun updateAzanVolume(volume: Float) {
        context.dataStore.edit { it[Keys.AZAN_VOLUME] = volume.coerceIn(0f, 1f) }
    }

    suspend fun updateFastingRemindersEnabled(enabled: Boolean) {
        context.dataStore.edit { it[Keys.FASTING_REMINDERS_ENABLED] = enabled }
    }

    suspend fun updateAyyamAlBeedEnabled(enabled: Boolean) {
        context.dataStore.edit { it[Keys.AYYAM_AL_BEED_ENABLED] = enabled }
    }

    suspend fun updateMondayThursdayFastingEnabled(enabled: Boolean) {
        context.dataStore.edit { it[Keys.MON_THU_FASTING_ENABLED] = enabled }
    }

    suspend fun updateFastingReminderTiming(timing: FastingReminderTiming) {
        context.dataStore.edit { it[Keys.FASTING_REMINDER_TIMING] = timing.name }
    }

    suspend fun updateFastingEveningTime(hour: Int, minute: Int) {
        context.dataStore.edit {
            it[Keys.FASTING_EVENING_HOUR] = hour.coerceIn(0, 23)
            it[Keys.FASTING_EVENING_MINUTE] = minute.coerceIn(0, 59)
        }
    }

    suspend fun updateFastingBeforeSuhoorMinutes(minutes: Int) {
        context.dataStore.edit {
            it[Keys.FASTING_BEFORE_SUHOOR_MINUTES] = minutes.coerceIn(10, 120)
        }
    }

    /**
     * Atomic deduplication check so the same prayer occurrence cannot trigger twice.
     * Returns true if this key has not yet been recorded.
     */
    suspend fun markPrayerTriggeredIfNew(occurrenceKey: String): Boolean {
        var isNew = false
        context.dataStore.edit { prefs ->
            if (prefs[Keys.LAST_TRIGGERED_PRAYER_KEY] != occurrenceKey) {
                prefs[Keys.LAST_TRIGGERED_PRAYER_KEY] = occurrenceKey
                isNew = true
            }
        }
        return isNew
    }

    /**
     * Atomic deduplication check so the same fasting reminder cannot fire twice.
     */
    suspend fun markFastingTriggeredIfNew(fastingKey: String): Boolean {
        var isNew = false
        context.dataStore.edit { prefs ->
            if (prefs[Keys.LAST_TRIGGERED_FASTING_KEY] != fastingKey) {
                prefs[Keys.LAST_TRIGGERED_FASTING_KEY] = fastingKey
                isNew = true
            }
        }
        return isNew
    }
}
