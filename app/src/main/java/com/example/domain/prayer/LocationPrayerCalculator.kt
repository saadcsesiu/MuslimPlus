package com.example.domain.prayer

import com.example.data.local.UserPreferences
import com.example.data.model.BangladeshDistricts
import com.example.data.model.District
import java.time.LocalDate
import java.time.ZoneId
import java.time.ZonedDateTime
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

data class LocationPrayerTimes(
    val date: LocalDate,
    val location: GeoLocation,
    val fajr: ZonedDateTime,
    val sunrise: ZonedDateTime,
    val dhuhr: ZonedDateTime,
    val asr: ZonedDateTime,
    val maghrib: ZonedDateTime,
    val isha: ZonedDateTime
) {
    fun timeFor(prayer: AzanPrayer): ZonedDateTime = when (prayer) {
        AzanPrayer.FAJR -> fajr
        AzanPrayer.DHUHR -> dhuhr
        AzanPrayer.ASR -> asr
        AzanPrayer.MAGHRIB -> maghrib
        AzanPrayer.ISHA -> isha
    }
}

/**
 * Location-aware offline astronomical prayer time calculator supporting both Bangladesh districts
 * (delegating to PrayerCalculationEngine for 100% parity) and arbitrary global coordinates/timezones.
 */
object LocationPrayerCalculator {

    private const val SUNRISE_SUNSET_ANGLE = -0.8333
    private const val DHUHR_AFTER_TRANSIT_MINUTES = 1L

    fun resolveEffectiveLocation(prefs: UserPreferences): GeoLocation {
        return when (prefs.locationMode) {
            LocationMode.DISTRICT -> {
                val district = BangladeshDistricts.findById(prefs.selectedDistrictId)
                GeoLocation(
                    labelBengali = "${district.nameBengali}, বাংলাদেশ",
                    labelEnglish = "${district.nameEnglish}, Bangladesh",
                    latitude = district.latitude,
                    longitude = district.longitude,
                    zoneId = PrayerCalculationEngine.DHAKA_ZONE
                )
            }
            LocationMode.GPS -> {
                val lat = prefs.gpsLatitude
                val lng = prefs.gpsLongitude
                if (lat != null && lng != null) {
                    val zone = runCatching { ZoneId.of(prefs.customZoneId) }
                        .getOrElse { ZoneId.systemDefault() }
                    GeoLocation(
                        labelBengali = prefs.gpsLocationLabel.ifBlank { "জিপিএস অবস্থান" },
                        labelEnglish = prefs.gpsLocationLabel.ifBlank { "GPS Location" },
                        latitude = lat,
                        longitude = lng,
                        zoneId = zone
                    )
                } else {
                    val district = BangladeshDistricts.findById(prefs.selectedDistrictId)
                    GeoLocation(
                        labelBengali = "${district.nameBengali}, বাংলাদেশ",
                        labelEnglish = "${district.nameEnglish}, Bangladesh",
                        latitude = district.latitude,
                        longitude = district.longitude,
                        zoneId = PrayerCalculationEngine.DHAKA_ZONE
                    )
                }
            }
            LocationMode.CUSTOM_COORDINATES -> {
                val zone = runCatching { ZoneId.of(prefs.customZoneId) }
                    .getOrElse { ZoneId.systemDefault() }
                GeoLocation(
                    labelBengali = prefs.customLocationLabel.ifBlank { "কাস্টম অবস্থান" },
                    labelEnglish = prefs.customLocationLabel.ifBlank { "Custom Location" },
                    latitude = prefs.customLatitude,
                    longitude = prefs.customLongitude,
                    zoneId = zone
                )
            }
        }
    }

