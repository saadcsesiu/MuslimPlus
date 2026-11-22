package com.example.domain.prayer

import com.example.data.model.District
import java.time.Duration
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

enum class PrayerCalculationMethod(
    val displayNameBengali: String,
    val displayNameEnglish: String,
    val fajrAngle: Double,
    val ishaAngle: Double?,
    val ishaMinutesAfterMaghrib: Int? = null
) {
    KARACHI(
        displayNameBengali = "করাচি বিশ্ববিদ্যালয় (বাংলাদেশ স্ট্যান্ডার্ড ১৮°/১৮°)",
        displayNameEnglish = "University of Islamic Sciences, Karachi (18° / 18°)",
        fajrAngle = 18.0,
        ishaAngle = 18.0
    ),
    MWL(
        displayNameBengali = "মুসলিম ওয়ার্ল্ড লীগ (১৮°/১৭°)",
        displayNameEnglish = "Muslim World League (18° / 17°)",
        fajrAngle = 18.0,
        ishaAngle = 17.0
    ),
    ISNA(
        displayNameBengali = "ইসলামিক সোসাইটি অব নর্থ আমেরিকা (১৫°/১৫°)",
        displayNameEnglish = "ISNA (15° / 15°)",
        fajrAngle = 15.0,
        ishaAngle = 15.0
    ),
    EGYPTIAN(
        displayNameBengali = "ইজিপশিয়ান জেনারেল অথরিটি (১৯.৫°/১৭.৫°)",
        displayNameEnglish = "Egyptian General Authority (19.5° / 17.5°)",
        fajrAngle = 19.5,
        ishaAngle = 17.5
    ),
    UMM_AL_QURA(
        displayNameBengali = "উম্মুল কুরা, মক্কা (১৮.৫° / মাগরিব+৯০মি.)",
        displayNameEnglish = "Umm Al-Qura, Makkah (18.5° / 90m)",
        fajrAngle = 18.5,
        ishaAngle = null,
        ishaMinutesAfterMaghrib = 90
    )
}

enum class AsrJuristicMethod(
    val displayNameBengali: String,
    val displayNameEnglish: String,
    val shadowFactor: Double
) {
    HANAFI(
        displayNameBengali = "হানাফি (ছায়া ২ গুণ - বাংলাদেশ প্রচলিত)",
        displayNameEnglish = "Hanafi (2x shadow)",
        shadowFactor = 2.0
    ),
    SHAFI_STANDARD(
        displayNameBengali = "শাফেয়ী / জমহুর (ছায়া ১ গুণ)",
        displayNameEnglish = "Standard / Shafi / Maliki / Hanbali (1x shadow)",
        shadowFactor = 1.0
    )
}

data class ProhibitedPeriod(
    val titleBengali: String,
    val descriptionBengali: String,
    val start: ZonedDateTime,
    val end: ZonedDateTime
)

data class DailyPrayerSchedule(
    val date: LocalDate,
    val district: District,
    val suhoorEnd: ZonedDateTime,
    val fajrStart: ZonedDateTime,
    val sunrise: ZonedDateTime,
    val solarTransit: ZonedDateTime,
    val dhuhrStart: ZonedDateTime,
    val asrStart: ZonedDateTime,
    val maghribAndIftar: ZonedDateTime,
    val ishaStart: ZonedDateTime,
    val tahajjudStart: ZonedDateTime,
    val tahajjudEnd: ZonedDateTime,
    val prohibitedPeriods: List<ProhibitedPeriod>
)

data class CurrentPrayerStatus(
    val currentTitleBengali: String,
    val currentSubtitleBengali: String,
    val isProhibitedNow: Boolean,
    val currentStart: ZonedDateTime,
    val currentEnd: ZonedDateTime,
    val remainingTime: Duration,
    val nextPrayerTitleBengali: String,
    val nextPrayerTime: ZonedDateTime,
    val timeUntilNextPrayer: Duration,
    val todaySchedule: DailyPrayerSchedule
)

/**
 * Pure offline astronomical prayer calculation engine anchored to Asia/Dhaka (Bangladesh Standard Time, UTC+6).
 * Deterministic and reliable across +/- 100+ years, leap years, midnight rollovers, and device timezone changes.
 */
object PrayerCalculationEngine {

    val DHAKA_ZONE: ZoneId = ZoneId.of("Asia/Dhaka")
    private const val DHAKA_UTC_OFFSET_HOURS = 6.0
    private const val SUNRISE_SUNSET_ANGLE = -0.8333
    private const val SUNRISE_PROHIBITED_MINUTES = 15L
    private const val ZAWAL_BEFORE_TRANSIT_MINUTES = 5L
    private const val DHUHR_AFTER_TRANSIT_MINUTES = 1L
    private const val SUNSET_PROHIBITED_MINUTES = 15L

    fun calculateSchedule(
        date: LocalDate,
        district: District,
        method: PrayerCalculationMethod = PrayerCalculationMethod.KARACHI,
        asrMethod: AsrJuristicMethod = AsrJuristicMethod.HANAFI
    ): DailyPrayerSchedule {
        val todayBase = computeBaseDay(date, district, method, asrMethod)
        val tomorrowBase = computeBaseDay(date.plusDays(1), district, method, asrMethod)

        // Last third of the night following today's Maghrib until tomorrow's Fajr
        val nightDuration = Duration.between(todayBase.maghrib, tomorrowBase.fajr)
        val tahajjudStart = todayBase.maghrib.plus(nightDuration.multipliedBy(2).dividedBy(3))
        val tahajjudEnd = tomorrowBase.fajr

        val prohibitedPeriods = listOf(
            ProhibitedPeriod(
                titleBengali = "সূর্যোদয় কালীন নিষিদ্ধ সময়",
                descriptionBengali = "সূর্যোদয় থেকে সূর্য কিছুটা উপরে ওঠা পর্যন্ত",
                start = todayBase.sunrise,
                end = todayBase.sunrise.plusMinutes(SUNRISE_PROHIBITED_MINUTES)
            ),
            ProhibitedPeriod(
                titleBengali = "দ্বিপ্রহর (যাওয়াল) নিষিদ্ধ সময়",
                descriptionBengali = "সূর্য ঠিক মাথার উপর অবস্থানের সময়",
                start = todayBase.transit.minusMinutes(ZAWAL_BEFORE_TRANSIT_MINUTES),
                end = todayBase.dhuhr
            ),
            ProhibitedPeriod(
                titleBengali = "সূর্যাস্ত কালীন নিষিদ্ধ সময়",
                descriptionBengali = "সূর্য লালচে হয়ে অস্ত যাওয়ার পূর্ব মুহূর্ত",
                start = todayBase.maghrib.minusMinutes(SUNSET_PROHIBITED_MINUTES),
                end = todayBase.maghrib
            )
        )

        return DailyPrayerSchedule(
            date = date,
            district = district,
            suhoorEnd = todayBase.fajr,
            fajrStart = todayBase.fajr,
            sunrise = todayBase.sunrise,
            solarTransit = todayBase.transit,
            dhuhrStart = todayBase.dhuhr,
            asrStart = todayBase.asr,
            maghribAndIftar = todayBase.maghrib,
            ishaStart = todayBase.isha,
            tahajjudStart = tahajjudStart,
            tahajjudEnd = tahajjudEnd,
            prohibitedPeriods = prohibitedPeriods
        )
    }