    fun calculateForLocation(
        date: LocalDate,
        location: GeoLocation,
        method: PrayerCalculationMethod = PrayerCalculationMethod.KARACHI,
        asrMethod: AsrJuristicMethod = AsrJuristicMethod.HANAFI
    ): LocationPrayerTimes {
        if (location.zoneId == PrayerCalculationEngine.DHAKA_ZONE) {
            val schedule = PrayerCalculationEngine.calculateSchedule(
                date = date,
                district = District(
                    id = "resolved",
                    nameEnglish = location.labelEnglish,
                    nameBengali = location.labelBengali,
                    latitude = location.latitude,
                    longitude = location.longitude
                ),
                method = method,
                asrMethod = asrMethod
            )
            return LocationPrayerTimes(
                date = date,
                location = location,
                fajr = schedule.fajrStart,
                sunrise = schedule.sunrise,
                dhuhr = schedule.dhuhrStart,
                asr = schedule.asrStart,
                maghrib = schedule.maghribAndIftar,
                isha = schedule.ishaStart
            )
        }

        val zone = location.zoneId
        val noonInstant = date.atTime(12, 0).atZone(zone).toInstant()
        val utcOffsetHours = zone.rules.getOffset(noonInstant).totalSeconds / 3600.0
        val jd0 = julianDate(date)
        val lat = location.latitude.coerceIn(-65.0, 65.0)
        val lng = location.longitude

        val approxNoonJd = jd0 + (12.0 - lng / 15.0) / 24.0
        val transitHour1 = computeTransitHour(approxNoonJd, lng, utcOffsetHours)

        val fajrHour = refineEventHour(jd0, lat, lng, utcOffsetHours, -method.fajrAngle, isMorning = true, initialHour = 5.0)
        val sunriseHour = refineEventHour(jd0, lat, lng, utcOffsetHours, SUNRISE_SUNSET_ANGLE, isMorning = true, initialHour = 6.0)
        val transitHour = computeTransitHour(jd0 + (transitHour1 - utcOffsetHours) / 24.0, lng, utcOffsetHours)
        val asrHour = refineAsrHour(jd0, lat, lng, utcOffsetHours, asrMethod.shadowFactor, initialHour = 15.5)
        val sunsetHour = refineEventHour(jd0, lat, lng, utcOffsetHours, SUNRISE_SUNSET_ANGLE, isMorning = false, initialHour = 18.0)

        val fajr = hoursToZonedDateTime(date, fajrHour, zone)
        val sunrise = hoursToZonedDateTime(date, sunriseHour, zone)
        val transit = hoursToZonedDateTime(date, transitHour, zone)
        val dhuhr = transit.plusMinutes(DHUHR_AFTER_TRANSIT_MINUTES)
        val asr = hoursToZonedDateTime(date, asrHour, zone)
        val maghrib = hoursToZonedDateTime(date, sunsetHour, zone)
        val isha = if (method.ishaAngle != null) {
            val ishaHour = refineEventHour(jd0, lat, lng, utcOffsetHours, -method.ishaAngle, isMorning = false, initialHour = 19.5)
            hoursToZonedDateTime(date, ishaHour, zone)
        } else {
            maghrib.plusMinutes((method.ishaMinutesAfterMaghrib ?: 90).toLong())
        }

        return LocationPrayerTimes(
            date = date,
            location = location,
            fajr = fajr,
            sunrise = sunrise,
            dhuhr = dhuhr,
            asr = asr,
            maghrib = maghrib,
            isha = isha
        )
    }

    fun nextPrayerOccurrences(
        now: ZonedDateTime,
        location: GeoLocation,
        method: PrayerCalculationMethod,
        asrMethod: AsrJuristicMethod
    ): Map<AzanPrayer, ZonedDateTime> {
        val localNow = now.withZoneSameInstant(location.zoneId)
        val today = localNow.toLocalDate()
        val todayTimes = calculateForLocation(today, location, method, asrMethod)
        val tomorrowTimes = calculateForLocation(today.plusDays(1), location, method, asrMethod)

        return AzanPrayer.entries.associateWith { prayer ->
            val candidate = todayTimes.timeFor(prayer)
            if (candidate.isAfter(localNow)) candidate else tomorrowTimes.timeFor(prayer)
        }
    }