    fun resolveCurrentStatus(
        nowInDhaka: ZonedDateTime,
        district: District,
        method: PrayerCalculationMethod = PrayerCalculationMethod.KARACHI,
        asrMethod: AsrJuristicMethod = AsrJuristicMethod.HANAFI
    ): CurrentPrayerStatus {
        val dhakaNow = nowInDhaka.withZoneSameInstant(DHAKA_ZONE)
        val today = dhakaNow.toLocalDate()

        val yesterdaySchedule = calculateSchedule(today.minusDays(1), district, method, asrMethod)
        val todaySchedule = calculateSchedule(today, district, method, asrMethod)
        val tomorrowSchedule = calculateSchedule(today.plusDays(1), district, method, asrMethod)

        val sunriseProhibitedEnd = todaySchedule.sunrise.plusMinutes(SUNRISE_PROHIBITED_MINUTES)
        val zawalStart = todaySchedule.solarTransit.minusMinutes(ZAWAL_BEFORE_TRANSIT_MINUTES)
        val sunsetProhibitedStart = todaySchedule.maghribAndIftar.minusMinutes(SUNSET_PROHIBITED_MINUTES)

        return when {
            // Between midnight and yesterday's Tahajjud start -> Isha from yesterday
            dhakaNow.isBefore(yesterdaySchedule.tahajjudStart) -> {
                CurrentPrayerStatus(
                    currentTitleBengali = "ইশা",
                    currentSubtitleBengali = "রাতের ইবাদতের সময়",
                    isProhibitedNow = false,
                    currentStart = yesterdaySchedule.ishaStart,
                    currentEnd = todaySchedule.fajrStart,
                    remainingTime = Duration.between(dhakaNow, todaySchedule.fajrStart),
                    nextPrayerTitleBengali = "তাহাজ্জুদ",
                    nextPrayerTime = yesterdaySchedule.tahajjudStart,
                    timeUntilNextPrayer = Duration.between(dhakaNow, yesterdaySchedule.tahajjudStart),
                    todaySchedule = todaySchedule
                )
            }
            // Between yesterday's Tahajjud start and today's Fajr -> Tahajjud (last third of night)
            dhakaNow.isBefore(todaySchedule.fajrStart) -> {
                CurrentPrayerStatus(
                    currentTitleBengali = "তাহাজ্জুদ",
                    currentSubtitleBengali = "রাতের শেষ তৃতীয়াংশ • সাহরীর শেষ সময় পর্যন্ত",
                    isProhibitedNow = false,
                    currentStart = yesterdaySchedule.tahajjudStart,
                    currentEnd = todaySchedule.fajrStart,
                    remainingTime = Duration.between(dhakaNow, todaySchedule.fajrStart),
                    nextPrayerTitleBengali = "ফজর",
                    nextPrayerTime = todaySchedule.fajrStart,
                    timeUntilNextPrayer = Duration.between(dhakaNow, todaySchedule.fajrStart),
                    todaySchedule = todaySchedule
                )
            }
            // Fajr active
            dhakaNow.isBefore(todaySchedule.sunrise) -> {
                CurrentPrayerStatus(
                    currentTitleBengali = "ফজর",
                    currentSubtitleBengali = "সূর্যোদয় পর্যন্ত ফজরের ওয়াক্ত",
                    isProhibitedNow = false,
                    currentStart = todaySchedule.fajrStart,
                    currentEnd = todaySchedule.sunrise,
                    remainingTime = Duration.between(dhakaNow, todaySchedule.sunrise),
                    nextPrayerTitleBengali = "ইশরাক",
                    nextPrayerTime = sunriseProhibitedEnd,
                    timeUntilNextPrayer = Duration.between(dhakaNow, sunriseProhibitedEnd),
                    todaySchedule = todaySchedule
                )
            }
            // Sunrise prohibited window
            dhakaNow.isBefore(sunriseProhibitedEnd) -> {
                CurrentPrayerStatus(
                    currentTitleBengali = "নিষিদ্ধ সময় (সূর্যোদয়)",
                    currentSubtitleBengali = "এই সময়ে যেকোনো নামাজ পড়া নিষেধ",
                    isProhibitedNow = true,
                    currentStart = todaySchedule.sunrise,
                    currentEnd = sunriseProhibitedEnd,
                    remainingTime = Duration.between(dhakaNow, sunriseProhibitedEnd),
                    nextPrayerTitleBengali = "ইশরাক",
                    nextPrayerTime = sunriseProhibitedEnd,
                    timeUntilNextPrayer = Duration.between(dhakaNow, sunriseProhibitedEnd),
                    todaySchedule = todaySchedule
                )
            }
            // Ishraq / Duha window
            dhakaNow.isBefore(zawalStart) -> {
                CurrentPrayerStatus(
                    currentTitleBengali = "ইশরাক ও চাশত",
                    currentSubtitleBengali = "নফল ইশরাক ও দুহা নামাজের সময়",
                    isProhibitedNow = false,
                    currentStart = sunriseProhibitedEnd,
                    currentEnd = zawalStart,
                    remainingTime = Duration.between(dhakaNow, zawalStart),
                    nextPrayerTitleBengali = "যোহর",
                    nextPrayerTime = todaySchedule.dhuhrStart,
                    timeUntilNextPrayer = Duration.between(dhakaNow, todaySchedule.dhuhrStart),
                    todaySchedule = todaySchedule
                )
            }
            // Zawal prohibited window
            dhakaNow.isBefore(todaySchedule.dhuhrStart) -> {
                CurrentPrayerStatus(
                    currentTitleBengali = "নিষিদ্ধ সময় (যাওয়াল)",
                    currentSubtitleBengali = "দ্বিপ্রহরের নিষিদ্ধ সময় চলছে",
                    isProhibitedNow = true,
                    currentStart = zawalStart,
                    currentEnd = todaySchedule.dhuhrStart,
                    remainingTime = Duration.between(dhakaNow, todaySchedule.dhuhrStart),
                    nextPrayerTitleBengali = "যোহর",
                    nextPrayerTime = todaySchedule.dhuhrStart,
                    timeUntilNextPrayer = Duration.between(dhakaNow, todaySchedule.dhuhrStart),
                    todaySchedule = todaySchedule
                )
            }
            // Dhuhr active
            dhakaNow.isBefore(todaySchedule.asrStart) -> {
                CurrentPrayerStatus(
                    currentTitleBengali = "যোহর",
                    currentSubtitleBengali = "আসর শুরু হওয়ার পূর্ব পর্যন্ত",
                    isProhibitedNow = false,
                    currentStart = todaySchedule.dhuhrStart,
                    currentEnd = todaySchedule.asrStart,
                    remainingTime = Duration.between(dhakaNow, todaySchedule.asrStart),
                    nextPrayerTitleBengali = "আসর",
                    nextPrayerTime = todaySchedule.asrStart,
                    timeUntilNextPrayer = Duration.between(dhakaNow, todaySchedule.asrStart),
                    todaySchedule = todaySchedule
                )
            }
            // Asr active (normal window)
            dhakaNow.isBefore(sunsetProhibitedStart) -> {
                CurrentPrayerStatus(
                    currentTitleBengali = "আসর",
                    currentSubtitleBengali = "সূর্যাস্তের পূর্বেই আদায় করা উত্তম",
                    isProhibitedNow = false,
                    currentStart = todaySchedule.asrStart,
                    currentEnd = todaySchedule.maghribAndIftar,
                    remainingTime = Duration.between(dhakaNow, todaySchedule.maghribAndIftar),
                    nextPrayerTitleBengali = "মাগরিব",
                    nextPrayerTime = todaySchedule.maghribAndIftar,
                    timeUntilNextPrayer = Duration.between(dhakaNow, todaySchedule.maghribAndIftar),
                    todaySchedule = todaySchedule
                )
            }
            // Sunset prohibited window (last 15 mins before Maghrib)
            dhakaNow.isBefore(todaySchedule.maghribAndIftar) -> {
                CurrentPrayerStatus(
                    currentTitleBengali = "নিষিদ্ধ সময় (সূর্যাস্ত)",
                    currentSubtitleBengali = "নফল নিষিদ্ধ (আজকের আসর সূর্যাস্ত পর্যন্ত আদায়যোগ্য)",
                    isProhibitedNow = true,
                    currentStart = sunsetProhibitedStart,
                    currentEnd = todaySchedule.maghribAndIftar,
                    remainingTime = Duration.between(dhakaNow, todaySchedule.maghribAndIftar),
                    nextPrayerTitleBengali = "মাগরিব",
                    nextPrayerTime = todaySchedule.maghribAndIftar,
                    timeUntilNextPrayer = Duration.between(dhakaNow, todaySchedule.maghribAndIftar),
                    todaySchedule = todaySchedule
                )
            }
            // Maghrib active
            dhakaNow.isBefore(todaySchedule.ishaStart) -> {
                CurrentPrayerStatus(
                    currentTitleBengali = "মাগরিব",
                    currentSubtitleBengali = "ইশা শুরু হওয়ার পূর্ব পর্যন্ত",
                    isProhibitedNow = false,
                    currentStart = todaySchedule.maghribAndIftar,
                    currentEnd = todaySchedule.ishaStart,
                    remainingTime = Duration.between(dhakaNow, todaySchedule.ishaStart),
                    nextPrayerTitleBengali = "ইশা",
                    nextPrayerTime = todaySchedule.ishaStart,
                    timeUntilNextPrayer = Duration.between(dhakaNow, todaySchedule.ishaStart),
                    todaySchedule = todaySchedule
                )
            }
            // Isha active (before Tahajjud start)
            dhakaNow.isBefore(todaySchedule.tahajjudStart) -> {
                CurrentPrayerStatus(
                    currentTitleBengali = "ইশা",
                    currentSubtitleBengali = "রাতের শেষ তৃতীয়াংশে তাহাজ্জুদ শুরু",
                    isProhibitedNow = false,
                    currentStart = todaySchedule.ishaStart,
                    currentEnd = tomorrowSchedule.fajrStart,
                    remainingTime = Duration.between(dhakaNow, tomorrowSchedule.fajrStart),
                    nextPrayerTitleBengali = "তাহাজ্জুদ",
                    nextPrayerTime = todaySchedule.tahajjudStart,
                    timeUntilNextPrayer = Duration.between(dhakaNow, todaySchedule.tahajjudStart),
                    todaySchedule = todaySchedule
                )
            }
            // Late night after Tahajjud start (if Tahajjud happens before midnight, rare at high latitudes, included for completeness)
            else -> {
                CurrentPrayerStatus(
                    currentTitleBengali = "তাহাজ্জুদ",
                    currentSubtitleBengali = "সাহরীর শেষ সময় পর্যন্ত",
                    isProhibitedNow = false,
                    currentStart = todaySchedule.tahajjudStart,
                    currentEnd = tomorrowSchedule.fajrStart,
                    remainingTime = Duration.between(dhakaNow, tomorrowSchedule.fajrStart),
                    nextPrayerTitleBengali = "ফজর",
                    nextPrayerTime = tomorrowSchedule.fajrStart,
                    timeUntilNextPrayer = Duration.between(dhakaNow, tomorrowSchedule.fajrStart),
                    todaySchedule = todaySchedule
                )
            }
        }
    }

    private data class BaseDayTimes(
        val fajr: ZonedDateTime,
        val sunrise: ZonedDateTime,
        val transit: ZonedDateTime,
        val dhuhr: ZonedDateTime,
        val asr: ZonedDateTime,
        val maghrib: ZonedDateTime,
        val isha: ZonedDateTime
    )

    private fun computeBaseDay(
        date: LocalDate,
        district: District,
        method: PrayerCalculationMethod,
        asrMethod: AsrJuristicMethod
    ): BaseDayTimes {
        val jd0 = julianDate(date)
        val lat = district.latitude
        val lng = district.longitude

        // Pass 1: estimate around local solar noon
        val approxNoonJd = jd0 + (12.0 - lng / 15.0) / 24.0
        val transitHour1 = computeTransitHour(approxNoonJd, lng)

        // Pass 2: refine each event at its approximate time for high-precision 100-year accuracy
        val fajrHour = refineEventHour(jd0, lat, lng, -method.fajrAngle, isMorning = true, initialHour = 5.0)
        val sunriseHour = refineEventHour(jd0, lat, lng, SUNRISE_SUNSET_ANGLE, isMorning = true, initialHour = 6.0)
        val transitHour = computeTransitHour(jd0 + (transitHour1 - DHAKA_UTC_OFFSET_HOURS) / 24.0, lng)
        val asrHour = refineAsrHour(jd0, lat, lng, asrMethod.shadowFactor, initialHour = 15.5)
        val sunsetHour = refineEventHour(jd0, lat, lng, SUNRISE_SUNSET_ANGLE, isMorning = false, initialHour = 18.0)

        val fajr = hoursToZonedDateTime(date, fajrHour)
        val sunrise = hoursToZonedDateTime(date, sunriseHour)
        val transit = hoursToZonedDateTime(date, transitHour)
        val dhuhr = transit.plusMinutes(DHUHR_AFTER_TRANSIT_MINUTES)
        val asr = hoursToZonedDateTime(date, asrHour)
        val maghrib = hoursToZonedDateTime(date, sunsetHour)

        val isha = if (method.ishaAngle != null) {
            val ishaHour = refineEventHour(jd0, lat, lng, -method.ishaAngle, isMorning = false, initialHour = 19.5)
            hoursToZonedDateTime(date, ishaHour)
        } else {
            maghrib.plusMinutes((method.ishaMinutesAfterMaghrib ?: 90).toLong())
        }

        return BaseDayTimes(
            fajr = fajr,
            sunrise = sunrise,
            transit = transit,
            dhuhr = dhuhr,
            asr = asr,
            maghrib = maghrib,
            isha = isha
        )
    }