    private fun refineEventHour(
        jd0: Double,
        lat: Double,
        lng: Double,
        utcOffsetHours: Double,
        altitudeDeg: Double,
        isMorning: Boolean,
        initialHour: Double
    ): Double {
        var hour = initialHour
        repeat(2) {
            val jd = jd0 + (hour - utcOffsetHours) / 24.0
            val (_, decl, eqt) = solarPosition(jd)
            val transit = fixHour(12.0 + utcOffsetHours - lng / 15.0 - eqt)
            val ha = hourAngleHours(lat, decl, altitudeDeg)
            hour = if (isMorning) transit - ha else transit + ha
        }
        return hour
    }

    private fun refineAsrHour(
        jd0: Double,
        lat: Double,
        lng: Double,
        utcOffsetHours: Double,
        shadowFactor: Double,
        initialHour: Double
    ): Double {
        var hour = initialHour
        repeat(2) {
            val jd = jd0 + (hour - utcOffsetHours) / 24.0
            val (_, decl, eqt) = solarPosition(jd)
            val transit = fixHour(12.0 + utcOffsetHours - lng / 15.0 - eqt)
            val angle = deg(atan(1.0 / (shadowFactor + tan(rad(abs(lat - decl))))))
            val ha = hourAngleHours(lat, decl, angle)
            hour = transit + ha
        }
        return hour
    }

    private fun computeTransitHour(jd: Double, lng: Double, utcOffsetHours: Double): Double {
        val (_, _, eqt) = solarPosition(jd)
        return fixHour(12.0 + utcOffsetHours - lng / 15.0 - eqt)
    }

    private fun hourAngleHours(lat: Double, decl: Double, altitudeDeg: Double): Double {
        val numerator = sin(rad(altitudeDeg)) - sin(rad(lat)) * sin(rad(decl))
        val denominator = cos(rad(lat)) * cos(rad(decl))
        val cosHa = (numerator / denominator).coerceIn(-1.0, 1.0)
        return deg(acos(cosHa)) / 15.0
    }

    private fun solarPosition(jd: Double): Triple<Double, Double, Double> {
        val d = jd - 2451545.0
        val g = fixAngle(357.529 + 0.98560028 * d)
        val q = fixAngle(280.459 + 0.98564736 * d)
        val l = fixAngle(q + 1.915 * sin(rad(g)) + 0.020 * sin(rad(2.0 * g)))

        val e = 23.439 - 0.00000036 * d
        val ra = deg(atan2(cos(rad(e)) * sin(rad(l)), cos(rad(l)))) / 15.0
        val decl = deg(asin(sin(rad(e)) * sin(rad(l))))
        val eqt = (q / 15.0) - fixHour(ra)

        return Triple(ra, decl, eqt)
    }

    private fun julianDate(date: LocalDate): Double {
        var year = date.year
        var month = date.monthValue
        if (month <= 2) {
            year -= 1
            month += 12
        }
        val a = floor(year / 100.0)
        val b = 2.0 - a + floor(a / 4.0)
        return floor(365.25 * (year + 4716)) + floor(30.6001 * (month + 1)) + date.dayOfMonth + b - 1524.5
    }

    private fun hoursToZonedDateTime(date: LocalDate, hours: Double, zoneId: ZoneId): ZonedDateTime {
        val normalizedSeconds = (hours * 3600.0).roundToLong()
        return date.atStartOfDay(zoneId).plusSeconds(normalizedSeconds)
    }

    private fun rad(deg: Double): Double = Math.toRadians(deg)
    private fun deg(rad: Double): Double = Math.toDegrees(rad)

    private fun fixAngle(angle: Double): Double {
        var a = angle % 360.0
        if (a < 0) a += 360.0
        return a
    }

    private fun fixHour(hour: Double): Double {
        var h = hour % 24.0
        if (h < 0) h += 24.0
        return h
    }
}