    private fun refineEventHour(
        jd0: Double,
        lat: Double,
        lng: Double,
        altitudeDeg: Double,
        isMorning: Boolean,
        initialHour: Double
    ): Double {
        var hour = initialHour
        repeat(2) {
            val jd = jd0 + (hour - DHAKA_UTC_OFFSET_HOURS) / 24.0
            val (_, decl, eqt) = solarPosition(jd)
            val transit = fixHour(12.0 + DHAKA_UTC_OFFSET_HOURS - lng / 15.0 - eqt)
            val ha = hourAngleHours(lat, decl, altitudeDeg)
            hour = if (isMorning) transit - ha else transit + ha
        }
        return hour
    }

    private fun refineAsrHour(
        jd0: Double,
        lat: Double,
        lng: Double,
        shadowFactor: Double,
        initialHour: Double
    ): Double {
        var hour = initialHour
        repeat(2) {
            val jd = jd0 + (hour - DHAKA_UTC_OFFSET_HOURS) / 24.0
            val (_, decl, eqt) = solarPosition(jd)
            val transit = fixHour(12.0 + DHAKA_UTC_OFFSET_HOURS - lng / 15.0 - eqt)
            val angle = deg(atan(1.0 / (shadowFactor + tan(rad(abs(lat - decl))))))
            val ha = hourAngleHours(lat, decl, angle)
            hour = transit + ha
        }
        return hour
    }

    private fun computeTransitHour(jd: Double, lng: Double): Double {
        val (_, _, eqt) = solarPosition(jd)
        return fixHour(12.0 + DHAKA_UTC_OFFSET_HOURS - lng / 15.0 - eqt)
    }

    private fun hourAngleHours(lat: Double, decl: Double, altitudeDeg: Double): Double {
        val numerator = sin(rad(altitudeDeg)) - sin(rad(lat)) * sin(rad(decl))
        val denominator = cos(rad(lat)) * cos(rad(decl))
        val cosHa = (numerator / denominator).coerceIn(-1.0, 1.0)
        return deg(acos(cosHa)) / 15.0
    }

    /**
     * Returns Triple(rightAscensionHours, declinationDeg, equationOfTimeHours)
     */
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

    private fun hoursToZonedDateTime(date: LocalDate, hours: Double): ZonedDateTime {
        val normalizedSeconds = (hours * 3600.0).roundToLong()
        return date.atStartOfDay(DHAKA_ZONE).plusSeconds(normalizedSeconds)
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
